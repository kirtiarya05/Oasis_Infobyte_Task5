import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

/**
 * Task 5: Digital Library Management System
 * A feature-rich, digitized library automation tool for the Oasis Infobyte Internship.
 */
public class DigitalLibraryManagement extends JFrame {
    // --- UI Constants ---
    private static final Color PRIMARY_COLOR = new Color(63, 81, 181);   // Elegant Indigo
    private static final Color SECONDARY_COLOR = new Color(255, 64, 129); // Accent Pink
    private static final Color BG_COLOR = new Color(245, 245, 250);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_PLAIN = new Font("Segoe UI", Font.PLAIN, 13);

    // --- Data Persistence ---
    private static final String DATA_FILE = "library_data.dat";
    private Map<String, Book> books = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    private String currentUserRole = "";
    private String currentUserID = "";

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public DigitalLibraryManagement() {
        loadData();
        if (members.isEmpty()) {
            // Seed initial data
            members.put("admin", new Member("admin", "Administrator", "admin@library.com", "admin123", "Admin"));
            members.put("user1", new Member("user1", "Kirti Arya", "user@test.com", "pass123", "User"));
            
            books.put("B001", new Book("B001", "Java Programming", "James Gosling", "Technology"));
            books.put("B002", new Book("B002", "Clean Code", "Robert Martin", "Software"));
            books.put("B003", new Book("B003", "The Alchemist", "Paulo Coelho", "Fiction"));
        }

        setTitle("NexLib - Digital Library Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(new LoginScreen(), "Login");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { saveData(); }
        });
    }

    // --- UI Logic Helpers ---

    private void showDashboard(String role, String id) {
        this.currentUserRole = role;
        this.currentUserID = id;
        if (role.equals("Admin")) {
            mainPanel.add(new AdminDashboard(), "AdminDashboard");
            cardLayout.show(mainPanel, "AdminDashboard");
        } else {
            mainPanel.add(new UserDashboard(), "UserDashboard");
            cardLayout.show(mainPanel, "UserDashboard");
        }
    }

    // --- Screens ---

    class LoginScreen extends JPanel {
        public LoginScreen() {
            setLayout(new GridBagLayout());
            setBackground(BG_COLOR);

            JPanel card = new JPanel(new GridBagLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
            ));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("L I B R A R Y", SwingConstants.CENTER);
            title.setFont(FONT_HEADER);
            title.setForeground(PRIMARY_COLOR);
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            card.add(title, gbc);

            JLabel subTitle = new JLabel("Digital Management System", SwingConstants.CENTER);
            subTitle.setFont(FONT_PLAIN);
            gbc.gridy = 1;
            card.add(subTitle, gbc);

            gbc.gridwidth = 1; gbc.gridy = 2; gbc.insets = new Insets(30, 10, 5, 10);
            card.add(new JLabel("Username:"), gbc);
            JTextField userField = new JTextField(15);
            gbc.gridx = 1; card.add(userField, gbc);

            gbc.gridx = 0; gbc.gridy = 3; gbc.insets = new Insets(5, 10, 20, 10);
            card.add(new JLabel("Password:"), gbc);
            JPasswordField passField = new JPasswordField(15);
            gbc.gridx = 1; card.add(passField, gbc);

            JButton loginBtn = new JButton("LOGIN");
            loginBtn.setBackground(PRIMARY_COLOR);
            loginBtn.setForeground(Color.WHITE);
            loginBtn.setFocusPainted(false);
            loginBtn.setFont(FONT_BOLD);
            gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
            card.add(loginBtn, gbc);

            add(card);

            loginBtn.addActionListener(e -> {
                String id = userField.getText();
                String pass = new String(passField.getPassword());
                if (members.containsKey(id) && members.get(id).password.equals(pass)) {
                    showDashboard(members.get(id).role, id);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials", "Auth Error", JOptionPane.ERROR_MESSAGE);
                }
            });
        }
    }

    // --- Admin Dashboard ---
    class AdminDashboard extends JPanel {
        private JTable bookTable;
        private DefaultTableModel tableModel;

        public AdminDashboard() {
            setLayout(new BorderLayout());
            setBackground(BG_COLOR);

            // Header
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(PRIMARY_COLOR);
            header.setPreferredSize(new Dimension(0, 70));
            header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            
            JLabel lblTitle = new JLabel("Admin Panel - Inventory Control");
            lblTitle.setFont(FONT_BOLD);
            lblTitle.setForeground(Color.WHITE);
            header.add(lblTitle, BorderLayout.WEST);

            JButton logout = new JButton("Log Out");
            logout.addActionListener(e -> cardLayout.show(mainPanel, "Login"));
            header.add(logout, BorderLayout.EAST);
            add(header, BorderLayout.NORTH);

            // Content
            JPanel content = new JPanel(new BorderLayout(20, 20));
            content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            content.setOpaque(false);

            // Book Table
            String[] cols = {"Book ID", "Title", "Author", "Category", "Status", "Due Date"};
            tableModel = new DefaultTableModel(cols, 0);
            bookTable = new JTable(tableModel);
            refreshTable();
            content.add(new JScrollPane(bookTable), BorderLayout.CENTER);

            // Controls
            JPanel sidePanel = new JPanel();
            sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
            sidePanel.setPreferredSize(new Dimension(250, 0));
            sidePanel.setOpaque(false);

            String[] btnLabels = {"Add New Book", "Modify Details", "Delete Book", "View Reports", "Add Member"};
            for (String label : btnLabels) {
                JButton btn = new JButton(label);
                btn.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
                btn.setAlignmentX(Component.CENTER_ALIGNMENT);
                sidePanel.add(btn);
                sidePanel.add(Box.createVerticalStrut(10));
                
                btn.addActionListener(e -> handleAdminAction(label));
            }

            content.add(sidePanel, BorderLayout.EAST);
            add(content, BorderLayout.CENTER);
        }

        private void refreshTable() {
            tableModel.setRowCount(0);
            for (Book b : books.values()) {
                tableModel.addRow(new Object[]{b.id, b.title, b.author, b.category, b.status, 
                    (b.dueDate != null ? b.dueDate : "N/A")});
            }
        }

        private void handleAdminAction(String action) {
            switch (action) {
                case "Add New Book":
                    JTextField idF = new JTextField();
                    JTextField tiF = new JTextField();
                    JTextField auF = new JTextField();
                    JTextField caF = new JTextField();
                    Object[] msg = {"ID:", idF, "Title:", tiF, "Author:", auF, "Category:", caF};
                    if (JOptionPane.showConfirmDialog(null, msg, "Add Book", JOptionPane.OK_CANCEL_OPTION) == 0) {
                        books.put(idF.getText(), new Book(idF.getText(), tiF.getText(), auF.getText(), caF.getText()));
                        refreshTable();
                        saveData();
                    }
                    break;
                case "Delete Book":
                    int row = bookTable.getSelectedRow();
                    if (row != -1) {
                        String id = (String) tableModel.getValueAt(row, 0);
                        books.remove(id);
                        refreshTable();
                        saveData();
                    } else {
                        JOptionPane.showMessageDialog(this, "Select a book first.");
                    }
                    break;
                case "View Reports":
                    long issued = books.values().stream().filter(b -> b.status.equals("Issued")).count();
                    JOptionPane.showMessageDialog(this, "Library Statistics:\nTotal Books: " + books.size() + 
                        "\nBooks Issued: " + issued + "\nActive Members: " + members.size());
                    break;
            }
        }
    }

    // --- User Dashboard ---
    class UserDashboard extends JPanel {
        private JTable userTable;
        private DefaultTableModel userModel;

        public UserDashboard() {
            setLayout(new BorderLayout());
            setBackground(BG_COLOR);

            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(new Color(0, 150, 136));
            header.setPreferredSize(new Dimension(0, 60));
            header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            
            JLabel lbl = new JLabel("Welcome, " + members.get(currentUserID).name);
            lbl.setFont(FONT_BOLD);
            lbl.setForeground(Color.WHITE);
            header.add(lbl, BorderLayout.WEST);

            JButton logout = new JButton("Logout");
            logout.addActionListener(e -> cardLayout.show(mainPanel, "Login"));
            header.add(logout, BorderLayout.EAST);
            add(header, BorderLayout.NORTH);

            JPanel main = new JPanel(new BorderLayout(20, 20));
            main.setOpaque(false);
            main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Search Bar
            JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            searchBar.setOpaque(false);
            searchBar.add(new JLabel("Search Title: "));
            JTextField searchField = new JTextField(20);
            searchBar.add(searchField);
            JButton sBtn = new JButton("\uD83D\uDD0D Search");
            searchBar.add(sBtn);
            main.add(searchBar, BorderLayout.NORTH);

            // Table
            String[] cols = {"ID", "Title", "Author", "Category", "Status"};
            userModel = new DefaultTableModel(cols, 0);
            userTable = new JTable(userModel);
            refreshUserTable("");
            main.add(new JScrollPane(userTable), BorderLayout.CENTER);

            // Buttons
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btns.setOpaque(false);
            JButton issue = new JButton("Issue Selected Book");
            JButton returnBtn = new JButton("Return Book");
            JButton query = new JButton("Send Query (\u2709)");
            btns.add(issue); btns.add(returnBtn); btns.add(query);
            main.add(btns, BorderLayout.SOUTH);
            
            add(main, BorderLayout.CENTER);

            // Logic
            sBtn.addActionListener(e -> refreshUserTable(searchField.getText()));
            issue.addActionListener(e -> handleIssue());
            returnBtn.addActionListener(e -> handleReturn());
            query.addActionListener(e -> JOptionPane.showMessageDialog(this, "Query sent to Librarian successfully!"));
        }

        private void refreshUserTable(String filter) {
            userModel.setRowCount(0);
            for (Book b : books.values()) {
                if (filter.isEmpty() || b.title.toLowerCase().contains(filter.toLowerCase())) {
                    userModel.addRow(new Object[]{b.id, b.title, b.author, b.category, b.status});
                }
            }
        }

        private void handleIssue() {
            int row = userTable.getSelectedRow();
            if (row != -1) {
                String id = (String) userModel.getValueAt(row, 0);
                Book b = books.get(id);
                if (b.status.equals("Available")) {
                    b.status = "Issued";
                    b.issuedTo = currentUserID;
                    b.dueDate = LocalDate.now().plusDays(14);
                    JOptionPane.showMessageDialog(this, "Book Issued! Please return by " + b.dueDate);
                    refreshUserTable("");
                    saveData();
                } else {
                    JOptionPane.showMessageDialog(this, "Book is already issued.");
                }
            }
        }

        private void handleReturn() {
            String id = JOptionPane.showInputDialog("Enter Book ID to return:");
            if (id != null && books.containsKey(id)) {
                Book b = books.get(id);
                if (b.status.equals("Issued") && b.issuedTo.equals(currentUserID)) {
                    long daysLate = ChronoUnit.DAYS.between(b.dueDate, LocalDate.now());
                    if (daysLate > 0) {
                        JOptionPane.showMessageDialog(this, "Book is overdue. Fine generated: \u20B9" + (daysLate * 5));
                    }
                    b.status = "Available";
                    b.issuedTo = null;
                    b.dueDate = null;
                    JOptionPane.showMessageDialog(this, "Book returned successfully.");
                    refreshUserTable("");
                    saveData();
                } else {
                    JOptionPane.showMessageDialog(this, "You haven't issued this book.");
                }
            }
        }
    }

    // --- Domain Models ---
    static class Book implements Serializable {
        String id, title, author, category, status, issuedTo;
        LocalDate dueDate;

        Book(String id, String title, String author, String category) {
            this.id = id; this.title = title; this.author = author; this.category = category;
            this.status = "Available";
        }
    }

    static class Member implements Serializable {
        String id, name, email, password, role;

        Member(String id, String name, String email, String password, String role) {
            this.id = id; this.name = name; this.email = email; this.password = password; this.role = role;
        }
    }

    // --- Persistence ---
    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(books);
            oos.writeObject(members);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                books = (Map<String, Book>) ois.readObject();
                members = (Map<String, Member>) ois.readObject();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new DigitalLibraryManagement().setVisible(true));
    }
}
