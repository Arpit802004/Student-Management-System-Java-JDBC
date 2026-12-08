
package com.studentmanagement;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class StudentManagementGUI extends JFrame {

    private final StudentDAO dao = new StudentDAO();

    // COLORS
    private final Color NAVY = new Color(18, 28, 52);
    private final Color BLUE = new Color(65, 105, 240);
    private final Color PURPLE = new Color(130, 85, 230);
    private final Color BG = new Color(243, 246, 252);
    private final Color TEXT = new Color(37, 48, 71);
    private final Color MUTED = new Color(125, 137, 158);
    private final Color WHITE = Color.WHITE;

    // NAVIGATION
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);

    private String currentPage = "dashboard";

    private JButton overviewNav;
    private JButton studentsNav;
    private JButton analyticsNav;
    private JButton databaseNav;

    // STUDENT TABLE
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    private List<Student> students = new ArrayList<>();

    // DASHBOARD LABELS
    private JLabel totalValue;
    private JLabel courseValue;
    private JLabel cityValue;
    private JLabel databaseValue;
    private JLabel databasePageStatus;
    private JLabel footerStatus;

    // CHARTS
    private BarChartPanel dashboardCourseChart;
    private DonutChartPanel dashboardCityChart;

    private BarChartPanel analyticsCourseChart;
    private DonutChartPanel analyticsCityChart;

    // CONSTRUCTOR
    public StudentManagementGUI() {

        setTitle("Student Hub | Premium Administration");
        setSize(1360, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(BG);

        workspace.add(createTopbar(), BorderLayout.NORTH);

        pages.add(createDashboardPage(), "dashboard");
        pages.add(createStudentsPage(), "students");
        pages.add(createAnalyticsPage(), "analytics");
        pages.add(createDatabasePage(), "database");

        workspace.add(pages, BorderLayout.CENTER);

        add(workspace, BorderLayout.CENTER);

        setActiveNavigation("dashboard");
        loadStudents();
    }

    // =========================================
    // SIDEBAR
    // =========================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(245, 0));

        JPanel branding = new JPanel();
        branding.setBackground(NAVY);
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));
        branding.setBorder(new EmptyBorder(30, 25, 25, 20));

        JLabel logo = new JLabel("S");
        logo.setOpaque(true);
        logo.setBackground(BLUE);
        logo.setForeground(WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 31));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(55, 55));
        logo.setMaximumSize(new Dimension(55, 55));

        JLabel brand = new JLabel("STUDENT HUB");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 21));
        brand.setForeground(WHITE);
        brand.setBorder(new EmptyBorder(18, 0, 5, 0));

        JLabel brandSub = new JLabel("PREMIUM MANAGEMENT");
        brandSub.setForeground(new Color(155, 173, 207));
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        branding.add(logo);
        branding.add(brand);
        branding.add(brandSub);

        JPanel navigation = new JPanel();
        navigation.setBackground(NAVY);
        navigation.setBorder(new EmptyBorder(15, 13, 10, 13));
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));

        JLabel navHeading = new JLabel("  WORKSPACE");
        navHeading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navHeading.setForeground(new Color(120, 143, 183));
        navHeading.setBorder(new EmptyBorder(5, 0, 15, 0));
        navHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigation.add(navHeading);

        overviewNav = createNavButton("  ◈   Overview");
        studentsNav = createNavButton("  ▦   Student Directory");
        analyticsNav = createNavButton("  ◉   Analytics");
        databaseNav = createNavButton("  ◆   Database");

        navigation.add(overviewNav);
        navigation.add(Box.createVerticalStrut(9));
        navigation.add(studentsNav);
        navigation.add(Box.createVerticalStrut(9));
        navigation.add(analyticsNav);
        navigation.add(Box.createVerticalStrut(9));
        navigation.add(databaseNav);

        overviewNav.addActionListener(e -> showPage("dashboard"));
        studentsNav.addActionListener(e -> showPage("students"));
        analyticsNav.addActionListener(e -> showPage("analytics"));
        databaseNav.addActionListener(e -> showPage("database"));

        JPanel bottom = new JPanel();
        bottom.setBackground(NAVY);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(15, 23, 25, 15));

        JLabel line = new JLabel("________________________");
        line.setForeground(new Color(70, 88, 123));

        JLabel developed = new JLabel("DEVELOPED WITH");
        developed.setForeground(new Color(135, 153, 185));
        developed.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel technology = new JLabel("Java 21  |  JDBC  |  MySQL");
        technology.setForeground(WHITE);
        technology.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        technology.setBorder(new EmptyBorder(10, 0, 0, 0));

        bottom.add(line);
        bottom.add(Box.createVerticalStrut(15));
        bottom.add(developed);
        bottom.add(technology);

        sidebar.add(branding, BorderLayout.NORTH);
        sidebar.add(navigation, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String text) {

        JButton button = new JButton(text);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(new Color(180, 194, 218));
        button.setBackground(NAVY);
        button.setBorder(new EmptyBorder(16, 12, 16, 10));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(220, 49));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                if (!button.getBackground().equals(
                        new Color(51, 76, 125))) {
                    button.setBackground(new Color(36, 53, 85));
                }
            }

            public void mouseExited(MouseEvent e) {
                setActiveNavigation(currentPage);
            }
        });

        return button;
    }

    private void setActiveNavigation(String page) {

        currentPage = page;

        JButton[] buttons = {
            overviewNav, studentsNav, analyticsNav, databaseNav
        };

        String[] names = {
            "dashboard", "students", "analytics", "database"
        };

        for (int i = 0; i < buttons.length; i++) {

            boolean active = names[i].equals(page);

            buttons[i].setBackground(
                active ? new Color(51, 76, 125) : NAVY
            );

            buttons[i].setForeground(
                active ? WHITE : new Color(180, 194, 218)
            );
        }
    }

    private void showPage(String page) {

        cardLayout.show(pages, page);
        setActiveNavigation(page);

        loadStudents();
    }

    // =========================================
    // TOP HEADER
    // =========================================

    private JPanel createTopbar() {

        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(WHITE);
        topbar.setBorder(new EmptyBorder(17, 27, 17, 27));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome to Student Hub");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Premium Student Administration Workspace"
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(MUTED);

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(subtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        JLabel admin = new JLabel("● ADMIN");
        admin.setFont(new Font("Segoe UI", Font.BOLD, 11));
        admin.setForeground(new Color(20, 155, 110));

        JButton logout = createButton("Logout", new Color(75, 87, 110));
        logout.addActionListener(e -> logout());

        right.add(admin);
        right.add(logout);

        topbar.add(left, BorderLayout.WEST);
        topbar.add(right, BorderLayout.EAST);

        return topbar;
    }

    // =========================================
    // DASHBOARD
    // =========================================

    private JPanel createDashboardPage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel content = new JPanel();
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(24, 28, 25, 28));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        GradientPanel hero = new GradientPanel();
        hero.setLayout(new BorderLayout());
        hero.setBorder(new EmptyBorder(25, 30, 25, 30));
        hero.setPreferredSize(new Dimension(1000, 135));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 135));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Your Campus, Organized.");
        welcome.setForeground(WHITE);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel welcomeSub = new JLabel(
            "Manage students, track records and explore your data."
        );

        welcomeSub.setForeground(new Color(232, 237, 255));
        welcomeSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        heroText.add(welcome);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(welcomeSub);

        JButton openDirectory = createButton(
            "Explore Students  →", new Color(31, 43, 78)
        );

        openDirectory.addActionListener(e -> showPage("students"));

        hero.add(heroText, BorderLayout.WEST);
        hero.add(openDirectory, BorderLayout.EAST);

        content.add(hero);
        content.add(Box.createVerticalStrut(23));

        content.add(sectionTitle("Workspace Overview"));
        content.add(Box.createVerticalStrut(13));

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(BG);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

        totalValue = new JLabel("0");
        courseValue = new JLabel("0");
        cityValue = new JLabel("0");
        databaseValue = new JLabel("ONLINE");

        cards.add(createStatCard(
            "TOTAL STUDENTS", totalValue,
            "Registered records", BLUE
        ));

        cards.add(createStatCard(
            "TOTAL COURSES", courseValue,
            "Unique courses", PURPLE
        ));

        cards.add(createStatCard(
            "CITIES COVERED", cityValue,
            "Student locations", new Color(20, 160, 130)
        ));

        cards.add(createStatCard(
            "DATABASE", databaseValue,
            "MySQL connectivity", new Color(230, 155, 55)
        ));

        content.add(cards);
        content.add(Box.createVerticalStrut(25));

        content.add(sectionTitle("Analytics Snapshot"));
        content.add(Box.createVerticalStrut(13));

        dashboardCourseChart = new BarChartPanel(BLUE);
        dashboardCityChart = new DonutChartPanel();

        JPanel chartRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartRow.setBackground(BG);
        chartRow.setPreferredSize(new Dimension(900, 260));
        chartRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        chartRow.add(createChartCard(
            "Course Statistics", dashboardCourseChart
        ));

        chartRow.add(createChartCard(
            "Student Locations", dashboardCityChart
        ));

        content.add(chartRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // =========================================
    // STUDENT DIRECTORY
    // =========================================

    private JPanel createStudentsPage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(25, 27, 20, 27));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(sectionTitle("Student Directory"));

        JLabel description = new JLabel(
            "Create, search, edit and manage student records."
        );

        description.setForeground(MUTED);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        heading.add(Box.createVerticalStrut(5));
        heading.add(description);
        heading.add(Box.createVerticalStrut(20));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel tableHeading = new JLabel("All Students");
        tableHeading.setForeground(TEXT);
        tableHeading.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        searchPanel.setOpaque(false);

        searchField = new JTextField(16);
        searchField.setPreferredSize(new Dimension(185, 37));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setToolTipText(
            "Search by ID, name, email, course or city"
        );

        styleInput(searchField);

        JButton refresh = createButton("↻ Refresh", NAVY);
        refresh.addActionListener(e -> loadStudents());

        searchPanel.add(searchField);
        searchPanel.add(refresh);

        toolbar.add(tableHeading, BorderLayout.WEST);
        toolbar.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "ID", "STUDENT NAME", "EMAIL",
            "PHONE", "COURSE", "CITY"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(43);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(224, 234, 255));
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(235, 238, 245));
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setPreferredSize(new Dimension(100, 43));
        table.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        table.getTableHeader().setBackground(
            new Color(235, 241, 252)
        );

        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer renderer =
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable t,
                    Object value,
                    boolean selected,
                    boolean focus,
                    int row,
                    int column
                ) {

                    Component c = super.getTableCellRendererComponent(
                        t, value, selected, focus, row, column
                    );

                    setBorder(new EmptyBorder(0, 12, 0, 8));

                    if (!selected) {
                        c.setBackground(
                            row % 2 == 0
                            ? WHITE
                            : new Color(248, 250, 254)
                        );

                        c.setForeground(TEXT);
                    }

                    return c;
                }
            };

        table.setDefaultRenderer(Object.class, renderer);

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // LIVE SEARCH
        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                private void filter() {

                    String text = searchField.getText().trim();

                    if (text.isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(
                            RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(text)
                            )
                        );
                    }
                }

                public void insertUpdate(DocumentEvent e) {
                    filter();
                }

                public void removeUpdate(DocumentEvent e) {
                    filter();
                }

                public void changedUpdate(DocumentEvent e) {
                    filter();
                }
            }
        );

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WHITE);

        RoundedPanel tableCard = new RoundedPanel(WHITE, 18);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(9, 9, 9, 9));
        tableCard.add(scroll, BorderLayout.CENTER);

        // ACTION BUTTONS
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 15)
        );

        actions.setOpaque(false);

        JButton add = createButton("+ Add Student", BLUE);
        JButton edit = createButton("Edit Selected", PURPLE);

        JButton delete = createButton(
            "Delete Selected", new Color(204, 65, 80)
        );

        JButton clear = createButton(
            "Clear Search", new Color(86, 101, 128)
        );

        JButton export = createButton(
            "↓ Export CSV", new Color(20, 145, 115)
        );

        add.addActionListener(e -> addStudent());
        edit.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());

        clear.addActionListener(e -> {
            searchField.setText("");
            table.clearSelection();
        });

        export.addActionListener(e -> exportStudentsCsv());

        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(clear);
        actions.add(export);

        footerStatus = new JLabel("Loading student records...");
        footerStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerStatus.setForeground(MUTED);

        JPanel lower = new JPanel(new BorderLayout());
        lower.setOpaque(false);
        lower.add(actions, BorderLayout.CENTER);
        lower.add(footerStatus, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        center.add(lower, BorderLayout.SOUTH);

        page.add(heading, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);

        return page;
    }

    // =========================================
    // ANALYTICS PAGE
    // =========================================

    private JPanel createAnalyticsPage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 28, 25, 28));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(sectionTitle("Data Analytics"));

        JLabel subtitle = new JLabel(
            "Visual overview of your student database."
        );

        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);
        heading.add(Box.createVerticalStrut(22));

        analyticsCourseChart = new BarChartPanel(PURPLE);
        analyticsCityChart = new DonutChartPanel();

        JPanel charts = new JPanel(new GridLayout(2, 1, 0, 18));
        charts.setOpaque(false);

        charts.add(createChartCard(
            "Course-wise Student Analysis", analyticsCourseChart
        ));

        charts.add(createChartCard(
            "Location-wise Distribution", analyticsCityChart
        ));

        page.add(heading, BorderLayout.NORTH);
        page.add(charts, BorderLayout.CENTER);

        return page;
    }

    // =========================================
    // DATABASE PAGE
    // =========================================

    private JPanel createDatabasePage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 28, 25, 28));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(sectionTitle("Database Management"));

        JLabel subtitle = new JLabel(
            "Monitor your MySQL database connection."
        );

        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(25));

        RoundedPanel details = new RoundedPanel(WHITE, 20);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBorder(new EmptyBorder(25, 25, 25, 25));
        details.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));

        JLabel dbTitle = new JLabel("MySQL Connection Details");
        dbTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        dbTitle.setForeground(TEXT);

        databasePageStatus = new JLabel("● Checking connection...");
        databasePageStatus.setFont(new Font("Segoe UI", Font.BOLD, 15));
        databasePageStatus.setForeground(new Color(20, 155, 110));

        JButton test = createButton(
            "Test Database Connection", BLUE
        );

        test.addActionListener(e -> testDatabaseConnection());

        details.add(dbTitle);
        details.add(Box.createVerticalStrut(22));
        details.add(infoLine("Database", "student_management"));
        details.add(infoLine("Main Table", "students"));
        details.add(infoLine("Admin Table", "admin_users"));
        details.add(infoLine("Connection", "localhost:3306"));
        details.add(Box.createVerticalStrut(15));
        details.add(databasePageStatus);
        details.add(Box.createVerticalStrut(20));
        details.add(test);

        content.add(details);
        page.add(content, BorderLayout.NORTH);

        return page;
    }

    // =========================================
    // REUSABLE COMPONENTS
    // =========================================

    private JLabel infoLine(String title, String value) {

        JLabel label = new JLabel(
            title + "       :       " + value
        );

        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setBorder(new EmptyBorder(7, 0, 7, 0));

        return label;
    }

    private JLabel sectionTitle(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 21));

        return label;
    }

    private JPanel createStatCard(
        String title,
        JLabel value,
        String subtitle,
        Color accent
    ) {

        RoundedPanel card = new RoundedPanel(WHITE, 18);
        card.setLayout(new BorderLayout(5, 8));
        card.setBorder(new EmptyBorder(17, 17, 15, 15));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 27));
        value.setForeground(accent);

        JLabel hint = new JLabel(subtitle);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        hint.setForeground(MUTED);

        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(value, BorderLayout.CENTER);
        middle.add(hint, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);

        return card;
    }

    private RoundedPanel createChartCard(
        String title,
        JComponent chart
    ) {

        RoundedPanel card = new RoundedPanel(WHITE, 19);
        card.setLayout(new BorderLayout(8, 10));
        card.setBorder(new EmptyBorder(17, 18, 13, 18));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(TEXT);

        card.add(heading, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);

        return card;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(12, 17, 12, 17));

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(color.brighter());
                }
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void styleInput(JTextField field) {

        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(BLUE);

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(220, 226, 238)
            ),
            new EmptyBorder(8, 11, 8, 11)
        ));
    }

    // =========================================
    // STUDENT FORM
    // =========================================

    private Student showStudentForm(
        String title,
        Student existing
    ) {

        JTextField name = new JTextField(20);
        JTextField email = new JTextField(20);
        JTextField phone = new JTextField(20);
        JTextField course = new JTextField(20);
        JTextField city = new JTextField(20);

        JTextField[] fields = {
            name, email, phone, course, city
        };

        for (JTextField field : fields) {
            styleInput(field);
        }

        if (existing != null) {

            name.setText(existing.getName());
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            course.setText(existing.getCourse());
            city.setText(existing.getCity());
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 13, 13));
        form.setBorder(new EmptyBorder(15, 17, 15, 17));
        form.setBackground(WHITE);

        addFormField(form, "Student Name", name);
        addFormField(form, "Email Address", email);
        addFormField(form, "Phone Number", phone);
        addFormField(form, "Course", course);
        addFormField(form, "City", city);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            title,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String n = name.getText().trim();
        String em = email.getText().trim();
        String ph = phone.getText().trim();
        String co = course.getText().trim();
        String ci = city.getText().trim();

        if (n.isEmpty() || em.isEmpty() || ph.isEmpty()
                || co.isEmpty() || ci.isEmpty()) {

            showMessage("Please fill all fields!");
            return null;
        }

        if (!em.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            showMessage("Enter a valid email address!");
            return null;
        }

        if (!ph.matches("[0-9]{10,15}")) {

            showMessage(
                "Phone number must contain 10 to 15 digits!"
            );

            return null;
        }

        return new Student(n, em, ph, co, ci);
    }

    private void addFormField(
        JPanel panel,
        String title,
        JTextField field
    ) {

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT);

        panel.add(label);
        panel.add(field);
    }

    // =========================================
    // ADD STUDENT
    // =========================================

    private void addStudent() {

        Student student = showStudentForm(
            "Register New Student", null
        );

        if (student == null) return;

        try {

            if (dao.addStudent(student)) {

                showMessage("Student added successfully!");
                loadStudents();
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // =========================================
    // LOAD ALL STUDENTS
    // =========================================

    private void loadStudents() {

        try {

            students = dao.getAllStudents();

            if (model != null) {

                model.setRowCount(0);

                for (Student s : students) {

                    model.addRow(new Object[] {
                        s.getStudentId(),
                        s.getName(),
                        s.getEmail(),
                        s.getPhone(),
                        s.getCourse(),
                        s.getCity()
                    });
                }
            }

            Set<String> courses = new HashSet<>();
            Set<String> cities = new HashSet<>();

            Map<String, Integer> courseCounts = new TreeMap<>();
            Map<String, Integer> cityCounts = new TreeMap<>();

            for (Student s : students) {

                courses.add(s.getCourse());
                cities.add(s.getCity());

                courseCounts.merge(
                    s.getCourse(), 1, Integer::sum
                );

                cityCounts.merge(
                    s.getCity(), 1, Integer::sum
                );
            }

            if (totalValue != null) {
                totalValue.setText(String.valueOf(students.size()));
            }

            if (courseValue != null) {
                courseValue.setText(String.valueOf(courses.size()));
            }

            if (cityValue != null) {
                cityValue.setText(String.valueOf(cities.size()));
            }

            if (dashboardCourseChart != null) {
                dashboardCourseChart.setValues(courseCounts);
            }

            if (dashboardCityChart != null) {
                dashboardCityChart.setValues(cityCounts);
            }

            if (analyticsCourseChart != null) {
                analyticsCourseChart.setValues(courseCounts);
            }

            if (analyticsCityChart != null) {
                analyticsCityChart.setValues(cityCounts);
            }

            if (footerStatus != null) {

                footerStatus.setText(
                    "Showing " + students.size()
                    + " records  •  Database synchronized"
                );
            }

            if (databaseValue != null) {
                databaseValue.setText("ONLINE");
            }

            if (databasePageStatus != null) {
                databasePageStatus.setText(
                    "● DATABASE CONNECTED"
                );
            }

        } catch (SQLException e) {

            if (databaseValue != null) {
                databaseValue.setText("OFFLINE");
            }

            if (footerStatus != null) {
                footerStatus.setText("Unable to load records");
            }

            if (databasePageStatus != null) {
                databasePageStatus.setText(
                    "● CONNECTION FAILED"
                );
            }

            showError(e);
        }
    }

    // =========================================
    // UPDATE STUDENT
    // =========================================

    private void updateStudent() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Select a student from the table first!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);

        int id = Integer.parseInt(
            model.getValueAt(modelRow, 0).toString()
        );

        try {

            Student existing = dao.getStudentById(id);

            if (existing == null) {

                showMessage("Student record not found!");
                loadStudents();
                return;
            }

            Student updated = showStudentForm(
                "Edit Student Details - ID " + id,
                existing
            );

            if (updated != null
                    && dao.updateStudent(id, updated)) {

                showMessage("Student updated successfully!");
                loadStudents();
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // =========================================
    // DELETE STUDENT
    // =========================================

    private void deleteStudent() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Select a student to delete!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);

        int id = Integer.parseInt(
            model.getValueAt(modelRow, 0).toString()
        );

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete Student ID " + id + "?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) return;

        try {

            if (dao.deleteStudent(id)) {

                showMessage("Student deleted successfully!");
                loadStudents();

            } else {

                showMessage("Student record not found!");
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // =========================================
    // CSV EXPORT - EXCEL COMPATIBLE
    // =========================================

    private void exportStudentsCsv() {

        if (table.getRowCount() == 0) {

            showMessage("There are no student records to export!");
            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Export Student Records to CSV");

        chooser.setSelectedFile(
            new File("Student_Records.csv")
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();

        if (!path.toString().toLowerCase().endsWith(".csv")) {

            path = path.resolveSibling(
                path.getFileName().toString() + ".csv"
            );
        }

        // OVERWRITE CONFIRMATION
        if (Files.exists(path)) {

            int overwrite = JOptionPane.showConfirmDialog(
                this,
                "This file already exists. Replace it?",
                "Confirm Overwrite",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // EXPORT CSV
        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)) {

            // UTF-8 BOM for Excel compatibility
            writer.write('\uFEFF');

            // COLUMN HEADINGS
            for (int col = 0; col < model.getColumnCount(); col++) {

                if (col > 0) {
                    writer.write(",");
                }

                writer.write(
                    csvEscape(model.getColumnName(col))
                );
            }

            writer.newLine();

            // EXPORT CURRENTLY VISIBLE ROWS
            for (int row = 0; row < table.getRowCount(); row++) {

                int modelRow = table.convertRowIndexToModel(row);

                for (int col = 0; col < model.getColumnCount(); col++) {

                    if (col > 0) {
                        writer.write(",");
                    }

                    Object value = model.getValueAt(modelRow, col);

                    writer.write(
                        csvEscape(
                            value == null ? "" : value.toString()
                        )
                    );
                }

                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                this,
                "Student records exported successfully!\n"
                    + path.toAbsolutePath(),
                "Export Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

            if (footerStatus != null) {
                footerStatus.setText("CSV exported successfully");
            }

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Export failed: " + e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CSV ESCAPING
    private String csvEscape(String value) {

        String safe = value == null ? "" : value;

        // Protect spreadsheet cells from formula interpretation
        if (!safe.isEmpty()
                && "=@+-".indexOf(safe.charAt(0)) >= 0) {

            safe = "'" + safe;
        }

        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    // =========================================
    // DATABASE CONNECTION TEST
    // =========================================

    private void testDatabaseConnection() {

        try (Connection con = DBConnection.getConnection()) {

            if (con != null) {

                databasePageStatus.setText(
                    "● DATABASE CONNECTED"
                );

                JOptionPane.showMessageDialog(
                    this,
                    "MySQL connection is working!"
                );

            } else {

                databasePageStatus.setText(
                    "● CONNECTION FAILED"
                );
            }

        } catch (SQLException e) {

            showError(e);

            databasePageStatus.setText(
                "● CONNECTION FAILED"
            );
        }
    }

    // =========================================
    // LOGOUT
    // =========================================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Do you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            LoginGUI login = new LoginGUI();
            login.setVisible(true);
            login.ensureAdminAccount();
        }
    }

    // =========================================
    // MESSAGE AND ERROR
    // =========================================

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Student Hub",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Database Error:\n" + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================
    // ROUNDED PANEL
    // =========================================

    private class RoundedPanel extends JPanel {

        private final Color fill;
        private final int radius;

        RoundedPanel(Color fill, int radius) {

            this.fill = fill;
            this.radius = radius;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(fill);

            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), radius, radius
            );

            g2.dispose();
        }
    }

    // =========================================
    // GRADIENT PANEL
    // =========================================

    private class GradientPanel extends JPanel {

        GradientPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            GradientPaint gradient = new GradientPaint(
                0, 0, BLUE,
                getWidth(), getHeight(), PURPLE
            );

            g2.setPaint(gradient);

            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 23, 23
            );

            g2.setColor(new Color(255, 255, 255, 22));

            g2.fillOval(
                getWidth() - 180, -85, 230, 230
            );

            g2.fillOval(
                getWidth() - 100, 65, 110, 110
            );

            g2.dispose();
        }
    }

    // =========================================
    // BAR CHART
    // =========================================

    private class BarChartPanel extends JPanel {

        private Map<String, Integer> values =
            new LinkedHashMap<>();

        private final Color accent;

        BarChartPanel(Color accent) {

            this.accent = accent;
            setOpaque(false);
            setPreferredSize(new Dimension(400, 200));
        }

        void setValues(Map<String, Integer> newValues) {

            values = new LinkedHashMap<>(newValues);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            if (values.isEmpty()) {

                g2.setColor(MUTED);
                g2.drawString(
                    "No analytics data available", 25, 80
                );

                g2.dispose();
                return;
            }

            int left = 38;
            int right = width - 15;
            int top = 28;
            int bottom = height - 32;

            int chartHeight = bottom - top;

            int max = values.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(1);

            int scale = Math.max(max, 1);

            for (int i = 0; i <= 4; i++) {

                int y = bottom - chartHeight * i / 4;

                g2.setColor(new Color(231, 235, 244));
                g2.drawLine(left, y, right, y);
            }

            int count = values.size();
            int available = right - left;
            int slot = Math.max(1, available / count);
            int barWidth = Math.min(45, Math.max(12, slot / 2));

            int index = 0;

            for (Map.Entry<String, Integer> entry : values.entrySet()) {

                int value = entry.getValue();

                int barHeight = (int)
                    (chartHeight * 0.85 * value / scale);

                int x = left + index * slot
                    + (slot - barWidth) / 2;

                int y = bottom - barHeight;

                g2.setColor(accent);

                g2.fillRoundRect(
                    x, y, barWidth, barHeight, 9, 9
                );

                g2.setColor(TEXT);
                g2.setFont(
                    new Font("Segoe UI", Font.BOLD, 10)
                );

                String amount = String.valueOf(value);

                g2.drawString(
                    amount,
                    x + (barWidth -
                    g2.getFontMetrics().stringWidth(amount)) / 2,
                    y - 7
                );

                g2.setColor(MUTED);
                g2.setFont(
                    new Font("Segoe UI", Font.PLAIN, 9)
                );

                String label = entry.getKey();

                if (label.length() > 10) {
                    label = label.substring(0, 9) + "...";
                }

                int labelWidth =
                    g2.getFontMetrics().stringWidth(label);

                g2.drawString(
                    label,
                    x + (barWidth - labelWidth) / 2,
                    bottom + 18
                );

                index++;
            }

            g2.dispose();
        }
    }

    // =========================================
    // DONUT CHART
    // =========================================

    private class DonutChartPanel extends JPanel {

        private Map<String, Integer> values =
            new LinkedHashMap<>();

        private final Color[] palette = {
            BLUE,
            PURPLE,
            new Color(20, 165, 135),
            new Color(235, 155, 55),
            new Color(230, 90, 120),
            new Color(85, 150, 210)
        };

        DonutChartPanel() {

            setOpaque(false);
            setPreferredSize(new Dimension(400, 200));
        }

        void setValues(Map<String, Integer> newValues) {

            values = new LinkedHashMap<>(newValues);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (values.isEmpty()) {

                g2.setColor(MUTED);
                g2.drawString(
                    "No location data available", 30, 80
                );

                g2.dispose();
                return;
            }

            int total = values.values().stream()
                .mapToInt(Integer::intValue)
                .sum();

            if (total <= 0) {
                g2.dispose();
                return;
            }

            int x = 20;
            int y = 23;
            int size = 125;
            int start = 90;
            int index = 0;

            for (Map.Entry<String, Integer> entry
                    : values.entrySet()) {

                int angle = entry.getValue() * 360 / total;

                g2.setColor(
                    palette[index % palette.length]
                );

                g2.setStroke(
                    new BasicStroke(
                        19,
                        BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_ROUND
                    )
                );

                g2.drawArc(
                    x, y, size, size, start, -angle
                );

                start -= angle;
                index++;
            }

            // DONUT CENTER
            g2.setColor(WHITE);
            g2.fillOval(
                x + 35, y + 35, 55, 55
            );

            g2.setColor(TEXT);
            g2.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
            );

            g2.drawString(
                String.valueOf(total), x + 50, y + 69
            );

            // LEGEND
            int legendX = 180;
            int legendY = 43;
            index = 0;

            for (Map.Entry<String, Integer> entry
                    : values.entrySet()) {

                Color color = palette[index % palette.length];

                g2.setColor(color);

                g2.fillRoundRect(
                    legendX, legendY - 9, 10, 10, 4, 4
                );

                g2.setColor(TEXT);
                g2.setFont(
                    new Font("Segoe UI", Font.PLAIN, 10)
                );

                g2.drawString(
                    entry.getKey(), legendX + 17, legendY
                );

                g2.setColor(MUTED);

                g2.drawString(
                    entry.getValue() + " students",
                    legendX + 17, legendY + 15
                );

                legendY += 42;
                index++;

                if (index >= 6) break;
            }

            g2.dispose();
        }
    }
}
