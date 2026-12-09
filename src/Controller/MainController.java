package Controller;

/**
 * Hlavný controller pre prepínanie pohľadov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class MainController
{
    private DashboardController dashboardController;
    private TradeController tradeController;
    private AnalyticsController analyticsController;
    private AccountController accountController;

    /**
     * @param dashboardController controller pre dashboard
     * @param tradeController controller pre obchody
     * @param analyticsController controller pre analytiku
     * @param accountController controller pre účty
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
     * Prepne na dashboard a obnoví jeho dáta
     */
    public void showDashboard()
    {
        dashboardController.refreshDashboard();
    }

    /**
     * Prepne na prehľad obchodov a obnoví zoznam
     */
    public void showTrades()
    {
        tradeController.refreshTrades();
    }

    /**
     * Prepne na analytiku a prepočíta štatistiky
     */
    public void showAnalytics()
    {
        analyticsController.refreshAnalytics();
    }

    /**
     * Prepne na správu účtov a obnoví zoznam účtov
     */
    public void showAccounts()
    {
        accountController.refreshAccounts();
    }
}
