package Model;

import java.math.BigDecimal;

/**
 * DTO so štatistikami pre dashboard
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class DashboardStatistics
{
    private int totalTrades;
    private int winningTrades;
    private int losingTrades;
    private BigDecimal winRate;
    private BigDecimal profitFactor;
    private BigDecimal netProfit;
    private BigDecimal averageWin;
    private BigDecimal averageLoss;

    /**
     * Konštruktor objektov triedy DashboardStatistics
     */
    public DashboardStatistics()
    {
    }
}
