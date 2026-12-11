package View;

import Controller.DashboardController;
import Model.Account;
import Model.DashboardStatistics;
import Model.Trade;
import Service.AccountService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pohľad hlavného dashboardu so štatistikami, equity krivkou a poslednými obchodmi
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class DashboardPanel extends JPanel
{
    private static final long serialVersionUID = 1L;
    private static final int RECENT_TRADES_LIMIT = 8;

    private final DashboardController dashboardController;
    private final AccountService accountService;

    private final JLabel accountInfoLabel;
    private final JPanel noAccountBanner;
    private final StatCard netProfitCard;
    private final StatCard balanceCard;
    private final StatCard winRateCard;
    private final StatCard profitFactorCard;
    private final StatCard totalTradesCard;
    private final StatCard avgWinLossCard;
    private final StatCard maxDrawdownCard;
    private final StatCard currentDrawdownCard;

    private final EquityChartPanel equityChart;
    private final TradeTableModel recentModel;

    public DashboardPanel(DashboardController dashboardController,
                          AccountService accountService,
                          Runnable onCreateAccount)
    {
        this.dashboardController = dashboardController;
        this.accountService = accountService;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Hlavička + banner pre prázdny stav (bez účtu)
        JPanel topArea = new JPanel(new BorderLayout(0, 12));
        topArea.setBackground(Theme.BG_APP);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(Theme.BG_APP);
        header.add(Theme.createTitleLabel("Dashboard"), BorderLayout.NORTH);
        accountInfoLabel = Theme.createMutedLabel("Nie je vybraný žiadny účet");
        header.add(accountInfoLabel, BorderLayout.SOUTH);
        topArea.add(header, BorderLayout.NORTH);

        noAccountBanner = new JPanel(new BorderLayout(12, 0));
        noAccountBanner.setBackground(Theme.BG_SURFACE);
        noAccountBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel bannerText = new JLabel("Zatiaľ nemáte vytvorený žiadny obchodný účet. Vytvorte si prvý účet pre sledovanie obchodov.");
        bannerText.setFont(Theme.FONT_BODY);
        bannerText.setForeground(Theme.TEXT_PRIMARY);
        JButton createFirstBtn = Theme.createPrimaryButton("+ Vytvoriť prvý účet");
        createFirstBtn.addActionListener(e -> onCreateAccount.run());
        JPanel bannerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bannerActions.setBackground(Theme.BG_SURFACE);
        bannerActions.add(createFirstBtn);
        noAccountBanner.add(bannerText, BorderLayout.CENTER);
        noAccountBanner.add(bannerActions, BorderLayout.EAST);
        noAccountBanner.setVisible(false);
        topArea.add(noAccountBanner, BorderLayout.SOUTH);

        add(topArea, BorderLayout.NORTH);

        // Stred: KPI karty + Equity krivka + Posledné obchody
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(Theme.BG_APP);

        JPanel kpiGrid = new JPanel(new GridLayout(2, 4, 12, 12));
        kpiGrid.setBackground(Theme.BG_APP);

        netProfitCard = new StatCard("ČISTÝ ZISK (NET PROFIT)", "-", "Uzavreté obchody");
        balanceCard = new StatCard("AKTUÁLNY ZOSTATOK", "-", "Počiatočný: -");
        winRateCard = new StatCard("WINRATE", "-", "Výhry / Prehry");
        profitFactorCard = new StatCard("PROFIT FACTOR", "-", "Hrubý zisk / strata");
        totalTradesCard = new StatCard("UZAVRETÉ OBCHODY", "0", "Celkom v účte: 0");
        avgWinLossCard = new StatCard("PRIEM. ZISK / STRATA", "-", "Priemer na obchod");
        maxDrawdownCard = new StatCard("MAX DRAWDOWN", "-", "Najväčší pokles z vrcholu");
        currentDrawdownCard = new StatCard("AKTUÁLNY DRAWDOWN", "-", "Pokles oproti maximu");

        kpiGrid.add(netProfitCard);
        kpiGrid.add(balanceCard);
        kpiGrid.add(winRateCard);
        kpiGrid.add(profitFactorCard);
        kpiGrid.add(totalTradesCard);
        kpiGrid.add(avgWinLossCard);
        kpiGrid.add(maxDrawdownCard);
        kpiGrid.add(currentDrawdownCard);

        center.add(kpiGrid, BorderLayout.NORTH);

        // Graf + tabuľka posledných obchodov
        JPanel chartsAndTable = new JPanel(new BorderLayout(0, 16));
        chartsAndTable.setBackground(Theme.BG_APP);

        JPanel chartCard = new JPanel(new BorderLayout(0, 10));
        chartCard.setBackground(Theme.BG_SURFACE);
        chartCard.setBorder(Theme.createCardBorder());
        chartCard.add(Theme.createSectionLabel("Equity krivka"), BorderLayout.NORTH);
        equityChart = new EquityChartPanel();
        chartCard.add(equityChart, BorderLayout.CENTER);
        chartsAndTable.add(chartCard, BorderLayout.CENTER);

        JPanel recentCard = new JPanel(new BorderLayout(0, 10));
        recentCard.setBackground(Theme.BG_SURFACE);
        recentCard.setBorder(Theme.createCardBorder());
        recentCard.setPreferredSize(new Dimension(600, 220));
        recentCard.add(Theme.createSectionLabel("Posledné obchody"), BorderLayout.NORTH);

        recentModel = new TradeTableModel();
        JTable recentTable = new JTable(recentModel);
        TradeTableModel.configureTable(recentTable, recentModel);
        JScrollPane scroll = Theme.createStyledScrollPane(recentTable);
        recentCard.add(scroll, BorderLayout.CENTER);
        chartsAndTable.add(recentCard, BorderLayout.SOUTH);

        center.add(chartsAndTable, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    /**
     * Aktualizuje zobrazené dáta dashboardu podľa vybraného účtu a vypočítaných štatistík
     */
    public void updateView(Account activeAccount)
    {
        if (activeAccount == null)
        {
            noAccountBanner.setVisible(true);
            accountInfoLabel.setText("Vytvorte alebo vyberte obchodný účet v sekcii Účty.");
            netProfitCard.setValue("-", Theme.TEXT_SECONDARY);
            balanceCard.setValue("-", Theme.TEXT_SECONDARY);
            balanceCard.setSubtitle("Počiatočný: -");
            winRateCard.setValue("-", Theme.TEXT_SECONDARY);
            winRateCard.setSubtitle("Výhry / Prehry");
            profitFactorCard.setValue("-", Theme.TEXT_SECONDARY);
            totalTradesCard.setValue("0", Theme.TEXT_PRIMARY);
            totalTradesCard.setSubtitle("Celkom v účte: 0");
            avgWinLossCard.setValue("-", Theme.TEXT_SECONDARY);
            maxDrawdownCard.setValue("-", Theme.TEXT_SECONDARY);
            currentDrawdownCard.setValue("-", Theme.TEXT_SECONDARY);
            equityChart.setData(new ArrayList<>(), BigDecimal.ZERO, "USD");
            recentModel.setTrades(new ArrayList<>(), "USD");
            return;
        }

        noAccountBanner.setVisible(false);
        String currency = activeAccount.getCurrency() != null ? activeAccount.getCurrency() : "USD";
        DashboardStatistics stats = dashboardController.getStatistics();
        BigDecimal currentBalance = accountService.calculateBalance(activeAccount.getId());
        BigDecimal maxDd = dashboardController.getMaxDrawdown();
        BigDecimal curDd = dashboardController.getCurrentDrawdown();
        List<Trade> allTrades = dashboardController.getTrades();

        accountInfoLabel.setText(activeAccount.getName() + "  •  " + activeAccount.getBroker()
                + "  •  Mena: " + currency);

        BigDecimal netProfit = stats.getNetProfit() != null ? stats.getNetProfit() : BigDecimal.ZERO;
        Color netColor = netProfit.compareTo(BigDecimal.ZERO) > 0
                ? Theme.PROFIT
                : (netProfit.compareTo(BigDecimal.ZERO) < 0 ? Theme.LOSS : Theme.TEXT_PRIMARY);
        netProfitCard.setValue(Theme.formatSignedMoney(netProfit, currency), netColor);
        netProfitCard.setSubtitle("Z " + stats.getTotalTrades() + " uzavretých obchodov");

        balanceCard.setValue(Theme.formatMoney(currentBalance, currency), Theme.TEXT_PRIMARY);
        balanceCard.setSubtitle("Počiatočný: " + Theme.formatMoney(activeAccount.getInitialBalance(), currency));

        BigDecimal winRate = stats.getWinRate() != null ? stats.getWinRate() : BigDecimal.ZERO;
        Color wrColor = winRate.compareTo(new BigDecimal("50")) >= 0 ? Theme.PROFIT : Theme.WARNING;
        winRateCard.setValue(winRate.toPlainString() + " %", stats.getTotalTrades() > 0 ? wrColor : Theme.TEXT_SECONDARY);
        winRateCard.setSubtitle("Výhry: " + stats.getWinningTrades() + "  |  Straty: " + stats.getLosingTrades());

        if (stats.getProfitFactor() == null)
        {
            profitFactorCard.setValue("∞", Theme.PROFIT);
            profitFactorCard.setSubtitle("Žiadne stratové obchody");
        }
        else
        {
            BigDecimal pf = stats.getProfitFactor();
            Color pfColor = pf.compareTo(BigDecimal.ONE) >= 0 ? Theme.PROFIT : Theme.LOSS;
            profitFactorCard.setValue(pf.toPlainString(), stats.getTotalTrades() > 0 ? pfColor : Theme.TEXT_SECONDARY);
            profitFactorCard.setSubtitle("Hrubý zisk / hrubá strata");
        }

        totalTradesCard.setValue(String.valueOf(stats.getTotalTrades()), Theme.TEXT_PRIMARY);
        totalTradesCard.setSubtitle("Celkom záznamov: " + allTrades.size());

        avgWinLossCard.setValue(
                Theme.formatNumber(stats.getAverageWin()) + " / " + Theme.formatNumber(stats.getAverageLoss()),
                Theme.TEXT_PRIMARY
        );
        avgWinLossCard.setSubtitle("Priem. zisk / priem. strata (" + currency + ")");

        maxDrawdownCard.setValue(Theme.formatMoney(maxDd, currency),
                maxDd != null && maxDd.compareTo(BigDecimal.ZERO) > 0 ? Theme.LOSS : Theme.TEXT_PRIMARY);
        currentDrawdownCard.setValue(Theme.formatMoney(curDd, currency),
                curDd != null && curDd.compareTo(BigDecimal.ZERO) > 0 ? Theme.WARNING : Theme.PROFIT);

        equityChart.setData(dashboardController.getEquityCurve(), activeAccount.getInitialBalance(), currency);

        // Posledné obchody zoradené od najnovšieho
        List<Trade> sorted = new ArrayList<>(allTrades);
        sorted.sort(new Comparator<Trade>()
        {
            @Override
            public int compare(Trade a, Trade b)
            {
                LocalDateTime t1 = a.getOpenTime();
                LocalDateTime t2 = b.getOpenTime();
                if (t1 == null && t2 == null)
                {
                    return 0;
                }
                if (t1 == null)
                {
                    return 1;
                }
                if (t2 == null)
                {
                    return -1;
                }
                return t2.compareTo(t1);
            }
        });
        if (sorted.size() > RECENT_TRADES_LIMIT)
        {
            sorted = new ArrayList<>(sorted.subList(0, RECENT_TRADES_LIMIT));
        }
        recentModel.setTrades(sorted, currency);
    }
}
