package View;

import Controller.AccountController;
import Controller.AnalyticsController;
import Controller.DashboardController;
import Controller.MainController;
import Controller.TradeController;
import Model.Account;
import Model.Trade;
import Service.AccountService;
import Service.ImportService;
import Service.TradeService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Hlavné okno aplikácie TheBee Trading Journal so sidebar navigáciou a prepínaním pohľadov
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class MainFrame extends JFrame
{
    private static final long serialVersionUID = 1L;

    private static final String VIEW_DASHBOARD = "DASHBOARD";
    private static final String VIEW_TRADES = "TRADES";
    private static final String VIEW_ANALYTICS = "ANALYTICS";
    private static final String VIEW_ACCOUNTS = "ACCOUNTS";

    private final MainController mainController;
    private final AccountController accountController;
    private final TradeController tradeController;
    private final DashboardController dashboardController;
    private final AnalyticsController analyticsController;
    private final AccountService accountService;
    private final TradeService tradeService;

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private final DashboardPanel dashboardPanel;
    private final TradesPanel tradesPanel;
    private final AnalyticsPanel analyticsPanel;
    private final AccountsPanel accountsPanel;

    private final JComboBox<AccountItem> accountCombo;
    private final JLabel sidebarBalanceLabel;
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private String currentView = VIEW_DASHBOARD;
    private boolean suppressAccountComboEvents;

    public MainFrame(MainController mainController,
                     AccountController accountController,
                     TradeController tradeController,
                     DashboardController dashboardController,
                     AnalyticsController analyticsController,
                     AccountService accountService,
                     TradeService tradeService,
                     ImportService importService)
    {
        super("TheBee Trading Journal");
        this.mainController = mainController;
        this.accountController = accountController;
        this.tradeController = tradeController;
        this.dashboardController = dashboardController;
        this.analyticsController = analyticsController;
        this.accountService = accountService;
        this.tradeService = tradeService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_APP);

        // Sidebar
        accountCombo = new JComboBox<>();
        Theme.styleComboBox(accountCombo);
        accountCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        accountCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountCombo.addActionListener(e -> onAccountComboChanged());

        sidebarBalanceLabel = new JLabel("Zostatok: -");
        sidebarBalanceLabel.setFont(Theme.FONT_SMALL);
        sidebarBalanceLabel.setForeground(Theme.TEXT_SECONDARY);
        sidebarBalanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(buildSidebar(), BorderLayout.WEST);

        // Obsah (CardLayout)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_APP);

        dashboardPanel = new DashboardPanel(dashboardController, accountService, this::openCreateAccount);
        tradesPanel = new TradesPanel(tradeController, tradeService, importService, this::refreshAll);
        analyticsPanel = new AnalyticsPanel(analyticsController);
        accountsPanel = new AccountsPanel(
                accountController,
                accountService,
                tradeService,
                this::selectAccountById,
                this::refreshAll
        );

        contentPanel.add(dashboardPanel, VIEW_DASHBOARD);
        contentPanel.add(tradesPanel, VIEW_TRADES);
        contentPanel.add(analyticsPanel, VIEW_ANALYTICS);
        contentPanel.add(accountsPanel, VIEW_ACCOUNTS);

        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        // Počiatočné načítanie dát
        dashboardController.initialize();
        refreshAll();
        switchView(VIEW_DASHBOARD);
    }

    private JPanel buildSidebar()
    {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 800));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Theme.BG_SIDEBAR);
        top.setBorder(BorderFactory.createEmptyBorder(22, 18, 18, 18));

        // Logo / názov
        JLabel brandLabel = new JLabel("TheBee");
        brandLabel.setFont(Theme.FONT_BRAND);
        brandLabel.setForeground(Theme.ACCENT);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subBrandLabel = new JLabel("Trading Journal");
        subBrandLabel.setFont(Theme.FONT_SMALL);
        subBrandLabel.setForeground(Theme.TEXT_SECONDARY);
        subBrandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(brandLabel);
        top.add(Box.createVerticalStrut(2));
        top.add(subBrandLabel);
        top.add(Box.createVerticalStrut(22));

        // Výber aktívneho účtu
        JLabel accHeading = new JLabel("AKTÍVNY ÚČET");
        accHeading.setFont(Theme.FONT_SMALL);
        accHeading.setForeground(Theme.TEXT_MUTED);
        accHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(accHeading);
        top.add(Box.createVerticalStrut(6));
        top.add(accountCombo);
        top.add(Box.createVerticalStrut(6));
        top.add(sidebarBalanceLabel);
        top.add(Box.createVerticalStrut(10));

        JButton newAccountBtn = Theme.createPrimaryButton("+ Nový účet");
        newAccountBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        newAccountBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        newAccountBtn.addActionListener(e -> openCreateAccount());
        top.add(newAccountBtn);
        top.add(Box.createVerticalStrut(22));

        // Navigácia
        JLabel navHeading = new JLabel("NAVIGÁCIA");
        navHeading.setFont(Theme.FONT_SMALL);
        navHeading.setForeground(Theme.TEXT_MUTED);
        navHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(navHeading);
        top.add(Box.createVerticalStrut(8));

        addNavButton(top, VIEW_DASHBOARD, "Dashboard");
        addNavButton(top, VIEW_TRADES, "Obchody");
        addNavButton(top, VIEW_ANALYTICS, "Analytika");
        addNavButton(top, VIEW_ACCOUNTS, "Účty");

        sidebar.add(top, BorderLayout.NORTH);

        // Pätička sidebaru
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.BG_SIDEBAR);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 18, 16, 18));
        JLabel versionLabel = new JLabel("v1.0.0  •  Swing UI");
        versionLabel.setFont(Theme.FONT_SMALL);
        versionLabel.setForeground(Theme.TEXT_MUTED);
        footer.add(versionLabel, BorderLayout.WEST);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavButton(JPanel container, String viewKey, String label)
    {
        JButton btn = new JButton(label);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> switchView(viewKey));

        navButtons.put(viewKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private void updateNavStyles()
    {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet())
        {
            boolean active = entry.getKey().equals(currentView);
            JButton btn = entry.getValue();
            if (active)
            {
                btn.setBackground(Theme.BG_SURFACE);
                btn.setForeground(Theme.ACCENT);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.ACCENT),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
            }
            else
            {
                btn.setBackground(Theme.BG_SIDEBAR);
                btn.setForeground(Theme.TEXT_SECONDARY);
                btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 12));
            }
        }
    }

    private void openCreateAccount()
    {
        accountsPanel.openCreateAccountDialog();
    }

    private void switchView(String viewKey)
    {
        this.currentView = viewKey;
        updateNavStyles();
        refreshCurrentView();
        cardLayout.show(contentPanel, viewKey);
    }

    private void onAccountComboChanged()
    {
        if (suppressAccountComboEvents)
        {
            return;
        }
        AccountItem selected = (AccountItem) accountCombo.getSelectedItem();
        if (selected != null && selected.account != null)
        {
            selectAccountById(selected.account.getId());
            refreshAll();
        }
    }

    private void selectAccountById(UUID accountId)
    {
        if (accountId == null)
        {
            accountController.selectAccount(null);
            return;
        }
        try
        {
            accountController.selectAccount(accountId);
        }
        catch (IllegalArgumentException ignored)
        {
            accountController.selectAccount(null);
        }
    }

    /**
     * Synchronizuje zoznam účtov, aktívny účet, controllery a prekreslí aktuálny pohľad
     */
    private void refreshAll()
    {
        accountController.refreshAccounts();
        List<Account> accounts = accountController.getAccounts();

        Account selected = accountController.getSelectedAccount();
        if (selected != null)
        {
            // Overíme, či účet stále existuje (napr. nebol zmazaný)
            boolean exists = false;
            for (Account acc : accounts)
            {
                if (acc.getId().equals(selected.getId()))
                {
                    selected = acc;
                    exists = true;
                    break;
                }
            }
            if (!exists)
            {
                selected = null;
                accountController.selectAccount(null);
            }
        }

        if (selected == null && !accounts.isEmpty())
        {
            selected = accounts.get(0);
            accountController.selectAccount(selected.getId());
        }

        // Aktualizácia dropdownu účtov v sidebare
        suppressAccountComboEvents = true;
        try
        {
            accountCombo.removeAllItems();
            if (accounts.isEmpty())
            {
                accountCombo.addItem(new AccountItem(null));
                sidebarBalanceLabel.setText("Zostatok: -");
                sidebarBalanceLabel.setForeground(Theme.TEXT_MUTED);
            }
            else
            {
                AccountItem toSelect = null;
                for (Account acc : accounts)
                {
                    AccountItem item = new AccountItem(acc);
                    accountCombo.addItem(item);
                    if (selected != null && acc.getId().equals(selected.getId()))
                    {
                        toSelect = item;
                    }
                }
                if (toSelect != null)
                {
                    accountCombo.setSelectedItem(toSelect);
                }
            }
        }
        finally
        {
            suppressAccountComboEvents = false;
        }

        // Synchronizácia dát do pod-controllerov
        if (selected != null)
        {
            BigDecimal currentBal = accountService.calculateBalance(selected.getId());
            sidebarBalanceLabel.setText("Zostatok: " + Theme.formatMoney(currentBal, selected.getCurrency()));
            Color balColor = currentBal.compareTo(selected.getInitialBalance()) >= 0
                    ? Theme.PROFIT
                    : Theme.LOSS;
            sidebarBalanceLabel.setForeground(balColor);

            List<Trade> accountTrades = tradeService.getTrades(selected.getId());
            tradeController.setSelectedAccountId(selected.getId());
            dashboardController.setTrades(accountTrades);
            dashboardController.setInitialBalance(selected.getInitialBalance());
            analyticsController.setTrades(accountTrades);
            analyticsController.setInitialBalance(selected.getInitialBalance());
        }
        else
        {
            tradeController.setSelectedAccountId(null);
            dashboardController.setTrades(new ArrayList<>());
            dashboardController.setInitialBalance(BigDecimal.ZERO);
            analyticsController.setTrades(new ArrayList<>());
            analyticsController.setInitialBalance(BigDecimal.ZERO);
        }

        refreshCurrentView();
    }

    private void refreshCurrentView()
    {
        Account active = accountController.getSelectedAccount();
        switch (currentView)
        {
            case VIEW_DASHBOARD:
                mainController.showDashboard();
                dashboardPanel.updateView(active);
                break;
            case VIEW_TRADES:
                mainController.showTrades();
                tradesPanel.updateView(active);
                break;
            case VIEW_ANALYTICS:
                mainController.showAnalytics();
                analyticsPanel.updateView(active);
                break;
            case VIEW_ACCOUNTS:
                mainController.showAccounts();
                accountsPanel.updateView(active);
                break;
            default:
                break;
        }
    }

    private static class AccountItem
    {
        final Account account;

        AccountItem(Account account)
        {
            this.account = account;
        }

        @Override
        public String toString()
        {
            if (account == null)
            {
                return "(Žiadny účet)";
            }
            return account.getName() + " (" + account.getCurrency() + ")";
        }
    }
}
