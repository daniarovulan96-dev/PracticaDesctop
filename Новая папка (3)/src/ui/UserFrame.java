package ui;

import model.Order;
import model.Product;
import model.User;
import service.OrderService;
import service.ProductService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class UserFrame extends JFrame {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final User user;
    private final ProductService productService = new ProductService();
    private final OrderService orderService = new OrderService();

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private final JTextField searchField = UiStyle.textField(18);
    private final JComboBox<String> frameFilter = new JComboBox<>();
    private final JComboBox<String> coatingFilter = new JComboBox<>();
    private final JComboBox<String> lensFilter = new JComboBox<>();
    private final JPanel catalogPanel = new JPanel(new GridLayout(0, 3, 16, 16));
    private final DefaultTableModel userOrdersModel = nonEditableModel("№", "Дата", "Статус", "Итого");
    private final DefaultTableModel userOrderItemsModel = nonEditableModel("Товар", "Количество", "Цена", "Сумма");
    private final JTable userOrdersTable = new JTable(userOrdersModel);
    private final JTable userOrderItemsTable = new JTable(userOrderItemsModel);
    private final JLabel orderNumberValue = detailValueLabel();
    private final JLabel orderDateValue = detailValueLabel();
    private final JLabel orderStatusValue = detailValueLabel();
    private final JLabel orderTotalValue = detailValueLabel();
    private final JLabel orderItemsCountValue = detailValueLabel();
    private final JLabel orderItemsTotalValue = detailValueLabel();

    private List<Product> allProducts = new ArrayList<>();
    private List<Order> userOrders = new ArrayList<>();

    public UserFrame(User user) {
        super("Магазин оптики");
        this.user = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UiTheme.BG);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildMainContent(), BorderLayout.CENTER);
        add(root);

        reloadCatalog();
        loadUserOrders();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SIDEBAR);
        header.setBorder(new EmptyBorder(16, 28, 16, 28));

        JLabel brand = new JLabel("Магазин оптики");
        brand.setFont(UiTheme.FONT_HEAD);
        brand.setForeground(Color.WHITE);
        header.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        JLabel welcome = new JLabel("Здравствуйте, " + user.getFullname());
        welcome.setFont(UiTheme.FONT_BODY);
        welcome.setForeground(new Color(203, 213, 225));
        right.add(welcome);
        JButton catalogBtn = UiStyle.secondaryButton("Каталог");
        catalogBtn.addActionListener(e -> contentLayout.show(contentPanel, "catalog"));
        right.add(catalogBtn);
        JButton ordersBtn = UiStyle.primaryButton("Мои заказы");
        ordersBtn.addActionListener(e -> {
            loadUserOrders();
            contentLayout.show(contentPanel, "orders");
        });
        right.add(ordersBtn);
        JButton logoutBtn = UiStyle.secondaryButton("Выход");
        logoutBtn.setBackground(new Color(51, 65, 85));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(logoutBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildMainContent() {
        contentPanel.setBackground(UiTheme.BG);
        contentPanel.add(buildToolbar(), "catalog");
        contentPanel.add(buildUserOrdersPanel(), "orders");
        return contentPanel;
    }

    private JPanel buildToolbar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBackground(UiTheme.BG);
        wrapper.setBorder(new EmptyBorder(20, 28, 28, 28));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filters.setOpaque(false);
        filters.add(UiStyle.fieldLabel("Поиск:"));
        filters.add(searchField);
        styleCombo(frameFilter);
        styleCombo(coatingFilter);
        styleCombo(lensFilter);
        filters.add(UiStyle.fieldLabel("Оправа:"));
        filters.add(frameFilter);
        filters.add(UiStyle.fieldLabel("Покрытие:"));
        filters.add(coatingFilter);
        filters.add(UiStyle.fieldLabel("Линзы:"));
        filters.add(lensFilter);

        JButton searchBtn = UiStyle.primaryButton("Найти");
        JButton resetBtn = UiStyle.secondaryButton("Сброс");
        searchBtn.addActionListener(e -> applyFilters());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            frameFilter.setSelectedIndex(0);
            coatingFilter.setSelectedIndex(0);
            lensFilter.setSelectedIndex(0);
            applyFilters();
        });
        filters.add(Box.createHorizontalStrut(12));
        filters.add(searchBtn);
        filters.add(Box.createHorizontalStrut(8));
        filters.add(resetBtn);
        wrapper.add(filters, BorderLayout.NORTH);

        catalogPanel.setOpaque(false);
        catalogPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        JScrollPane scroll = UiStyle.scrollPane(catalogPanel);
        scroll.setBackground(UiTheme.BG);
        scroll.getViewport().setBackground(UiTheme.BG);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildUserOrdersPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 18));
        wrapper.setBackground(UiTheme.BG);
        wrapper.setBorder(new EmptyBorder(24, 28, 28, 28));

        JLabel title = new JLabel("Мои заказы");
        title.setFont(UiTheme.FONT_TITLE);
        title.setForeground(UiTheme.TEXT);
        wrapper.add(title, BorderLayout.NORTH);

        UiStyle.styleTable(userOrdersTable);
        UiStyle.styleTable(userOrderItemsTable);
        userOrdersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userOrdersTable.setRowHeight(44);
        userOrderItemsTable.setRowHeight(38);

        JPanel listCard = UiStyle.cardPanel();
        listCard.setLayout(new BorderLayout(0, 12));
        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        JLabel listTitle = new JLabel("История заказов");
        listTitle.setFont(UiTheme.FONT_HEAD);
        listTitle.setForeground(UiTheme.TEXT);
        JButton refreshBtn = UiStyle.primaryButton("↻ Обновить");
        refreshBtn.addActionListener(e -> loadUserOrders());
        listHeader.add(listTitle, BorderLayout.WEST);
        listHeader.add(refreshBtn, BorderLayout.EAST);
        listCard.add(listHeader, BorderLayout.NORTH);
        listCard.add(UiStyle.scrollPane(userOrdersTable), BorderLayout.CENTER);

        JScrollPane detailScroll = UiStyle.scrollPane(buildUserOrderDetailsPanel());
        detailScroll.setPreferredSize(new Dimension(420, 0));
        detailScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        javax.swing.JSplitPane split = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, listCard, detailScroll);
        split.setResizeWeight(0.58);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        wrapper.add(split, BorderLayout.CENTER);

        userOrdersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedUserOrder();
            }
        });
        return wrapper;
    }

    private JPanel buildUserOrderDetailsPanel() {
        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 18));

        JPanel summary = new JPanel(new GridLayout(0, 2, 10, 10));
        summary.setOpaque(false);
        summary.add(infoField("Номер", orderNumberValue));
        summary.add(infoField("Дата", orderDateValue));
        summary.add(infoField("Статус", orderStatusValue));
        summary.add(infoField("Итого", orderTotalValue));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        JLabel title = new JLabel("Информация о заказе");
        title.setFont(UiTheme.FONT_HEAD);
        title.setForeground(UiTheme.TEXT);
        top.add(title, BorderLayout.NORTH);
        top.add(summary, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        JLabel itemsTitle = new JLabel("Состав заказа");
        itemsTitle.setFont(UiTheme.FONT_HEAD);
        itemsTitle.setForeground(UiTheme.TEXT);
        itemsTitle.setAlignmentX(LEFT_ALIGNMENT);
        center.add(itemsTitle);
        center.add(Box.createVerticalStrut(10));
        center.add(UiStyle.scrollPane(userOrderItemsTable));
        center.add(Box.createVerticalStrut(12));
        JPanel totals = new JPanel(new GridLayout(1, 2, 10, 0));
        totals.setOpaque(false);
        totals.add(infoField("Всего товаров", orderItemsCountValue));
        totals.add(infoField("Итоговая стоимость", orderItemsTotalValue));
        center.add(totals);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private void loadUserOrders() {
        try {
            userOrders = orderService.getUserOrders(user.getId());
            userOrdersModel.setRowCount(0);
            for (Order order : userOrders) {
                userOrdersModel.addRow(new Object[]{
                        order.getId(),
                        formatDate(order),
                        valueOrDefault(order.getStatus(), "Новый"),
                        String.format("%.2f сом", order.getTotalPrice())
                });
            }
            if (userOrdersTable.getRowCount() > 0) {
                userOrdersTable.setRowSelectionInterval(0, 0);
                showSelectedUserOrder();
            } else {
                clearUserOrderDetails();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки заказов: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSelectedUserOrder() {
        int row = userOrdersTable.getSelectedRow();
        if (row < 0) {
            clearUserOrderDetails();
            return;
        }
        int orderId = (Integer) userOrdersModel.getValueAt(row, 0);
        Order order = findUserOrder(orderId);
        if (order == null) {
            clearUserOrderDetails();
            return;
        }

        orderNumberValue.setText("#" + order.getId());
        orderDateValue.setText(formatDate(order));
        orderStatusValue.setText(valueOrDefault(order.getStatus(), "Новый"));
        orderTotalValue.setText(String.format("%.2f сом", order.getTotalPrice()));

        userOrderItemsModel.setRowCount(0);
        addUserOrderItem(valueOrDash(order.getProductName()), 1, order.getFramePrice());
        addUserOrderItem("Покрытие", 1, order.getCoatingPrice());
        addUserOrderItem("Линзы", 1, order.getLensPrice());
        if (order.getMasterServicePrice() > 0) {
            addUserOrderItem("Услуги мастера", 1, order.getMasterServicePrice());
        }
        orderItemsCountValue.setText(String.valueOf(userOrderItemsModel.getRowCount()));
        orderItemsTotalValue.setText(String.format("%.2f сом", order.getTotalPrice()));
    }

    private void addUserOrderItem(String name, int quantity, double price) {
        userOrderItemsModel.addRow(new Object[]{
                name,
                quantity,
                String.format("%.2f сом", price),
                String.format("%.2f сом", price * quantity)
        });
    }

    private Order findUserOrder(int id) {
        for (Order order : userOrders) {
            if (order.getId() == id) {
                return order;
            }
        }
        return null;
    }

    private void clearUserOrderDetails() {
        orderNumberValue.setText("—");
        orderDateValue.setText("—");
        orderStatusValue.setText("—");
        orderTotalValue.setText("—");
        orderItemsCountValue.setText("0");
        orderItemsTotalValue.setText("0.00 сом");
        userOrderItemsModel.setRowCount(0);
    }

    private JPanel infoField(String title, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        JLabel label = UiStyle.fieldLabel(title);
        panel.add(label, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    private JLabel detailValueLabel() {
        JLabel label = new JLabel("—", SwingConstants.LEFT);
        label.setFont(UiTheme.FONT_BTN);
        label.setForeground(UiTheme.TEXT);
        label.setOpaque(true);
        label.setBackground(new Color(248, 250, 252));
        label.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return label;
    }

    private DefaultTableModel nonEditableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private String formatDate(Order order) {
        return order.getCreatedAt() != null ? order.getCreatedAt().format(DT) : "—";
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(UiTheme.FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(130, 34));
    }

    private void reloadCatalog() {
        try {
            allProducts = productService.getAllProductsWithImages();
            updateFilterOptions();
            applyFilters();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateFilterOptions() {
        fillCombo(frameFilter, collectValues(p -> p.getFrameType()));
        fillCombo(coatingFilter, collectValues(p -> p.getCoating()));
        fillCombo(lensFilter, collectValues(p -> p.getLensType()));
    }

    private Set<String> collectValues(java.util.function.Function<Product, String> fn) {
        Set<String> set = new LinkedHashSet<>();
        set.add("Все");
        for (Product p : allProducts) {
            String v = fn.apply(p);
            if (v != null && !v.isBlank()) {
                set.add(v);
            }
        }
        return set;
    }

    private void fillCombo(JComboBox<String> combo, Set<String> values) {
        combo.removeAllItems();
        for (String v : values) {
            combo.addItem(v);
        }
    }

    private void applyFilters() {
        String query = searchField.getText().trim().toLowerCase();
        List<Product> base = allProducts;
        if (!query.isEmpty()) {
            base = allProducts.stream()
                    .filter(p -> contains(p.getName(), query)
                            || contains(p.getDescription(), query)
                            || contains(p.getFrameType(), query)
                            || contains(p.getCoating(), query)
                            || contains(p.getLensType(), query))
                    .toList();
        }
        List<Product> filtered = productService.filterProducts(base,
                (String) frameFilter.getSelectedItem(),
                (String) coatingFilter.getSelectedItem(),
                (String) lensFilter.getSelectedItem());
        renderCards(filtered);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private void renderCards(List<Product> products) {
        catalogPanel.removeAll();
        if (products.isEmpty()) {
            catalogPanel.setLayout(new BorderLayout());
            JLabel empty = new JLabel("Товары не найдены", JLabel.CENTER);
            empty.setFont(UiTheme.FONT_HEAD);
            empty.setForeground(UiTheme.TEXT_MUTED);
            catalogPanel.add(empty, BorderLayout.CENTER);
        } else {
            catalogPanel.setLayout(new GridLayout(0, 3, 16, 16));
            for (Product p : products) {
                catalogPanel.add(createProductCard(p));
            }
        }
        catalogPanel.revalidate();
        catalogPanel.repaint();
    }

    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel imageLabel = new JLabel(loadImage(product), JLabel.CENTER);
        imageLabel.setPreferredSize(new Dimension(200, 140));
        imageLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(0, 0, 12, 0)
        ));
        card.add(imageLabel, BorderLayout.NORTH);

        JPanel info = new JPanel(new BorderLayout(0, 8));
        info.setOpaque(false);

        JLabel name = new JLabel(product.getName());
        name.setFont(UiTheme.FONT_BTN);
        name.setForeground(UiTheme.TEXT);
        info.add(name, BorderLayout.NORTH);

        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        priceRow.setOpaque(false);
        JLabel price = new JLabel(String.format("%.0f сом", product.getFramePrice()));
        price.setFont(UiTheme.FONT_HEAD);
        price.setForeground(UiTheme.PRIMARY);
        priceRow.add(price);
        if (product.getDiscount() > 0) {
            JLabel disc = new JLabel("−" + (int) product.getDiscount() + "%");
            disc.setFont(UiTheme.FONT_SMALL);
            disc.setForeground(Color.WHITE);
            disc.setOpaque(true);
            disc.setBackground(UiTheme.DANGER);
            disc.setBorder(new EmptyBorder(3, 8, 3, 8));
            priceRow.add(disc);
        }
        if (product.isNew()) {
            JLabel badge = new JLabel("NEW");
            badge.setFont(UiTheme.FONT_SMALL);
            badge.setForeground(Color.WHITE);
            badge.setOpaque(true);
            badge.setBackground(UiTheme.SUCCESS);
            badge.setBorder(new EmptyBorder(3, 8, 3, 8));
            priceRow.add(badge);
        }
        info.add(priceRow, BorderLayout.CENTER);

        JLabel stock = new JLabel(product.getStock() > 0 ? "В наличии: " + product.getStock() : "Нет в наличии");
        stock.setFont(UiTheme.FONT_SMALL);
        stock.setForeground(product.getStock() > 0 ? UiTheme.TEXT_MUTED : UiTheme.DANGER);
        info.add(stock, BorderLayout.SOUTH);
        card.add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        JButton detailsBtn = UiStyle.secondaryButton("Подробнее");
        JButton orderBtn = UiStyle.primaryButton("В заказ");
        detailsBtn.addActionListener(e -> showProductDetails(product));
        orderBtn.addActionListener(e -> showOrderDialog(product));
        orderBtn.setEnabled(product.getStock() > 0);
        actions.add(detailsBtn);
        actions.add(orderBtn);
        card.add(actions, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showProductDetails(product);
                }
            }
        });
        return card;
    }

    private ImageIcon loadImage(Product product) {
        if (product.getImage() != null && product.getImage().length > 0) {
            Image img = new ImageIcon(product.getImage()).getImage().getScaledInstance(200, 140, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        return new ImageIcon(createPlaceholder(200, 140));
    }

    private java.awt.image.BufferedImage createPlaceholder(int w, int h) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setColor(UiTheme.BG);
        g.fillRect(0, 0, w, h);
        g.setColor(UiTheme.TEXT_MUTED);
        g.setFont(UiTheme.FONT_HEAD);
        g.drawString("Очки", w / 2 - 12, h / 2 + 8);
        g.dispose();
        return img;
    }

    private void showProductDetails(Product product) {
        JDialog dialog = new JDialog(this, product.getName(), true);
        dialog.setSize(480, 520);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UiTheme.BG);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel img = new JLabel(loadImage(product), JLabel.CENTER);
        root.add(img, BorderLayout.NORTH);

        JPanel details = UiStyle.cardPanel();
        details.setLayout(new GridLayout(0, 1, 4, 6));
        details.add(detailRow("Тип оправы", product.getFrameType()));
        details.add(detailRow("Покрытие", product.getCoating()));
        details.add(detailRow("Линзы", product.getLensType()));
        details.add(detailRow("Цена", String.format("%.2f сом", product.getFramePrice())));
        details.add(detailRow("Описание", product.getDescription()));
        root.add(details, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton orderBtn = UiStyle.primaryButton("Оформить заказ");
        orderBtn.setEnabled(product.getStock() > 0);
        orderBtn.addActionListener(e -> {
            dialog.dispose();
            showOrderDialog(product);
        });
        JButton closeBtn = UiStyle.secondaryButton("Закрыть");
        closeBtn.addActionListener(e -> dialog.dispose());
        bottom.add(closeBtn);
        bottom.add(orderBtn);
        root.add(bottom, BorderLayout.SOUTH);

        dialog.add(root);
        dialog.setVisible(true);
    }

    private JPanel detailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_SMALL);
        l.setForeground(UiTheme.TEXT_MUTED);
        JLabel v = new JLabel(value != null ? value : "—");
        v.setFont(UiTheme.FONT_BODY);
        v.setForeground(UiTheme.TEXT);
        row.add(l, BorderLayout.NORTH);
        row.add(v, BorderLayout.CENTER);
        return row;
    }

    private void showOrderDialog(Product product) {
        if (product.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Товар отсутствует на складе", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Оформление заказа", true);
        dialog.setSize(880, 680);
        dialog.setMinimumSize(new Dimension(760, 560));
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UiTheme.BG);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Оформление заказа");
        title.setFont(UiTheme.FONT_TITLE);
        title.setForeground(UiTheme.TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);

        JTextField customerNameField = UiStyle.textField(18);
        customerNameField.setText(user.getFullname() != null ? user.getFullname() : "");
        JTextField phoneField = UiStyle.textField(18);
        JTextField emailField = UiStyle.textField(18);
        emailField.setText(user.getEmail() != null ? user.getEmail() : "");
        JTextField addressField = UiStyle.textField(18);
        JTextArea commentArea = new JTextArea(4, 18);
        styleTextArea(commentArea);
        JComboBox<String> paymentBox = new JComboBox<>(new String[]{
                "Выберите способ оплаты", "Банковская карта", "Перевод", "Наличные"
        });
        styleCombo(paymentBox);

        JComboBox<String> coatingBox = new JComboBox<>(ProductService.COATING_OPTIONS);
        JComboBox<String> lensBox = new JComboBox<>(ProductService.LENS_OPTIONS);
        JCheckBox masterCheck = new JCheckBox("Услуга мастера (+1000 сом)");
        styleCombo(coatingBox);
        styleCombo(lensBox);
        masterCheck.setFont(UiTheme.FONT_BODY);
        masterCheck.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JPanel customerCard = createInfoCard("Клиент");
        customerCard.setLayout(new GridLayout(0, 1, 0, 10));
        customerCard.add(formField("Имя клиента *", customerNameField));
        customerCard.add(formField("Номер телефона *", phoneField));
        customerCard.add(formField("Email", emailField));
        customerCard.add(formField("Адрес доставки", addressField));
        customerCard.add(formField("Комментарий", new JScrollPane(commentArea)));

        JPanel optionsCard = createInfoCard("Параметры и оплата");
        optionsCard.setLayout(new GridLayout(0, 1, 0, 10));
        optionsCard.add(formField("Покрытие линз", coatingBox));
        optionsCard.add(formField("Тип линз", lensBox));
        optionsCard.add(masterCheck);
        optionsCard.add(formField("Способ оплаты *", paymentBox));
        left.add(customerCard);
        left.add(Box.createVerticalStrut(16));
        left.add(optionsCard);

        DefaultTableModel checkoutItemsModel = nonEditableModel("Товар", "Кол-во", "Цена", "Сумма");
        JTable checkoutItemsTable = new JTable(checkoutItemsModel);
        UiStyle.styleTable(checkoutItemsTable);
        JLabel itemsCountLabel = detailValueLabel();
        JLabel totalLabel = detailValueLabel();

        JPanel orderCard = createInfoCard("Ваш заказ");
        orderCard.setLayout(new BorderLayout(0, 14));
        JPanel productInfo = new JPanel(new GridLayout(0, 1, 0, 6));
        productInfo.setOpaque(false);
        productInfo.add(createInfoRow("Товар", product.getName()));
        productInfo.add(createInfoRow("Тип оправы", product.getFrameType()));
        productInfo.add(createInfoRow("Наличие", product.getStock() + " шт."));
        orderCard.add(productInfo, BorderLayout.NORTH);
        orderCard.add(UiStyle.scrollPane(checkoutItemsTable), BorderLayout.CENTER);
        JPanel totals = new JPanel(new GridLayout(1, 2, 10, 0));
        totals.setOpaque(false);
        totals.add(infoField("Всего товаров", itemsCountLabel));
        totals.add(infoField("Итоговая стоимость", totalLabel));
        orderCard.add(totals, BorderLayout.SOUTH);

        Runnable updateSummary = () -> {
            double[] prices = ProductService.calculatePrices(
                    product.getFramePrice(),
                    coatingBox.getSelectedIndex(),
                    lensBox.getSelectedIndex(),
                    masterCheck.isSelected()
            );
            checkoutItemsModel.setRowCount(0);
            addSummaryItem(checkoutItemsModel, product.getName(), 1, prices[0]);
            addSummaryItem(checkoutItemsModel, "Покрытие", 1, prices[1]);
            addSummaryItem(checkoutItemsModel, "Линзы", 1, prices[2]);
            if (prices[3] > 0) {
                addSummaryItem(checkoutItemsModel, "Услуги мастера", 1, prices[3]);
            }
            itemsCountLabel.setText(String.valueOf(checkoutItemsModel.getRowCount()));
            totalLabel.setText(String.format("%.2f сом", prices[4]));
        };
        coatingBox.addActionListener(e -> updateSummary.run());
        lensBox.addActionListener(e -> updateSummary.run());
        masterCheck.addActionListener(e -> updateSummary.run());
        updateSummary.run();

        content.add(left);
        content.add(orderCard);
        JScrollPane scroll = UiStyle.scrollPane(content);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        root.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = UiStyle.secondaryButton("Отмена");
        JButton confirmBtn = UiStyle.primaryButton("Подтвердить заказ");
        cancelBtn.addActionListener(e -> dialog.dispose());
        confirmBtn.addActionListener(e -> {
            String validationError = validateCheckout(customerNameField, phoneField, emailField, paymentBox, product);
            if (validationError != null) {
                JOptionPane.showMessageDialog(dialog, validationError, "Проверьте данные", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double[] prices = ProductService.calculatePrices(
                    product.getFramePrice(),
                    coatingBox.getSelectedIndex(),
                    lensBox.getSelectedIndex(),
                    masterCheck.isSelected()
            );
            Order order = new Order();
            order.setUserId(user.getId());
            order.setProductId(product.getId());
            order.setFramePrice(prices[0]);
            order.setCoatingPrice(prices[1]);
            order.setLensPrice(prices[2]);
            order.setMasterServicePrice(prices[3]);
            order.setTotalPrice(prices[4]);
            order.setStatus("Новый");
            order.setCustomerName(customerNameField.getText().trim());
            order.setCustomerEmail(emailField.getText().trim());
            order.setCustomerPhone(phoneField.getText().trim());
            order.setCustomerAddress(addressField.getText().trim());
            order.setCustomerComment(commentArea.getText().trim());
            order.setPaymentMethod(String.valueOf(paymentBox.getSelectedItem()));
            try {
                orderService.createOrder(order);
                dialog.dispose();
                showOrderSuccess(order);
                reloadCatalog();
                loadUserOrders();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttons.add(cancelBtn);
        buttons.add(confirmBtn);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.add(root);
        dialog.setVisible(true);
    }
    private JPanel formField(String label, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(UiStyle.fieldLabel(label), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void styleTextArea(JTextArea area) {
        area.setFont(UiTheme.FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
    }

    private void addSummaryItem(DefaultTableModel model, String name, int quantity, double price) {
        model.addRow(new Object[]{
                name,
                quantity,
                String.format("%.2f сом", price),
                String.format("%.2f сом", price * quantity)
        });
    }

    private String validateCheckout(JTextField nameField, JTextField phoneField, JTextField emailField,
                                    JComboBox<String> paymentBox, Product product) {
        if (product == null || product.getId() <= 0 || product.getStock() <= 0) {
            return "Нельзя оформить пустой заказ или товар без наличия.";
        }
        if (nameField.getText().trim().isEmpty()) {
            return "Введите имя клиента.";
        }
        if (phoneField.getText().trim().isEmpty()) {
            return "Введите номер телефона.";
        }
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            return "Введите корректный email.";
        }
        if (paymentBox.getSelectedIndex() <= 0) {
            return "Выберите способ оплаты.";
        }
        return null;
    }

    private void showOrderSuccess(Order order) {
        JPanel message = UiStyle.cardPanel();
        message.setLayout(new GridLayout(0, 1, 0, 8));
        message.add(new JLabel("Заказ успешно оформлен"));
        message.add(new JLabel("Номер заказа: #" + order.getId()));
        message.add(new JLabel(String.format("Итоговая стоимость: %.2f сом", order.getTotalPrice())));
        message.add(new JLabel("Оплата: " + valueOrDash(order.getPaymentMethod())));
        JOptionPane.showMessageDialog(this, message, "Готово", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createInfoCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiTheme.FONT_BTN);
        titleLabel.setForeground(UiTheme.TEXT);
        titleLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        card.add(titleLabel, BorderLayout.NORTH);
        
        return card;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(0, 8));
        row.setOpaque(false);
        
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_SMALL);
        l.setForeground(UiTheme.TEXT_MUTED);
        l.setPreferredSize(new Dimension(100, 20));
        
        JLabel v = new JLabel(value != null ? value : "—");
        v.setFont(UiTheme.FONT_BODY);
        v.setForeground(UiTheme.TEXT);
        
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.CENTER);
        
        return row;
    }
}

