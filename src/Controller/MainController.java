package Controller;

/**
 * Hlavný UI kontroler na prepínanie pohladov aplikácie
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class MainController
{
    // Asociácie
    private DashboardController dashboardController;
    private TradeController tradeController;
    private AnalyticsController analyticsController;
    private AccountController accountController;

    /**
     * Konštruktor objektov triedy MainController
     *
     * @param dashboardController kontroler pre dashboard
     * @param tradeController     kontroler pre obchody
     * @param analyticsController kontroler pre analytiku
     * @param accountController   kontroler pre účty
     */
    public MainController(DashboardController dashboardController,
                          TradeController tradeController,
                          AnalyticsController analyticsController,
                          AccountController accountController)
    {
        this.dashboardController = dashboardController;
        this.tradeController = tradeController;
        this.analyticsController = analyticsController;
        this.accountController = accountController;
    }

    /**
     * Zobrazí dashboard a obnoví jeho dáta
     */
    public void showDashboard()
    {
        dashboardController.refreshDashboard();
    }

    /**
     * Zobrazí zoznam obchodov a obnoví jeho dáta
     */
    public void showTrades()
    {
        tradeController.refreshTrades();
    }

    /**
     * Zobrazí analytiku a obnoví jej dáta
     */
    public void showAnalytics()
    {
        analyticsController.refreshAnalytics();
    }

    /**
     * Zobrazí pohľad s účtami
     */
    public void showAccounts()
    {
    }
}
