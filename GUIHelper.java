import javax.swing.*;
import java.awt.*;

/**
 * GUIHelper - Modern Pink-Themed GUI Utility Class
 * All components use pink as the primary color theme
 */
public class GUIHelper {

    // Pink color palette
    public static final Color HOT_PINK = new Color(255, 105, 180);
    public static final Color LIGHT_PINK = new Color(255, 182, 193);
    public static final Color DARK_PINK = new Color(219, 112, 147);
    public static final Color TEXT_COLOR = Color.WHITE;

    /**
     * Create a rounded pink button
     */
    public static JButton createRoundedButton(String text, int radius) {
        JButton button = new JButton(text) {
            private Color backgroundColor = HOT_PINK;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(backgroundColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(backgroundColor.brighter());
                } else {
                    g2.setColor(backgroundColor);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();

                super.paintComponent(g);
            }

            public void setCustomBackground(Color newColor) {
                this.backgroundColor = newColor;
                repaint();
            }
        };

        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setForeground(TEXT_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));

        return button;
    }

    /**
     * Create a pink gradient panel
     */
    public static JPanel createGradientPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, LIGHT_PINK,
                        getWidth(), getHeight(), HOT_PINK
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    /**
     * Add shadow effect to a component
     */
    public static void addShadowEffect(JComponent component, int shadowSize) {
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(shadowSize, shadowSize, shadowSize, shadowSize),
                BorderFactory.createLineBorder(TEXT_COLOR, 1)
        ));
    }

    /**
     * Create a loading dialog
     */
    public static JDialog createLoadingDialog(JFrame parent, String message) {
        JDialog dialog = new JDialog(parent, "Loading", true);
        dialog.setUndecorated(true);
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(LIGHT_PINK);
        panel.setBorder(BorderFactory.createLineBorder(HOT_PINK, 2));

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        label.setForeground(DARK_PINK);

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBackground(LIGHT_PINK);
        progressBar.setForeground(HOT_PINK);

        panel.add(label, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        dialog.add(panel);
        return dialog;
    }

    /**
     * Scale image icon
     */
    public static ImageIcon scaleImageIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image scaledImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImg);
    }

    /**
     * Create a modern pink text field
     */
    public static JTextField createModernTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, HOT_PINK),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        field.setBackground(new Color(255, 240, 245)); // very light pink
        return field;
    }

    /**
     * Create a modern label
     */
    public static JLabel createModernLabel(String text, int fontSize) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        label.setForeground(DARK_PINK);
        return label;
    }

    /**
     * Center component on screen
     */
    public static void centerOnScreen(Window window) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension windowSize = window.getSize();
        int x = (screenSize.width - windowSize.width) / 2;
        int y = (screenSize.height - windowSize.height) / 2;
        window.setLocation(x, y);
    }

    /**
     * Show a custom confirm dialog
     */
    public static int showCustomConfirmDialog(Component parent, String message,
                                               String title, String[] options) {
        return JOptionPane.showOptionDialog(parent, message, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
    }

    /**
     * Create a pink progress bar
     */
    public static JProgressBar createColorfulProgressBar(int min, int max) {
        JProgressBar progressBar = new JProgressBar(min, max);
        progressBar.setForeground(HOT_PINK);
        progressBar.setBackground(LIGHT_PINK);
        progressBar.setBorder(BorderFactory.createLineBorder(DARK_PINK, 1));
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return progressBar;
    }
}
