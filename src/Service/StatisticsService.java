package Service;

import Model.DashboardStatistics;
import Model.Trade;

import java.math.BigDecimal;
import java.util.List;

/**
 * Služba pre výpočet obchodných štatistík
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class StatisticsService
{
    /**
     * Konštruktor objektov triedy StatisticsService
     */
    public StatisticsService()
    {
    }

    /**
     * Vypočíta win rate
     *
     * @param trades zoznam obchodov
     * @return win rate
     */
    public BigDecimal calculateWinRate(List<Trade> trades)
    {
        return null;
    }

    /**
     * Vypočíta profit factor
     *
     * @param trades zoznam obchodov
     * @return profit factor
     */
    public BigDecimal calculateProfitFactor(List<Trade> trades)
    {
        return null;
    }

    /**
     * Vypočíta čistý zisk
     *
     * @param trades zoznam obchodov
     * @return čistý zisk
     */
    public BigDecimal calculateNetProfit(List<Trade> trades)
    {
        return null;
    }

    /**
     * Vypočíta štatistiky pre dashboard
     *
     * @param trades zoznam obchodov
     * @return štatistiky dashboardu
     */
    public DashboardStatistics calculateDashboardStatistics(List<Trade> trades)
    {
        return null;
    }
}
