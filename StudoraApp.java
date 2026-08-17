import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Custom Exception Class
class StudoraException extends Exception {
    public StudoraException(String message) {
        super(message);
    }
}

// Item Model Class
class Item {
    private String id;
    private String title;
    private String category;
    private String details;
    private double price;
    private String contact;
    private String date;
    private int durationDays;
    private String posterName;
    private String posterIntake;
    private String posterSec;
    private boolean isSold;

    public Item(String id, String title, String category, String details, double price, String contact, String date, int durationDays, String posterName, String posterIntake, String posterSec) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.details = details;
        this.price = price;
        this.contact = contact;
        this.date = date;
        this.durationDays = durationDays;
        this.posterName = posterName;
        this.posterIntake = posterIntake;
        this.posterSec = posterSec;
        this.isSold = false;
    }

    public String getId()
     { return id; }
    public String getDisplayTitle()
     { return title; }
    public String getCategory()
     { return category; }
    public String getDetails()
     { return details; }
    public double getPrice() 
    { return price; }
    public String getContact() 
    { return contact; }
    public String getDate()
     { return date; }
    public int getDurationDays()
     { return durationDays; }
    public String getPosterDetails() 
    { return posterName + " (Intake: " + posterIntake + ")"; }
    public boolean isSold() 
    { return isSold; }
    public void setSold(boolean sold)
     { isSold = sold; }
}

// Interface for Data Management
interface ItemManager<T> {
    void addItem(T item);
    List<T> getItemsByCategory(String category);
    void markAsSold(String id);
}

// Data Manager Implementation
class DataManager implements ItemManager<Item> {
    private final List<Item> itemList = new ArrayList<>();

    @Override
    public synchronized void addItem(Item item) {
        itemList.add(item);
    }

    @Override
    public synchronized List<Item> getItemsByCategory(String category) {
        List<Item> filtered = new ArrayList<>();
        for (Item item : itemList) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    @Override
    public synchronized void markAsSold(String id) {
        for (Item item : itemList) {
            if (item.getId().equals(id)) {
                item.setSold(true);
                break;
            }
        }
    }
}

// Main Application Class
public class StudoraApp {
    private static final ItemManager<Item> itemManager = new DataManager();
    private static String currentRole = "Student";
    private static String currentUserEmail = "";
    
    // Logged in Student Details
    private static String currentStudentName = "";
    private static String currentStudentIntake = "";
    private static String currentStudentSec = "";

    // Global Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudoraApp::showRoleSelectionWindow);
    }

    // Custom Panel with Single Background Image Support
    static class GradientPanel extends JPanel {
        private Color color1, color2;
        private Image backgroundImage;

        public GradientPanel(Color c1, Color c2) {
            this.color1 = c1;
            this.color2 = c2;
            try {
                // Single local image file "bg.jpg"
                this.backgroundImage = new ImageIcon("bg.jpg").getImage();
            } catch (Exception e) {
                this.backgroundImage = null;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (backgroundImage != null && backgroundImage.getWidth(null) > 0) {
                // Draw Background Image
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                // Dark Overlay for Better Text Visibility
                g2d.setColor(new Color(0, 0, 0, 160));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            } else {
                // Gradient Fallback if image isn't found
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    // ==========================================
    // 1. ROLE SELECTION WINDOW
    // ==========================================
    private static void showRoleSelectionWindow() {
        JFrame roleFrame = new JFrame("Studora Portal");
        roleFrame.setSize(550, 420);
        roleFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        roleFrame.setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel(new Color(15, 23, 42), new Color(30, 58, 138));
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel("STUDORA PORTAL", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel("Smart Campus Utility & Marketplace System", JLabel.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(new Color(226, 232, 240));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setOpaque(false);
        headerPanel.add(titleLabel);
        headerPanel.add(subLabel);

        JPanel btnContainer = new JPanel(new GridBagLayout());
        btnContainer.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;

        Dimension btnSize = new Dimension(280, 50);

        JButton adminBtn = new JButton("Admin Login");
        adminBtn.setFont(TITLE_FONT);
        adminBtn.setPreferredSize(btnSize);
        adminBtn.setBackground(new Color(30, 41, 59));
        adminBtn.setForeground(Color.WHITE);
        adminBtn.setFocusPainted(false);
        adminBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton studentBtn = new JButton("Student Verification");
        studentBtn.setFont(TITLE_FONT);
        studentBtn.setPreferredSize(btnSize);
        studentBtn.setBackground(new Color(16, 185, 129));
        studentBtn.setForeground(Color.WHITE);
        studentBtn.setFocusPainted(false);
        studentBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        gbc.gridy = 0;
        btnContainer.add(adminBtn, gbc);
        gbc.gridy = 1;
        btnContainer.add(studentBtn, gbc);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(btnContainer, BorderLayout.CENTER);

        roleFrame.add(mainPanel);
        roleFrame.setVisible(true);

        adminBtn.addActionListener(e -> { roleFrame.dispose(); showAdminLoginWindow(); });
        studentBtn.addActionListener(e -> { roleFrame.dispose(); showStudentVerificationWindow(); });
    }

    // ==========================================
    // 2. ADMIN LOGIN PAGE
    // ==========================================
    private static void showAdminLoginWindow() {
        JFrame adminFrame = new JFrame("Admin Login");
        adminFrame.setSize(450, 350);
        adminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminFrame.setLocationRelativeTo(null);

        GradientPanel panel = new GradientPanel(new Color(30, 41, 59), new Color(15, 23, 42));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("ADMIN ACCESS", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JTextField usernameField = new JTextField(15);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(SUBTITLE_FONT);
        loginBtn.setBackground(new Color(37, 99, 235));
        loginBtn.setForeground(Color.WHITE);

        JButton backBtn = new JButton("Back");
        backBtn.setFont(SUBTITLE_FONT);
        backBtn.addActionListener(e -> { adminFrame.dispose(); showRoleSelectionWindow(); });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        JLabel userLbl = new JLabel("Username:"); userLbl.setForeground(Color.WHITE); userLbl.setFont(SUBTITLE_FONT);
        JLabel passLbl = new JLabel("Password:"); passLbl.setForeground(Color.WHITE); passLbl.setFont(SUBTITLE_FONT);

        gbc.gridwidth = 1; gbc.gridy = 1; panel.add(userLbl, gbc);
        gbc.gridx = 1; panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(passLbl, gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        JPanel btnBox = new JPanel(new FlowLayout());
        btnBox.setOpaque(false);
        btnBox.add(loginBtn); btnBox.add(backBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(btnBox, gbc);

        adminFrame.add(panel);
        adminFrame.setVisible(true);

        loginBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword()).trim();

            if (user.equals("maybin") && pass.equals("5663")) {
                currentRole = "Admin";
                currentUserEmail = "admin@studora.edu";
                currentStudentName = "System Admin";
                currentStudentIntake = "N/A";
                currentStudentSec = "N/A";
                adminFrame.dispose();
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(adminFrame, "Invalid Admin Credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // ==========================================
    // 3. STUDENT VERIFICATION PAGE
    // ==========================================
    private static void showStudentVerificationWindow() {
        JFrame loginFrame = new JFrame("Student Verification");
        loginFrame.setSize(480, 380);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);

        GradientPanel panel = new GradientPanel(new Color(13, 148, 136), new Color(15, 23, 42));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("STUDENT VERIFICATION", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JTextField emailField = new JTextField(16); emailField.setFont(TEXT_FONT);
        JTextField idField = new JTextField(16); idField.setFont(TEXT_FONT);
        JTextField intakeField = new JTextField(16); intakeField.setFont(TEXT_FONT);

        JButton verifyBtn = new JButton("Verify & Continue");
        verifyBtn.setFont(SUBTITLE_FONT);
        verifyBtn.setBackground(new Color(16, 185, 129));
        verifyBtn.setForeground(Color.WHITE);

        JButton backBtn = new JButton("Back");
        backBtn.setFont(SUBTITLE_FONT);
        backBtn.addActionListener(e -> { loginFrame.dispose(); showRoleSelectionWindow(); });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; panel.add(titleLabel, gbc);

        String[] labels = {"Edu Email:", "Student ID:", "Intake:"};
        JTextField[] fields = {emailField, idField, intakeField};

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(SUBTITLE_FONT);
            lbl.setForeground(Color.WHITE);
            gbc.gridwidth = 1; gbc.gridy = i + 1; gbc.gridx = 0;
            panel.add(lbl, gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        JPanel btnBox = new JPanel(new FlowLayout());
        btnBox.setOpaque(false);
        btnBox.add(verifyBtn); btnBox.add(backBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnBox, gbc);

        loginFrame.add(panel);
        loginFrame.setVisible(true);

        verifyBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String studentId = idField.getText().trim();
            String intake = intakeField.getText().trim();

            try {
                if (email.isEmpty() || studentId.isEmpty() || intake.isEmpty()) {
                    throw new StudoraException("All fields are required!");
                }
                if (!email.contains("@") || !email.contains(".edu")) {
                    throw new StudoraException("Enter a valid email containing .edu!");
                }

                saveStudentToFile(email, studentId, intake);
                currentRole = "Student";
                currentUserEmail = email;
                currentStudentName = "ID: " + studentId;
                currentStudentIntake = intake;
                currentStudentSec = "N/A";

                loginFrame.dispose();
                showDashboard();

            } catch (StudoraException ex) {
                JOptionPane.showMessageDialog(loginFrame, ex.getMessage(), "Verification Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void saveStudentToFile(String email, String studentId, String intake) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("registered_students.txt", true))) {
            writer.println("Email: " + email + " | ID: " + studentId + " | Intake: " + intake + " | Date: " + java.time.LocalDateTime.now());
        } catch (IOException e) {
            System.err.println("Error saving student data: " + e.getMessage());
        }
    }

    // ==========================================
    // 4. VIBRANT GRADIENT DASHBOARD
    // ==========================================
    private static void showDashboard() {
        JFrame dashboard = new JFrame("Studora - Utility Dashboard");
        dashboard.setSize(980, 680);
        dashboard.setExtendedState(JFrame.MAXIMIZED_BOTH);
        dashboard.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        dashboard.setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel(new Color(15, 23, 42), new Color(88, 28, 135));
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("STUDORA UTILITY PORTAL", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(250, 204, 21));

        JLabel userLabel = new JLabel("Logged in: " + currentStudentName + " | Intake: " + currentStudentIntake, JLabel.CENTER);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel);
        headerPanel.add(userLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(4, 2, 20, 20));
        gridPanel.setOpaque(false);

        gridPanel.add(createPopUpCard("Book Marketplace", "Buy & Sell Campus Textbooks", new Color(37, 99, 235), e -> openCategoryWindow("Book Marketplace", true, false, new Color(37, 99, 235))));
        gridPanel.add(createPopUpCard("Notes Marketplace", "Share Lecture Notes & Guides", new Color(147, 51, 234), e -> openCategoryWindow("Notes Marketplace", true, false, new Color(147, 51, 234))));
        gridPanel.add(createPopUpCard("Exchange System", "Swap Study Materials Easily", new Color(217, 119, 6), e -> openCategoryWindow("Exchange System", false, false, new Color(217, 119, 6))));
        gridPanel.add(createPopUpCard("Rent System", "Rent Equipment & Gadgets", new Color(5, 150, 105), e -> openCategoryWindow("Rent System", true, true, new Color(5, 150, 105))));
        gridPanel.add(createPopUpCard("Student Services", "Tutoring & Freelance Services", new Color(13, 148, 136), e -> openCategoryWindow("Student Services", true, false, new Color(13, 148, 136))));
        gridPanel.add(createPopUpCard("Notice Board", "Official Notices & Announcements", new Color(202, 138, 4), e -> openCategoryWindow("Notice Board", false, false, new Color(202, 138, 4))));
        gridPanel.add(createPopUpCard("Lost & Found", "Report & Reclaim Lost Belongings", new Color(225, 29, 72), e -> openCategoryWindow("Lost & Found", false, false, new Color(225, 29, 72))));

        gridPanel.add(createPopUpCard("Switch Account", "Log out & Return to Portal", new Color(71, 85, 105), e -> {
            dashboard.dispose();
            showRoleSelectionWindow();
        }));

        mainPanel.add(gridPanel, BorderLayout.CENTER);
        dashboard.add(mainPanel);
        dashboard.setVisible(true);
    }

    private static JPanel createPopUpCard(String title, String subtitle, Color bgColor, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 210));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 6, 0, bgColor.darker()),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel titleLbl = new JLabel(title, JLabel.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(Color.WHITE);

        JLabel subLbl = new JLabel(subtitle, JLabel.CENTER);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLbl.setForeground(new Color(240, 240, 240));

        card.add(titleLbl, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { card.setBackground(bgColor); }
            @Override
            public void mouseExited(MouseEvent e) { card.setBackground(new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 210)); }
            @Override
            public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
        });

        return card;
    }

    // ==========================================
    // 5. COLORFUL ALL-PAGES FEATURE WINDOW
    // ==========================================
    private static void openCategoryWindow(String categoryName, boolean showPrice, boolean isRent, Color themeColor) {
        JDialog window = new JDialog((Frame) null, categoryName, true);
        window.setSize(820, 580);
        window.setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel(new Color(15, 23, 42), themeColor.darker().darker());
        mainPanel.setLayout(new BorderLayout(10, 10));

        GradientPanel headerBanner = new GradientPanel(themeColor, themeColor.darker());
        headerBanner.setPreferredSize(new Dimension(820, 50));
        
        JLabel headerTitle = new JLabel(categoryName.toUpperCase(), JLabel.CENTER);
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerTitle.setForeground(Color.WHITE);
        headerBanner.add(headerTitle);

        String[] columnNames;
        if (isRent) {
            columnNames = new String[]{"ID", "Title / Item", "Details", "Price (TK)", "Rent Duration", "Contact Info", "Posted By", "Status", "Date"};
        } else if (showPrice) {
            columnNames = new String[]{"ID", "Title / Item", "Details", "Price (TK)", "Contact Info", "Posted By", "Status", "Date"};
        } else {
            columnNames = new String[]{"ID", "Title / Item", "Details", "Contact Info", "Posted By", "Status", "Date"};
        }

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(30, 41, 59, 220));
        table.setSelectionBackground(themeColor);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(51, 65, 85));

        table.getTableHeader().setFont(SUBTITLE_FONT);
        table.getTableHeader().setBackground(themeColor);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setOpaque(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setBackground(new Color(30, 41, 59, 210));
        centerRenderer.setForeground(Color.WHITE);
        table.setDefaultRenderer(Object.class, centerRenderer);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(30, 41, 59, 210));
        scrollPane.setBorder(BorderFactory.createLineBorder(themeColor, 1));

        JLabel statusLabel = new JLabel("Status: Fetching items...", JLabel.CENTER);
        statusLabel.setFont(SUBTITLE_FONT);
        statusLabel.setForeground(new Color(250, 204, 21));

        loadTableData(categoryName, tableModel, statusLabel, showPrice, isRent);

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setOpaque(false);

        boolean canPost = true;
        if (categoryName.equals("Notice Board") && !currentRole.equals("Admin")) {
            canPost = false;
        }

        if (canPost) {
            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 8));
            formPanel.setOpaque(false);
            
            TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(themeColor, 2, true),
                " Add New Entry ", 
                TitledBorder.LEFT, TitledBorder.TOP, SUBTITLE_FONT, Color.WHITE
            );
            formPanel.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(8, 12, 8, 12)));

            JTextField titleField = createStyledTextField();
            JTextField descField = createStyledTextField();
            JTextField priceField = createStyledTextField();
            JTextField durationField = createStyledTextField();
            JTextField contactField = createStyledTextField();

            formPanel.add(createFormLabel("Title / Item Name:"));
            formPanel.add(titleField);
            formPanel.add(createFormLabel("Description / Details:"));
            formPanel.add(descField);

            if (showPrice) {
                formPanel.add(createFormLabel("Price (TK):"));
                formPanel.add(priceField);
            }

            if (isRent) {
                formPanel.add(createFormLabel("Rent Duration (Days):"));
                formPanel.add(durationField);
            }

            formPanel.add(createFormLabel("Contact Info:"));
            formPanel.add(contactField);

            JButton postBtn = new JButton("Submit Post");
            postBtn.setBackground(themeColor);
            postBtn.setForeground(Color.WHITE);
            postBtn.setFont(SUBTITLE_FONT);

            JButton markSoldBtn = new JButton("Mark Selected as Sold / Claimed");
            markSoldBtn.setBackground(new Color(220, 38, 38));
            markSoldBtn.setForeground(Color.WHITE);
            markSoldBtn.setFont(SUBTITLE_FONT);

            JButton closeBtn = new JButton("Back to Dashboard");
            closeBtn.setBackground(new Color(71, 85, 105));
            closeBtn.setForeground(Color.WHITE);
            closeBtn.setFont(SUBTITLE_FONT);
            closeBtn.addActionListener(e -> window.dispose());

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            btnPanel.setOpaque(false);
            btnPanel.add(postBtn);
            btnPanel.add(markSoldBtn);
            btnPanel.add(closeBtn);

            bottomContainer.add(formPanel, BorderLayout.CENTER);
            bottomContainer.add(btnPanel, BorderLayout.SOUTH);

            markSoldBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(window, "Please select an item from the table first!", "Select Item", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String itemId = tableModel.getValueAt(selectedRow, 0).toString();
                itemManager.markAsSold(itemId);
                JOptionPane.showMessageDialog(window, "Item status updated to Sold / Claimed!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTableData(categoryName, tableModel, statusLabel, showPrice, isRent);
            });

            postBtn.addActionListener(e -> {
                try {
                    String title = titleField.getText().trim();
                    String desc = descField.getText().trim();
                    String contact = contactField.getText().trim();
                    double price = 0;
                    int duration = 0;
                    String todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                    if (title.isEmpty() || desc.isEmpty() || contact.isEmpty()) {
                        throw new StudoraException("Title, Details, and Contact Info are required!");
                    }

                    if (showPrice) {
                        if (priceField.getText().trim().isEmpty()) throw new StudoraException("Price is required!");
                        try { price = Double.parseDouble(priceField.getText().trim()); } 
                        catch (NumberFormatException ex) { throw new StudoraException("Price must be a valid number!"); }
                    }

                    if (isRent) {
                        if (durationField.getText().trim().isEmpty()) throw new StudoraException("Duration is required!");
                        try { duration = Integer.parseInt(durationField.getText().trim()); } 
                        catch (NumberFormatException ex) { throw new StudoraException("Duration must be a number!"); }
                    }

                    Item item = new Item(
                        UUID.randomUUID().toString(), title, categoryName, desc, price, contact, todayDate, duration,
                        currentStudentName, currentStudentIntake, currentStudentSec
                    );
                    itemManager.addItem(item);

                    JOptionPane.showMessageDialog(window, "Posted Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                    titleField.setText(""); descField.setText(""); priceField.setText(""); durationField.setText(""); contactField.setText("");
                    loadTableData(categoryName, tableModel, statusLabel, showPrice, isRent);

                } catch (StudoraException ex) {
                    JOptionPane.showMessageDialog(window, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            });

        } else {
            JLabel noticeInfo = new JLabel("Only Admin can post announcements on Notice Board.", JLabel.CENTER);
            noticeInfo.setFont(SUBTITLE_FONT);
            noticeInfo.setForeground(new Color(248, 113, 113));

            JButton closeBtn = new JButton("Back to Dashboard");
            closeBtn.setFont(SUBTITLE_FONT);
            closeBtn.setBackground(new Color(71, 85, 105));
            closeBtn.setForeground(Color.WHITE);
            closeBtn.addActionListener(e -> window.dispose());

            JPanel btnPanel = new JPanel(new FlowLayout());
            btnPanel.setOpaque(false);
            btnPanel.add(closeBtn);

            bottomContainer.add(noticeInfo, BorderLayout.CENTER);
            bottomContainer.add(btnPanel, BorderLayout.SOUTH);
        }

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        contentPanel.add(statusLabel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(bottomContainer, BorderLayout.SOUTH);

        mainPanel.add(headerBanner, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        window.add(mainPanel);
        window.setVisible(true);
    }

    private static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(TEXT_FONT);
        field.setBackground(new Color(30, 41, 59, 200));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        return field;
    }

    private static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE_FONT);
        label.setForeground(Color.WHITE);
        return label;
    }

    private static void loadTableData(String category, DefaultTableModel model, JLabel statusLabel, boolean showPrice, boolean isRent) {
        statusLabel.setText("Status: Fetching items...");

        SwingWorker<List<Item>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Item> doInBackground() throws Exception {
                Thread.sleep(120);
                return itemManager.getItemsByCategory(category);
            }

            @Override
            protected void done() {
                try {
                    List<Item> items = get();
                    model.setRowCount(0);
                    
                    for (Item item : items) {
                        String statusStr = item.isSold() ? "SOLD" : "AVAILABLE";
                        if (isRent) {
                            model.addRow(new Object[]{item.getId(), item.getDisplayTitle(), item.getDetails(), "TK " + item.getPrice(), item.getDurationDays() + " Days", item.getContact(), item.getPosterDetails(), statusStr, item.getDate()});
                        } else if (showPrice) {
                            model.addRow(new Object[]{item.getId(), item.getDisplayTitle(), item.getDetails(), "TK " + item.getPrice(), item.getContact(), item.getPosterDetails(), statusStr, item.getDate()});
                        } else {
                            model.addRow(new Object[]{item.getId(), item.getDisplayTitle(), item.getDetails(), item.getContact(), item.getPosterDetails(), statusStr, item.getDate()});
                        }
                    }
                    statusLabel.setText("Status: Loaded (" + items.size() + " active posts)");
                } catch (Exception e) {
                    statusLabel.setText("Status: Error loading data");
                }
            }
        };

        worker.execute();
    }
}