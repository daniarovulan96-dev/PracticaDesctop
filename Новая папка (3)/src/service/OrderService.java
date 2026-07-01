package service;

import dao.AuditLogDao;
import dao.OrderDao;
import dao.ProductDao;
import dao.UserDao;
import model.Order;
import model.User;

import java.sql.SQLException;
import java.util.List;

public class OrderService {

    private final OrderDao orderDao = new OrderDao();
    private final UserDao userDao = new UserDao();
    private final ProductDao productDao = new ProductDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    public void createOrder(Order order) throws SQLException {
        if (order.getProductId() <= 0) {
            throw new IllegalArgumentException("Выберите товар");
        }
        if (order.getTotalPrice() <= 0) {
            throw new IllegalArgumentException("Некорректная сумма заказа");
        }
        productDao.decrementStock(order.getProductId());
        orderDao.insert(order);
        auditLogDao.insert(order.getUserId(), "ORDER_CREATE", "OK: заказ ID " + order.getId());
    }

    public List<Order> getUserOrders(int userId) throws SQLException {
        return orderDao.findByUserId(userId);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDao.findAll();
    }

    public List<User> getAllUsers() throws SQLException {
        return userDao.findAll();
    }
}
