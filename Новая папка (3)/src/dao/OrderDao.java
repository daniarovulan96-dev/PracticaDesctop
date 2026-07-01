package dao;

import db.Database;
import model.Order;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public void insert(Order order) throws SQLException {
        ensureOrderDetailsColumns();
        String sql = """
                INSERT INTO orders (
                    user_id, product_id, frame_price, coating_price, lens_price, master_service_price, total_price,
                    status, customer_name, customer_email, customer_phone, customer_address, customer_comment, payment_method
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setInt(2, order.getProductId());
            ps.setDouble(3, order.getFramePrice());
            ps.setDouble(4, order.getCoatingPrice());
            ps.setDouble(5, order.getLensPrice());
            ps.setDouble(6, order.getMasterServicePrice());
            ps.setDouble(7, order.getTotalPrice());
            ps.setString(8, order.getStatus() != null ? order.getStatus() : "Новый");
            ps.setString(9, order.getCustomerName());
            ps.setString(10, order.getCustomerEmail());
            ps.setString(11, order.getCustomerPhone());
            ps.setString(12, order.getCustomerAddress());
            ps.setString(13, order.getCustomerComment());
            ps.setString(14, order.getPaymentMethod());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Order> findByUserId(int userId) throws SQLException {
        ensureOrderDetailsColumns();
        String sql = """
                SELECT o.id, o.user_id, o.product_id, o.frame_price, o.coating_price, o.lens_price,
                       o.master_service_price, o.total_price, p.name AS product_name,
                       o.created_at, o.status, o.customer_name, o.customer_email,
                       o.customer_phone, o.customer_address, o.customer_comment, o.payment_method
                FROM orders o
                JOIN products p ON p.id = o.product_id
                WHERE o.user_id = ?
                ORDER BY o.id DESC
                """;
        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        }
        return orders;
    }

    public List<Order> findAll() throws SQLException {
        ensureOrderDetailsColumns();
        String sql = """
                SELECT o.id, o.user_id, o.product_id, o.frame_price, o.coating_price, o.lens_price,
                       o.master_service_price, o.total_price, u.fullname AS user_fullname, p.name AS product_name,
                       o.created_at, o.status, o.customer_name, o.customer_email,
                       o.customer_phone, o.customer_address, o.customer_comment, o.payment_method
                FROM orders o
                JOIN users u ON u.id = o.user_id
                JOIN products p ON p.id = o.product_id
                ORDER BY o.id DESC
                """;
        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = mapRow(rs);
                order.setUserFullname(rs.getString("user_fullname"));
                orders.add(order);
            }
        }
        return orders;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setProductId(rs.getInt("product_id"));
        order.setFramePrice(rs.getDouble("frame_price"));
        order.setCoatingPrice(rs.getDouble("coating_price"));
        order.setLensPrice(rs.getDouble("lens_price"));
        order.setMasterServicePrice(rs.getDouble("master_service_price"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setProductName(rs.getString("product_name"));
        java.sql.Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime());
        }
        order.setStatus(rs.getString("status"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setCustomerEmail(rs.getString("customer_email"));
        order.setCustomerPhone(rs.getString("customer_phone"));
        order.setCustomerAddress(rs.getString("customer_address"));
        order.setCustomerComment(rs.getString("customer_comment"));
        order.setPaymentMethod(rs.getString("payment_method"));
        return order;
    }

    private void ensureOrderDetailsColumns() throws SQLException {
        addColumnIfMissing("created_at", "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
        addColumnIfMissing("status", "VARCHAR(30) NOT NULL DEFAULT 'Новый'");
        addColumnIfMissing("customer_name", "VARCHAR(100)");
        addColumnIfMissing("customer_email", "VARCHAR(100)");
        addColumnIfMissing("customer_phone", "VARCHAR(30)");
        addColumnIfMissing("customer_address", "VARCHAR(255)");
        addColumnIfMissing("customer_comment", "VARCHAR(500)");
        addColumnIfMissing("payment_method", "VARCHAR(50)");
    }

    private void addColumnIfMissing(String columnName, String definition) throws SQLException {
        Connection connection = Database.getConnection();
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet columns = metaData.getColumns(null, null, "orders", columnName)) {
            if (columns.next()) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE orders ADD COLUMN " + columnName + " " + definition);
        }
    }
}
