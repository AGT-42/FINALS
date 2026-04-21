import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class NotepadApp extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/secure_notepad?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";  // xampp user
    private static final String DB_PASS = "";      // xampp passcode
   
    private String currentUser = null;
    private List<Note> notes = new ArrayList<>();

    //GUI
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTextField usernamField, loginUsernameFeild;
    private JPasswordField paasswordFeild, loginPasswordField;
    private JTable notesTable;
    private DefaultTableModel tableModel;
    private JTextArea noteEditor;
    private JLabel noteTitleLabel, noteCreatedLabel;
    private Note currentNote;
    private Connection dbConnection;

    public NotepadApp(){
        setTitle("NOTEPAD ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        initDarkTheme();
        initDatabase();
        createGUI();
    }

    private void initDarkTheme() {
        UIManager.put("Panel.background", new Color(45, 45, 45));
        UIManager.put("Panel.foreground", Color.WHITE);
        UIManager.put("Button.background", new Color(70, 70, 70));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("TextField.background", new Color(60, 60, 60));
        UIManager.put("TextField.foreground", Color.WHITE);
        UIManager.put("PasswordField.background", new Color(60, 60, 60));
        UIManager.put("PasswordField.foreground", Color.WHITE);
        UIManager.put("TextArea.background", new Color(35, 35, 35));
        UIManager.put("TextArea.foreground", Color.WHITE);
        UIManager.put("Table.background", new Color(50, 50, 50));
        UIManager.put("Table.foreground", Color.WHITE);
        UIManager.put("Table.headerBackground", new Color(70, 70, 70));
        UIManager.put("Table.selectionBackground", new Color(90, 90, 90));
        UIManager.put("Label.background", new Color(45, 45, 45));
        UIManager.put("Label.foreground", Color.WHITE);
        UIManager.put("OptionPane.background", new Color(45, 45, 45));
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
    }

    private void initDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            dbConnection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("connected");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection failed!\n" + e.getMessage() + 
                "\n\nMake sure:\n1. XAMPP MySQL is running\n2. Database 'notepad' exists\n3. MySQL Connector JAR is in classpath",
                "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.exit(1);
        }

    //gui

//

}