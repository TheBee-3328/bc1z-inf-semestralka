package Controller;

import Service.DrawdownService;
import Service.StatisticsService;

import java.time.LocalDate;

/**
 * Kontroler pre pohľad analytiky
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class AnalyticsController
{
    // Asociácie
    private StatisticsService statisticsService;
    private DrawdownService drawdownService;

    /**
     * Konštruktor objektov triedy AnalyticsController
     *
     * @param statisticsService služba pre štatistiky
     * @param drawdownService   služba pre drawdown
     */
    public AnalyticsController(StatisticsService statisticsService,
                               DrawdownService drawdownService)
    {
        this.statisticsService = statisticsService;
        this.drawdownService = drawdownService;
    }

    /**
     * Obnoví analytické dáta
     */
    public void refreshAnalytics()
    {
    }

    /**
     * Filtruje analytiku podľa časového obdobia
     *
     * @param from začiatok obdobia
     * @param to   koniec obdobia
     */
    public void filterByPeriod(LocalDate from, LocalDate to)
    {
    }
}
