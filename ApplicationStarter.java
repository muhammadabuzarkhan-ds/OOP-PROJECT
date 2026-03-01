import java.awt.*;
import javax.swing.*;

public class ApplicationStarter {
    
    public static void main(String[] args) {
        // Show splash screen
        showSplashScreen();
        
        // Start main application
        SwingUtilities.invokeLater(() -> {
            UpdatedMainGUI gui = UpdatedMainGUI.getInstance();
            gui.setVisible(true);
        });
    }
    
    private static void showSplashScreen() {
        JWindow splashScreen = new JWindow();
        splashScreen.setSize(400, 300);
        splashScreen.setLocationRelativeTo(null);
        
        JPanel splashPanel = new JPanel(new BorderLayout());
        splashPanel.setBackground(GameTheme.BACKGROUND_COLOR);
        
        // Title
        JLabel titleLabel = new JLabel("SynABrain", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(GameTheme.PRIMARY_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Brain Training Games System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(GameTheme.TEXT_PRIMARY);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        
        // Loading indicator
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setForeground(GameTheme.PRIMARY_COLOR);
        progressBar.setBackground(GameTheme.BACKGROUND_COLOR);
        progressBar.setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));
        
        // Version info
        JLabel versionLabel = new JLabel("Version 1.0 | © 2025", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        versionLabel.setForeground(GameTheme.TEXT_SECONDARY);
        versionLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        splashPanel.add(titleLabel, BorderLayout.NORTH);
        splashPanel.add(subtitleLabel, BorderLayout.CENTER);
        splashPanel.add(progressBar, BorderLayout.SOUTH);
        splashPanel.add(versionLabel, BorderLayout.PAGE_END);
        
        splashScreen.add(splashPanel);
        splashScreen.setVisible(true);
        
        // Close splash screen after delay
        Timer timer = new Timer(2000, e -> {splashScreen.dispose();
        });
        timer.setRepeats(false);
        timer.start();
    }
}