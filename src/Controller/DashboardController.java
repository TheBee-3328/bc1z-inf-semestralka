package Controller;

import Service.DrawdownService;
import Service.StatisticsService;

/**
 * Kontroler pre dashboard
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class DashboardController
{
    // Asociácie
    private DrawdownService drawdownService;
    private StatisticsService statisticsService;

    /**
     * Konštruktor objektov triedy DashboardController
     *
     * @param drawdownService   služba pre drawdown
     * @param statisticsService služba pre štatistiky
     */
    public DashboardController(DrawdownService drawdownService,
                               StatisticsService statisticsService)
    {
        this.drawdownService = drawdownService;
        this.statisticsService = statisticsService;
    }

    /**
     * Inicializuje dashboard
     */
    public void initialize()
    {
    }

    /**
     * Obnoví štatistiky a grafy na dashboarde
     */
    public void refreshDashboard()
    {
    }
}
