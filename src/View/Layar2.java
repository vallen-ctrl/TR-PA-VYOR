/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

/**
 *
 * @author ricor
 */
public class Layar2 extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Layar2.class.getName());

    /**
     * Creates new form Layar2
     */
    public Layar2() {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        resetLayar(); // Membersihkan baris kosong bawaan JTable saat pertama dibuka
    }

    // =========================================================================
    // [MODUL C - UPDATE REAL-TIME CUSTOMER DISPLAY]
    // =========================================================================
    private String formatRupiahAman(Object nilai) {
        if (nilai == null) {
            return "Rp. 0";
        }
        String teks = nilai.toString().trim();
        if (teks.isEmpty()) {
            return "Rp. 0";
        }
        return teks.startsWith("Rp") ? teks : "Rp. " + teks;
    }

    public void updateKeranjang(javax.swing.table.DefaultTableModel modelKasir,
            String subTotal, String pajak, String grandTotal) {
        if (modelKasir == null) {
            return;
        }

        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.table.DefaultTableModel modelLayar2
                    = (javax.swing.table.DefaultTableModel) TabelBelanjaLayar2.getModel();
            modelLayar2.setRowCount(0);

            int jumlahKolom = modelKasir.getColumnCount();
            int colNama = modelKasir.findColumn("Nama");
            if (colNama < 0) {
                colNama = 1;
            }

            int colJumlah = modelKasir.findColumn("Jumlah");
            if (colJumlah < 0) {
                colJumlah = 2;
            }

            int colSatuan = modelKasir.findColumn("Satuan");
            if (colSatuan < 0) {
                colSatuan = 3;
            }

            int colNetto = modelKasir.findColumn("Netto");
            if (colNetto < 0) {
                colNetto = 5;
            }

            int colTotal = modelKasir.findColumn("Total");
            if (colTotal < 0) {
                colTotal = 6;
            }

            for (int i = 0; i < modelKasir.getRowCount(); i++) {
                Object nama = jumlahKolom > colNama ? modelKasir.getValueAt(i, colNama) : "";
                Object jumlah = jumlahKolom > colJumlah ? modelKasir.getValueAt(i, colJumlah) : 0;
                Object satuan = jumlahKolom > colSatuan ? modelKasir.getValueAt(i, colSatuan) : "";
                Object hargaAkhir = jumlahKolom > colNetto ? modelKasir.getValueAt(i, colNetto) : 0;
                Object total = jumlahKolom > colTotal ? modelKasir.getValueAt(i, colTotal) : 0;

                modelLayar2.addRow(new Object[]{
                    (i + 1),
                    nama,
                    jumlah,
                    satuan,
                    formatRupiahAman(hargaAkhir),
                    formatRupiahAman(total)
                });
            }

            LabelTotalBesar.setText(formatRupiahAman(grandTotal));
            LabelSubTotal.setText(formatRupiahAman(subTotal));
            LabelPajak.setText(formatRupiahAman(pajak));
            LabelGrandTotal.setText(formatRupiahAman(grandTotal));
        });
    }

    public void updatePembayaran(String metode, String dibayar, String kembalian, String pesanInfo) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            LabelMetode.setText((metode != null && !metode.isBlank()) ? metode : "-");
            LabelDibayar.setText(formatRupiahAman(dibayar));
            LabelKembalian.setText(formatRupiahAman(kembalian));
            if (pesanInfo != null && !pesanInfo.isBlank()) {
                jLabel16.setText(pesanInfo);
            }
        });
    }

    public void resetLayar() {
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.table.DefaultTableModel modelLayar2
                    = (javax.swing.table.DefaultTableModel) TabelBelanjaLayar2.getModel();
            modelLayar2.setRowCount(0);
            LabelTotalBesar.setText("Rp. 0");
            LabelSubTotal.setText("Rp. 0");
            LabelPajak.setText("Rp. 0");
            LabelGrandTotal.setText("Rp. 0");
            LabelMetode.setText("-");
            LabelDibayar.setText("Rp. 0");
            LabelKembalian.setText("Rp. 0");
            jLabel16.setText("Terima Kasih Telah Berbelanja!");
        });
    }

    public void tutupLayar() {
        javax.swing.SwingUtilities.invokeLater(() -> {
            resetLayar();
            dispose();
        });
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
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelBelanjaLayar2 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        LabelTotalBesar = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        LabelSubTotal = new javax.swing.JLabel();
        LabelPajak = new javax.swing.JLabel();
        LabelGrandTotal = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        LabelMetode = new javax.swing.JLabel();
        LabelDibayar = new javax.swing.JLabel();
        LabelKembalian = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Daftar Belanja Anda");

        TabelBelanjaLayar2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Nama Barang", "Jumlah", "Satuan", "Harga", "Total"
            }
        ));
        jScrollPane1.setViewportView(TabelBelanjaLayar2);

        jPanel3.setBackground(new java.awt.Color(13, 71, 161));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("TOTAL");

        LabelTotalBesar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        LabelTotalBesar.setForeground(new java.awt.Color(255, 255, 255));
        LabelTotalBesar.setText("Rp. 0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(84, 84, 84)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LabelTotalBesar)
                    .addComponent(jLabel2))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LabelTotalBesar)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jLabel4.setText("Sub Total");

        jLabel5.setText("Pajak (11%)");

        jLabel6.setText("Grand Total");

        LabelSubTotal.setText("Rp. 0 ");

        LabelPajak.setText("Rp. 0");

        LabelGrandTotal.setText("Rp. 0");

        jLabel10.setText("Metode Pembayaran");

        jLabel11.setText("Dibayar");

        jLabel12.setText("Kembalian");

        LabelMetode.setText("CASH / QRIS");

        LabelDibayar.setText("Rp. 0");

        LabelKembalian.setText("Rp. 0");

        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("Terima Kasih Telah Berbelanja!");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel12)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(LabelKembalian))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(LabelDibayar))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(LabelMetode))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(157, 157, 157)
                                .addComponent(LabelSubTotal))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(LabelGrandTotal))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(LabelPajak))
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSeparator2)
                            .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(9, 9, 9)
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LabelSubTotal)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(LabelPajak))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(LabelGrandTotal))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(LabelMetode))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(LabelDibayar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(LabelKembalian))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel16))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
        java.awt.EventQueue.invokeLater(() -> new Layar2().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel LabelDibayar;
    private javax.swing.JLabel LabelGrandTotal;
    private javax.swing.JLabel LabelKembalian;
    private javax.swing.JLabel LabelMetode;
    private javax.swing.JLabel LabelPajak;
    private javax.swing.JLabel LabelSubTotal;
    private javax.swing.JLabel LabelTotalBesar;
    private javax.swing.JTable TabelBelanjaLayar2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    // End of variables declaration//GEN-END:variables
}
