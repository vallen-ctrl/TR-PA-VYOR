/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.customers;
import Model.interfaces.customerInterface;
import Model.interfaces.productInterface;
import Model.interfaces.transaction_itemInterface;
import Model.interfaces.transactionsInterface;
import Model.interfaces.vouchersInterface;
import Model.products;
import Model.transaction_items;
import Model.transactions;
import Model.vouchers;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import utils.GenerateRandomKode;
import utils.Luhn;
import utils.voucher;

/**
 *
 * @author ricor
 */
public class TransaksiController {

    public static final BigDecimal PERSEN_DISKON_VOUCHER = new BigDecimal("10");
    private static final BigDecimal TARIF_PAJAK = new BigDecimal("0.11");

    public record ItemKeranjangInput(
            String kodeBarang,
            String namaBarang,
            int qty,
            String satuan,
            BigDecimal hargaSatuan
            ) {}

    public record HasilSimpanTransaksi(
            boolean berhasil,
            String pesan,
            long transactionId
            ) {}

    public record HasilCekVoucherMember(
            boolean ditemukan,
            boolean berhakVoucher,
            String pesan,
            customerInterface customer,
            Integer voucherId,
            String kodeVoucher,
            LocalDate berlakuSampai,
            BigDecimal persenDiskon
            ) {}

    public record RingkasanBelanja(
            BigDecimal subTotal,
            BigDecimal diskonVoucher,
            BigDecimal pajak,
            BigDecimal grandTotal
            ) {}

    private record ItemTervalidasi(
            int productId,
            ItemKeranjangInput input
            ) {}

    public productInterface cariProdukByNomor(String nomor) throws SQLException {
        return new products().getProductByNumber(nomor);
    }

    public BigDecimal parseNominalUang(Object rawValue) {
        if (rawValue == null) {
            return BigDecimal.ZERO;
        }
        String clean = rawValue.toString().replaceAll("[^0-9]", "");
        return clean.isEmpty() ? BigDecimal.ZERO : new BigDecimal(clean);
    }

    public boolean cekStatusVoucherHariIni(int customerId, LocalDate tanggalCek) {
        LocalDate hariIni = tanggalCek != null ? tanggalCek : LocalDate.now();

        vouchers voucherModel = new vouchers();
        vouchersInterface voucherAktif = voucherModel.getVoucherAktifByCustomer(customerId, hariIni);
        boolean sudahPunyaVoucherAktif = voucherAktif != null
                && voucherAktif.kode != null
                && !voucherAktif.kode.isBlank();

        if (sudahPunyaVoucherAktif) {
            return true; 
        }

        customerInterface cust = new customers().getCustomerById(customerId);
        if (cust == null || cust.tanggal_lahir == null) {
            return false; 
        }

        voucher validatorVoucher = new voucher();
        return validatorVoucher.checkIsValidDate(hariIni, cust.tanggal_lahir);
    }

    public BigDecimal hitungDiskonVoucher(BigDecimal subTotal, BigDecimal persenDiskon) {
        if (subTotal == null || subTotal.signum() <= 0 || persenDiskon == null || persenDiskon.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return subTotal.multiply(persenDiskon)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }

    public RingkasanBelanja hitungRingkasanBelanja(
            Iterable<Object> daftarTotalBaris,
            BigDecimal persenDiskonAktif
    ) {
        BigDecimal subTotal = BigDecimal.ZERO;
        if (daftarTotalBaris != null) {
            for (Object valTotal : daftarTotalBaris) {
                subTotal = subTotal.add(parseNominalUang(valTotal));
            }
        }

        BigDecimal diskonVoucher = (persenDiskonAktif != null && persenDiskonAktif.signum() > 0)
                ? hitungDiskonVoucher(subTotal, persenDiskonAktif)
                : BigDecimal.ZERO;

        BigDecimal pajak = subTotal.multiply(TARIF_PAJAK)
                .setScale(0, RoundingMode.HALF_UP);

        BigDecimal grandTotal = subTotal.add(pajak).subtract(diskonVoucher);
        if (grandTotal.compareTo(BigDecimal.ZERO) < 0) {
            grandTotal = BigDecimal.ZERO;
        }

        return new RingkasanBelanja(subTotal, diskonVoucher, pajak, grandTotal);
    }

    public HasilCekVoucherMember cekCustomerDanVoucher(
            String kodeMember,
            String kodeVoucher,
            LocalDate tanggalTransaksi
    ) {
        String kodeMemberBersih = kodeMember != null ? kodeMember.trim() : "";
        customerInterface cust = !kodeMemberBersih.isEmpty()
                ? new customers().getCustomerByKode(kodeMemberBersih)
                : null;

        if (cust == null) {
            return new HasilCekVoucherMember(
                    false,
                    false,
                    "Member dengan kode '" + kodeMemberBersih + "' tidak ditemukan!",
                    null,
                    null,
                    "",
                    null,
                    BigDecimal.ZERO
            );
        }

        String kodeVoucherBersih = kodeVoucher != null ? kodeVoucher.trim() : "";
        if (kodeVoucherBersih.isEmpty()) {
            return new HasilCekVoucherMember(
                    true,
                    false,
                    "Data member ditemukan.",
                    cust,
                    null,
                    "",
                    null,
                    BigDecimal.ZERO
            );
        }

        LocalDate hariIni = tanggalTransaksi != null ? tanggalTransaksi : LocalDate.now();
        vouchersInterface voucherValid = new vouchers()
                .getVoucherValidByKodeDanCustomer(kodeVoucherBersih, cust.id, hariIni);

        if (voucherValid == null) {
            return new HasilCekVoucherMember(
                    true,
                    false,
                    "Kode voucher tidak valid, sudah digunakan, atau sudah kedaluwarsa.",
                    cust,
                    null,
                    kodeVoucherBersih,
                    null,
                    BigDecimal.ZERO
            );
        }

        BigDecimal persen = (voucherValid.persen_diskon != null && voucherValid.persen_diskon.signum() > 0)
                ? voucherValid.persen_diskon
                : PERSEN_DISKON_VOUCHER;

        return new HasilCekVoucherMember(
                true,
                true,
                "Voucher valid! Diskon " + persen.stripTrailingZeros().toPlainString() + "% diterapkan.",
                cust,
                voucherValid.id,
                voucherValid.kode,
                voucherValid.berlaku_sampai,
                persen
        );
    }

    public String terbitkanVoucherSetelahTransaksi(int customerId, LocalDate tanggalTransaksi) {
        customerInterface cust = new customers().getCustomerById(customerId);
        if (cust == null || cust.tanggal_lahir == null) {
            return "";
        }

        LocalDate hariIni = tanggalTransaksi != null ? tanggalTransaksi : LocalDate.now();
        voucher validatorVoucher = new voucher();
        if (!validatorVoucher.checkIsValidDate(hariIni, cust.tanggal_lahir)) {
            return "";
        }

        int bulan = cust.tanggal_lahir.getMonthValue();
        int hari = cust.tanggal_lahir.getDayOfMonth();
        if (bulan == 2 && hari == 29 && !Year.of(hariIni.getYear()).isLeap()) {
            hari = 28;
        }
        LocalDate batasAwal = LocalDate.of(hariIni.getYear(), bulan, hari);
        LocalDate batasAkhir = batasAwal.plusDays(validatorVoucher.extensionDays);

        vouchers voucherModel = new vouchers();
        vouchersInterface voucherAktif = voucherModel.getVoucherAktifByCustomer(cust.id, hariIni);
        if (voucherAktif != null && voucherAktif.kode != null && !voucherAktif.kode.isBlank()) {
            return voucherAktif.kode.trim();
        }

        if (this.cekStatusVoucherHariIni(cust.id, hariIni)) {
            return voucherAktif != null ? voucherAktif.kode.trim() : "";
        }

        String kodeBaru = buatKodeVoucher();
        voucherModel.add(new vouchersInterface(
                cust.id,
                kodeBaru,
                "ulang_tahun",
                PERSEN_DISKON_VOUCHER,
                batasAwal,
                batasAkhir,
                "aktif"
        ));
        return kodeBaru;
    }

    public HasilSimpanTransaksi simpanTransaksi(
            transactionsInterface trx,
            List<ItemKeranjangInput> items
    ) {
        try {
            if (trx == null) {
                return new HasilSimpanTransaksi(false, "Data transaksi tidak valid!", -1);
            }
            if (items == null || items.isEmpty()) {
                return new HasilSimpanTransaksi(false, "Keranjang belanja masih kosong!", -1);
            }

            products prodModel = new products();
            java.util.List<ItemTervalidasi> daftarValid = new java.util.ArrayList<>();

            // 1. Validasi seluruh item & stok sebelum menyimpan header transaksi
            for (ItemKeranjangInput in : items) {
                if (in == null || in.qty() <= 0) {
                    return new HasilSimpanTransaksi(
                            false,
                            "Jumlah (qty) barang tidak valid untuk kode: " + (in != null ? in.kodeBarang() : "-"),
                            -1
                    );
                }

                productInterface prod = prodModel.getProductByNumber(in.kodeBarang());
                if (prod == null || prod.id == null) {
                    return new HasilSimpanTransaksi(
                            false,
                            "Produk dengan kode '" + in.kodeBarang() + "' tidak ditemukan di database!",
                            -1
                    );
                }

                int sisaStok = (prod.stok != null) ? prod.stok : 0;
                if (sisaStok < in.qty()) {
                    return new HasilSimpanTransaksi(
                            false,
                            "Stok tidak cukup untuk '" + in.namaBarang() + "' (tersisa: " + sisaStok + ").",
                            -1
                    );
                }

                daftarValid.add(new ItemTervalidasi(prod.id, in));
            }

            // 2. Simpan header transaksi setelah semua item lolos validasi
            transactions trxModel = new transactions();
            long trxId = trxModel.add(trx);
            if (trxId <= 0) {
                return new HasilSimpanTransaksi(false, "Gagal menyimpan transaksi ke database!", -1);
            }

            // 3. Simpan item transaksi & kurangi stok
            transaction_items itemModel = new transaction_items();
            for (ItemTervalidasi valid : daftarValid) {
                ItemKeranjangInput in = valid.input();
                transaction_itemInterface item = new transaction_itemInterface(
                        trxId,
                        valid.productId(),
                        in.kodeBarang(),
                        in.namaBarang(),
                        in.qty(),
                        in.satuan(),
                        in.hargaSatuan()
                );
                itemModel.add(item);
                prodModel.kurangiStok(valid.productId(), in.qty());
            }

            if (trx.voucher_id != null) {
                new vouchers().tandaiDipakai(trx.voucher_id);
            }

            return new HasilSimpanTransaksi(true, "Transaksi berhasil disimpan.", trxId);
        } catch (Exception ex) {
            return new HasilSimpanTransaksi(
                    false,
                    "Error menyimpan transaksi: " + ex.getMessage(),
                    -1
            );
        }
    }

    public List<transactionsInterface> daftarTransaksi(
            String status,
            LocalDate dari,
            LocalDate sampai,
            Integer customerId,
            int limit,
            int offset
    ) {
        return new transactions().daftar(status, dari, sampai, customerId, limit, offset);
    }

    public List<transaction_itemInterface> detailItemTransaksi(long transactionId) {
        return new transaction_items().byTransaksi(transactionId);
    }

    public String buatKodeVoucher() {
        GenerateRandomKode generator = new GenerateRandomKode();
        Luhn luhn = new Luhn();

        String kodeDasar = generator.generate(4);
        char checkDigit = luhn.chekSumGenerate(kodeDasar);
        return kodeDasar + checkDigit;
    }

    private String formatRupiah(BigDecimal amount) {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        rupiah.setMaximumFractionDigits(0);
        rupiah.setRoundingMode(RoundingMode.HALF_UP);
        BigDecimal safe = amount != null ? amount : BigDecimal.ZERO;
        return rupiah.format(safe);
    }

    public String buatStruk(
            long transactionId,
            String noNota,
            List<ItemKeranjangInput> items,
            BigDecimal subTotal,
            BigDecimal diskonVoucher,
            BigDecimal pajak11Persen,
            BigDecimal grandTotal,
            BigDecimal bayar,
            BigDecimal kembalian,
            String kodeVoucher
    ) {
        BigDecimal safeSubTotal = subTotal != null ? subTotal : BigDecimal.ZERO;
        BigDecimal safeDiskon = diskonVoucher != null ? diskonVoucher : BigDecimal.ZERO;
        BigDecimal safePajak = pajak11Persen != null ? pajak11Persen : BigDecimal.ZERO;
        BigDecimal safeGrandTotal = grandTotal != null ? grandTotal : BigDecimal.ZERO;
        BigDecimal safeBayar = bayar != null ? bayar : BigDecimal.ZERO;
        BigDecimal safeKembalian = kembalian != null ? kembalian : BigDecimal.ZERO;

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            STRUK TRANSAKSI             \n");
        sb.append("========================================\n");
        sb.append("ID Trx     : #").append(transactionId).append("\n");
        sb.append("No. Nota   : ").append((noNota != null && !noNota.isBlank()) ? noNota.trim() : "-").append("\n");
        sb.append("----------------------------------------\n");

        if (items != null) {
            for (ItemKeranjangInput item : items) {
                if (item == null) {
                    continue;
                }
                BigDecimal hargaSatuan = item.hargaSatuan() != null ? item.hargaSatuan() : BigDecimal.ZERO;
                int qty = Math.max(0, item.qty());
                String satuan = item.satuan() != null ? item.satuan() : "";
                String namaBarang = item.namaBarang() != null ? item.namaBarang() : "-";

                BigDecimal totalItem = hargaSatuan.multiply(BigDecimal.valueOf(qty));
                sb.append(namaBarang).append("\n");
                sb.append("  ")
                        .append(qty).append(satuan.isEmpty() ? "" : " " + satuan)
                        .append(" x ").append(formatRupiah(hargaSatuan))
                        .append(" = ").append(formatRupiah(totalItem)).append("\n");
            }
        }

        sb.append("----------------------------------------\n");
        sb.append("Sub Total  : ").append(formatRupiah(safeSubTotal)).append("\n");
        sb.append("Diskon     : ").append(formatRupiah(safeDiskon)).append("\n");
        sb.append("Pajak (11%): ").append(formatRupiah(safePajak)).append("\n");
        sb.append("Grand Total: ").append(formatRupiah(safeGrandTotal)).append("\n");
        sb.append("Bayar      : ").append(formatRupiah(safeBayar)).append("\n");
        sb.append("Kembalian  : ").append(formatRupiah(safeKembalian)).append("\n");

        if (kodeVoucher != null && !kodeVoucher.isBlank()) {
            sb.append("----------------------------------------\n");
            sb.append("Kode Voucher: ").append(kodeVoucher.trim()).append("\n");
        }

        sb.append("========================================\n");
        return sb.toString();
    }

}
