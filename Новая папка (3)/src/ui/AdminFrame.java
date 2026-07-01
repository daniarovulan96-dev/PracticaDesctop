package ui;

import dao.AuditLogDao;
import model.AuditLog;
import model.Order;
import model.Product;
import model.User;
import service.OrderService;
import service.ProductService;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminFrame extends JFrame {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final User admin;
    private final ProductService productService = new ProductService();
    private final OrderService orderService = new OrderService();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<JButton> menuButtons = new ArrayList<>();

    private final DefaultTableModel productModel = nonEditableModel(
            "ID", "Название", "Тип", "Цена", "Склад", "Новинка", "Скидка %");
    private final DefaultTableModel userModel = nonEditableModel("ID", "ФИО", "Email", "Роль");
    private final DefaultTableModel orderModel = nonEditableModel(
            "ID", "Клиент", "Товар", "Оправа", "Покрытие", "Линзы", "Мастер", "Итого");
    private final DefaultTableModel auditModel = nonEditableModel(
            "ID", "Пользователь", "Действие", "Результат", "Время");

    private final JTable productTable = new JTable(productModel);
    private final DefaultTableModel ordersViewModel = nonEditableModel(
            "ID", "Дата", "Клиент", "Телефон", "Статус", "Товар", "Итого");
    private final DefaultTableModel orderItemsModel = nonEditableModel(
            "Товар", "Количество", "Цена", "Сумма");
    private final JTable orderTable = new JTable(ordersViewModel);
    private final JTable orderItemsTable = new JTable(orderItemsModel);
    private TableRowSorter<DefaultTableModel> orderSorter;
    private List<Order> currentOrders = new ArrayList<>();
    private final JTextField orderNameSearch = UiStyle.textField(12);
    private final JTextField orderPhoneSearch = UiStyle.textField(12);
    private final JComboBox<String> orderStatusFilter = new JComboBox<>(
            new String[]{"Все статусы", "Новый", "В обработке", "Выполнен", "Отменён"});
    private final JComboBox<String> orderDateSort = new JComboBox<>(
            new String[]{"Сначала новые", "Сначала старые"});
    private final JLabel orderEmptyLabel = new JLabel("Заказы не найдены", SwingConstants.CENTER);
    private final JLabel detailOrderId = detailValueLabel();
    private final JLabel detailOrderDate = detailValueLabel();
    private final JLabel detailOrderStatus = detailValueLabel();
    private final JLabel detailOrderTotal = detailValueLabel();
    private final JLabel detailPayment = detailValueLabel();
    private final JLabel detailClientName = detailValueLabel();
    private final JLabel detailClientPhone = detailValueLabel();
    private final JLabel detailClientAddress = detailValueLabel();
    private final JTextArea detailClientComment = readonlyArea(3);
    private final JLabel detailItemsCount = detailValueLabel();
    private final JLabel detailItemsTotal = detailValueLabel();
    private final DefaultTableModel customersViewModel = nonEditableModel(
            "ID", "Клиент", "Email", "Телефон", "Заказы", "Сумма");
    private final DefaultTableModel customerOrdersModel = nonEditableModel(
            "№", "Дата", "Статус", "Итоговая сумма");
    private final DefaultTableModel customerOrderItemsModel = nonEditableModel(
            "Товар", "Количество", "Цена", "Сумма");
    private final JTable customersTable = new JTable(customersViewModel);
    private final JTable customerOrdersTable = new JTable(customerOrdersModel);
    private final JTable customerOrderItemsTable = new JTable(customerOrderItemsModel);
    private TableRowSorter<DefaultTableModel> customerSorter;
    private List<User> currentUsers = new ArrayList<>();
    private final JTextField customerNameSearch = UiStyle.textField(12);
    private final JTextField customerPhoneSearch = UiStyle.textField(12);
    private final JTextField customerEmailSearch = UiStyle.textField(12);
    private final JComboBox<String> customerSort = new JComboBox<>(
            new String[]{"Сначала активные", "Больше заказов", "Больше сумма", "По имени"});
    private final JLabel customerEmptyLabel = new JLabel("Клиенты не найдены", SwingConstants.CENTER);
    private final JLabel customerNameValue = detailValueLabel();
    private final JLabel customerPhoneValue = detailValueLabel();
    private final JLabel customerAddressValue = detailValueLabel();
    private final JLabel customerEmailValue = detailValueLabel();
    private final JLabel customerOrdersCountValue = detailValueLabel();
    private final JLabel customerTotalValue = detailValueLabel();
    private final JLabel customerFirstOrderValue = detailValueLabel();
    private final JLabel customerLastOrderValue = detailValueLabel();
    private final JTextField nameField = UiStyle.textField(12);
    private final JTextField frameTypeField = UiStyle.textField(10);
    private final JTextField coatingField = UiStyle.textField(10);
    private final JTextField lensTypeField = UiStyle.textField(10);
    private final JTextField priceField = UiStyle.textField(8);
    private final JTextField stockField = UiStyle.textField(5);
    private final JTextField discountField = UiStyle.textField(5);
    private final JCheckBox isNewCheck = new JCheckBox("Новинка");
    private final JTextArea descArea = new JTextArea(3, 30);
    private byte[] selectedImage;

    private final JLabel statUsers = new JLabel("0");
    private final JLabel statProducts = new JLabel("0");
    private final JLabel statOrders = new JLabel("0");
    private final JLabel statLogs = new JLabel("0");
    private DefaultTableModel dashAuditModel;

    public AdminFrame(User admin) {
        super("CRM — Магазин оптики");
        if (!admin.isAdmin()) {
            throw new IllegalArgumentException("Доступ только для ADMIN");
        }
        this.admin = admin;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 900);
        setLocationRelativeTo(null);
        setMinimumSize(new java.awt.Dimension(950, 600));

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainArea(), BorderLayout.CENTER);
        add(root);

        showPanel("dashboard");
        refreshAll();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiTheme.SIDEBAR);
        sidebar.setPreferredSize(new java.awt.Dimension(220, 0));

        JPanel brand = new JPanel(new BorderLayout());
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(24, 24, 24, 24));
        JLabel title = new JLabel("Optic CRM");
        title.setFont(UiTheme.FONT_HEAD);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(admin.getFullname());
        sub.setFont(UiTheme.FONT_SMALL);
        sub.setForeground(new Color(148, 163, 184));
        brand.add(title, BorderLayout.NORTH);
        brand.add(sub, BorderLayout.SOUTH);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 2));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(8, 8, 8, 8));
        addMenuItem(menu, "Dashboard", "dashboard");
        addMenuItem(menu, "Customers", "users");
        addMenuItem(menu, "Products", "products");
        addMenuItem(menu, "Orders", "orders");
        addMenuItem(menu, "Logs", "logs");
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(16, 16, 20, 16));
        JButton logoutBtn = UiStyle.sidebarButton("  Выход");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        footer.add(logoutBtn, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addMenuItem(JPanel menu, String text, String panelKey) {
        JButton btn = UiStyle.sidebarButton("  " + text);
        btn.addActionListener(e -> showPanel(panelKey));
        menu.add(btn);
        menuButtons.add(btn);
        btn.putClientProperty("panelKey", panelKey);
    }

    private void showPanel(String key) {
        cardLayout.show(contentPanel, key);
        for (JButton btn : menuButtons) {
            UiStyle.setSidebarActive(btn, key.equals(btn.getClientProperty("panelKey")));
        }
        if ("dashboard".equals(key)) {
            refreshDashboard();
        }
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UiTheme.BG);

        contentPanel.setBackground(UiTheme.BG);
        contentPanel.add(buildDashboardPanel(), "dashboard");
        contentPanel.add(wrapTablePanel("Пользователи", new JTable(userModel), this::loadUsers), "users");
        contentPanel.add(buildCustomersPanel(), "users");
        contentPanel.add(buildProductsPanel(), "products");
        contentPanel.add(wrapTablePanel("Заказы", new JTable(orderModel), this::loadOrders), "orders");
        contentPanel.add(wrapTablePanel("Журнал аудита", new JTable(auditModel), this::loadAudit), "logs");

        contentPanel.add(buildOrdersPanel(), "orders");
        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildDashboardPanel() {
        JPanel panel = pageWrapper("Dashboard");

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        styleStatValue(statUsers);
        styleStatValue(statProducts);
        styleStatValue(statOrders);
        styleStatValue(statLogs);
        stats.add(buildStatCard("Пользователи", statUsers, UiTheme.PRIMARY));
        stats.add(buildStatCard("Товары", statProducts, UiTheme.ACCENT));
        stats.add(buildStatCard("Заказы", statOrders, UiTheme.SUCCESS));
        stats.add(buildStatCard("Записи лога", statLogs, UiTheme.SIDEBAR));
        panel.add(stats, BorderLayout.NORTH);

        JPanel recent = UiStyle.cardPanel();
        recent.setLayout(new BorderLayout());
        recent.add(sectionTitle("Последние действия"), BorderLayout.NORTH);
        dashAuditModel = nonEditableModel("Пользователь", "Действие", "Результат", "Время");
        JTable dashTable = new JTable(dashAuditModel);
        UiStyle.styleTable(dashTable);
        recent.add(UiStyle.scrollPane(dashTable), BorderLayout.CENTER);
        panel.add(recent, BorderLayout.CENTER);
        return panel;
    }

    private void styleStatValue(JLabel label) {
        label.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 28));
        label.setForeground(UiTheme.TEXT);
    }

    private JPanel buildStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                        new EmptyBorder(20, 24, 20, 24)
                )
        ));
        
        JLabel t = new JLabel(title);
        t.setFont(UiTheme.FONT_SMALL);
        t.setForeground(UiTheme.TEXT_MUTED);
        t.setBorder(new EmptyBorder(0, 0, 4, 0));
        card.add(t, BorderLayout.NORTH);
        
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel pageWrapper(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UiTheme.BG);
        panel.setBorder(new EmptyBorder(28, 32, 28, 32));
        panel.add(pageTitle(title), BorderLayout.NORTH);
        return panel;
    }

    private JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.FONT_TITLE);
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.FONT_HEAD);
        l.setForeground(UiTheme.TEXT);
        l.setBorder(new EmptyBorder(0, 0, 8, 0));
        return l;
    }

    private JPanel wrapTablePanel(String title, JTable table, Runnable refresh) {
        JPanel panel = pageWrapper(title);
        UiStyle.styleTable(table);
        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UiStyle.scrollPane(table), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton refreshBtn = UiStyle.secondaryButton("Обновить");
        refreshBtn.addActionListener(e -> refresh.run());
        bottom.add(refreshBtn);
        card.add(bottom, BorderLayout.SOUTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCustomersPanel() {
        JPanel panel = pageWrapper("Customers");
        UiStyle.styleTable(customersTable);
        UiStyle.styleTable(customerOrdersTable);
        UiStyle.styleTable(customerOrderItemsTable);
        customersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerOrdersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customersTable.setRowHeight(46);
        customerOrdersTable.setRowHeight(40);
        customerOrderItemsTable.setRowHeight(38);

        customerSorter = new TableRowSorter<>(customersViewModel);
        customerSorter.setComparator(4, (a, b) -> Integer.compare((Integer) a, (Integer) b));
        customerSorter.setComparator(5, (a, b) -> Double.compare((Double) a, (Double) b));
        customersTable.setRowSorter(customerSorter);
        customersTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        customersTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        customersTable.getColumnModel().getColumn(2).setPreferredWidth(190);
        customersTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        customersTable.getColumnModel().getColumn(5).setPreferredWidth(100);

        customerNameSearch.putClientProperty("JTextField.placeholderText", "Имя");
        customerPhoneSearch.putClientProperty("JTextField.placeholderText", "Телефон");
        customerEmailSearch.putClientProperty("JTextField.placeholderText", "Email");
        styleCombo(customerSort);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filters.setOpaque(false);
        filters.add(labeled("Имя", customerNameSearch));
        filters.add(labeled("Телефон", customerPhoneSearch));
        filters.add(labeled("Email", customerEmailSearch));
        filters.add(labeled("Сортировка", customerSort));
        JButton refreshBtn = UiStyle.primaryButton("↻ Обновить");
        refreshBtn.addActionListener(e -> loadUsers());
        filters.add(refreshBtn);

        JPanel listCard = UiStyle.cardPanel();
        listCard.setLayout(new BorderLayout(0, 16));
        listCard.add(filters, BorderLayout.NORTH);
        customerEmptyLabel.setFont(UiTheme.FONT_HEAD);
        customerEmptyLabel.setForeground(UiTheme.TEXT_MUTED);
        JPanel tableStack = new JPanel(new BorderLayout());
        tableStack.setOpaque(false);
        tableStack.add(UiStyle.scrollPane(customersTable), BorderLayout.CENTER);
        tableStack.add(customerEmptyLabel, BorderLayout.SOUTH);
        listCard.add(tableStack, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listCard, buildCustomerDetailsPanel());
        split.setResizeWeight(0.56);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        panel.add(split, BorderLayout.CENTER);

        javax.swing.event.DocumentListener filterListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyCustomerFilters();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyCustomerFilters();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyCustomerFilters();
            }
        };
        customerNameSearch.getDocument().addDocumentListener(filterListener);
        customerPhoneSearch.getDocument().addDocumentListener(filterListener);
        customerEmailSearch.getDocument().addDocumentListener(filterListener);
        customerSort.addActionListener(e -> applyCustomerSort());
        customersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedCustomerDetails();
            }
        });
        customerOrdersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedCustomerOrderItems();
            }
        });
        clearCustomerDetails();
        return panel;
    }

    private JPanel buildCustomerDetailsPanel() {
        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 18));
        card.setPreferredSize(new Dimension(420, 0));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(sectionTitle("Информация о клиенте"), BorderLayout.NORTH);
        JPanel summary = new JPanel(new GridLayout(0, 2, 10, 10));
        summary.setOpaque(false);
        summary.add(infoField("Имя", customerNameValue));
        summary.add(infoField("Email", customerEmailValue));
        summary.add(infoField("Телефон", customerPhoneValue));
        summary.add(infoField("Адрес", customerAddressValue));
        summary.add(infoField("Количество заказов", customerOrdersCountValue));
        summary.add(infoField("Общая сумма", customerTotalValue));
        summary.add(infoField("Первый заказ", customerFirstOrderValue));
        summary.add(infoField("Последний заказ", customerLastOrderValue));
        top.add(summary, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(blockTitle("История заказов клиента"));
        center.add(UiStyle.scrollPane(customerOrdersTable));
        center.add(Box.createVerticalStrut(14));
        center.add(blockTitle("Состав выбранного заказа"));
        center.add(UiStyle.scrollPane(customerOrderItemsTable));
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildOrdersPanel() {
        JPanel panel = pageWrapper("Orders");
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setRowHeight(46);
        UiStyle.styleTable(orderTable);
        UiStyle.styleTable(orderItemsTable);
        orderItemsTable.setRowHeight(38);
        orderSorter = new TableRowSorter<>(ordersViewModel);
        orderTable.setRowSorter(orderSorter);
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        orderTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        orderNameSearch.putClientProperty("JTextField.placeholderText", "Имя клиента");
        orderPhoneSearch.putClientProperty("JTextField.placeholderText", "Телефон");
        styleCombo(orderStatusFilter);
        styleCombo(orderDateSort);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filters.setOpaque(false);
        filters.add(labeled("Клиент", orderNameSearch));
        filters.add(labeled("Телефон", orderPhoneSearch));
        filters.add(labeled("Статус", orderStatusFilter));
        filters.add(labeled("Дата", orderDateSort));
        JButton refreshBtn = UiStyle.primaryButton("Обновить");
        refreshBtn.addActionListener(e -> loadOrders());
        filters.add(refreshBtn);

        JPanel listCard = UiStyle.cardPanel();
        listCard.setLayout(new BorderLayout(0, 16));
        listCard.add(filters, BorderLayout.NORTH);

        orderEmptyLabel.setFont(UiTheme.FONT_HEAD);
        orderEmptyLabel.setForeground(UiTheme.TEXT_MUTED);
        JPanel tableStack = new JPanel(new BorderLayout());
        tableStack.setOpaque(false);
        tableStack.add(UiStyle.scrollPane(orderTable), BorderLayout.CENTER);
        tableStack.add(orderEmptyLabel, BorderLayout.SOUTH);
        listCard.add(tableStack, BorderLayout.CENTER);

        JScrollPane detailsScroll = UiStyle.scrollPane(buildOrderDetailsPanel());
        detailsScroll.setPreferredSize(new Dimension(400, 0));
        detailsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listCard, detailsScroll);
        split.setResizeWeight(0.64);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        panel.add(split, BorderLayout.CENTER);

        javax.swing.event.DocumentListener filterListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyOrderFilters();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyOrderFilters();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyOrderFilters();
            }
        };
        orderNameSearch.getDocument().addDocumentListener(filterListener);
        orderPhoneSearch.getDocument().addDocumentListener(filterListener);
        orderStatusFilter.addActionListener(e -> applyOrderFilters());
        orderDateSort.addActionListener(e -> applyOrderSort());
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedOrderDetails();
            }
        });
        orderTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 1) {
                    showSelectedOrderDetails();
                }
            }
        });
        clearOrderDetails();
        return panel;
    }

    private JPanel buildOrderDetailsPanel() {
        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(390, 900));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(sectionTitle("Информация о заказе"), BorderLayout.NORTH);
        JPanel summary = new JPanel(new GridLayout(0, 2, 10, 10));
        summary.setOpaque(false);
        summary.add(infoField("Номер", detailOrderId));
        summary.add(infoField("Дата и время", detailOrderDate));
        summary.add(infoField("Статус", detailOrderStatus));
        summary.add(infoField("Оплата", detailPayment));
        summary.add(infoField("Итог", detailOrderTotal));
        top.add(summary, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(blockTitle("Клиент"));
        center.add(infoFieldWide("Имя", detailClientName));
        center.add(Box.createVerticalStrut(8));
        center.add(infoFieldWide("Телефон", detailClientPhone));
        center.add(Box.createVerticalStrut(8));
        center.add(infoFieldWide("Адрес", detailClientAddress));
        center.add(Box.createVerticalStrut(8));
        center.add(infoFieldWide("Комментарий", detailClientComment));
        center.add(Box.createVerticalStrut(18));
        center.add(blockTitle("Состав заказа"));
        center.add(UiStyle.scrollPane(orderItemsTable));
        center.add(Box.createVerticalStrut(10));
        JPanel totals = new JPanel(new GridLayout(1, 2, 10, 0));
        totals.setOpaque(false);
        totals.add(infoField("Всего товаров", detailItemsCount));
        totals.add(infoField("Итоговая стоимость", detailItemsTotal));
        center.add(totals);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel infoField(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.add(UiStyle.fieldLabel(title), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JPanel infoFieldWide(String title, Component value) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, value instanceof JTextArea ? 92 : 54));
        p.add(UiStyle.fieldLabel(title), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JLabel blockTitle(String text) {
        JLabel label = sectionTitle(text);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel buildProductsPanel() {
        JPanel panel = pageWrapper("Products");
        UiStyle.styleTable(productTable);
        productTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(16, 16));
        card.add(UiStyle.scrollPane(productTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new BorderLayout(0, 16));
        form.setOpaque(false);
        
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);
        
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row1.setOpaque(false);
        row1.add(labeled("Название", nameField));
        row1.add(labeled("Тип", frameTypeField));
        row1.add(labeled("Покрытие", coatingField));
        
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row2.setOpaque(false);
        row2.add(labeled("Линзы", lensTypeField));
        row2.add(labeled("Цена", priceField));
        row2.add(labeled("Склад", stockField));
        
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row3.setOpaque(false);
        row3.add(labeled("Скидка", discountField));
        isNewCheck.setFont(UiTheme.FONT_BODY);
        isNewCheck.setOpaque(false);
        row3.add(isNewCheck);
        
        fields.add(row1);
        fields.add(Box.createVerticalStrut(12));
        fields.add(row2);
        fields.add(Box.createVerticalStrut(12));
        fields.add(row3);
        
        form.add(fields, BorderLayout.NORTH);

        descArea.setFont(UiTheme.FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        form.add(new JScrollPane(descArea), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.setOpaque(false);
        JButton imageBtn = UiStyle.secondaryButton("Загрузить JPG");
        JButton addBtn = UiStyle.primaryButton("Добавить");
        JButton updateBtn = UiStyle.secondaryButton("Изменить");
        JButton deleteBtn = UiStyle.dangerButton("Удалить");
        JButton clearBtn = UiStyle.secondaryButton("Очистить");
        imageBtn.addActionListener(e -> loadImage());
        addBtn.addActionListener(e -> addProduct());
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearProductForm());
        buttons.add(imageBtn);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(addBtn);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(updateBtn);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(deleteBtn);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(clearBtn);
        form.add(buttons, BorderLayout.SOUTH);
        card.add(form, BorderLayout.SOUTH);

        productTable.getSelectionModel().addListSelectionListener(e -> fillProductForm());
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.add(UiStyle.fieldLabel(text), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JLabel detailValueLabel() {
        JLabel label = new JLabel("—");
        label.setFont(UiTheme.FONT_BTN);
        label.setForeground(UiTheme.TEXT);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        label.setOpaque(true);
        label.setBackground(new Color(248, 250, 252));
        return label;
    }

    private JTextArea readonlyArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(UiTheme.FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setBackground(new Color(248, 250, 252));
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return area;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(UiTheme.FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(UiTheme.TEXT);
        combo.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER, 1, true));
        combo.setPreferredSize(new Dimension(150, 38));
    }

    private DefaultTableModel nonEditableModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void refreshAll() {
        loadProducts();
        loadUsers();
        loadOrders();
        loadAudit();
        refreshDashboard();
    }

    private void refreshDashboard() {
        try {
            statUsers.setText(String.valueOf(orderService.getAllUsers().size()));
            statProducts.setText(String.valueOf(productService.getAllProducts().size()));
            statOrders.setText(String.valueOf(orderService.getAllOrders().size()));
            List<AuditLog> allLogs = auditLogDao.findAll();
            statLogs.setText(String.valueOf(allLogs.size()));

            if (dashAuditModel != null) {
                dashAuditModel.setRowCount(0);
                int limit = Math.min(8, allLogs.size());
                for (int i = 0; i < limit; i++) {
                    AuditLog log = allLogs.get(i);
                    dashAuditModel.addRow(new Object[]{
                            log.getUserFullname() != null ? log.getUserFullname() : "—",
                            log.getAction(),
                            log.getResult(),
                            log.getTimestamp() != null ? log.getTimestamp().format(DT) : ""
                    });
                }
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            productModel.setRowCount(0);
            for (Product p : products) {
                productModel.addRow(new Object[]{
                        p.getId(), p.getName(), p.getFrameType(),
                        String.format("%.2f", p.getPrice()), p.getStock(),
                        p.isNew() ? "Да" : "Нет", p.getDiscount()
                });
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadUsers() {
        try {
            List<User> users = orderService.getAllUsers();
            currentUsers = users;
            currentOrders = orderService.getAllOrders();
            userModel.setRowCount(0);
            customersViewModel.setRowCount(0);
            for (User u : users) {
                userModel.addRow(new Object[]{u.getId(), u.getFullname(), u.getEmail(), u.getRole()});
                List<Order> userOrders = ordersForUser(u.getId());
                customersViewModel.addRow(new Object[]{
                        u.getId(),
                        valueOrDash(u.getFullname()),
                        valueOrDash(u.getEmail()),
                        "—",
                        userOrders.size(),
                        totalForOrders(userOrders)
                });
            }
            applyCustomerFilters();
            applyCustomerSort();
            customerEmptyLabel.setVisible(customersTable.getRowCount() == 0);
            if (customersTable.getRowCount() > 0) {
                customersTable.setRowSelectionInterval(0, 0);
                showSelectedCustomerDetails();
            } else {
                clearCustomerDetails();
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void applyCustomerFilters() {
        if (customerSorter == null) {
            return;
        }
        String name = customerNameSearch.getText().trim().toLowerCase();
        String phone = customerPhoneSearch.getText().trim().toLowerCase();
        String email = customerEmailSearch.getText().trim().toLowerCase();
        customerSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String rowName = String.valueOf(entry.getValue(1)).toLowerCase();
                String rowEmail = String.valueOf(entry.getValue(2)).toLowerCase();
                String rowPhone = String.valueOf(entry.getValue(3)).toLowerCase();
                boolean nameOk = name.isEmpty() || rowName.contains(name);
                boolean phoneOk = phone.isEmpty() || rowPhone.contains(phone);
                boolean emailOk = email.isEmpty() || rowEmail.contains(email);
                return nameOk && phoneOk && emailOk;
            }
        });
        customerEmptyLabel.setText(customersViewModel.getRowCount() == 0 ? "Список клиентов пуст" : "По заданным условиям клиентов нет");
        customerEmptyLabel.setVisible(customersTable.getRowCount() == 0);
        if (customersTable.getRowCount() > 0) {
            customersTable.setRowSelectionInterval(0, 0);
            showSelectedCustomerDetails();
        } else {
            clearCustomerDetails();
        }
    }

    private void applyCustomerSort() {
        if (customerSorter == null) {
            return;
        }
        List<javax.swing.RowSorter.SortKey> keys = new ArrayList<>();
        int selected = customerSort.getSelectedIndex();
        if (selected == 1) {
            keys.add(new javax.swing.RowSorter.SortKey(4, javax.swing.SortOrder.DESCENDING));
        } else if (selected == 2) {
            keys.add(new javax.swing.RowSorter.SortKey(5, javax.swing.SortOrder.DESCENDING));
        } else if (selected == 3) {
            keys.add(new javax.swing.RowSorter.SortKey(1, javax.swing.SortOrder.ASCENDING));
        } else {
            keys.add(new javax.swing.RowSorter.SortKey(4, javax.swing.SortOrder.DESCENDING));
            keys.add(new javax.swing.RowSorter.SortKey(5, javax.swing.SortOrder.DESCENDING));
        }
        customerSorter.setSortKeys(keys);
        customerSorter.sort();
    }

    private void showSelectedCustomerDetails() {
        int viewRow = customersTable.getSelectedRow();
        if (viewRow < 0) {
            clearCustomerDetails();
            return;
        }
        int modelRow = customersTable.convertRowIndexToModel(viewRow);
        int userId = (Integer) customersViewModel.getValueAt(modelRow, 0);
        User user = findUser(userId);
        if (user == null) {
            clearCustomerDetails();
            return;
        }
        List<Order> userOrders = ordersForUser(userId);
        customerNameValue.setText(valueOrDash(user.getFullname()));
        customerEmailValue.setText(valueOrDash(user.getEmail()));
        customerPhoneValue.setText("—");
        customerAddressValue.setText("—");
        customerOrdersCountValue.setText(String.valueOf(userOrders.size()));
        customerTotalValue.setText(String.format("%.2f", totalForOrders(userOrders)));
        customerFirstOrderValue.setText(firstOrderDate(userOrders));
        customerLastOrderValue.setText(lastOrderDate(userOrders));

        customerOrdersModel.setRowCount(0);
        for (Order order : userOrders) {
            customerOrdersModel.addRow(new Object[]{
                    order.getId(),
                    formatDate(order),
                    valueOrDefault(order.getStatus(), "Новый"),
                    String.format("%.2f", order.getTotalPrice())
            });
        }
        if (customerOrdersTable.getRowCount() > 0) {
            customerOrdersTable.setRowSelectionInterval(0, 0);
            showSelectedCustomerOrderItems();
        } else {
            customerOrderItemsModel.setRowCount(0);
        }
    }

    private void showSelectedCustomerOrderItems() {
        int viewRow = customerOrdersTable.getSelectedRow();
        if (viewRow < 0) {
            customerOrderItemsModel.setRowCount(0);
            return;
        }
        int modelRow = customerOrdersTable.convertRowIndexToModel(viewRow);
        int orderId = (Integer) customerOrdersModel.getValueAt(modelRow, 0);
        Order order = findOrder(orderId);
        customerOrderItemsModel.setRowCount(0);
        if (order == null) {
            return;
        }
        addCustomerOrderItem(valueOrDash(order.getProductName()), 1, order.getFramePrice());
        addCustomerOrderItem("Покрытие", 1, order.getCoatingPrice());
        addCustomerOrderItem("Линзы", 1, order.getLensPrice());
        if (order.getMasterServicePrice() > 0) {
            addCustomerOrderItem("Услуги мастера", 1, order.getMasterServicePrice());
        }
    }

    private void addCustomerOrderItem(String name, int quantity, double price) {
        customerOrderItemsModel.addRow(new Object[]{
                name,
                quantity,
                String.format("%.2f", price),
                String.format("%.2f", price * quantity)
        });
    }

    private void clearCustomerDetails() {
        customerNameValue.setText("—");
        customerPhoneValue.setText("—");
        customerAddressValue.setText("—");
        customerEmailValue.setText("—");
        customerOrdersCountValue.setText("0");
        customerTotalValue.setText("0.00");
        customerFirstOrderValue.setText("—");
        customerLastOrderValue.setText("—");
        customerOrdersModel.setRowCount(0);
        customerOrderItemsModel.setRowCount(0);
    }

    private User findUser(int id) {
        for (User user : currentUsers) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    private List<Order> ordersForUser(int userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : currentOrders) {
            if (order.getUserId() == userId) {
                result.add(order);
            }
        }
        return result;
    }

    private double totalForOrders(List<Order> orders) {
        double total = 0;
        for (Order order : orders) {
            total += order.getTotalPrice();
        }
        return total;
    }

    private String firstOrderDate(List<Order> orders) {
        for (int i = orders.size() - 1; i >= 0; i--) {
            if (orders.get(i).getCreatedAt() != null) {
                return orders.get(i).getCreatedAt().format(DT);
            }
        }
        return "—";
    }

    private String lastOrderDate(List<Order> orders) {
        for (Order order : orders) {
            if (order.getCreatedAt() != null) {
                return order.getCreatedAt().format(DT);
            }
        }
        return "—";
    }

    private void loadOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();
            currentOrders = orders;
            ordersViewModel.setRowCount(0);
            for (Order o : orders) {
                ordersViewModel.addRow(new Object[]{
                        o.getId(),
                        formatDate(o),
                        valueOrDash(o.getUserFullname()),
                        valueOrDash(o.getCustomerPhone()),
                        valueOrDefault(o.getStatus(), "Новый"),
                        valueOrDash(o.getProductName()),
                        String.format("%.2f", o.getTotalPrice())
                });
            }
            applyOrderFilters();
            applyOrderSort();
            orderEmptyLabel.setVisible(ordersViewModel.getRowCount() == 0);
            if (orderTable.getRowCount() > 0) {
                orderTable.setRowSelectionInterval(0, 0);
                showSelectedOrderDetails();
            } else {
                clearOrderDetails();
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void applyOrderFilters() {
        if (orderSorter == null) {
            return;
        }
        String name = orderNameSearch.getText().trim().toLowerCase();
        String phone = orderPhoneSearch.getText().trim().toLowerCase();
        String status = String.valueOf(orderStatusFilter.getSelectedItem());
        orderSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String rowName = String.valueOf(entry.getValue(2)).toLowerCase();
                String rowPhone = String.valueOf(entry.getValue(3)).toLowerCase();
                String rowStatus = String.valueOf(entry.getValue(4));
                boolean nameOk = name.isEmpty() || rowName.contains(name);
                boolean phoneOk = phone.isEmpty() || rowPhone.contains(phone);
                boolean statusOk = "Все статусы".equals(status) || status.equals(rowStatus);
                return nameOk && phoneOk && statusOk;
            }
        });
        orderEmptyLabel.setText(ordersViewModel.getRowCount() == 0 ? "Список заказов пуст" : "По заданным условиям заказов нет");
        orderEmptyLabel.setVisible(orderTable.getRowCount() == 0);
        if (orderTable.getRowCount() > 0) {
            orderTable.setRowSelectionInterval(0, 0);
            showSelectedOrderDetails();
        } else {
            clearOrderDetails();
        }
    }

    private void applyOrderSort() {
        if (orderSorter == null) {
            return;
        }
        boolean newestFirst = orderDateSort.getSelectedIndex() == 0;
        orderSorter.setComparator(0, (a, b) -> Integer.compare((Integer) a, (Integer) b));
        List<javax.swing.RowSorter.SortKey> keys = new ArrayList<>();
        keys.add(new javax.swing.RowSorter.SortKey(0,
                newestFirst ? javax.swing.SortOrder.DESCENDING : javax.swing.SortOrder.ASCENDING));
        orderSorter.setSortKeys(keys);
        orderSorter.sort();
    }

    private void showSelectedOrderDetails() {
        int viewRow = orderTable.getSelectedRow();
        if (viewRow < 0) {
            clearOrderDetails();
            return;
        }
        int modelRow = orderTable.convertRowIndexToModel(viewRow);
        int orderId = (Integer) ordersViewModel.getValueAt(modelRow, 0);
        Order order = findOrder(orderId);
        if (order == null) {
            clearOrderDetails();
            return;
        }
        detailOrderId.setText("#" + order.getId());
        detailOrderDate.setText(formatDate(order));
        detailOrderStatus.setText(valueOrDefault(order.getStatus(), "Новый"));
        detailPayment.setText(valueOrDash(order.getPaymentMethod()));
        detailOrderTotal.setText(String.format("%.2f", order.getTotalPrice()));
        detailClientName.setText(valueOrDash(order.getUserFullname()));
        detailClientPhone.setText(valueOrDash(order.getCustomerPhone()));
        detailClientAddress.setText(valueOrDash(order.getCustomerAddress()));
        detailClientComment.setText(valueOrDash(order.getCustomerComment()));
        fillOrderItems(order);
    }

    private void fillOrderItems(Order order) {
        orderItemsModel.setRowCount(0);
        addOrderItem(valueOrDash(order.getProductName()), 1, order.getFramePrice());
        addOrderItem("Покрытие", 1, order.getCoatingPrice());
        addOrderItem("Линзы", 1, order.getLensPrice());
        if (order.getMasterServicePrice() > 0) {
            addOrderItem("Услуги мастера", 1, order.getMasterServicePrice());
        }
        detailItemsCount.setText(String.valueOf(orderItemsModel.getRowCount()));
        detailItemsTotal.setText(String.format("%.2f", order.getTotalPrice()));
    }

    private void addOrderItem(String name, int quantity, double price) {
        orderItemsModel.addRow(new Object[]{
                name,
                quantity,
                String.format("%.2f", price),
                String.format("%.2f", price * quantity)
        });
    }

    private Order findOrder(int id) {
        for (Order order : currentOrders) {
            if (order.getId() == id) {
                return order;
            }
        }
        return null;
    }

    private void clearOrderDetails() {
        detailOrderId.setText("—");
        detailOrderDate.setText("—");
        detailOrderStatus.setText("—");
        detailPayment.setText("—");
        detailOrderTotal.setText("—");
        detailClientName.setText("—");
        detailClientPhone.setText("—");
        detailClientAddress.setText("—");
        detailClientComment.setText("Выберите заказ в таблице");
        detailItemsCount.setText("0");
        detailItemsTotal.setText("0.00");
        orderItemsModel.setRowCount(0);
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

    private final class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            String status = String.valueOf(value);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(UiTheme.FONT_BTN);
            label.setBorder(new EmptyBorder(6, 12, 6, 12));
            if (!selected) {
                label.setForeground(statusColor(status));
                label.setBackground(statusBackground(status));
            }
            return label;
        }
    }

    private Color statusColor(String status) {
        if ("В обработке".equals(status)) {
            return new Color(2, 132, 199);
        }
        if ("Выполнен".equals(status)) {
            return new Color(22, 101, 52);
        }
        if ("Отменён".equals(status) || "Отменен".equals(status)) {
            return new Color(153, 27, 27);
        }
        return new Color(146, 64, 14);
    }

    private Color statusBackground(String status) {
        if ("В обработке".equals(status)) {
            return new Color(224, 242, 254);
        }
        if ("Выполнен".equals(status)) {
            return new Color(220, 252, 231);
        }
        if ("Отменён".equals(status) || "Отменен".equals(status)) {
            return new Color(254, 226, 226);
        }
        return new Color(254, 243, 199);
    }

    private void loadAudit() {
        try {
            List<AuditLog> logs = auditLogDao.findAll();
            auditModel.setRowCount(0);
            for (AuditLog log : logs) {
                auditModel.addRow(new Object[]{
                        log.getId(),
                        log.getUserFullname() != null ? log.getUserFullname() : "—",
                        log.getAction(),
                        log.getResult(),
                        log.getTimestamp() != null ? log.getTimestamp().format(DT) : ""
                });
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void fillProductForm() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        try {
            Product p = productService.getProduct((int) productModel.getValueAt(row, 0));
            if (p == null) {
                return;
            }
            nameField.setText(p.getName());
            frameTypeField.setText(p.getFrameType());
            coatingField.setText(p.getCoating());
            lensTypeField.setText(p.getLensType());
            priceField.setText(String.valueOf(p.getPrice()));
            stockField.setText(String.valueOf(p.getStock()));
            discountField.setText(String.valueOf(p.getDiscount()));
            isNewCheck.setSelected(p.isNew());
            descArea.setText(p.getDescription());
            selectedImage = p.getImage();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void clearProductForm() {
        productTable.clearSelection();
        nameField.setText("");
        frameTypeField.setText("");
        coatingField.setText("");
        lensTypeField.setText("");
        priceField.setText("");
        stockField.setText("");
        discountField.setText("0");
        isNewCheck.setSelected(false);
        descArea.setText("");
        selectedImage = null;
    }

    private void loadImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("JPEG images", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                selectedImage = Files.readAllBytes(chooser.getSelectedFile().toPath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Не удалось прочитать файл", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Product buildProductFromForm(Integer id) {
        Product product = new Product();
        if (id != null) {
            product.setId(id);
        }
        product.setName(nameField.getText().trim());
        product.setFrameType(frameTypeField.getText().trim());
        product.setCoating(coatingField.getText().trim());
        product.setLensType(lensTypeField.getText().trim());
        product.setDescription(descArea.getText().trim());
        try {
            product.setPrice(Double.parseDouble(priceField.getText().trim().replace(',', '.')));
            product.setStock(Integer.parseInt(stockField.getText().trim()));
            product.setDiscount(Double.parseDouble(discountField.getText().trim().replace(',', '.')));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректные числовые значения");
        }
        product.setNew(isNewCheck.isSelected());
        product.setImage(selectedImage);
        return product;
    }

    private void addProduct() {
        try {
            productService.addProduct(buildProductFromForm(null), admin.getId());
            clearProductForm();
            refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите товар", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = (int) productModel.getValueAt(row, 0);
            productService.updateProduct(buildProductFromForm(id), admin.getId());
            refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите товар", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) productModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Удалить товар ID " + id + "?", "Подтверждение",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            productService.deleteProduct(id, admin.getId());
            clearProductForm();
            refreshAll();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
