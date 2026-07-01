package dao;

import db.Database;
import model.Product;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private static final String SELECT_COLUMNS =
            "id, name, frame_type, coating, lens_type, description, price, stock, is_new, discount";

    public List<Product> findAll() throws SQLException {
        return queryList("SELECT " + SELECT_COLUMNS + " FROM products ORDER BY id", false);
    }

    public List<Product> findAllWithImages() throws SQLException {
        return queryList("SELECT " + SELECT_COLUMNS + ", image FROM products ORDER BY id", true);
    }

    private List<Product> queryList(String sql, boolean withImage) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product product = mapRow(rs);
                if (withImage) {
                    product.setImage(rs.getBytes("image"));
                }
                products.add(product);
            }
        }
        return products;
    }

    public void decrementStock(int productId) throws SQLException {
        String sql = "UPDATE products SET stock = stock - 1 WHERE id = ? AND stock > 0";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, productId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Товар отсутствует на складе");
            }
        }
    }

    public List<Product> search(String query) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM products WHERE name LIKE ? OR description LIKE ? OR frame_type LIKE ? ORDER BY id";
        List<Product> products = new ArrayList<>();
        String pattern = "%" + query + "%";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        }
        return products;
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + ", image FROM products WHERE id = ?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product product = mapRow(rs);
                    product.setImage(rs.getBytes("image"));
                    return product;
                }
            }
        }
        return null;
    }

    public void insert(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, frame_type, coating, lens_type, description, price, stock, is_new, discount, image) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bindProduct(ps, product);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, frame_type = ?, coating = ?, lens_type = ?, description = ?, price = ?, stock = ?, is_new = ?, discount = ?, image = ? WHERE id = ?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            bindProduct(ps, product);
            ps.setInt(11, product.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bindProduct(PreparedStatement ps, Product product) throws SQLException {
        ps.setString(1, product.getName());
        ps.setString(2, product.getFrameType());
        ps.setString(3, product.getCoating());
        ps.setString(4, product.getLensType());
        ps.setString(5, product.getDescription());
        ps.setDouble(6, product.getPrice());
        ps.setInt(7, product.getStock());
        ps.setBoolean(8, product.isNew());
        ps.setDouble(9, product.getDiscount());
        if (product.getImage() != null) {
            ps.setBytes(10, product.getImage());
        } else {
            ps.setNull(10, java.sql.Types.BLOB);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setFrameType(rs.getString("frame_type"));
        product.setCoating(rs.getString("coating"));
        product.setLensType(rs.getString("lens_type"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getDouble("price"));
        product.setStock(rs.getInt("stock"));
        product.setNew(rs.getBoolean("is_new"));
        product.setDiscount(rs.getDouble("discount"));
        return product;
    }
}
