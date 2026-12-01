/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import java.awt.event.KeyEvent;
import utils.TimeNow;
import View.components.ModalAddOrEditSupplier;
import javax.swing.JDialog;
import javax.swing.table.DefaultTableModel;
import Controller.SupplierControler;
import Model.interfaces.SupplierInterface;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import javax.swing.event.TableModelEvent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import utils.Dialog;
import View.components.ModalAddOrEditSupplier;

/**
 *
 * @author vallen
 */
public class supplier extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(supplier.class.getName());
    private TimeNow TIME = new TimeNow();
    private DefaultTableModel model;
    private SupplierControler supplierControler = new SupplierControler();
    private List<SupplierInterface> supply = new ArrayList<>();
    private int selectedRow = 0;
    private Dialog dialog = new Dialog();

    /**
     * Creates new form produk
     */
    public supplier() {
        initComponents();
        TIME.startTime(this.TextDateTimeNow, this.TextDayNow);
        this.setupShortcut();
        this.getAllSupplier();
        this.model = (DefaultTableModel) this.TabelSupplier.getModel();
        this.RenderTabel();
        this.setupTabelListener();
    }

    private void toproduk() {
        produk next = new produk();
        next.setLocation(this.getLocation());
        next.setSize(this.getSize());
        next.setVisible(true);
        this.dispose();
    }

    private void search() {
        try {
            this.supply = this.supplierControler.getByName(this.InputTextSupplierName.getText());
        } catch (SQLException ex) {
            System.getLogger(supplier.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        this.RenderTabel();
    }

    private void hapusSupplier() {
        boolean isHapus = this.dialog.confirm(this, "Apakah anda ingin menghapus suppliyer " + this.supply.get(this.selectedRow).nama);
        if (isHapus) {
            try {
                this.supplierControler.hapusSupplier(this.supply.get(this.selectedRow).id);
            } catch (SQLException ex) {
                this.dialog.error(this, ex.getMessage());
            }
        }
    }

    private void toModalEditOrAdd(SupplierInterface addOrEdit) {
        ModalAddOrEditSupplier modal = addOrEdit!= null ? new ModalAddOrEditSupplier(addOrEdit) : new ModalAddOrEditSupplier();
        dialog.show(this, "Edit", modal, true);
    }

    private void setupTabelListener() {
        this.TabelSupplier.getSelectionModel().addListSelectionListener(e -> {
            int viewRow = this.TabelSupplier.getSelectedRow();
            if (viewRow >= 0) {
                this.selectedRow = this.TabelSupplier.convertRowIndexToModel(viewRow);
                System.out.println("Selected Row -> " + this.selectedRow);
            }
        });

        this.TabelSupplier.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2 || !SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                int viewRow = TabelSupplier.rowAtPoint(e.getPoint());
                if (viewRow < 0) {
                    return;
                }

                int modelRow = TabelSupplier.convertRowIndexToModel(viewRow);

                toModalEditOrAdd(new SupplierInterface(
                        (int) model.getValueAt(modelRow, 0),
                        (String) model.getValueAt(modelRow, 1),
                        (String) model.getValueAt(modelRow, 2),
                        (String) model.getValueAt(modelRow, 3)));
                
                getAllSupplier();
                RenderTabel();
            }
        });

        this.model.addTableModelListener(Event -> {
            if (Event.getType() == TableModelEvent.UPDATE) {
                int row = Event.getFirstRow();
                if (row >= 0) {

                    Object[] semuaNilai = new Object[this.model.getColumnCount()];
                    for (int i = 0; i < semuaNilai.length; i++) {
                        semuaNilai[i] = this.model.getValueAt(row, i);
                    }

                    int id = Integer.parseInt(String.valueOf(semuaNilai[0]));
                    String nama = String.valueOf(semuaNilai[1]);
                    String alamat = String.valueOf(semuaNilai[2]);
                    String nomor_hp = String.valueOf(semuaNilai[3]);

                    try {
                        this.supplierControler.updateSupplier(new SupplierInterface(id, nama, alamat, nomor_hp));
                        this.dialog.info(this, "Penghapusan berhasil");
                    } catch (SQLException ex) {
                        this.dialog.error(this, ex.getMessage());
                    }
                }
            }
        });
    }

    private void setupShortcut() {
        KeyStroke esc = KeyStroke.getKeyStroke(
                java.awt.event.KeyEvent.VK_ESCAPE, 0);
        KeyStroke enter = KeyStroke.getKeyStroke(
                java.awt.event.KeyEvent.VK_ENTER, 0);

        this.getRootPane().registerKeyboardAction(
                e -> toproduk(),
                esc,
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        this.getRootPane().registerKeyboardAction(
                e -> this.search(),
                enter,
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void getAllSupplier() {
        try {
            this.supply = this.supplierControler.getAll();
        } catch (SQLException ex) {
            System.getLogger(supplier.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void RenderTabel() {
        this.model.setRowCount(0);
        for (SupplierInterface suply : this.supply) {
            this.model.addRow(new Object[]{suply.id, suply.nama, suply.alamat, suply.nomorHp});
        }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelSupplier = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        ButtonToAddSupplier = new javax.swing.JToggleButton();
        ButtonToTransaksi = new javax.swing.JToggleButton();
        jButton1 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        InputTextSupplierName = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Liberation Sans", 1, 36)); // NOI18N
        jLabel1.setText("Supplier");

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
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(TextDateTimeNow))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(897, 897, 897)
                        .addComponent(TextDayNow, javax.swing.GroupLayout.DEFAULT_SIZE, 359, Short.MAX_VALUE)))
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

        TabelSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "No.", "Nama Supplier", "Alamat", "Nomor Hp"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(TabelSupplier);
        if (TabelSupplier.getColumnModel().getColumnCount() > 0) {
            TabelSupplier.getColumnModel().getColumn(0).setMaxWidth(100);
        }

        ButtonToAddSupplier.setText("Tambah Supplier");
        ButtonToAddSupplier.addActionListener(this::ButtonToAddSupplierActionPerformed);

        ButtonToTransaksi.setText("Kembali (esc)");
        ButtonToTransaksi.addActionListener(this::ButtonToTransaksiActionPerformed);

        jButton1.setText("HapusSupplier dipilih");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(ButtonToTransaksi, javax.swing.GroupLayout.DEFAULT_SIZE, 527, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 19, Short.MAX_VALUE)
                .addComponent(ButtonToAddSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, 535, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(ButtonToTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(ButtonToAddSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel4.setText("Cari Supplier (Enter)");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(0, 260, Short.MAX_VALUE))
                    .addComponent(InputTextSupplierName))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(InputTextSupplierName, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 303, Short.MAX_VALUE)
                .addGap(36, 36, 36)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ButtonToAddSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ButtonToAddSupplierActionPerformed
        ModalAddOrEditSupplier modal = new ModalAddOrEditSupplier();
        JDialog dialog = new JDialog(this, "Tambah supplier", true);
        dialog.setContentPane(modal);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        this.RenderTabel();
    }//GEN-LAST:event_ButtonToAddSupplierActionPerformed

    private void ButtonToTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ButtonToTransaksiActionPerformed
        this.toproduk();
    }//GEN-LAST:event_ButtonToTransaksiActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        this.hapusSupplier();
    }//GEN-LAST:event_jButton1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new supplier().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton ButtonToAddSupplier;
    private javax.swing.JToggleButton ButtonToTransaksi;
    private javax.swing.JTextField InputTextSupplierName;
    private javax.swing.JTable TabelSupplier;
    private javax.swing.JLabel TextDateTimeNow;
    private javax.swing.JLabel TextDayNow;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
