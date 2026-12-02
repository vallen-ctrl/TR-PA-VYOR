package utils;

import java.awt.Component;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class Dialog {

    private static final String TITLE_APP = "Kasir";

    public void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void warning(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirm(Component parent, String pesan) {
        int hasil = JOptionPane.showConfirmDialog(
                parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return hasil == JOptionPane.YES_OPTION;
    }

//    public String input(Component parent, String pesan) {
//        return JOptionPane.showInputDialog(parent, pesan, TITLE_APP, JOptionPane.QUESTION_MESSAGE);
//    }

    public JDialog show(Component parent, String judul, JPanel konten, boolean modal) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, judul,
                modal ? JDialog.ModalityType.APPLICATION_MODAL : JDialog.ModalityType.MODELESS);
        dialog.setContentPane(konten);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
        return dialog;
    }
}