package View;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Centrálna vizuálna téma a pomocné metódy pre Swing komponenty
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public final class Theme
{
    // Paleta farieb (Dark Trading Theme + TheBee amber akcent)
    public static final Color BG_APP = new Color(15, 23, 42);        // #0F172A
    public static final Color BG_SIDEBAR = new Color(11, 17, 32);    // #0B1120
    public static final Color BG_SURFACE = new Color(30, 41, 59);    // #1E293B
    public static final Color BG_SURFACE_ALT = new Color(24, 34, 52);// #182234
    public static final Color BG_INPUT = new Color(15, 23, 42);      // #0F172A
    public static final Color BG_HOVER = new Color(51, 65, 85);      // #334155
    public static final Color BG_SELECTED = new Color(45, 58, 82);   // #2D3A52

    public static final Color BORDER = new Color(51, 65, 85);        // #334155
    public static final Color BORDER_LIGHT = new Color(71, 85, 105); // #475569

    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);   // #F8FAFC
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // #94A3B8
    public static final Color TEXT_MUTED = new Color(100, 116, 139);     // #64748B

    public static final Color ACCENT = new Color(245, 158, 11);      // #F59E0B (Amber / Bee)
    public static final Color ACCENT_HOVER = new Color(217, 119, 6); // #D97706
    public static final Color ACCENT_TEXT = new Color(15, 23, 42);   // #0F172A

    public static final Color PROFIT = new Color(16, 185, 129);      // #10B981
    public static final Color LOSS = new Color(239, 68, 68);         // #EF4444
    public static final Color INFO = new Color(59, 130, 246);        // #3B82F6
    public static final Color WARNING = new Color(234, 179, 8);      // #EAB308

    // Písma
    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Theme()
    {
    }

    /**
     * Aplikuje globálne nastavenia UIManager pre tmavú tému
     */
    public static void applyGlobalDefaults()
    {
        try
        {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        }
        catch (Exception ignored)
        {
            // ponechá predvolený LookAndFeel
        }

        UIManager.put("Panel.background", BG_APP);
        UIManager.put("OptionPane.background", BG_SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.background", BG_SURFACE);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", BG_INPUT);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", BG_HOVER);
        UIManager.put("ComboBox.selectionForeground", TEXT_PRIMARY);
        UIManager.put("Table.background", BG_SURFACE);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", BG_SELECTED);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("ScrollPane.background", BG_SURFACE);
        UIManager.put("Viewport.background", BG_SURFACE);
    }

    public static JButton createPrimaryButton(String text)
    {
        return createStyledButton(text, ACCENT, ACCENT_HOVER, ACCENT_TEXT);
    }

    public static JButton createSecondaryButton(String text)
    {
        return createStyledButton(text, BG_SURFACE, BG_HOVER, TEXT_PRIMARY);
    }

    public static JButton createDangerButton(String text)
    {
        return createStyledButton(text, new Color(127, 29, 29), LOSS, TEXT_PRIMARY);
    }

    public static JButton createStyledButton(String text, Color bg, Color hoverBg, Color fg)
    {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY_BOLD);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.equals(BG_SURFACE) ? BORDER : bg, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));

        button.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseEntered(MouseEvent e)
            {
                if (button.isEnabled())
                {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                button.setBackground(bg);
            }
        });

        return button;
    }

    public static JTextField createTextField(int columns)
    {
        JTextField field = new JTextField(columns);
        styleTextField(field);
        return field;
    }

    public static void styleTextField(JTextField field)
    {
        field.setFont(FONT_BODY);
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    public static <T> void styleComboBox(JComboBox<T> combo)
    {
        combo.setFont(FONT_BODY);
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1));
    }

    public static JLabel createTitleLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createSectionLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createMutedLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static JPanel createCardPanel()
    {
        JPanel panel = new JPanel();
        panel.setBackground(BG_SURFACE);
        panel.setBorder(createCardBorder());
        return panel;
    }

    public static Border createCardBorder()
    {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        );
    }

    public static void styleTable(JTable table)
    {
        table.setFont(FONT_BODY);
        table.setBackground(BG_SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(BG_SELECTED);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(BG_SURFACE_ALT);
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer defaultRenderer = new StripedCellRenderer();
        table.setDefaultRenderer(Object.class, defaultRenderer);
    }

    public static JScrollPane createStyledScrollPane(Component view)
    {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scroll.getViewport().setBackground(BG_SURFACE);
        scroll.setBackground(BG_SURFACE);
        return scroll;
    }

    public static void applyPadding(JComponent component, int top, int left, int bottom, int right)
    {
        component.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }

    /**
     * Naformátuje peňažnú hodnotu s oddelením tisícov a 2 desatinnými miestami
     */
    public static String formatMoney(BigDecimal amount, String currency)
    {
        if (amount == null)
        {
            return "-";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        String formatted = df.format(amount.setScale(2, RoundingMode.HALF_UP));
        if (currency != null && !currency.isBlank())
        {
            return formatted + " " + currency;
        }
        return formatted;
    }

    /**
     * Naformátuje PnL so znamienkom + pre kladné hodnoty
     */
    public static String formatSignedMoney(BigDecimal amount, String currency)
    {
        if (amount == null)
        {
            return "-";
        }
        String prefix = amount.compareTo(BigDecimal.ZERO) > 0 ? "+" : "";
        return prefix + formatMoney(amount, currency);
    }

    public static String formatNumber(BigDecimal value)
    {
        if (value == null)
        {
            return "-";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    public static String formatDateTime(LocalDateTime dt)
    {
        if (dt == null)
        {
            return "-";
        }
        return DATE_TIME_FORMAT.format(dt);
    }

    /**
     * Základný renderer buniek tabuľky so striedaním riadkov a paddingom
     */
    public static class StripedCellRenderer extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column)
        {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (isSelected)
            {
                c.setBackground(BG_SELECTED);
                c.setForeground(TEXT_PRIMARY);
            }
            else
            {
                c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_SURFACE_ALT);
                c.setForeground(TEXT_PRIMARY);
            }
            return c;
        }
    }
}
