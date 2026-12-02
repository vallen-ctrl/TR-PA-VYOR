package Model;

import Model.interfaces.categoriesInterface;
import Model.interfaces.productInterface;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
import java.util.Date;

/**
 *
 * @author vallen
 */
public class products extends model {

    public List<String> getNomorMendekatiKadaluarsa() throws SQLException {
        List<String> hasil = new ArrayList<>();

        ResultSet rs = this.select("DISTINCT products.nomor")
                .innerJoin("product_batches", "product_batches.product_id = products.id")
                .where(
                        "product_batches.qty_sisa > 0",
                        "AND product_batches.tanggal_kadaluarsa >= CURDATE()",
                        "AND product_batches.tanggal_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 3 MONTH)",
                        "AND dihapus = 0"
                )
                .run();

        while (rs.next()) {
            hasil.add(rs.getString("nomor"));
        }
        rs.close();

        return hasil;
    }

    public List<String> getNomorStokRendah() throws SQLException {
        List<String> hasil = new ArrayList<>();

        ResultSet rs = this.select("DISTINCT products.nomor")
                .innerJoin("product_batches", "product_batches.product_id = products.id")
                .where(
                        "products.stok < 50",
                        "AND product_batches.tanggal_masuk IS NOT NULL",
                        "AND dihapus = 0"
                )
                .run();

        while (rs.next()) {
            hasil.add(rs.getString("nomor"));
        }
        rs.close();

        return hasil;
    }

    public int add(productInterface product) throws SQLException {
        String[] Column = {
            "nomor", "nama", "category_id",
            "supplier_id", "satuan", "harga_beli",
            "harga_jual", "stok", "terakhir_disuplai",
            "dihapus"
        };

        String[] Values = {
            product.nomor, product.nama, product.category_id.toString(),
            product.supplier_id.toString(), product.satuan, product.harga_beli.toString(),
            product.harga_jual.toString(), product.stok.toString(), product.terakhir_disuppli.toString(),
            product.dihapus ? "1" : "0"
        };
        return this.insert(Column, Values).execute();
    }

    public int remove(int Product) throws SQLException {
        return this.updateOnce("dihapus", "1").where("id = " + Product).execute();
    }

    public int kurangiStok(int productId, int qty) throws SQLException {
        String sql = "UPDATE products SET stok = stok - " + qty + " WHERE id = " + productId;
        return this.setQuery(sql).execute();
    }

    public List<productInterface> getAll(String NumberOrName, Integer idKategori) throws SQLException {
        List<productInterface> product = new ArrayList<>();

        this.select(
                "products.id", "products.nomor", "products.nama", "c.nama as categories", "products.category_id", "s.nama as supplier", "products.supplier_id", "products.satuan", "products.harga_beli",
                "products.harga_jual", "products.stok", "products.terakhir_disuplai", "products.dihapus"
        )
                .leftJoin("categories c", "c.id = products.category_id")
                .leftJoin("suppliers s", "s.id = products.supplier_id")
                .where("products.dihapus = 0");
        if (NumberOrName != null && !NumberOrName.isBlank()) {
            String kw = this.esc("%" + NumberOrName.trim() + "%");
            this.where(" AND (products.nomor LIKE " + kw + " OR products.nama LIKE " + kw + ")");
        }
        if (idKategori != null) {
            this.where(" AND nomor = " + this.esc(idKategori.toString()));
        }

        ResultSet res = this.run();

        while (res.next()) {
            product.add(this.mapping(res));
        }

        return product;
    }

    public productInterface getProductByNumber(String nomor) throws SQLException {
        String nomorAman = nomor.replace("'", "''");
        ResultSet res = this.select(
                "products.id", "products.nomor", "products.nama", "c.nama as categories", "products.category_id", "s.nama as supplier", "products.supplier_id", "products.satuan", "products.harga_beli",
                "products.harga_jual", "products.stok", "products.terakhir_disuplai", "products.dihapus"
        )
                .leftJoin("categories c", "c.id = products.category_id")
                .leftJoin("suppliers s", "s.id = products.supplier_id")
                .where("products.dihapus = 0 AND products.nomor = '" + nomorAman + "'")
                .run();
        if (res == null) {
            throw new SQLException("Query getProductByNumber gagal, cek log.");
        }

        try {
            if (res.next()) {
                return this.mapping(res);
            }
            return null; // produk tidak ditemukan
        } finally {
            res.close();
        }
    }

    public List<productInterface> getProdukByNumberOrCategoris(String Number, Integer idKategori) throws SQLException {
        List<productInterface> product = new ArrayList<>();

        this.select(
                "products.id", "products.nomor", "products.nama", "c.nama as categories", "products.category_id", "s.nama as supplier", "products.supplier_id", "products.satuan", "products.harga_beli",
                "products.harga_jual", "products.stok", "products.terakhir_disuplai", "products.dihapus"
        )
                .leftJoin("categories c", "c.id = products.category_id")
                .leftJoin("suppliers s", "s.id = products.supplier_id")
                .where("products.dihapus = 0");
        if (Number != null) {
            this.where(" AND nomor = " + this.esc(Number));
        }
        if (idKategori != null) {
            this.where(" AND nomor = " + this.esc(idKategori.toString()));
        }

        ResultSet res = this.run();
        while (res.next()) {
            product.add(this.mapping(res));
        }

        return product;
    }

    public void tambahStok(int productId, int stokLama, int qtyTambah, java.time.LocalDate tanggalMasuk, BigDecimal hargaBeli) throws SQLException {
        this.updateOnce("stok", String.valueOf(stokLama + qtyTambah))
                .where("id = " + productId).execute();

        this.updateOnce("terakhir_disuplai", tanggalMasuk.toString())
                .where("id = " + productId).execute();

        this.updateOnce("harga_beli", hargaBeli.toString());
    }

    public productInterface mapping(ResultSet res) throws SQLException {
        java.sql.Date terakhir = res.getDate("terakhir_disuplai");

        return new productInterface(
                res.getInt("id"),
                res.getString("nomor"),
                res.getString("nama"),
                res.getInt("category_id"),
                res.getInt("supplier_id"),
                res.getString("satuan"),
                res.getDouble("harga_beli"),
                res.getDouble("harga_jual"),
                res.getInt("stok"),
                terakhir != null ? terakhir.toLocalDate() : null,
                res.getBoolean("dihapus"),
                res.getString("categories"),
                res.getString("supplier")
        );
    }
}
