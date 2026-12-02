/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import java.awt.event.KeyEvent;
import javax.swing.JDialog;
import utils.TimeNow;
import View.components.AddBarang;
import javax.swing.table.DefaultTableModel;
import Controller.ProdukController;
import Model.interfaces.productInterface;
import java.sql.SQLException;
import Model.interfaces.categoriesInterface;
import View.components.AddCategories;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelListener;
import utils.Dialog;
import java.awt.event.ItemEvent;
import javax.swing.KeyStroke;
import utils.Text;

/**
 *
 * @author vallen
 */
public class produk extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(produk.class.getName());
    private TimeNow TIME = new TimeNow();
    private DefaultTableModel model;
    private ProdukController produkController = new ProdukController();
    private Dialog dialog = new Dialog();
    private List<categoriesInterface> categories = new ArrayList<>();
    private List<productInterface> produk = new ArrayList<>();
    private Text tx = new Text();

    private void toDetailProduk(long id) {
        detail_produk next = new detail_produk(String.valueOf(id));
        next.setSize(this.getSize());
        next.setLocation(this.getLocation());
        next.setVisible(true);
        this.dispose();
    }

    private void setWarning() {
        //stokKadaluarsa
        StringBuilder stokKadaluarsa = new StringBuilder();
        StringBuilder StokHabis = new StringBuilder();
        
        stokKadaluarsa.append("List barang: ");
        StokHabis.append("List Barang: ");
        List<String> kadaluarsa;
        List<String> menipis;
        try {
            kadaluarsa = this.produkController.getProdukMendekatiKadaluarsa();
            menipis = this.produkController.getProdukMendekatiStokHabis();
            for (String stok : kadaluarsa) {
                stokKadaluarsa.append(stok).append(", ");
            }

            for (String stok : menipis) {
                StokHabis.append(stok).append(", ");
            }

            
            this.ChangeBarangKadaluarsa.setText(String.valueOf(kadaluarsa.size()));
            this.ChangeBarangStokMenipis.setText(String.valueOf(menipis.size()));
            this.ChangeListBarangKadaluarsa.setText(stokKadaluarsa.toString());
            this.ChangeListBarangStokMenipis.setText(StokHabis.toString());
        } catch (SQLException ex) {
            System.getLogger(produk.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    private void setTableMouseListener() {
        this.TabelProduk.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2 || !SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                int viewRow = TabelProduk.rowAtPoint(e.getPoint());
                if (viewRow < 0) {
                    return;
                }

                int modelRow = TabelProduk.convertRowIndexToModel(viewRow);
                Object id = model.getValueAt(modelRow, 0);

                // aksi double click di sini, misalnya buka form edit
                System.out.println("Double click ID: " + id);
                toDetailProduk(Long.parseLong(String.valueOf(id)));
            }
        });
    }

    private void getAllProduk() {
        try {
            this.produk = this.produkController.get();
        } catch (SQLException ex) {
            System.getLogger(produk.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void renderTabel() {
        this.model.setRowCount(0);
        int ditemukan = 0;
        for (productInterface prod : this.produk) {
            int selectedItems = this.ComboBoxCategories.getSelectedIndex();
            if (selectedItems <= 0) {
                this.model.addRow(
                        new Object[]{prod.nomor, prod.nama, prod.String_categories,
                            prod.stok, prod.satuan, this.tx.formatUang(prod.harga_jual),
                            prod.String_supplier, prod.terakhir_disuppli}
                );
            } else if (selectedItems <= this.ComboBoxCategories.getItemCount() - 2 && this.categories.get(selectedItems - 1).name.equals(prod.String_categories)) { //unuk apply kalau terjadi perubahan
                this.model.addRow(
                        new Object[]{prod.nomor, prod.nama, prod.String_categories,
                            prod.stok, prod.satuan, prod.harga_jual,
                            prod.String_supplier, prod.terakhir_disuppli}
                );
            }
            ditemukan++;
        }
        this.ChangeTextLabelDitemukan.setText(String.valueOf(ditemukan));
    }

    private void renderCategory() {
        this.ComboBoxCategories.removeAllItems();
        try {
            this.categories = this.produkController.getCategories();
            if (this.categories.size() > 0) {
                this.ComboBoxCategories.addItem("Tampilkan Semua");
                for (categoriesInterface items : this.categories) {
                    this.ComboBoxCategories.addItem(items.name);
                }
            } else {
                this.ComboBoxCategories.addItem("Items Kosong");
            }
        } catch (SQLException ex) {
            System.getLogger(produk.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        this.ComboBoxCategories.addItem("Tambah baru");
    }

    private void search() {
        System.out.println("Start Search");
        int selectedKategoris = this.ComboBoxCategories.getSelectedIndex();
        Integer idKategori;
        if (selectedKategoris == 0) {
            idKategori = null;
        } else {
            idKategori = this.categories.get(selectedKategoris - 1).id;
        }

        try {
            this.produk = this.produkController.getByNumberAndIdKategori(
                    this.InputNomorAtauNamaBarang.getText().isBlank() ? null : this.InputNomorAtauNamaBarang.getText(), idKategori);
            this.renderTabel();
        } catch (SQLException ex) {
            System.getLogger(produk.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    /**
     * Creates new form produk
     */
    public produk() {
        initComponents();
        TIME.startTime(this.TextDateTimeNow, this.TextDayNow);
        this.setupShortcut();
        this.model = (DefaultTableModel) this.TabelProduk.getModel();
        this.getAllProduk();
        this.renderTabel();
        this.renderCategory();
        this.setTableMouseListener();
        
        this.setWarning();
    }

    private void toTransaksi() {
        Transaksi next = new Transaksi();
        next.setLocation(this.getLocation());
        next.setSize(this.getSize());
        next.setVisible(true);
        this.dispose();
    }

    private void toSupplier() {
        supplier next = new supplier();
        next.setLocation(this.getLocation());
        next.setSize(this.getSize());
        next.setVisible(true);
        this.dispose();
    }

    private void setupShortcut() {
        KeyStroke esc = KeyStroke.getKeyStroke(
                java.awt.event.KeyEvent.VK_ESCAPE, 0);
        KeyStroke enter = KeyStroke.getKeyStroke(
                java.awt.event.KeyEvent.VK_ENTER, 0);

        this.getRootPane().registerKeyboardAction(
                e -> toTransaksi(),
                esc,
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        this.getRootPane().registerKeyboardAction(
                e -> this.search(), enter, javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        TextDateTimeNow = new javax.swing.JLabel();
        TextDayNow = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        InputNomorAtauNamaBarang = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        ComboBoxCategories = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        ChangeBarangKadaluarsa = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        ChangeBarangStokMenipis = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        ChangeListBarangStokMenipis = new javax.swing.JLabel();
        ChangeListBarangKadaluarsa = new javax.swing.JLabel();
        ChangeTextLabelDitemukan = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelProduk = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        jToggleButton2 = new javax.swing.JToggleButton();
        ButtonToTransaksi = new javax.swing.JToggleButton();
        jToggleButton1 = new javax.swing.JToggleButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Liberation Sans", 1, 36)); // NOI18N
        jLabel1.setText("Manajemen Barang");

        TextDateTimeNow.setFont(new java.awt.Font("Liberation Sans", 1, 36)); // NOI18N
        TextDateTimeNow.setText("12 - 12- 2026 | 00:00:00");

        TextDayNow.setFont(new java.awt.Font("Liberation Sans", 1, 36)); // NOI18N
        TextDayNow.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        TextDayNow.setText("Senin");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(TextDateTimeNow))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(872, 872, 872)
                        .addComponent(TextDayNow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(TextDateTimeNow))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TextDayNow)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel4.setText("Cari Nomor / Nama barang (enter)");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(0, 25, Short.MAX_VALUE))
                    .addComponent(InputNomorAtauNamaBarang))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(InputNomorAtauNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel5.setText("Kategori");

        ComboBoxCategories.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        ComboBoxCategories.addItemListener(this::ComboBoxCategoriesItemStateChanged);
        ComboBoxCategories.addActionListener(this::ComboBoxCategoriesActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(ComboBoxCategories, 0, 164, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ComboBoxCategories)
                .addContainerGap())
        );

        jLabel6.setText("Ditemukan: ");

        jLabel7.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 51, 51));
        jLabel7.setText("Mendekati Kadaluarsa:");

        ChangeBarangKadaluarsa.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        ChangeBarangKadaluarsa.setForeground(new java.awt.Color(255, 51, 51));
        ChangeBarangKadaluarsa.setText("000");

        jLabel9.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 51, 51));
        jLabel9.setText("Stok Menipis:");

        ChangeBarangStokMenipis.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        ChangeBarangStokMenipis.setForeground(new java.awt.Color(255, 51, 51));
        ChangeBarangStokMenipis.setText("000");

        jLabel11.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 51, 51));
        jLabel11.setText("Barang");

        jLabel12.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 51, 51));
        jLabel12.setText("Barang");

        ChangeListBarangStokMenipis.setText("List Barang: ");
        ChangeListBarangStokMenipis.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        ChangeListBarangKadaluarsa.setText("List Barang: ");
        ChangeListBarangKadaluarsa.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ChangeBarangKadaluarsa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11))
                    .addComponent(ChangeListBarangKadaluarsa, javax.swing.GroupLayout.DEFAULT_SIZE, 357, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 61, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ChangeBarangStokMenipis)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(ChangeListBarangStokMenipis, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(ChangeBarangKadaluarsa)
                    .addComponent(jLabel9)
                    .addComponent(ChangeBarangStokMenipis)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ChangeListBarangStokMenipis, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(ChangeListBarangKadaluarsa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        ChangeTextLabelDitemukan.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        ChangeTextLabelDitemukan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChangeTextLabelDitemukan.setText("00");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(ChangeTextLabelDitemukan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(32, 32, 32)
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ChangeTextLabelDitemukan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        TabelProduk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Nomor", "Nama", "Kategori", "Stok", "Satuan", "Harga Jual", "Supplier", "Terakhir diSupply"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(TabelProduk);
        if (TabelProduk.getColumnModel().getColumnCount() > 0) {
            TabelProduk.getColumnModel().getColumn(3).setMaxWidth(50);
            TabelProduk.getColumnModel().getColumn(4).setMaxWidth(60);
        }

        jToggleButton2.setText("Lihat Supplier (F2)");
        jToggleButton2.addActionListener(this::jToggleButton2ActionPerformed);

        ButtonToTransaksi.setText("Kembali (esc)");
        ButtonToTransaksi.addActionListener(this::ButtonToTransaksiActionPerformed);

        jToggleButton1.setText("Tambah Barang (F1)");
        jToggleButton1.addActionListener(this::jToggleButton1ActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(ButtonToTransaksi, javax.swing.GroupLayout.DEFAULT_SIZE, 403, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jToggleButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jToggleButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 429, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ButtonToTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 439, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 68, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jToggleButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton2ActionPerformed
        this.toSupplier();
    }//GEN-LAST:event_jToggleButton2ActionPerformed

    private void ButtonToTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ButtonToTransaksiActionPerformed
        this.toTransaksi();
    }//GEN-LAST:event_ButtonToTransaksiActionPerformed

    private void jToggleButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton1ActionPerformed
        AddBarang panel = new AddBarang();
        JDialog modal = new JDialog(this, "Tambah Barang", true);
        modal.setContentPane(panel);
        modal.pack();
        modal.setLocationRelativeTo(this);
        modal.setVisible(true);

        this.getAllProduk();
        this.renderTabel();
        this.renderCategory();
    }//GEN-LAST:event_jToggleButton1ActionPerformed

    private void ComboBoxCategoriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ComboBoxCategoriesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ComboBoxCategoriesActionPerformed

    private void ComboBoxCategoriesItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_ComboBoxCategoriesItemStateChanged
        if (ItemEvent.SELECTED == evt.getStateChange()) {
            this.renderTabel();
            int maxCombobox = this.ComboBoxCategories.getItemCount() - 1;
            int selectedIdexItems = this.ComboBoxCategories.getSelectedIndex();

            System.out.println("MAX ->" + maxCombobox);
            System.out.println("now ->" + selectedIdexItems);
            if (maxCombobox > 0 && maxCombobox == selectedIdexItems && this.categories != null) {
                AddCategories addCategories = new AddCategories();
                this.dialog.show(this, "Tambah kategori", addCategories, true);
                this.renderCategory();
                this.ComboBoxCategories.setSelectedIndex(this.ComboBoxCategories.getItemCount() - 2);
            }
        }
    }//GEN-LAST:event_ComboBoxCategoriesItemStateChanged

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new produk().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton ButtonToTransaksi;
    private javax.swing.JLabel ChangeBarangKadaluarsa;
    private javax.swing.JLabel ChangeBarangStokMenipis;
    private javax.swing.JLabel ChangeListBarangKadaluarsa;
    private javax.swing.JLabel ChangeListBarangStokMenipis;
    private javax.swing.JLabel ChangeTextLabelDitemukan;
    private javax.swing.JComboBox<String> ComboBoxCategories;
    private javax.swing.JTextField InputNomorAtauNamaBarang;
    private javax.swing.JTable TabelProduk;
    private javax.swing.JLabel TextDateTimeNow;
    private javax.swing.JLabel TextDayNow;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JToggleButton jToggleButton1;
    private javax.swing.JToggleButton jToggleButton2;
    // End of variables declaration//GEN-END:variables
}
