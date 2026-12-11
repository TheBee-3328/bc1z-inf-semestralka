package View;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * KPI karta pre zobrazenie kľúčovej metriky (názov, hodnota, podnadpis)
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class StatCard extends JPanel
{
    private static final long serialVersionUID = 1L;

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public StatCard(String title, String initialValue, String initialSubtitle)
    {
        setLayout(new BorderLayout(0, 6));
        setBackground(Theme.BG_SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        setPreferredSize(new Dimension(180, 96));

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SMALL);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(Theme.FONT_KPI);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        subtitleLabel = new JLabel(initialSubtitle != null ? initialSubtitle : " ");
        subtitleLabel.setFont(Theme.FONT_SMALL);
        subtitleLabel.setForeground(Theme.TEXT_MUTED);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);
    }

    public void setValue(String value)
    {
        valueLabel.setText(value);
    }

    public void setValue(String value, Color color)
    {
        valueLabel.setText(value);
        valueLabel.setForeground(color != null ? color : Theme.TEXT_PRIMARY);
    }

    public void setSubtitle(String subtitle)
    {
        subtitleLabel.setText(subtitle != null && !subtitle.isEmpty() ? subtitle : " ");
    }

    public void setTitle(String title)
    {
        titleLabel.setText(title);
    }
}
