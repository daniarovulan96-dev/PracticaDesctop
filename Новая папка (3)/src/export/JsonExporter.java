package export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dao.ProductDao;
import model.Product;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonExporter {

    private static final String WEBSITE_PRODUCTS_PATH = "c:\\Users\\user\\Desktop\\Новая папка (4)\\optica2\\products.json";
    private static final String DEFAULT_IMAGE_URL = "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=600&q=80";

    private final ProductDao productDao;
    private final Gson gson;

    public JsonExporter() {
        this.productDao = new ProductDao();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void exportProductsToJson() throws SQLException, IOException {
        List<Product> products = productDao.findAllWithImages();
        List<Map<String, Object>> jsonProducts = new ArrayList<>();

        for (Product product : products) {
            jsonProducts.add(convertProductToJsonFormat(product));
        }

        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(WEBSITE_PRODUCTS_PATH), StandardCharsets.UTF_8)) {
            gson.toJson(jsonProducts, writer);
        }
    }

    private Map<String, Object> convertProductToJsonFormat(Product product) {
        Map<String, Object> jsonProduct = new HashMap<>();

        jsonProduct.put("id", product.getId());
        jsonProduct.put("name", product.getName());
        jsonProduct.put("description", product.getDescription() != null ? product.getDescription() : "");

        // Determine category based on lens type
        String category = determineCategory(product.getLensType());
        jsonProduct.put("category", category);

        // Determine purpose based on frame type and lens type
        jsonProduct.put("purpose", determinePurpose(product.getFrameType(), product.getLensType()));

        jsonProduct.put("frameType", product.getFrameType());
        jsonProduct.put("material", determineMaterial(product.getFrameType()));
        jsonProduct.put("coating", product.getCoating());

        // Build specs object
        Map<String, String> specs = new HashMap<>();
        specs.put("Тип оправы", product.getFrameType());
        specs.put("Покрытие", product.getCoating());
        specs.put("Тип линз", product.getLensType());
        if (product.getDescription() != null && !product.getDescription().isEmpty()) {
            specs.put("Описание", product.getDescription());
        }
        jsonProduct.put("specs", specs);

        // Price handling
        double price = product.getPrice();
        double discount = product.getDiscount();
        jsonProduct.put("price", price);

        if (discount > 0) {
            double oldPrice = price / (1 - discount / 100.0);
            jsonProduct.put("oldPrice", oldPrice);
            jsonProduct.put("discount", true);
        } else {
            jsonProduct.put("oldPrice", price);
            jsonProduct.put("discount", false);
        }

        // Stock and status
        jsonProduct.put("inStock", product.getStock() > 0);
        jsonProduct.put("isNew", product.isNew());

        // Default rating (since DB doesn't store it)
        jsonProduct.put("rating", 4.5);

        // Images - use base64 if available, otherwise default placeholder
        List<String> images = new ArrayList<>();
        if (product.getImage() != null && product.getImage().length > 0) {
            String base64Image = Base64.getEncoder().encodeToString(product.getImage());
            images.add("data:image/jpeg;base64," + base64Image);
        } else {
            images.add(DEFAULT_IMAGE_URL);
        }
        // Add a couple more placeholder images for gallery
        images.add(DEFAULT_IMAGE_URL);
        images.add(DEFAULT_IMAGE_URL);
        jsonProduct.put("images", images);

        return jsonProduct;
    }

    private String determineCategory(String lensType) {
        if (lensType == null) return "glasses";
        
        String lower = lensType.toLowerCase();
        if (lower.contains("линз") || lower.contains("контакт")) {
            return "lenses";
        } else if (lower.contains("оправ") || lower.contains("безободк")) {
            return "frames";
        }
        return "glasses";
    }

    private String determinePurpose(String frameType, String lensType) {
        if (frameType == null) return "коррекция зрения";
        
        String lowerFrame = frameType.toLowerCase();
        if (lowerFrame.contains("спорт")) {
            return "спортивные";
        } else if (lowerFrame.contains("компьют") || lowerFrame.contains("blue")) {
            return "компьютерные";
        } else if (lowerFrame.contains("авиатор") || lowerFrame.contains("солнц")) {
            return "солнцезащитные";
        }
        return "коррекция зрения";
    }

    private String determineMaterial(String frameType) {
        if (frameType == null) return "Пластик";
        
        String lower = frameType.toLowerCase();
        if (lower.contains("метал") || lower.contains("титан")) {
            return "Металл";
        } else if (lower.contains("пластик") || lower.contains("ацетат")) {
            return "Пластик";
        } else if (lower.contains("безободк")) {
            return "Безободковая";
        }
        return "Пластик";
    }
}
