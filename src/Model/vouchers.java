/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import Model.interfaces.vouchersInterface;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 *
 * @author vallen
 */
public class vouchers extends model {

    private String[] status = {"aktif", "dipakai", "kadaluarsa"};

    public void add(vouchersInterface voucher) {
        this.validator.chekPanjangKode(voucher.kode, 5);
        try {
            this.insert(
                    new String[]{"customer_id", "kode", "jenis", "persen_diskon", "berlaku_dari", "berlaku_sampai", "status"},
                    new String[]{
                        voucher.customer_id.toString(),
                        voucher.kode,
                        voucher.jenis,
                        voucher.persen_diskon != null ? voucher.persen_diskon.toString() : "0",
                        voucher.berlaku_dari.toString(),
                        voucher.berlaku_sampai.toString(),
                        voucher.status
                    }
            ).execute();
        } catch (SQLException ex) {
            System.getLogger(vouchers.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public vouchersInterface getVoucherAktifByCustomer(int customerId, LocalDate tanggalCek) {
        LocalDate acuan = tanggalCek != null ? tanggalCek : LocalDate.now();
        try (ResultSet res = this.select()
                .where("customer_id = %d AND status = 'aktif' AND berlaku_dari <= '%s' AND berlaku_sampai >= '%s'"
                        .formatted(customerId, acuan, acuan))
                .setLimit(1)
                .run()) {
            if (res != null && res.next()) {
                java.sql.Date mulai = res.getDate("berlaku_dari");
                java.sql.Date sampai = res.getDate("berlaku_sampai");
                return new vouchersInterface(
                        res.getInt("id"),
                        res.getInt("customer_id"),
                        res.getString("kode"),
                        res.getString("jenis"),
                        res.getBigDecimal("persen_diskon"),
                        mulai != null ? mulai.toLocalDate() : null,
                        sampai != null ? sampai.toLocalDate() : null,
                        res.getString("status")
                );
            }
        } catch (SQLException ex) {
            System.getLogger(vouchers.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    public boolean sudahKlaimUltah(int customerId, LocalDate dari, LocalDate sampai) {
        try (ResultSet res = this.select()
                .where("customer_id = %d AND jenis = 'ulang_tahun' AND berlaku_dari BETWEEN '%s' AND '%s'"
                        .formatted(customerId, dari, sampai))
                .setLimit(1)
                .run()) {
            if (res == null) {
                throw new IllegalStateException("Query voucher gagal");
            }
            return res.next();
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal cek klaim voucher", ex);
        }
    }

    public vouchersInterface getVoucherValidByKodeDanCustomer(String kodeVoucher, int customerId, LocalDate tanggalCek) {
        if (kodeVoucher == null || kodeVoucher.isBlank()) {
            return null;
        }
        String kodeAman = kodeVoucher.trim().replace("'", "''");
        LocalDate acuan = tanggalCek != null ? tanggalCek : LocalDate.now();
        try (ResultSet res = this.select()
                .where("kode = '%s' AND customer_id = %d AND status = 'aktif' AND berlaku_dari <= '%s' AND berlaku_sampai >= '%s'"
                        .formatted(kodeAman, customerId, acuan, acuan))
                .setLimit(1)
                .run()) {
            if (res != null && res.next()) {
                java.sql.Date mulai = res.getDate("berlaku_dari");
                java.sql.Date sampai = res.getDate("berlaku_sampai");
                return new vouchersInterface(
                        res.getInt("id"),
                        res.getInt("customer_id"),
                        res.getString("kode"),
                        res.getString("jenis"),
                        res.getBigDecimal("persen_diskon"),
                        mulai != null ? mulai.toLocalDate() : null,
                        sampai != null ? sampai.toLocalDate() : null,
                        res.getString("status")
                );
            }
        } catch (SQLException ex) {
            System.getLogger(vouchers.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    public int remove(String kode) {
        try {
            return this.delete().where("kode = '" + kode + "'").execute();
        } catch (SQLException ex) {
            System.getLogger(vouchers.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return -1;
    }

    /**
     *
     * @param Status 0 untuk aktif, 1 untuk dipakai, 2 untuk kadaluarsa
     * @return
     */
    public int updateStatus(int Status) {
        try {
            return this.updateOnce("status", this.status[Status]).execute();
        } catch (SQLException ex) {
            System.getLogger(vouchers.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return -1;
    }

    public int tandaiDipakai(int voucherId) throws SQLException {
        return this.updateOnce("status", "dipakai").where("id = " + voucherId).execute();
    }
}
