package Controller;

import Model.customers;
import Model.interfaces.customerInterface;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import utils.Luhn;

/**
 *
 * @author jein
 */
public class CustomerControler {

    public customers cust = new customers();
    private final Luhn luhn = new Luhn();
    private static int nomorTerakhir = 0;

    // Ambil satu halaman customer
    public List<customerInterface> getAll(int limit, int offset) {
        return cust.getCustomer(limit, offset);
    }

    // Cari berdasarkan nama atau nomor HP (besar/kecil huruf tidak dibedakan)
    public List<customerInterface> cari(String kataKunci) {
        List<customerInterface> semua = cust.getCustomer(1000, 0);
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return semua;
        }
        String kunci = kataKunci.trim().toLowerCase();
        List<customerInterface> hasil = new ArrayList<>();
        for (customerInterface c : semua) {
            if (c.nama.toLowerCase().contains(kunci) || c.nomorHp.contains(kunci)) {
                hasil.add(c);
            }
        }
        return hasil;
    }

    // Dictionary<String, Customer>: nomor HP -> customer
    public Map<String, customerInterface> getMapByNomorHp() {
        Map<String, customerInterface> peta = new HashMap<>();
        for (customerInterface c : cust.getCustomer(1000, 0)) {
            peta.put(c.nomorHp, c);
        }
        return peta;
    }

    // Kode otomatis: C001, C002, ... ditambah 1 huruf pengaman dari Luhn
    public String buatKodeBaru() {
        int terbesar = nomorTerakhir;
        for (customerInterface c : cust.getCustomer(1000, 0)) {
            try {
                int nomor = Integer.parseInt(c.kode.substring(1, 4));
                if (nomor > terbesar) {
                    terbesar = nomor;
                }
            } catch (Exception e) {
                // kode dengan format lain dilewati
            }
        }
        nomorTerakhir = terbesar + 1;
        String dasar = String.format("C%03d", nomorTerakhir);
        return dasar + luhn.chekSumGenerate(dasar);
    }

    public void tambah(String nama, LocalDate tanggalLahir, String nomorHp) {
        cust.add(new customerInterface(buatKodeBaru(), nama, tanggalLahir, nomorHp));
    }

    public int ubah(String kode, String nama, String nomorHp) throws SQLException {
        return cust.update(
                new String[]{"nama", "nomor_hp"},
                new String[]{nama, nomorHp}
        ).where("kode = '" + kode + "'").execute();
    }

    public int hapus(String kode) {
        // removeCustomer memakai "kode = %s", jadi tanda kutip ditambahkan di sini
        return cust.removeCustomer("'" + kode + "'");
    }
}
