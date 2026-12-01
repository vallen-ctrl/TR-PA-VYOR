/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package sistemkasir;

import java.sql.*;
import javax.swing.JFrame;

/**
 *
 * @author vallen
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws SQLException {
        java.awt.EventQueue.invokeLater(() -> {
            View.Transaksi form = new View.Transaksi();
            form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            form.setExtendedState(JFrame.MAXIMIZED_BOTH);
            form.setVisible(true);
        });
    }

}
