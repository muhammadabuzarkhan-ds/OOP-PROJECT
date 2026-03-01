import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Login/Create player panel
 */
public class LoginPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JTextField usernameField;
    private JButton loginButton;
    private JButton newPlayerButton;
    private JList<String> existingPlayersList;
    private DefaultListModel<String> listModel;
    
    public LoginPanel(UpdatedMainGUI mainGUI) {
        this.mainGUI = mainGUI;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        
        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("SynABrain", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(UpdatedMainGUI.SECONDARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        
        JLabel subtitleLabel = new JLabel("Brain Training Games System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        add(titlePanel, BorderLayout.NORTH);
        
        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username Label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel usernameLabel = new JLabel("Enter Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        usernameLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        contentPanel.add(usernameLabel, gbc);
        
        // Username Field
        gbc.gridy = 1;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        usernameField.addActionListener(e -> handleLogin());
        contentPanel.add(usernameField, gbc);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        loginButton = createStyledButton("Login Existing Player", UpdatedMainGUI.PRIMARY_COLOR);
        loginButton.addActionListener(e -> handleLogin());
        
        newPlayerButton = createStyledButton("Create New Player", UpdatedMainGUI.SUCCESS_COLOR);
        newPlayerButton.addActionListener(e -> handleNewPlayer());
        
        buttonPanel.add(loginButton);
        buttonPanel.add(newPlayerButton);
        
        gbc.gridy = 2;
        contentPanel.add(buttonPanel, gbc);
        
        // Existing Players Panel
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        
        JPanel existingPanel = new JPanel(new BorderLayout(10, 10));
        existingPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        existingPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SECONDARY_COLOR, 1),
            "Existing Players",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            UpdatedMainGUI.TEXT_COLOR
        ));
        
        listModel = new DefaultListModel<>();
        existingPlayersList = new JList<>(listModel);
        existingPlayersList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        existingPlayersList.setBackground(Color.WHITE);
        existingPlayersList.setSelectionBackground(UpdatedMainGUI.SECONDARY_COLOR);
        existingPlayersList.setSelectionForeground(Color.WHITE);
        existingPlayersList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selected = existingPlayersList.getSelectedValue();
                    if (selected != null) {
                        usernameField.setText(selected);
                        handleLogin();
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(existingPlayersList);
        scrollPane.setPreferredSize(new Dimension(300, 150));
        existingPanel.add(scrollPane, BorderLayout.CENTER);
        
        JButton refreshButton = createStyledButton("Refresh List", UpdatedMainGUI.WARNING_COLOR);
        refreshButton.addActionListener(e -> refreshPlayerList());
        existingPanel.add(refreshButton, BorderLayout.SOUTH);
        
        contentPanel.add(existingPanel, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Load existing players
        refreshPlayerList();
        
        // Set initial focus
        SwingUtilities.invokeLater(() -> usernameField.requestFocus());
    }
    
    private JButton createStyledButton(String text, Color color) {
        // Use GameTheme's modern painted button for consistent look and contrast
        // Choose text color based on background luminance for readability
        double luminance = (0.299 * color.getRed()) + (0.587 * color.getGreen()) + (0.114 * color.getBlue());
        Color textColor = (luminance > 186) ? Color.BLACK : Color.WHITE;

        Color hover = color.brighter();
        Color pressed = color.darker();

        JButton button = GameTheme.createModernColorButton(text, color, hover, pressed, textColor);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        
        if (username.isEmpty()) {
            showError("Please enter a username");
            return;
        }
        
        if (username.length() > 50) {
            showError("Username must be 50 characters or less");
            return;
        }
        
        // Load player
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private boolean success = false;
            private String message = "";
            
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    GameManager manager = mainGUI.getGameManager();
                    Player player = manager.createOrLoadPlayer(username, true);
                    
                    if (player != null) {
                        success = true;
                        message = "Welcome back, " + username + "!";
                    } else {
                        message = "Player not found: " + username;
                    }
                } catch (Exception e) {
                    message = "Error loading player: " + e.getMessage();
                }
                return null;
            }
            
            @Override
            protected void done() {
                if (success) {
                    JOptionPane.showMessageDialog(
                        LoginPanel.this,
                        message,
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    mainGUI.showMainMenuPanel();
                } else {
                    showError(message);
                }
            }
        };
        
        worker.execute();
    }
    
    private void handleNewPlayer() {
        String username = usernameField.getText().trim();
        
        if (username.isEmpty()) {
            showError("Please enter a username");
            return;
        }
        
        if (username.length() > 50) {
            showError("Username must be 50 characters or less");
            return;
        }
        
        // Check if player already exists
        List<String> existingPlayers = Player.getAllSavedPlayers();
        if (existingPlayers.contains(username)) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Player '" + username + "' already exists. Load existing player instead?",
                "Player Exists",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (choice == JOptionPane.YES_OPTION) {
                usernameField.setText(username);
                handleLogin();
            }
            return;
        }
        
        // Create new player
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private boolean success = false;
            private String message = "";
            
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    GameManager manager = mainGUI.getGameManager();
                    Player player = manager.createOrLoadPlayer(username, false);
                    
                    if (player != null) {
                        success = true;
                        message = "New player created: " + username;
                    } else {
                        message = "Failed to create player: " + username;
                    }
                } catch (Exception e) {
                    message = "Error creating player: " + e.getMessage();
                }
                return null;
            }
            
            @Override
            protected void done() {
                if (success) {
                    JOptionPane.showMessageDialog(
                        LoginPanel.this,
                        message,
                        "Player Created",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    mainGUI.showMainMenuPanel();
                } else {
                    showError(message);
                }
            }
        };
        
        worker.execute();
    }
    
    private void refreshPlayerList() {
        SwingWorker<List<String>, Void> worker = new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return Player.getAllSavedPlayers();
            }
            
            @Override
            protected void done() {
                try {
                    List<String> players = get();
                    listModel.clear();
                    
                    if (players.isEmpty()) {
                        listModel.addElement("No saved players found");
                    } else {
                        for (String player : players) {
                            listModel.addElement(player);
                        }
                    }
                } catch (Exception e) {
                    listModel.clear();
                    listModel.addElement("Error loading players: " + e.getMessage());
                }
            }
        };
        
        worker.execute();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
        usernameField.requestFocus();
        usernameField.selectAll();
    }
    
    public void refresh() {
        refreshPlayerList();
        usernameField.setText("");
        usernameField.requestFocus();
    }
}