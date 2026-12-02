package View;

import Controller.CustomerControler;
import Model.interfaces.customerInterface;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Tampilan Customer.
 * Alur: View (file ini) -> Controller (CustomerControler) -> Model (customers).
 *
 * @author jein
 */
public class customer extends JFrame {

    private final CustomerControler controller = new CustomerControler();
    private final utils.Dialog dialog = new utils.Dialog();

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Tanggal Lahir", "Nomor HP", "Tanggal Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    private final JTextField kolomCari = new JTextField();
    private final JTextField kolomKode = new JTextField("(otomatis)");
    private final JTextField kolomNama = new JTextField();
    private final JTextField kolomTanggalLahir = new JTextField();
    private final JTextField kolomNomorHp = new JTextField();
    private final JLabel labelTotal = new JLabel("Jumlah customer : 0");

    private String kodeTerpilih = null;
    private String namaAsli = "";
    private String hpAsli = "";

    public customer() {
        setTitle("Customer");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        susunTampilan();
        pasangAksi();
        muatData();
    }

    // ---------- TAMPILAN ----------
    private void susunTampilan() {
        JLabel judul = new JLabel("Customer");
        judul.setFont(new Font("SansSerif", Font.BOLD, 30));

        JPanel barisCari = new JPanel(new BorderLayout(10, 0));
        barisCari.add(new JLabel("Cari Customer (Enter)"), BorderLayout.WEST);
        barisCari.add(kolomCari, BorderLayout.CENTER);

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        atas.add(judul, BorderLayout.NORTH);
        atas.add(barisCari, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(26);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        kolomKode.setEditable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        tambahBaris(form, g, 0, "Kode", kolomKode);
        tambahBaris(form, g, 1, "Nama *", kolomNama);
        tambahBaris(form, g, 2, "Tanggal Lahir * (yyyy-MM-dd)", kolomTanggalLahir);
        tambahBaris(form, g, 3, "Nomor HP * (10 - 12 angka)", kolomNomorHp);

        JButton tombolTambah = new JButton("Tambah");
        JButton tombolUbah = new JButton("Ubah");
        JButton tombolHapus = new JButton("Hapus");
        JButton tombolKosongkan = new JButton("Kosongkan");
        tombolTambah.addActionListener(e -> tambah());
        tombolUbah.addActionListener(e -> ubah());
        tombolHapus.addActionListener(e -> hapus());
        tombolKosongkan.addActionListener(e -> kosongkan());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        tombol.add(tombolTambah);
        tombol.add(tombolUbah);
        tombol.add(tombolHapus);
        tombol.add(tombolKosongkan);
        tombol.add(labelTotal);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);
        bawah.setPreferredSize(new Dimension(1000, 230));

        setLayout(new BorderLayout());
        add(atas, BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    private void tambahBaris(JPanel form, GridBagConstraints g, int baris, String teks, JTextField kolom) {
        g.gridy = baris;
        g.gridx = 0;
        g.weightx = 0;
        form.add(new JLabel(teks), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(kolom, g);
    }

    private void pasangAksi() {
        kolomCari.addActionListener(e -> cari());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });
    }

    // ---------- DATA ----------
    private void muatData() {
        isiTabel(controller.getAll());
    }

    private void isiTabel(List<customerInterface> data) {
        modelTabel.setRowCount(0);
        for (customerInterface c : data) {
            modelTabel.addRow(new Object[]{c.kode, c.nama, c.tanggal_lahir, c.nomorHp, c.tanggal_daftar});
        }
        labelTotal.setText("Jumlah customer : " + data.size());
    }

    private void pilihBaris() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            return;
        }
        kodeTerpilih = String.valueOf(modelTabel.getValueAt(r, 0));
        namaAsli = String.valueOf(modelTabel.getValueAt(r, 1));
        hpAsli = String.valueOf(modelTabel.getValueAt(r, 3));
        kolomKode.setText(kodeTerpilih);
        kolomNama.setText(namaAsli);
        kolomTanggalLahir.setText(String.valueOf(modelTabel.getValueAt(r, 2)));
        kolomNomorHp.setText(hpAsli);
        kolomTanggalLahir.setEnabled(false); // tanggal lahir tidak bisa diubah
    }

    private void kosongkan() {
        kodeTerpilih = null;
        kolomKode.setText("(otomatis)");
        kolomNama.setText("");
        kolomTanggalLahir.setText("");
        kolomNomorHp.setText("");
        kolomTanggalLahir.setEnabled(true);
        tabel.clearSelection();
    }

    // ---------- CARI ----------
    private void cari() {
        String kunci = kolomCari.getText().trim();
        List<customerInterface> hasil = controller.cari(kunci);
        isiTabel(hasil);
        if (kunci.isEmpty()) {
            info("Kata kunci belum diisi, jadi semua customer ditampilkan.");
        } else if (hasil.isEmpty()) {
            info("Tidak ada customer dengan kata kunci '" + kunci + "'. Coba nama atau No HP.");
        }
    }

    // ---------- VALIDASI ----------
    private String cekNamaDanHp(String nama, String hp) {
        if (nama.isEmpty()) {
            return "Nama belum diisi. Lengkapi semua kolom.";
        }
        if (hp.isEmpty()) {
            return "Nomor HP belum diisi. Lengkapi semua kolom.";
        }
        if (!hp.matches("\\d{10,12}")) {
            return "No HP tidak valid. Gunakan 10 - 12 angka.";
        }
        return null;
    }

    // ---------- TAMBAH ----------
    private void tambah() {
        String nama = kolomNama.getText().trim();
        String hp = kolomNomorHp.getText().trim();
        String teksTanggal = kolomTanggalLahir.getText().trim();

        String salah = cekNamaDanHp(nama, hp);
        if (salah == null && teksTanggal.isEmpty()) {
            salah = "Tanggal lahir belum diisi. Lengkapi semua kolom.";
        }
        LocalDate tanggal = null;
        if (salah == null) {
            try {
                tanggal = LocalDate.parse(teksTanggal);
            } catch (DateTimeParseException e) {
                salah = "Format tanggal lahir salah. Gunakan yyyy-MM-dd, contoh 2000-11-10.";
            }
        }
        if (salah != null) {
            galat("Gagal Menyimpan", salah);
            return;
        }

        for (customerInterface c : controller.getAll()) {
            if (c.nama.equalsIgnoreCase(nama) || c.nomorHp.equals(hp)) {
                galat("Gagal Menambah Customer",
                        "Customer gagal ditambahkan karena nama atau No HP sudah terdaftar atas nama "
                        + c.nama + ". Gunakan data lain.");
                return;
            }
        }

        try {
            controller.tambah(nama, tanggal, hp);
            muatData();
            kosongkan();
            sukses("Customer " + nama + " berhasil ditambahkan sebagai member.");
        } catch (Exception e) {
            galat("Gagal Menyimpan", e.getMessage());
        }
    }

    // ---------- UBAH ----------
    private void ubah() {
        if (kodeTerpilih == null) {
            info("Pilih customer di tabel dulu, lalu ubah datanya.");
            return;
        }
        String nama = kolomNama.getText().trim();
        String hp = kolomNomorHp.getText().trim();
        String salah = cekNamaDanHp(nama, hp);
        if (salah != null) {
            galat("Gagal Menyimpan", salah);
            return;
        }
        if (nama.equals(namaAsli) && hp.equals(hpAsli)) {
            info("Tidak ada data yang diubah, jadi tidak ada yang disimpan.");
            return;
        }
        try {
            int hasil = controller.ubah(kodeTerpilih, nama, hp);
            if (hasil > 0) {
                muatData();
                kosongkan();
                sukses("Data customer " + nama + " berhasil diubah.");
            } else {
                galat("Gagal Mengubah", "Data customer tidak ditemukan atau gagal diubah.");
            }
        }catch(SQLIntegrityConstraintViolationException e){
            this.dialog.error(this, "Terjadi duplikasi. Nomor telah digunakan");
        } 
        catch (Exception e) {
            galat("Gagal Mengubah", e.getMessage());
        }
    }

    // ---------- HAPUS ----------
    private void hapus() {
        if (kodeTerpilih == null) {
            info("Pilih customer di tabel dulu, lalu klik Hapus.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus customer " + namaAsli + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int hasil = controller.hapus(kodeTerpilih);
            if (hasil > 0) {
                String nama = namaAsli;
                muatData();
                kosongkan();
                sukses("Customer " + nama + " berhasil dihapus.");
            } else {
                galat("Gagal Menghapus", "Data customer tidak ditemukan atau gagal dihapus.");
            }
        } catch (Exception e) {
            galat("Gagal Menghapus", e.getMessage());
        }
    }

    // ---------- POPUP ----------
    private void sukses(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void galat(String judul, String pesan) {
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    // Untuk mencoba jendela ini sendirian (klik kanan file -> Run File)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new customer().setVisible(true));
    }
}