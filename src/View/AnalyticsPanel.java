package View;

import Controller.AnalyticsController;
import Model.Account;
import Model.DashboardStatistics;
import Model.Trade;
import Model.TradeDirection;
import Model.TradeStatus;
import Model.TradingSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Pohľad analytiky s filtrovaním podľa časového obdobia, equity krivkou a rozpadom výkonnosti
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class AnalyticsPanel extends JPanel
{
    private static final long serialVersionUID = 1L;

    private final AnalyticsController analyticsController;

    private final JLabel subtitleLabel;
    private final JTextField fromDateField;
    private final JTextField toDateField;

    private final StatCard netProfitCard;
    private final StatCard winRateCard;
    private final StatCard profitFactorCard;
    private final StatCard tradesCard;
    private final StatCard avgWinCard;
    private final StatCard avgLossCard;
    private final StatCard maxDrawdownCard;
    private final StatCard currentDrawdownCard;

    private final EquityChartPanel equityChart;
    private final DefaultTableModel breakdownModel;

    private Account activeAccount;

    public AnalyticsPanel(AnalyticsController analyticsController)
    {
        this.analyticsController = analyticsController;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Hlavička + obdobie
        JPanel topArea = new JPanel(new BorderLayout(0, 12));
        topArea.setBackground(Theme.BG_APP);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(Theme.BG_APP);
        header.add(Theme.createTitleLabel("Analytika"), BorderLayout.NORTH);
        subtitleLabel = Theme.createMutedLabel("Štatistiky a výkonnosť podľa časového obdobia");
        header.add(subtitleLabel, BorderLayout.SOUTH);
        topArea.add(header, BorderLayout.NORTH);

        JPanel periodBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        periodBar.setBackground(Theme.BG_SURFACE);
        periodBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        fromDateField = Theme.createTextField(9);
        toDateField = Theme.createTextField(9);

        JButton applyBtn = Theme.createPrimaryButton("Použiť");
        applyBtn.addActionListener(e -> applyDateRange());

        JButton allBtn = Theme.createSecondaryButton("Všetko");
        allBtn.addActionListener(e -> setPreset(null, null));

        JButton d7Btn = Theme.createSecondaryButton("7 dní");
        d7Btn.addActionListener(e -> setPreset(LocalDate.now().minusDays(7), LocalDate.now()));

        JButton d30Btn = Theme.createSecondaryButton("30 dní");
        d30Btn.addActionListener(e -> setPreset(LocalDate.now().minusDays(30), LocalDate.now()));

        JButton d90Btn = Theme.createSecondaryButton("90 dní");
        d90Btn.addActionListener(e -> setPreset(LocalDate.now().minusDays(90), LocalDate.now()));

        JButton ytdBtn = Theme.createSecondaryButton("Tento rok");
        ytdBtn.addActionListener(e -> setPreset(LocalDate.now().withDayOfYear(1), LocalDate.now()));

        periodBar.add(createFieldLabel("Od (YYYY-MM-DD):"));
        periodBar.add(fromDateField);
        periodBar.add(createFieldLabel("Do:"));
        periodBar.add(toDateField);
        periodBar.add(applyBtn);
        periodBar.add(allBtn);
        periodBar.add(d7Btn);
        periodBar.add(d30Btn);
        periodBar.add(d90Btn);
        periodBar.add(ytdBtn);

        topArea.add(periodBar, BorderLayout.SOUTH);
        add(topArea, BorderLayout.NORTH);

        // Stred: KPI karty + graf + tabuľka rozpadu
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(Theme.BG_APP);

        JPanel kpiGrid = new JPanel(new GridLayout(2, 4, 12, 12));
        kpiGrid.setBackground(Theme.BG_APP);

        netProfitCard = new StatCard("ČISTÝ ZISK", "-", "Za zvolené obdobie");
        winRateCard = new StatCard("WINRATE", "-", "Výhry / Straty");
        profitFactorCard = new StatCard("PROFIT FACTOR", "-", "Hrubý zisk / strata");
        tradesCard = new StatCard("UZAVRETÉ OBCHODY", "0", "Vyfiltrované celkom: 0");
        avgWinCard = new StatCard("PRIEMERNÝ ZISK", "-", "Na ziskový obchod");
        avgLossCard = new StatCard("PRIEMERNÁ STRATA", "-", "Na stratový obchod");
        maxDrawdownCard = new StatCard("MAX DRAWDOWN", "-", "V zvolenom období");
        currentDrawdownCard = new StatCard("AKTUÁLNY DRAWDOWN", "-", "Oproti maximu");

        kpiGrid.add(netProfitCard);
        kpiGrid.add(winRateCard);
        kpiGrid.add(profitFactorCard);
        kpiGrid.add(tradesCard);
        kpiGrid.add(avgWinCard);
        kpiGrid.add(avgLossCard);
        kpiGrid.add(maxDrawdownCard);
        kpiGrid.add(currentDrawdownCard);
        center.add(kpiGrid, BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(0, 14));
        lower.setBackground(Theme.BG_APP);

        JPanel chartCard = new JPanel(new BorderLayout(0, 8));
        chartCard.setBackground(Theme.BG_SURFACE);
        chartCard.setBorder(Theme.createCardBorder());
        chartCard.add(Theme.createSectionLabel("Equity krivka za obdobie"), BorderLayout.NORTH);
        equityChart = new EquityChartPanel();
        chartCard.add(equityChart, BorderLayout.CENTER);
        lower.add(chartCard, BorderLayout.CENTER);

        JPanel breakdownCard = new JPanel(new BorderLayout(0, 8));
        breakdownCard.setBackground(Theme.BG_SURFACE);
        breakdownCard.setBorder(Theme.createCardBorder());
        breakdownCard.setPreferredSize(new Dimension(600, 210));
        breakdownCard.add(Theme.createSectionLabel("Rozpad výkonnosti (Session a Smer)"), BorderLayout.NORTH);

        breakdownModel = new DefaultTableModel(
                new String[]{"Kategória", "Uzavreté obchody", "Výhry", "Straty", "Winrate", "Čistý zisk (PnL)"}, 0
        )
        {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };
        JTable breakdownTable = new JTable(breakdownModel);
        Theme.styleTable(breakdownTable);
        JScrollPane breakdownScroll = Theme.createStyledScrollPane(breakdownTable);
        breakdownCard.add(breakdownScroll, BorderLayout.CENTER);
        lower.add(breakdownCard, BorderLayout.SOUTH);

        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }

    private void setPreset(LocalDate from, LocalDate to)
    {
        fromDateField.setText(from != null ? Theme.DATE_FORMAT.format(from) : "");
        toDateField.setText(to != null ? Theme.DATE_FORMAT.format(to) : "");
        applyDateRange();
    }

    private void applyDateRange()
    {
        try
        {
            LocalDate from = parseOptionalDate(fromDateField.getText(), "Od");
            LocalDate to = parseOptionalDate(toDateField.getText(), "Do");
            analyticsController.filterByPeriod(from, to);
            renderData();
        }
        catch (IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Neplatné obdobie", JOptionPane.WARNING_MESSAGE);
        }
    }

    private LocalDate parseOptionalDate(String raw, String fieldName)
    {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty())
        {
            return null;
        }
        try
        {
            return LocalDate.parse(text, Theme.DATE_FORMAT);
        }
        catch (DateTimeParseException ex)
        {
            throw new IllegalArgumentException("Pole '" + fieldName + "' musí byť vo formáte YYYY-MM-DD.");
        }
    }

    public void updateView(Account activeAccount)
    {
        this.activeAccount = activeAccount;
        if (analyticsController.getPeriodFrom() != null)
        {
            fromDateField.setText(Theme.DATE_FORMAT.format(analyticsController.getPeriodFrom()));
        }
        else
        {
            fromDateField.setText("");
        }
        if (analyticsController.getPeriodTo() != null)
        {
            toDateField.setText(Theme.DATE_FORMAT.format(analyticsController.getPeriodTo()));
        }
        else
        {
            toDateField.setText("");
        }
        renderData();
    }

    private void renderData()
    {
        if (activeAccount == null)
        {
            subtitleLabel.setText("Nie je vybraný žiadny účet.");
            netProfitCard.setValue("-", Theme.TEXT_SECONDARY);
            winRateCard.setValue("-", Theme.TEXT_SECONDARY);
            profitFactorCard.setValue("-", Theme.TEXT_SECONDARY);
            tradesCard.setValue("0", Theme.TEXT_PRIMARY);
            avgWinCard.setValue("-", Theme.TEXT_SECONDARY);
            avgLossCard.setValue("-", Theme.TEXT_SECONDARY);
            maxDrawdownCard.setValue("-", Theme.TEXT_SECONDARY);
            currentDrawdownCard.setValue("-", Theme.TEXT_SECONDARY);
            equityChart.setData(new ArrayList<>(), BigDecimal.ZERO, "USD");
            breakdownModel.setRowCount(0);
            return;
        }

        String currency = activeAccount.getCurrency() != null ? activeAccount.getCurrency() : "USD";
        DashboardStatistics stats = analyticsController.getStatistics();
        List<Trade> filtered = analyticsController.getFilteredTrades();

        String periodDesc = (analyticsController.getPeriodFrom() == null && analyticsController.getPeriodTo() == null)
                ? "Celé obdobie"
                : (analyticsController.getPeriodFrom() != null ? analyticsController.getPeriodFrom().toString() : "začiatok")
                + " → "
                + (analyticsController.getPeriodTo() != null ? analyticsController.getPeriodTo().toString() : "dnes");
        subtitleLabel.setText("Účet: " + activeAccount.getName() + "  •  Obdobie: " + periodDesc);

        BigDecimal net = stats.getNetProfit() != null ? stats.getNetProfit() : BigDecimal.ZERO;
        Color netColor = net.compareTo(BigDecimal.ZERO) > 0
                ? Theme.PROFIT
                : (net.compareTo(BigDecimal.ZERO) < 0 ? Theme.LOSS : Theme.TEXT_PRIMARY);
        netProfitCard.setValue(Theme.formatSignedMoney(net, currency), netColor);

        BigDecimal wr = stats.getWinRate() != null ? stats.getWinRate() : BigDecimal.ZERO;
        winRateCard.setValue(wr.toPlainString() + " %",
                stats.getTotalTrades() > 0 && wr.compareTo(new BigDecimal("50")) >= 0 ? Theme.PROFIT : Theme.WARNING);
        winRateCard.setSubtitle("Výhry: " + stats.getWinningTrades() + "  |  Straty: " + stats.getLosingTrades());

        if (stats.getProfitFactor() == null)
        {
            profitFactorCard.setValue("∞", Theme.PROFIT);
        }
        else
        {
            BigDecimal pf = stats.getProfitFactor();
            Color pfColor = pf.compareTo(BigDecimal.ONE) >= 0 ? Theme.PROFIT : Theme.LOSS;
            profitFactorCard.setValue(pf.toPlainString(), stats.getTotalTrades() > 0 ? pfColor : Theme.TEXT_SECONDARY);
        }

        tradesCard.setValue(String.valueOf(stats.getTotalTrades()), Theme.TEXT_PRIMARY);
        tradesCard.setSubtitle("Vyfiltrovaných záznamov: " + filtered.size());

        avgWinCard.setValue(Theme.formatMoney(stats.getAverageWin(), currency), Theme.PROFIT);
        avgLossCard.setValue(Theme.formatMoney(stats.getAverageLoss(), currency), Theme.LOSS);

        BigDecimal maxDd = analyticsController.getMaxDrawdown();
        BigDecimal curDd = analyticsController.getCurrentDrawdown();
        maxDrawdownCard.setValue(Theme.formatMoney(maxDd, currency),
                maxDd != null && maxDd.compareTo(BigDecimal.ZERO) > 0 ? Theme.LOSS : Theme.TEXT_PRIMARY);
        currentDrawdownCard.setValue(Theme.formatMoney(curDd, currency),
                curDd != null && curDd.compareTo(BigDecimal.ZERO) > 0 ? Theme.WARNING : Theme.PROFIT);

        equityChart.setData(analyticsController.getEquityCurve(), activeAccount.getInitialBalance(), currency);

        populateBreakdown(filtered, currency);
    }

    private void populateBreakdown(List<Trade> trades, String currency)
    {
        breakdownModel.setRowCount(0);

        List<Trade> closed = new ArrayList<>();
        for (Trade t : trades)
        {
            if (t.getStatus() == TradeStatus.CLOSED)
            {
                closed.add(t);
            }
        }

        for (TradeDirection dir : TradeDirection.values())
        {
            List<Trade> group = new ArrayList<>();
            for (Trade t : closed)
            {
                if (t.getDirection() == dir)
                {
                    group.add(t);
                }
            }
            addBreakdownRow("Smer: " + dir.name(), group, currency);
        }

        for (TradingSession session : TradingSession.values())
        {
            List<Trade> group = new ArrayList<>();
            for (Trade t : closed)
            {
                if (t.getSession() == session)
                {
                    group.add(t);
                }
            }
            addBreakdownRow("Session: " + session.name(), group, currency);
        }
    }

    private void addBreakdownRow(String label, List<Trade> group, String currency)
    {
        int total = group.size();
        int wins = 0;
        int losses = 0;
        BigDecimal pnlSum = BigDecimal.ZERO;

        for (Trade t : group)
        {
            BigDecimal pnl = t.getPnl() != null ? t.getPnl() : t.calculatePnl();
            if (pnl == null)
            {
                pnl = BigDecimal.ZERO;
            }
            pnlSum = pnlSum.add(pnl);
            if (pnl.compareTo(BigDecimal.ZERO) > 0)
            {
                wins++;
            }
            else if (pnl.compareTo(BigDecimal.ZERO) < 0)
            {
                losses++;
            }
        }

        String winRateStr = total == 0
                ? "0.00 %"
                : BigDecimal.valueOf(wins * 100L)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                .toPlainString() + " %";

        breakdownModel.addRow(new Object[]{
                label,
                total,
                wins,
                losses,
                winRateStr,
                Theme.formatSignedMoney(pnlSum, currency)
        });
    }
}
