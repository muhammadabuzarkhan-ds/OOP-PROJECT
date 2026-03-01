import javax.swing.*;
import java.awt.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/**
 * Modern theme configuration for the entire application
 * Gaming color scheme: Dark mode with neon accents
 */
public class GameTheme {

    // Color palette
    public static final Color PRIMARY_COLOR = new Color(0, 255, 255);       // Cyan
    public static final Color PRIMARY_LIGHT = new Color(102, 255, 255);     // Light Cyan
    public static final Color PRIMARY_DARK = new Color(0, 204, 204);        // Dark Cyan

    public static final Color SECONDARY_COLOR = new Color(128, 0, 128);     // Purple
    public static final Color SECONDARY_LIGHT = new Color(186, 85, 211);    // Medium Purple
    public static final Color SECONDARY_DARK = new Color(75, 0, 130);       // Indigo
    public static final Color ACCENT_COLOR = new Color(255, 140, 0);        // Orange

    public static final Color ACCENT_LIGHT = new Color(255, 165, 0);        // Lighter Orange
    public static final Color ACCENT_DARK = new Color(204, 102, 0);         // Darker Orange

    public static final Color WARNING_COLOR = new Color(255, 215, 0);       // Gold/Yellow
    public static final Color DANGER_COLOR = new Color(255, 69, 0);         // Red-Orange
    public static final Color SUCCESS_COLOR = new Color(50, 205, 50);       // Lime Green

    public static final Color BACKGROUND_COLOR = new Color(20, 20, 30);     // Dark Navy
    public static final Color CARD_BACKGROUND = new Color(35, 35, 50);      // Slightly lighter dark

    public static final Color TEXT_PRIMARY = new Color(0, 255, 255);        // Neon Cyan
    public static final Color TEXT_SECONDARY = new Color(255, 140, 0);      // Neon Orange
    public static final Color BORDER_COLOR = new Color(100, 100, 120);      // Greyish border

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);

    // Sizes
    public static final int CORNER_RADIUS = 10;
    public static final int SHADOW_SIZE = 5;
    public static final int PADDING_SMALL = 10;
    public static final int PADDING_MEDIUM = 20;
    public static final int PADDING_LARGE = 30;

    /**
     * Apply the theme to the entire application
     */
    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Panel
            UIManager.put("Panel.background", BACKGROUND_COLOR);
            UIManager.put("Panel.foreground", TEXT_PRIMARY);

            // Button
            UIManager.put("Button.background", ACCENT_COLOR); // use orange as default
            UIManager.put("Button.foreground", Color.BLACK);
            UIManager.put("Button.font", FONT_BUTTON);
            UIManager.put("Button.border", BorderFactory.createEmptyBorder(12, 24, 12, 24));
            UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
            UIManager.put("Button.select", ACCENT_LIGHT);

            // Label
            UIManager.put("Label.font", FONT_BODY);
            UIManager.put("Label.foreground", TEXT_PRIMARY);

            // Text Field
            UIManager.put("TextField.background", CARD_BACKGROUND);
            UIManager.put("TextField.foreground", TEXT_PRIMARY);
            UIManager.put("TextField.font", FONT_BODY);
            UIManager.put("TextField.border", 
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
                )
            );
            UIManager.put("TextField.caretForeground", PRIMARY_COLOR);

            // Text Area
            UIManager.put("TextArea.background", CARD_BACKGROUND);
            UIManager.put("TextArea.foreground", TEXT_PRIMARY);
            UIManager.put("TextArea.font", FONT_BODY);
            UIManager.put("TextArea.border", BorderFactory.createLineBorder(BORDER_COLOR, 1));

            // Combo Box
            UIManager.put("ComboBox.background", CARD_BACKGROUND);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.font", FONT_BODY);
            UIManager.put("ComboBox.border", BorderFactory.createLineBorder(BORDER_COLOR, 1));

            // Table
            UIManager.put("Table.background", CARD_BACKGROUND);
            UIManager.put("Table.foreground", TEXT_PRIMARY);
            UIManager.put("Table.font", FONT_BODY);
            UIManager.put("Table.gridColor", BORDER_COLOR);
            UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
            UIManager.put("Table.selectionForeground", Color.WHITE);

            // Table Header
            UIManager.put("TableHeader.background", PRIMARY_COLOR);
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("TableHeader.font", new FontUIResource(FONT_BUTTON.deriveFont(Font.BOLD)));

            // Scroll Pane
            UIManager.put("ScrollPane.background", BACKGROUND_COLOR);
            UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER_COLOR, 1));

            // Progress Bar
            UIManager.put("ProgressBar.foreground", PRIMARY_COLOR);
            UIManager.put("ProgressBar.background", new Color(60, 60, 70));
            UIManager.put("ProgressBar.font", FONT_SMALL);

            // Tabbed Pane
            UIManager.put("TabbedPane.background", BACKGROUND_COLOR);
            UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
            UIManager.put("TabbedPane.selected", PRIMARY_COLOR);
            UIManager.put("TabbedPane.font", FONT_BODY);

            // Menu
            UIManager.put("Menu.background", CARD_BACKGROUND);
            UIManager.put("Menu.foreground", TEXT_PRIMARY);
            UIManager.put("Menu.font", FONT_BODY);

            // Tooltip
            UIManager.put("ToolTip.background", CARD_BACKGROUND);
            UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
            UIManager.put("ToolTip.font", FONT_SMALL);
            UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)
            ));

            // Dialog
            UIManager.put("OptionPane.background", BACKGROUND_COLOR);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("OptionPane.messageFont", FONT_BODY);

        } catch (Exception e) {
            System.err.println("Error applying theme: " + e.getMessage());
        }
    }
    /**
 * Create a modern pink button with white text
 */
/**
 * Create a modern orange button with black text
 */
public static JButton createModernColorButton(String text, Color baseColor, Color hoverColor, Color pressedColor, Color textColor) {

    JButton button = new JButton(text) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background color based on state
            if (getModel().isPressed()) {
                g2.setColor(pressedColor);
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
            } else {
                g2.setColor(baseColor);
            }

            // Fully rounded ellipse button
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());

            // Draw text
            g2.setColor(textColor);
            FontMetrics fm = g2.getFontMetrics(getFont());
            int textWidth = fm.stringWidth(getText());
            int textHeight = fm.getHeight();
            int x = (getWidth() - textWidth) / 2;
            int y = (getHeight() - textHeight) / 2 + fm.getAscent();
            g2.setFont(getFont());
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    };

    button.setFont(FONT_BUTTON);
    button.setOpaque(false);
    button.setContentAreaFilled(false);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

    // Repaint on hover/press
    button.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) { button.repaint(); }
        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) { button.repaint(); }
        @Override
        public void mousePressed(java.awt.event.MouseEvent evt) { button.repaint(); }
        @Override
        public void mouseReleased(java.awt.event.MouseEvent evt) { button.repaint(); }
    });

    return button;
}

    /**
     * Convenience: create a colorful button with black text
     */
    public static JButton createColorfulButton(String text, Color baseColor) {
        Color hover = baseColor.brighter();
        Color pressed = baseColor.darker();
        return createModernColorButton(text, baseColor, hover, pressed, Color.BLACK);
    }

    /** Accent/green/success helpers */
    public static JButton createPrimaryButton(String text) {
        // Primary now uses accent (orange)
        return createColorfulButton(text, ACCENT_COLOR);
    }

    public static JButton createAccentButton(String text) {
        return createColorfulButton(text, ACCENT_COLOR);
    }

    public static JButton createGreenButton(String text) {
        // convenience for green-style buttons
        return createColorfulButton(text, SUCCESS_COLOR);
    }

    public static JButton createSuccessButton(String text) {
        return createColorfulButton(text, SUCCESS_COLOR);
    }

    /**
     * Create a modern panel with rounded corners
     */
    public static JPanel createRoundedPanel(Color bgColor) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
            }

            @Override
            public boolean isOpaque() {
                return false;
            }
        };
    }

    /**
     * Create a shadow effect for components
     */
    public static Border createShadowBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(SHADOW_SIZE, SHADOW_SIZE, SHADOW_SIZE, SHADOW_SIZE),
                BorderFactory.createLineBorder(BORDER_COLOR, 1)
        );
    }

    /**
     * Create a gradient background panel
     */
    public static JPanel createGradientPanel(Color color1, Color color2) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    /**
     * Create a modern card panel
     */
    public static JPanel createCardPanel() {
        JPanel card = createRoundedPanel(CARD_BACKGROUND);
        card.setBorder(createShadowBorder());
        return card;
    }

    /**
     * Create a styled label with appropriate font and color
     */
    public static JLabel createStyledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** Center any window on screen */
    public static void centerOnScreen(Window window) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screen.width - window.getWidth()) / 2;
        int y = (screen.height - window.getHeight()) / 2;
        window.setLocation(x, y);
    }

    /**
     * Apply theme to an existing component tree
     */
    public static void updateComponentTreeUI(Component component) {
        SwingUtilities.updateComponentTreeUI(component);
    }
}
