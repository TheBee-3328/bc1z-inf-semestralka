package View;

import Model.EquityPoint;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Vlastný Java2D graf pre vykreslenie equity krivky s interaktívnym tooltipom
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class EquityChartPanel extends JPanel
{
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter AXIS_DATE_FMT = DateTimeFormatter.ofPattern("dd.MM");
    private static final DateTimeFormatter TOOLTIP_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private List<EquityPoint> points = new ArrayList<>();
    private BigDecimal initialBalance = BigDecimal.ZERO;
    private String currency = "USD";
    private int hoveredIndex = -1;

    public EquityChartPanel()
    {
        setBackground(Theme.BG_SURFACE);
        setPreferredSize(new Dimension(600, 260));
        setMinimumSize(new Dimension(300, 180));

        MouseAdapter mouseHandler = new MouseAdapter()
        {
            @Override
            public void mouseMoved(MouseEvent e)
            {
                updateHoveredIndex(e.getX());
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                if (hoveredIndex != -1)
                {
                    hoveredIndex = -1;
                    repaint();
                }
            }
        };
        addMouseMotionListener(mouseHandler);
        addMouseListener(mouseHandler);
    }

    public void setData(List<EquityPoint> points, BigDecimal initialBalance, String currency)
    {
        this.points = points != null ? new ArrayList<>(points) : new ArrayList<>();
        this.initialBalance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        this.currency = currency != null ? currency : "USD";
        this.hoveredIndex = -1;
        repaint();
    }

    private void updateHoveredIndex(int mouseX)
    {
        int totalPoints = points.size() + 1; // vrátane počiatočného bodu
        if (points.isEmpty())
        {
            hoveredIndex = -1;
            return;
        }
        int padLeft = 74;
        int padRight = 24;
        int plotW = getWidth() - padLeft - padRight;
        if (plotW <= 0)
        {
            return;
        }

        int bestIdx = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < totalPoints; i++)
        {
            double x = padLeft + (totalPoints == 1 ? plotW / 2.0 : (double) i * plotW / (totalPoints - 1));
            double dist = Math.abs(mouseX - x);
            if (dist < bestDist)
            {
                bestDist = dist;
                bestIdx = i;
            }
        }
        int newIdx = bestDist <= 32 ? bestIdx : -1;
        if (newIdx != hoveredIndex)
        {
            hoveredIndex = newIdx;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try
        {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (points.isEmpty())
            {
                drawEmptyState(g2, w, h);
                return;
            }

            // Zostavíme hodnoty vrátane počiatočného zostatku
            int count = points.size() + 1;
            double[] values = new double[count];
            String[] labels = new String[count];
            values[0] = initialBalance.doubleValue();
            labels[0] = "Štart";
            for (int i = 0; i < points.size(); i++)
            {
                EquityPoint pt = points.get(i);
                values[i + 1] = pt.getBalance() != null ? pt.getBalance().doubleValue() : values[i];
                labels[i + 1] = pt.getTimestamp() != null ? AXIS_DATE_FMT.format(pt.getTimestamp()) : "#" + (i + 1);
            }

            double minVal = values[0];
            double maxVal = values[0];
            for (double v : values)
            {
                if (v < minVal)
                {
                    minVal = v;
                }
                if (v > maxVal)
                {
                    maxVal = v;
                }
            }
            double range = maxVal - minVal;
            if (range < 1e-6)
            {
                range = Math.max(Math.abs(maxVal) * 0.1, 100.0);
                minVal -= range / 2.0;
                maxVal += range / 2.0;
            }
            else
            {
                double margin = range * 0.12;
                minVal -= margin;
                maxVal += margin;
                range = maxVal - minVal;
            }

            int padLeft = 74;
            int padRight = 24;
            int padTop = 20;
            int padBottom = 34;
            int plotW = Math.max(10, w - padLeft - padRight);
            int plotH = Math.max(10, h - padTop - padBottom);

            // Horizontálna mriežka + Y popisky
            int gridLines = 4;
            g2.setFont(Theme.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i <= gridLines; i++)
            {
                double frac = (double) i / gridLines;
                int y = padTop + (int) Math.round(frac * plotH);
                double val = maxVal - frac * range;

                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(padLeft, y, padLeft + plotW, y);

                String yText = String.format("%.0f", val);
                g2.setColor(Theme.TEXT_MUTED);
                int textW = fm.stringWidth(yText);
                g2.drawString(yText, padLeft - textW - 8, y + fm.getAscent() / 2 - 1);
            }

            // Referenčná čiara počiatočného zostatku
            double startY = padTop + (maxVal - values[0]) / range * plotH;
            g2.setColor(new Color(148, 163, 184, 90));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                    0, new float[]{4f, 4f}, 0));
            g2.drawLine(padLeft, (int) Math.round(startY), padLeft + plotW, (int) Math.round(startY));

            // Vypočítame súradnice bodov
            double[] xs = new double[count];
            double[] ys = new double[count];
            for (int i = 0; i < count; i++)
            {
                xs[i] = padLeft + (count == 1 ? plotW / 2.0 : (double) i * plotW / (count - 1));
                ys[i] = padTop + (maxVal - values[i]) / range * plotH;
            }

            boolean isPositive = values[count - 1] >= values[0];
            Color lineColor = isPositive ? Theme.PROFIT : Theme.LOSS;
            Color fillTop = new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 75);
            Color fillBottom = new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 5);

            // Výplň pod krivkou
            Path2D.Double area = new Path2D.Double();
            area.moveTo(xs[0], padTop + plotH);
            for (int i = 0; i < count; i++)
            {
                area.lineTo(xs[i], ys[i]);
            }
            area.lineTo(xs[count - 1], padTop + plotH);
            area.closePath();
            g2.setPaint(new GradientPaint(0, padTop, fillTop, 0, padTop + plotH, fillBottom));
            g2.fill(area);

            // Samotná krivka
            Path2D.Double line = new Path2D.Double();
            line.moveTo(xs[0], ys[0]);
            for (int i = 1; i < count; i++)
            {
                line.lineTo(xs[i], ys[i]);
            }
            g2.setColor(lineColor);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);

            // Body na krivke (ak ich nie je príliš veľa)
            if (count <= 40)
            {
                for (int i = 0; i < count; i++)
                {
                    int px = (int) Math.round(xs[i]);
                    int py = (int) Math.round(ys[i]);
                    g2.setColor(Theme.BG_SURFACE);
                    g2.fillOval(px - 4, py - 4, 8, 8);
                    g2.setColor(lineColor);
                    g2.fillOval(px - 3, py - 3, 6, 6);
                }
            }

            // Popisky na X osi (max 6 rovnomerne rozložených)
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_SMALL);
            int step = Math.max(1, (int) Math.ceil((double) count / 6.0));
            for (int i = 0; i < count; i += step)
            {
                int textW = fm.stringWidth(labels[i]);
                int tx = Math.max(padLeft, Math.min(w - padRight - textW, (int) Math.round(xs[i]) - textW / 2));
                g2.drawString(labels[i], tx, h - 10);
            }

            // Hover indikátor + tooltip
            if (hoveredIndex >= 0 && hoveredIndex < count)
            {
                int hx = (int) Math.round(xs[hoveredIndex]);
                int hy = (int) Math.round(ys[hoveredIndex]);

                g2.setColor(new Color(248, 250, 252, 80));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(hx, padTop, hx, padTop + plotH);

                g2.setColor(Theme.ACCENT);
                g2.fillOval(hx - 5, hy - 5, 10, 10);
                g2.setColor(Theme.BG_SURFACE);
                g2.fillOval(hx - 2, hy - 2, 4, 4);

                String line1 = hoveredIndex == 0
                        ? "Počiatočný zostatok"
                        : (points.get(hoveredIndex - 1).getTimestamp() != null
                        ? TOOLTIP_DATE_FMT.format(points.get(hoveredIndex - 1).getTimestamp())
                        : "Obchod #" + hoveredIndex);
                BigDecimal bal = hoveredIndex == 0
                        ? initialBalance
                        : points.get(hoveredIndex - 1).getBalance();
                String line2 = Theme.formatMoney(bal, currency);

                g2.setFont(Theme.FONT_SMALL);
                FontMetrics tfm = g2.getFontMetrics();
                int boxW = Math.max(tfm.stringWidth(line1), tfm.stringWidth(line2)) + 20;
                int boxH = 42;
                int bx = hx + 12;
                if (bx + boxW > w - padRight)
                {
                    bx = hx - boxW - 12;
                }
                int by = Math.max(padTop, hy - boxH / 2);

                g2.setColor(Theme.BG_SIDEBAR);
                g2.fillRoundRect(bx, by, boxW, boxH, 8, 8);
                g2.setColor(Theme.BORDER_LIGHT);
                g2.drawRoundRect(bx, by, boxW, boxH, 8, 8);

                g2.setColor(Theme.TEXT_SECONDARY);
                g2.drawString(line1, bx + 10, by + 16);
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.setFont(Theme.FONT_BODY_BOLD);
                g2.drawString(line2, bx + 10, by + 33);
            }
        }
        finally
        {
            g2.dispose();
        }
    }

    private void drawEmptyState(Graphics2D g2, int w, int h)
    {
        g2.setColor(Theme.TEXT_MUTED);
        g2.setFont(Theme.FONT_BODY);
        String msg = "Zatiaľ nie sú k dispozícii žiadne uzavreté obchody pre equity krivku";
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(msg)) / 2;
        int ty = (h + fm.getAscent()) / 2;
        g2.drawString(msg, Math.max(10, tx), ty);
    }
}
