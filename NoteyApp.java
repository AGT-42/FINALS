import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class NoteyApp extends JFrame {

    //connect to database
private static final String APP_TITLE = "Notey";
private static final String DB_URL = "jdbc:mysql://localhost:3306/notepad_db";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
private String currentUser = null;

    //colour palette

private final Color BG      = new Color(235, 233, 229);
private final Color PANEL   = new Color(224, 221, 216);
private final Color PANEL_2 = new Color(213, 209, 203);
private final Color CARD    = new Color(245, 243, 240);
private final Color TEXT    = new Color(55,  52,  48);
private final Color SUBTEXT = new Color(130, 125, 118);
private final Color ACCENT  = new Color(180, 120,  80);
private final Color RED     = new Color(190,  80,  70);
private final Color GREEN   = new Color( 90, 155, 100);
private final Color BORDER  = new Color(200, 196, 190);

    //assets

private JPanel notesContainer;
private JTextField searchField;
private JButton sortButton;
private JLabel statusLabel;
private boolean sortAscending = false;
private List<Note> allNotes = new ArrayList<>();

static class ShareEntry {
    int id;
    String username;
    String permission;

    ShareEntry(int id, String username, String permission) {
        this.id = id;
        this.username = username;
        this.permission = permission;
    }

    @Override
    public String toString() {
        return username + " (" + permission + ")";
    }
}

static class Note {
    int id;
    String title, content, owner;
    Timestamp lastUpdated;
    List<ShareEntry> sharedWith = new ArrayList<>();

    Note(int id, String title, String content, String owner, Timestamp lastUpdated) {
        this.id = id; this.title = title; this.content = content;
        this.owner = owner; this.lastUpdated = lastUpdated;
    }
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        new NoteyApp().setVisible(true);
    });
}

public NoteyApp() {
    setTitle(APP_TITLE);
    setSize(900, 650);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    showLoginScreen();
}

    // login screen 

private void showLoginScreen() {
    getContentPane().removeAll();
    setLayout(new BorderLayout());

    JPanel wrapper = new JPanel(new GridBagLayout());
    wrapper.setBackground(BG);

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(CARD);
    card.setBorder(new CompoundBorder(
        new LineBorder(BORDER, 1, true),
        new EmptyBorder(32, 40, 32, 40)
    ));
    card.setMaximumSize(new Dimension(360, 420));

    JLabel logo = new JLabel("notey");
    logo.setFont(new Font("SansSerif", Font.BOLD, 36));
    logo.setForeground(ACCENT);
    logo.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel sub = new JLabel("your personal notes, simplified.");
    sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
    sub.setForeground(SUBTEXT);
    sub.setAlignmentX(Component.CENTER_ALIGNMENT);

    JTextField userField = new JTextField();
    styleTextField(userField);
    userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JPasswordField passField = new JPasswordField();
    styleTextField(passField);
    passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JLabel errorLabel = new JLabel(" ");
    errorLabel.setForeground(RED);
    errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
    errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JButton loginBtn = createButton("Log In", ACCENT, Color.WHITE);
    loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JButton registerBtn = createButton("Register", PANEL_2, TEXT);
    registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    Runnable doLogin = () -> {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }
        if (authenticateUser(user, pass)) {
            currentUser = user;
            showMainScreen();
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    };

    loginBtn.addActionListener(e -> doLogin.run());
    passField.addActionListener(e -> doLogin.run());
    registerBtn.addActionListener(e -> showRegisterScreen());

    card.add(logo);
    card.add(Box.createVerticalStrut(4));
    card.add(sub);
    card.add(Box.createVerticalStrut(28));
    card.add(sectionLabel("Username"));
    card.add(Box.createVerticalStrut(6));
    card.add(userField);
    card.add(Box.createVerticalStrut(14));
    card.add(sectionLabel("Password"));
    card.add(Box.createVerticalStrut(6));
    card.add(passField);
    card.add(Box.createVerticalStrut(8));
    card.add(errorLabel);
    card.add(Box.createVerticalStrut(12));
    card.add(loginBtn);
    card.add(Box.createVerticalStrut(8));
    card.add(registerBtn);

    wrapper.add(card);
    add(wrapper, BorderLayout.CENTER);
    revalidate();
    repaint();
}

    //register screen

private void showRegisterScreen() {
    getContentPane().removeAll();
    setLayout(new BorderLayout());

    JPanel wrapper = new JPanel(new GridBagLayout());
    wrapper.setBackground(BG);

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(CARD);
    card.setBorder(new CompoundBorder(
        new LineBorder(BORDER, 1, true),
        new EmptyBorder(32, 40, 32, 40)
    ));
    card.setMaximumSize(new Dimension(360, 480));

    JLabel logo = new JLabel("notey");
    logo.setFont(new Font("SansSerif", Font.BOLD, 36));
    logo.setForeground(ACCENT);
    logo.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel sub = new JLabel("create a new account");
    sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
    sub.setForeground(SUBTEXT);
    sub.setAlignmentX(Component.CENTER_ALIGNMENT);

    JTextField userField = new JTextField();
    styleTextField(userField);
    userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JPasswordField passField = new JPasswordField();
    styleTextField(passField);
    passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JPasswordField confirmField = new JPasswordField();
    styleTextField(confirmField);
    confirmField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JLabel errorLabel = new JLabel(" ");
    errorLabel.setForeground(RED);
    errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
    errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JButton registerBtn = createButton("Create Account", GREEN, Color.WHITE);
    registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JButton backBtn = createButton("Back to Login", PANEL_2, TEXT);
    backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
    backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    registerBtn.addActionListener(e -> {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword()).trim();
        String confirm = new String(confirmField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Username and password are required.");
            return;
        }
        if (user.length() < 3) {
            errorLabel.setText("Username must be at least 3 characters.");
            return;
        }
        if (pass.length() < 4) {
            errorLabel.setText("Passcode must be at least 4 characters.");
            return;
        }
        if (!pass.equals(confirm)) {
            errorLabel.setText("Passwords don't match.");
            return;
        }
        if (registerUser(user, pass)) {
            JOptionPane.showMessageDialog(this,
                "Account created! You can now log in.",
                "Welcome to Notey", JOptionPane.INFORMATION_MESSAGE);
            showLoginScreen();
        } else {
            errorLabel.setText("Username already taken.");
        }
    });

    backBtn.addActionListener(e -> showLoginScreen());

    card.add(logo);
    card.add(Box.createVerticalStrut(4));
    card.add(sub);
    card.add(Box.createVerticalStrut(28));
    card.add(sectionLabel("Username"));
    card.add(Box.createVerticalStrut(6));
    card.add(userField);
    card.add(Box.createVerticalStrut(14));
    card.add(sectionLabel("Passcode"));
    card.add(Box.createVerticalStrut(6));
    card.add(passField);
    card.add(Box.createVerticalStrut(14));
    card.add(sectionLabel("Confirm Passcode"));
    card.add(Box.createVerticalStrut(6));
    card.add(confirmField);
    card.add(Box.createVerticalStrut(8));
    card.add(errorLabel);
    card.add(Box.createVerticalStrut(12));
    card.add(registerBtn);
    card.add(Box.createVerticalStrut(8));
    card.add(backBtn);

    wrapper.add(card);
    add(wrapper, BorderLayout.CENTER);
    revalidate();
    repaint();
}

private boolean registerUser(String username, String password) {
    try (Connection conn = getConnection()) {
        try (PreparedStatement check = conn.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
            check.setString(1, username);
            if (check.executeQuery().next()) return false;
        }
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            return true;
        }
    } catch (Exception e) {
        showError("Registration failed: " + e.getMessage());
        return false;
    }
}

private boolean authenticateUser(String username, String password) {
    try (Connection conn = getConnection()) {
        String sql = "SELECT 1 FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeQuery().next();
        }
    } catch (Exception e) {
        return !username.isEmpty() && !password.isEmpty();
    }
}

    //main screen

private void showMainScreen() {
    getContentPane().removeAll();
    setLayout(new BorderLayout());

    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(16, 16, 16, 16));

    root.add(buildTopBar(), BorderLayout.NORTH);
    root.add(buildCenterPanel(), BorderLayout.CENTER);
    root.add(buildBottomBar(), BorderLayout.SOUTH);

    add(root, BorderLayout.CENTER);
    revalidate();
    repaint();
    initDatabaseCheck();
    loadNotes();
}

private JPanel buildTopBar() {
    JPanel top = new JPanel(new BorderLayout(12, 0));
    top.setBackground(BG);
    top.setBorder(new EmptyBorder(0, 0, 16, 0));

    JLabel title = new JLabel("notey");
    title.setForeground(ACCENT);
    title.setFont(new Font("SansSerif", Font.BOLD, 30));

    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    right.setOpaque(false);

    searchField = new JTextField(18);
    styleTextField(searchField);
    searchField.setToolTipText("Search noteys...");
    searchField.getDocument().addDocumentListener(new DocumentListener() {
        public void insertUpdate(DocumentEvent e) { refreshNotesView(); }
        public void removeUpdate(DocumentEvent e) { refreshNotesView(); }
        public void changedUpdate(DocumentEvent e) { refreshNotesView(); }
    });

    sortButton = createButton("Sort ↓", PANEL_2, TEXT);
    sortButton.addActionListener(e -> {
        sortAscending = !sortAscending;
        sortButton.setText(sortAscending ? "Sort ↑" : "Sort ↓");
        refreshNotesView();
    });

    JButton newBtn = createButton("+ New Notey", GREEN, Color.WHITE);
    newBtn.addActionListener(e -> openNoteDialog(null));

    JButton logoutBtn = createButton("Log Out", PANEL_2, RED);
    logoutBtn.addActionListener(e -> {
        currentUser = null;
        showLoginScreen();
    });

    right.add(searchField);
    right.add(sortButton);
    right.add(newBtn);
    right.add(logoutBtn);

    top.add(title, BorderLayout.WEST);
    top.add(right, BorderLayout.EAST);
    return top;
}

private JScrollPane buildCenterPanel() {
    notesContainer = new JPanel();
    notesContainer.setLayout(new BoxLayout(notesContainer, BoxLayout.Y_AXIS));
    notesContainer.setBackground(BG);

    JScrollPane scroll = new JScrollPane(notesContainer);
    scroll.setBorder(null);
    scroll.getViewport().setBackground(BG);
    scroll.getVerticalScrollBar().setUnitIncrement(14);
    return scroll;
}

private JPanel buildBottomBar() {
    JPanel bottom = new JPanel(new BorderLayout());
    bottom.setBackground(BG);
    bottom.setBorder(new EmptyBorder(10, 4, 0, 4));

    statusLabel = new JLabel("Ready");
    statusLabel.setForeground(SUBTEXT);
    statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

    JLabel userLabel = new JLabel("Logged in as: " + currentUser);
    userLabel.setForeground(SUBTEXT);
    userLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

    bottom.add(statusLabel, BorderLayout.WEST);
    bottom.add(userLabel, BorderLayout.EAST);
    return bottom;
}

    //database

private void initDatabaseCheck() {
    try (Connection conn = getConnection()) {
        statusLabel.setText("Connected to database.");
    } catch (Exception e) {
        statusLabel.setText("Database not connected.");
        JOptionPane.showMessageDialog(this,
            "Could not connect to MySQL.\n\nMake sure XAMPP is running and 'notepad_db' exists.\n\nError: " + e.getMessage(),
            "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

private Connection getConnection() throws Exception {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (ClassNotFoundException e) {
        try { Class.forName("com.mysql.jdbc.Driver"); }
        catch (ClassNotFoundException ex) {
            throw new ClassNotFoundException("MySQL JDBC driver not found on classpath.", ex);
        }
    }

    String url = DB_URL;
    if (!url.contains("?")) {
        url += "?useSSL=false&serverTimezone=UTC";
    } else {
        if (!url.contains("serverTimezone")) url += "&serverTimezone=UTC";
        if (!url.contains("useSSL")) url += "&useSSL=false";
    }

    return DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
}

private void loadNotes() {
    allNotes.clear();
    String sql = "SELECT DISTINCT n.id, n.title, n.content, n.owner, n.last_updated " +
                 "FROM notes n LEFT JOIN note_shares s ON n.id = s.note_id " +
                 "WHERE n.owner = ? OR s.shared_with = ?";
    try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, currentUser);
        ps.setString(2, currentUser);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Note note = new Note(rs.getInt("id"), rs.getString("title"),
                rs.getString("content"), rs.getString("owner"), rs.getTimestamp("last_updated"));
            note.sharedWith = loadSharesForNote(conn, note.id);
            allNotes.add(note);
        }
        refreshNotesView();
        statusLabel.setText("Loaded " + allNotes.size() + " noteys.");
    } catch (Exception e) {
        showError("Failed to load noteys: " + e.getMessage());
    }
}

private List<ShareEntry> loadSharesForNote(Connection conn, int noteId) throws SQLException {
    List<ShareEntry> shares = new ArrayList<>();
    try (PreparedStatement ps = conn.prepareStatement(
            "SELECT id, shared_with, permission FROM note_shares WHERE note_id = ?")) {
        ps.setInt(1, noteId);
        ResultSet rs = ps.executeQuery();
        while (rs.next())
            shares.add(new ShareEntry(rs.getInt("id"), rs.getString("shared_with"), rs.getString("permission")));
    }
    return shares;
}

private void createNote(String title, String content, List<ShareEntry> shares) {
    try (Connection conn = getConnection()) {
        conn.setAutoCommit(false);
        int noteId;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO notes (title, content, owner, last_updated) VALUES (?, ?, ?, NOW())",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, content);
            ps.setString(3, currentUser);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (!keys.next()) throw new SQLException("No generated ID.");
            noteId = keys.getInt(1);
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO note_shares (note_id, shared_with, permission) VALUES (?, ?, ?)")) {
            for (ShareEntry s : shares) {
                ps.setInt(1, noteId);
                ps.setString(2, s.username);
                ps.setString(3, s.permission);
                ps.addBatch();
            }
            ps.executeBatch();
        }
        conn.commit();
        statusLabel.setText("Notey created.");
        loadNotes();
    } catch (Exception e) {
        showError("Failed to create notey: " + e.getMessage());
    }
}

private void updateNote(Note note, String title, String content, List<ShareEntry> shares) {
    try (Connection conn = getConnection()) {
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE notes SET title=?, content=?, last_updated=NOW() WHERE id=?")) {
            ps.setString(1, title);
            ps.setString(2, content);
            ps.setInt(3, note.id);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM note_shares WHERE note_id=?")) {
            ps.setInt(1, note.id);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO note_shares (note_id, shared_with, permission) VALUES (?,?,?)")) {
            for (ShareEntry s : shares) {
                ps.setInt(1, note.id);
                ps.setString(2, s.username);
                ps.setString(3, s.permission);
                ps.addBatch();
            }
            ps.executeBatch();
        }
        conn.commit();
        statusLabel.setText("Notey updated.");
        loadNotes();
    } catch (Exception e) {
        showError("Failed to update notey: " + e.getMessage());
    }
}

private void deleteNote(Note note) {
    if (!isOwner(note)) {
        showError("Only the owner can delete this notey.");
        return;
    }
    int confirm = JOptionPane.showConfirmDialog(this,
        "Delete \"" + note.title + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement("DELETE FROM notes WHERE id=?")) {
        ps.setInt(1, note.id);
        ps.executeUpdate();
        statusLabel.setText("Notey deleted.");
        loadNotes();
    } catch (Exception e) {
        showError("Failed to delete notey: " + e.getMessage());
    }
}

        //view

private void refreshNotesView() {
    notesContainer.removeAll();
    String search = searchField.getText().trim().toLowerCase();

    List<Note> filtered = new ArrayList<>();
    for (Note note : allNotes) {
        String t = note.title == null ? "" : note.title.toLowerCase();
        String c = note.content == null ? "" : note.content.toLowerCase();
        if (t.contains(search) || c.contains(search)) filtered.add(note);
    }

    filtered.sort((a, b) -> {
        if (a.lastUpdated == null) return 1;
        if (b.lastUpdated == null) return -1;
        return sortAscending
            ? a.lastUpdated.compareTo(b.lastUpdated)
            : b.lastUpdated.compareTo(a.lastUpdated);
    });

    if (filtered.isEmpty()) {
        JLabel empty = new JLabel("No noteys found.");
        empty.setForeground(SUBTEXT);
        empty.setFont(new Font("SansSerif", Font.PLAIN, 15));
        empty.setBorder(new EmptyBorder(24, 10, 10, 10));
        notesContainer.add(empty);
    } else {
        for (Note note : filtered) {
            notesContainer.add(createNoteCard(note));
            notesContainer.add(Box.createVerticalStrut(10));
        }
    }
    notesContainer.revalidate();
    notesContainer.repaint();
}

private JPanel createNoteCard(Note note) {
    JPanel card = new JPanel(new BorderLayout(10, 8));
    card.setBackground(CARD);
    card.setBorder(new CompoundBorder(
        new LineBorder(BORDER, 1, true),
        new EmptyBorder(14, 16, 14, 16)
    ));
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

    JPanel top = new JPanel(new BorderLayout());
    top.setOpaque(false);

    JLabel titleLabel = new JLabel(truncate(
        note.title == null || note.title.isEmpty() ? "(Untitled)" : note.title, 40));
    titleLabel.setForeground(TEXT);
    titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

    String perm = getPermissionLabel(note);
    JLabel badge = new JLabel(perm);
    badge.setOpaque(true);
    badge.setBackground(perm.equals("Owner") ? ACCENT : PANEL_2);
    badge.setForeground(perm.equals("Owner") ? Color.WHITE : SUBTEXT);
    badge.setBorder(new EmptyBorder(4, 10, 4, 10));
    badge.setFont(new Font("SansSerif", Font.BOLD, 11));

    top.add(titleLabel, BorderLayout.WEST);
    top.add(badge, BorderLayout.EAST);

    JLabel preview = new JLabel("<html><body style='width:400px'>" +
        truncate(note.content == null ? "" : note.content.replace("\n", " "), 120) + "</body></html>");
    preview.setForeground(SUBTEXT);
    preview.setFont(new Font("SansSerif", Font.PLAIN, 13));

    JPanel bottom = new JPanel(new BorderLayout());
    bottom.setOpaque(false);

    JLabel meta = new JLabel("Owner: " + note.owner + "  ·  " + formatTimestamp(note.lastUpdated));
    meta.setForeground(SUBTEXT);
    meta.setFont(new Font("SansSerif", Font.PLAIN, 12));

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    actions.setOpaque(false);

    JButton openBtn = createSmallButton("Open", ACCENT, Color.WHITE);
    openBtn.addActionListener(e -> openNoteDialog(note));

    JButton delBtn = createSmallButton("Delete", RED, Color.WHITE);
    delBtn.addActionListener(e -> deleteNote(note));
    delBtn.setEnabled(isOwner(note));

    actions.add(openBtn);
    actions.add(delBtn);

    bottom.add(meta, BorderLayout.CENTER);
    bottom.add(actions, BorderLayout.EAST);

    card.add(top, BorderLayout.NORTH);
    card.add(preview, BorderLayout.CENTER);
    card.add(bottom, BorderLayout.SOUTH);

    card.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) openNoteDialog(note);
        }
    });

    return card;
}

    //note dialog

private void openNoteDialog(Note note) {
    boolean isNew = (note == null);
    boolean canEdit = isNew || canEdit(note);

    JDialog dialog = new JDialog(this, isNew ? "New Notey" : "Edit Notey", true);
    dialog.setSize(620, 580);
    dialog.setLocationRelativeTo(this);

    JPanel main = new JPanel(new BorderLayout(12, 12));
    main.setBackground(BG);
    main.setBorder(new EmptyBorder(20, 20, 20, 20));
    dialog.setContentPane(main);

    JPanel form = new JPanel();
    form.setBackground(BG);
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

    JTextField titleField = new JTextField(isNew ? "" : note.title);
    styleTextField(titleField);
    titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    JTextArea contentArea = new JTextArea(isNew ? "" : note.content, 12, 40);
    styleTextArea(contentArea);
    if (!canEdit) {
        titleField.setEditable(false);
        contentArea.setEditable(false);
    }

    DefaultListModel<ShareEntry> shareModel = new DefaultListModel<>();
    if (!isNew) for (ShareEntry s : note.sharedWith) shareModel.addElement(s);

    JList<ShareEntry> shareList = new JList<>(shareModel);
    shareList.setBackground(PANEL);
    shareList.setForeground(TEXT);
    shareList.setSelectionBackground(ACCENT);
    shareList.setSelectionForeground(Color.WHITE);
    shareList.setBorder(new LineBorder(BORDER, 1, true));
    shareList.setFixedCellHeight(26);

    JScrollPane contentScroll = new JScrollPane(contentArea);
    contentScroll.setBorder(new LineBorder(BORDER, 1, true));

    JScrollPane shareScroll = new JScrollPane(shareList);
    shareScroll.setPreferredSize(new Dimension(100, 90));
    shareScroll.setBorder(new LineBorder(BORDER, 1, true));

    form.add(sectionLabel("Title"));
    form.add(Box.createVerticalStrut(4));
    form.add(titleField);
    form.add(Box.createVerticalStrut(14));
    form.add(sectionLabel("Content"));
    form.add(Box.createVerticalStrut(4));
    form.add(contentScroll);
    form.add(Box.createVerticalStrut(14));

    boolean canManageSharing = isNew || isOwner(note);

    form.add(sectionLabel("Shared With"));
    form.add(Box.createVerticalStrut(4));
    form.add(shareScroll);
    form.add(Box.createVerticalStrut(8));

    JPanel shareControls = new JPanel();
    shareControls.setLayout(new BoxLayout(shareControls, BoxLayout.Y_AXIS));
    shareControls.setBackground(BG);

    JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    searchRow.setBackground(BG);

    JTextField userSearchField = new JTextField(14);
    styleTextField(userSearchField);
    userSearchField.setEnabled(canManageSharing);

    String[] perms = {"View Only", "Editor"};
    JComboBox<String> permBox = new JComboBox<>(perms);
    styleComboBox(permBox);
    permBox.setEnabled(canManageSharing);

    JButton removeShare = createSmallButton("Remove", RED, Color.WHITE);
    removeShare.setEnabled(canManageSharing);
    removeShare.addActionListener(e -> {
        int idx = shareList.getSelectedIndex();
        if (idx >= 0) shareModel.remove(idx);
    });

    searchRow.add(userSearchField);
    searchRow.add(permBox);
    searchRow.add(removeShare);

    DefaultListModel<String> suggestionModel = new DefaultListModel<>();
    JList<String> suggestionList = new JList<>(suggestionModel);
    suggestionList.setBackground(CARD);
    suggestionList.setForeground(TEXT);
    suggestionList.setSelectionBackground(ACCENT);
    suggestionList.setSelectionForeground(Color.WHITE);
    suggestionList.setFont(new Font("SansSerif", Font.PLAIN, 13));
    suggestionList.setFixedCellHeight(28);
    suggestionList.setBorder(new EmptyBorder(2, 8, 2, 8));

    JScrollPane suggestionScroll = new JScrollPane(suggestionList);
    suggestionScroll.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(0, 0, 0, 0)));
    suggestionScroll.setPreferredSize(new Dimension(200, 90));
    suggestionScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
    suggestionScroll.setVisible(false);

    Runnable addSelectedUser = () -> {
        String u = userSearchField.getText().trim();
        if (u.isEmpty()) return;
        if (u.equalsIgnoreCase(currentUser)) { showError("You can't share a notey with yourself :("); return; }
        for (int i = 0; i < shareModel.size(); i++)
            if (shareModel.get(i).username.equalsIgnoreCase(u)) { showError("Already shared with this user."); return; }
        shareModel.addElement(new ShareEntry(0, u, (String) permBox.getSelectedItem()));
        userSearchField.setText("");
        suggestionModel.clear();
        suggestionScroll.setVisible(false);
        shareControls.revalidate();
        shareControls.repaint();
    };

    suggestionList.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            String selected = suggestionList.getSelectedValue();
            if (selected != null) {
                userSearchField.setText(selected);
                addSelectedUser.run();
            }
        }
    });

    userSearchField.addActionListener(e -> addSelectedUser.run());

    userSearchField.getDocument().addDocumentListener(new DocumentListener() {
        public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
        public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
        public void changedUpdate(DocumentEvent e) { updateSuggestions(); }

        void updateSuggestions() {
            if (!canManageSharing) return;
            String query = userSearchField.getText().trim();
            suggestionModel.clear();
            if (query.isEmpty()) {
                suggestionScroll.setVisible(false);
                shareControls.revalidate();
                shareControls.repaint();
                return;
            }
            List<String> matches = searchUsers(query);
            for (String u : matches) {
                boolean alreadyAdded = false;
                for (int i = 0; i < shareModel.size(); i++)
                    if (shareModel.get(i).username.equalsIgnoreCase(u)) { alreadyAdded = true; break; }
                if (!alreadyAdded) suggestionModel.addElement(u);
            }
            suggestionScroll.setVisible(!suggestionModel.isEmpty());
            shareControls.revalidate();
            shareControls.repaint();
        }
    });

    shareControls.add(searchRow);
    shareControls.add(Box.createVerticalStrut(4));
    shareControls.add(suggestionScroll);
    form.add(shareControls);

    if (!canManageSharing && !isNew) {
        JLabel sharingNote = new JLabel("Only the owner can manage sharing.");
        sharingNote.setForeground(SUBTEXT);
        sharingNote.setFont(new Font("SansSerif", Font.ITALIC, 11));
        form.add(Box.createVerticalStrut(4));
        form.add(sharingNote);
    }

    JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    btnRow.setBackground(BG);

    JButton cancel = createButton("Cancel", PANEL_2, TEXT);
    cancel.addActionListener(e -> dialog.dispose());

    JButton save = createButton(isNew ? "Create" : "Save", ACCENT, Color.WHITE);
    save.setEnabled(canEdit);
    save.addActionListener(e -> {
        String title = titleField.getText().trim();
        if (title.isEmpty()) title = "Untitled";
        String content = contentArea.getText().trim();
        List<ShareEntry> shares = new ArrayList<>();
        for (int i = 0; i < shareModel.size(); i++) shares.add(shareModel.get(i));
        if (isNew) createNote(title, content, shares);
        else updateNote(note, title, content, shares);
        dialog.dispose();
    });

    btnRow.add(cancel);
    btnRow.add(save);

    main.add(form, BorderLayout.CENTER);
    main.add(btnRow, BorderLayout.SOUTH);
    dialog.setVisible(true);
}

//helpers

private List<String> searchUsers(String query) {
    List<String> results = new ArrayList<>();
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(
             "SELECT username FROM users WHERE username LIKE ? AND username != ? ORDER BY username LIMIT 10")) {
        ps.setString(1, "%" + query + "%");
        ps.setString(2, currentUser);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) results.add(rs.getString("username"));
    } catch (Exception ignored) {}
    return results;
}

private boolean isOwner(Note note) {
    return note.owner.equalsIgnoreCase(currentUser);
}

private boolean canEdit(Note note) {
    if (isOwner(note)) return true;
    for (ShareEntry s : note.sharedWith)
        if (s.username.equalsIgnoreCase(currentUser) && s.permission.equalsIgnoreCase("Editor")) return true;
    return false;
}

private String getPermissionLabel(Note note) {
    if (note.owner.equalsIgnoreCase(currentUser)) return "Owner";
    for (ShareEntry s : note.sharedWith)
        if (s.username.equalsIgnoreCase(currentUser)) return s.permission;
    return "Viewer";
}

private String formatTimestamp(Timestamp ts) {
    if (ts == null) return "N/A";
    return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(ts);
}

private String truncate(String text, int max) {
    if (text == null) return "";
    text = text.trim();
    return text.length() <= max ? text : text.substring(0, max - 3) + "...";
}

private JLabel sectionLabel(String text) {
    JLabel label = new JLabel(text);
    label.setForeground(SUBTEXT);
    label.setFont(new Font("SansSerif", Font.BOLD, 12));
    label.setBorder(new EmptyBorder(0, 0, 2, 0));
    return label;
}

private JButton createButton(String text, Color bg, Color fg) {
    JButton b = new JButton(text);
    b.setFocusPainted(false);
    b.setBackground(bg);
    b.setForeground(fg);
    b.setFont(new Font("SansSerif", Font.BOLD, 13));
    b.setBorder(new EmptyBorder(10, 18, 10, 18));
    b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return b;
}

private JButton createSmallButton(String text, Color bg, Color fg) {
    JButton b = createButton(text, bg, fg);
    b.setFont(new Font("SansSerif", Font.BOLD, 12));
    b.setBorder(new EmptyBorder(7, 12, 7, 12));
    return b;
}

private void styleTextField(JTextField f) {
    f.setBackground(PANEL);
    f.setForeground(TEXT);
    f.setCaretColor(TEXT);
    f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(8, 12, 8, 12)));
    f.setFont(new Font("SansSerif", Font.PLAIN, 14));
}

private void styleTextArea(JTextArea a) {
    a.setBackground(PANEL);
    a.setForeground(TEXT);
    a.setCaretColor(TEXT);
    a.setLineWrap(true);
    a.setWrapStyleWord(true);
    a.setBorder(new EmptyBorder(10, 12, 10, 12));
    a.setFont(new Font("SansSerif", Font.PLAIN, 14));
}

private void styleComboBox(JComboBox<String> cb) {
    cb.setBackground(PANEL);
    cb.setForeground(TEXT);
    cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
}

private void showError(String msg) {
    JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
}

}