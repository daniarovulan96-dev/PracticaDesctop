package service;

import dao.AuditLogDao;
import dao.ProductDao;
import export.JsonExporter;
import model.Product;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ProductService {

    public static final String[] FRAME_TYPE_OPTIONS = {"Металлическая", "Пластиковая", "Титановая", "Безободковая", "Полуободковая"};

    public static final String[] COATING_OPTIONS = {"Без покрытия", "Антибликовое", "Гидрофобное", "Защита от царапин", "Blue Light", "UV400", "Мультипокрытие"};
    public static final double[] COATING_PRICES = {0, 800, 1000, 1200, 1500, 1000, 2000};

    public static final String[] LENS_OPTIONS = {"Однофокальная", "Бифокальная", "Прогрессивная", "Фотохромная", "Поляризационная"};
    public static final double[] LENS_PRICES = {1500, 2500, 4000, 3500, 4500};

    public static final double MASTER_SERVICE_PRICE = 1000;

    private final ProductDao productDao = new ProductDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final JsonExporter jsonExporter = new JsonExporter();

    public List<Product> getAllProducts() throws SQLException {
        return productDao.findAll();
    }

    public List<Product> getAllProductsWithImages() throws SQLException {
        return productDao.findAllWithImages();
    }

    public List<Product> filterProducts(List<Product> products, String frameFilter, String coatingFilter, String lensFilter) {
        return products.stream()
                .filter(p -> frameFilter == null || frameFilter.isBlank() || "Все".equals(frameFilter) || frameFilter.equals(p.getFrameType()))
                .filter(p -> coatingFilter == null || coatingFilter.isBlank() || "Все".equals(coatingFilter) || coatingFilter.equals(p.getCoating()))
                .filter(p -> lensFilter == null || lensFilter.isBlank() || "Все".equals(lensFilter) || lensFilter.equals(p.getLensType()))
                .toList();
    }

    public List<Product> searchProducts(String query) throws SQLException {
        if (query == null || query.isBlank()) {
            return productDao.findAll();
        }
        return productDao.search(query.trim());
    }

    public Product getProduct(int id) throws SQLException {
        return productDao.findById(id);
    }

    public void addProduct(Product product, int adminId) throws SQLException {
        validateProduct(product);
        productDao.insert(product);
        auditLogDao.insert(adminId, "PRODUCT_ADD", "OK: " + product.getName());
        exportToJson();
    }

    public void updateProduct(Product product, int adminId) throws SQLException {
        validateProduct(product);
        productDao.update(product);
        auditLogDao.insert(adminId, "PRODUCT_UPDATE", "OK: ID " + product.getId());
        exportToJson();
    }

    public void deleteProduct(int id, int adminId) throws SQLException {
        productDao.delete(id);
        auditLogDao.insert(adminId, "PRODUCT_DELETE", "OK: ID " + id);
        exportToJson();
    }

    public static double[] calculatePrices(double framePrice, int coatingIndex, int lensIndex, boolean masterService) {
        double coating = COATING_PRICES[coatingIndex];
        double lens = LENS_PRICES[lensIndex];
        double master = masterService ? MASTER_SERVICE_PRICE : 0;
        double total = framePrice + coating + lens + master;
        return new double[]{framePrice, coating, lens, master, total};
    }

    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Введите название товара");
        }
        if (product.getFrameType() == null || product.getFrameType().isBlank()) {
            throw new IllegalArgumentException("Введите тип оправы");
        }
        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше 0");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным");
        }
    }

    private void exportToJson() {
        try {
            jsonExporter.exportProductsToJson();
        } catch (SQLException | IOException e) {
            System.err.println("Ошибка при экспорте в JSON: " + e.getMessage());
        }
    }
}
