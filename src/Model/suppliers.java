/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import Model.interfaces.SupplierInterface;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.sql.ResultSet;

/**
 *
 * @author vallen
 */
public class suppliers extends model {

    public int add(SupplierInterface supplier) throws SQLException {
        this.validator.chekNomorHp(supplier.nomorHp, 12);
        this.validator.chekPanjangNama(supplier.nama, 150);
        this.validator.chekPanjangAlamat(supplier.alamat, 150);

        return this.insert(
                new String[]{"nama", "alamat", "nomor_hp"},
                new String[]{supplier.nama, supplier.alamat, supplier.nomorHp})
                .execute();

    }

    public List<SupplierInterface> get() throws SQLException {
        List<SupplierInterface> supplierList = new ArrayList<>();
        ResultSet res = this.select().where("dihapus = 0").run();

        while (res.next()) {
            supplierList.add(this.mapping(res));
        }

        return supplierList;
    }

    public List<SupplierInterface> get(String nama) throws SQLException {
        List<SupplierInterface> supplierList = new ArrayList<>();
        String kw = this.esc("%" + nama.trim() + "%");
        ResultSet res = this.select().where("dihapus = 0")
                .where(" AND nama LIKE " + kw)
                .run();

        while (res.next()) {
            supplierList.add(this.mapping(res));
        }

        return supplierList;
    }

    public SupplierInterface mapping(ResultSet res) throws SQLException {
        return new SupplierInterface(
                res.getInt("id"),
                res.getString("nama"),
                res.getString("alamat"),
                res.getString("nomor_hp"),
                res.getInt("dihapus")
        );
    }

    public int removeSupplier(Integer idSupplier) throws SQLException {
        return this.updateOnce("dihapus", "1").where("id = %d".formatted(idSupplier.toString())).execute();
    }
}
