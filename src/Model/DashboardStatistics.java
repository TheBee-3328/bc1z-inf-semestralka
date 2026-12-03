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
        this.totalTrades = 0;
        this.winningTrades = 0;
        this.losingTrades = 0;
        this.winRate = BigDecimal.ZERO;
        this.profitFactor = BigDecimal.ZERO;
        this.netProfit = BigDecimal.ZERO;
        this.averageWin = BigDecimal.ZERO;
        this.averageLoss = BigDecimal.ZERO;
    }

    public int getTotalTrades()
    {
        return totalTrades;
    }

    public void setTotalTrades(int totalTrades)
    {
        this.totalTrades = totalTrades;
    }

    public int getWinningTrades()
    {
        return winningTrades;
    }

    public void setWinningTrades(int winningTrades)
    {
        this.winningTrades = winningTrades;
    }

    public int getLosingTrades()
    {
        return losingTrades;
    }

    public void setLosingTrades(int losingTrades)
    {
        this.losingTrades = losingTrades;
    }

    public BigDecimal getWinRate()
    {
        return winRate;
    }

    public void setWinRate(BigDecimal winRate)
    {
        this.winRate = winRate;
    }

    public BigDecimal getProfitFactor()
    {
        return profitFactor;
    }

    public void setProfitFactor(BigDecimal profitFactor)
    {
        this.profitFactor = profitFactor;
    }

    public BigDecimal getNetProfit()
    {
        return netProfit;
    }

    public void setNetProfit(BigDecimal netProfit)
    {
        this.netProfit = netProfit;
    }

    public BigDecimal getAverageWin()
    {
        return averageWin;
    }

    public void setAverageWin(BigDecimal averageWin)
    {
        this.averageWin = averageWin;
    }

    public BigDecimal getAverageLoss()
    {
        return averageLoss;
    }

    public void setAverageLoss(BigDecimal averageLoss)
    {
        this.averageLoss = averageLoss;
    }
}
