package Service;

import Model.DashboardStatistics;
import Model.Trade;
import Model.TradeStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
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
    private static final int SCALE = 2;

    /**
     * Konštruktor objektov triedy StatisticsService
     */
    public StatisticsService()
    {
    }

    /**
     * Vypočíta winrate (v percentách)
     *
     * @param trades zoznam obchodov
     * @return winrate
     */
    public BigDecimal calculateWinRate(List<Trade> trades)
    {
        List<Trade> closed = closedTrades(trades);
        if (closed.isEmpty())
        {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        }

        int wins = 0;
        for (Trade trade : closed)
        {
            if (isWin(trade))
            {
                wins++;
            }
        }

        return BigDecimal.valueOf(wins)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(closed.size()), SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Vypočíta profit factor (hrubé zisky / |hrubé straty|)
     *
     * @param trades zoznam obchodov
     * @return profit factor
     */
    public BigDecimal calculateProfitFactor(List<Trade> trades)
    {
        BigDecimal grossProfit = BigDecimal.ZERO;
        BigDecimal grossLoss = BigDecimal.ZERO;

        for (Trade trade : closedTrades(trades))
        {
            BigDecimal pnl = resolvePnl(trade);
            if (pnl.compareTo(BigDecimal.ZERO) > 0)
            {
                grossProfit = grossProfit.add(pnl);
            }
            else if (pnl.compareTo(BigDecimal.ZERO) < 0)
            {
                grossLoss = grossLoss.add(pnl.abs());
            }
        }

        if (grossLoss.compareTo(BigDecimal.ZERO) == 0)
        {
            if (grossProfit.compareTo(BigDecimal.ZERO) == 0)
            {
                return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
            }
            // žiadne straty, len zisky - PF nie je definovaný ako konečné číslo
            return null;
        }

        return grossProfit.divide(grossLoss, SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Vypočíta čistý zisk
     *
     * @param trades zoznam obchodov
     * @return čistý zisk
     */
    public BigDecimal calculateNetProfit(List<Trade> trades)
    {
        BigDecimal net = BigDecimal.ZERO;
        for (Trade trade : closedTrades(trades))
        {
            net = net.add(resolvePnl(trade));
        }
        return net.setScale(SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Vypočíta štatistiky pre dashboard
     *
     * @param trades zoznam obchodov
     * @return štatistiky dashboardu
     */
    public DashboardStatistics calculateDashboardStatistics(List<Trade> trades)
    {
        List<Trade> closed = closedTrades(trades);
        DashboardStatistics stats = new DashboardStatistics();

        int wins = 0;
        int losses = 0;
        BigDecimal winSum = BigDecimal.ZERO;
        BigDecimal lossSum = BigDecimal.ZERO;

        for (Trade trade : closed)
        {
            BigDecimal pnl = resolvePnl(trade);
            if (pnl.compareTo(BigDecimal.ZERO) > 0)
            {
                wins++;
                winSum = winSum.add(pnl);
            }
            else if (pnl.compareTo(BigDecimal.ZERO) < 0)
            {
                losses++;
                lossSum = lossSum.add(pnl.abs());
            }
        }

        stats.setTotalTrades(closed.size());
        stats.setWinningTrades(wins);
        stats.setLosingTrades(losses);
        stats.setWinRate(calculateWinRate(closed));
        stats.setProfitFactor(calculateProfitFactor(closed));
        stats.setNetProfit(calculateNetProfit(closed));

        if (wins > 0)
        {
            stats.setAverageWin(winSum.divide(BigDecimal.valueOf(wins), SCALE, RoundingMode.HALF_UP));
        }
        else
        {
            stats.setAverageWin(BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP));
        }

        if (losses > 0)
        {
            stats.setAverageLoss(lossSum.divide(BigDecimal.valueOf(losses), SCALE, RoundingMode.HALF_UP));
        }
        else
        {
            stats.setAverageLoss(BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP));
        }

        return stats;
    }

    private List<Trade> closedTrades(List<Trade> trades)
    {
        List<Trade> closed = new ArrayList<Trade>();
        if (trades == null)
        {
            return closed;
        }

        for (Trade trade : trades)
        {
            if (trade != null && trade.getStatus() == TradeStatus.CLOSED)
            {
                closed.add(trade);
            }
        }
        return closed;
    }

    private BigDecimal resolvePnl(Trade trade)
    {
        if (trade.getPnl() != null)
        {
            return trade.getPnl();
        }
        BigDecimal calculated = trade.calculatePnl();
        return calculated != null ? calculated : BigDecimal.ZERO;
    }

    private boolean isWin(Trade trade)
    {
        return resolvePnl(trade).compareTo(BigDecimal.ZERO) > 0;
    }
}
