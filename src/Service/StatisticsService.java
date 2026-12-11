package Service;

import Model.DashboardStatistics;
import Model.Trade;
import Model.TradeStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Výpočet obchodných štatistík
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class StatisticsService
{
    public StatisticsService()
    {
    }

    /**
     * Vypočíta percento ziskových obchodov (winrate) z uzavretých obchodov
     *
     * @param trades zoznam obchodov
     * @return winrate v percentách
     */
    public BigDecimal calculateWinRate(List<Trade> trades)
    {
        List<Trade> closed = getClosedTrades(trades);
        if (closed.isEmpty())
        {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        int wins = 0;
        for (Trade trade : closed)
        {
            if (getPnl(trade).compareTo(BigDecimal.ZERO) > 0)
            {
                wins++;
            }
        }

        return BigDecimal.valueOf(wins * 100L)
                .divide(BigDecimal.valueOf(closed.size()), 2, RoundingMode.HALF_UP);
    }

    /**
     * Vypočíta profit factor (súčet ziskov / súčet strát)
     * Ak sú len ziskové obchody bez strát, vráti null
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param trades zoznam obchodov
     * @return profit factor alebo null
     */
    public BigDecimal calculateProfitFactor(List<Trade> trades)
    {
        BigDecimal grossProfit = BigDecimal.ZERO;
        BigDecimal grossLoss = BigDecimal.ZERO;

        for (Trade trade : getClosedTrades(trades))
        {
            BigDecimal pnl = getPnl(trade);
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
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            // žiadne straty, len zisky - PF nie je definovaný ako konečné číslo
            return null;
        }

        return grossProfit.divide(grossLoss, 2, RoundingMode.HALF_UP);
    }

    /**
     * Vypočíta celkový čistý zisk (súčet PnL uzavretých obchodov)
     *
     * @param trades zoznam obchodov
     * @return čistý zisk
     */
    public BigDecimal calculateNetProfit(List<Trade> trades)
    {
        BigDecimal net = BigDecimal.ZERO;
        for (Trade trade : getClosedTrades(trades))
        {
            net = net.add(getPnl(trade));
        }
        return net.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Poskladá kompletné štatistiky pre zobrazenie na dashboarde
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param trades zoznam obchodov
     * @return DTO so štatistikami
     */
    public DashboardStatistics calculateDashboardStatistics(List<Trade> trades)
    {
        List<Trade> closed = getClosedTrades(trades);
        DashboardStatistics stats = new DashboardStatistics();

        int wins = 0;
        int losses = 0;
        BigDecimal winSum = BigDecimal.ZERO;
        BigDecimal lossSum = BigDecimal.ZERO;

        for (Trade trade : closed)
        {
            BigDecimal pnl = getPnl(trade);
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
        stats.setNetProfit(winSum.subtract(lossSum).setScale(2, RoundingMode.HALF_UP));

        if (wins > 0)
        {
            stats.setAverageWin(winSum.divide(BigDecimal.valueOf(wins), 2, RoundingMode.HALF_UP));
        }
        else
        {
            stats.setAverageWin(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        if (losses > 0)
        {
            stats.setAverageLoss(lossSum.divide(BigDecimal.valueOf(losses), 2, RoundingMode.HALF_UP));
        }
        else
        {
            stats.setAverageLoss(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        return stats;
    }

    private List<Trade> getClosedTrades(List<Trade> trades)
    {
        List<Trade> closed = new ArrayList<>();
        if (trades == null)
        {
            return closed;
        }
        for (Trade trade : trades)
        {
            if (trade.getStatus() == TradeStatus.CLOSED)
            {
                closed.add(trade);
            }
        }
        return closed;
    }

    private BigDecimal getPnl(Trade trade)
    {
        if (trade.getPnl() != null)
        {
            return trade.getPnl();
        }
        return trade.calculatePnl();
    }
}
