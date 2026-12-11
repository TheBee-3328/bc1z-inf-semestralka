package Service;

import Model.EquityPoint;
import Model.Trade;
import Model.TradeStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Výpočet equity krivky a drawdownu
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class DrawdownService
{
    public DrawdownService()
    {
    }

    /**
     * Vypočíta chronologickú equity krivku z uzavretých obchodov
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param trades zoznam obchodov
     * @param initialBalance počiatočný zostatok účtu
     * @return zoznam bodov equity krivky
     */
    public List<EquityPoint> calculateEquityCurve(List<Trade> trades, BigDecimal initialBalance)
    {
        List<EquityPoint> points = new ArrayList<>();
        if (trades == null || trades.isEmpty())
        {
            return points;
        }

        List<Trade> closed = new ArrayList<>();
        for (Trade trade : trades)
        {
            if (trade.getStatus() == TradeStatus.CLOSED)
            {
                closed.add(trade);
            }
        }

        Collections.sort(closed, new Comparator<Trade>()
        {
            @Override
            public int compare(Trade a, Trade b)
            {
                LocalDateTime t1 = a.getCloseTime() != null ? a.getCloseTime() : a.getOpenTime();
                LocalDateTime t2 = b.getCloseTime() != null ? b.getCloseTime() : b.getOpenTime();
                if (t1 == null && t2 == null)
                {
                    return 0;
                }
                if (t1 == null)
                {
                    return 1;
                }
                if (t2 == null)
                {
                    return -1;
                }
                return t1.compareTo(t2);
            }
        });

        BigDecimal balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        for (Trade trade : closed)
        {
            BigDecimal pnl = trade.getPnl();
            if (pnl == null)
            {
                pnl = trade.calculatePnl();
            }
            balance = balance.add(pnl);

            LocalDateTime time = trade.getCloseTime() != null ? trade.getCloseTime() : trade.getOpenTime();
            points.add(new EquityPoint(time, balance.setScale(2, RoundingMode.HALF_UP)));
        }

        return points;
    }

    /**
     * Nájde maximálny drawdown (najväčší pokles z vrcholu) v equity krivke
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param points body equity krivky
     * @return maximálny drawdown
     */
    public BigDecimal calculateMaxDrawdown(List<EquityPoint> points)
    {
        if (points == null || points.isEmpty())
        {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal peak = points.get(0).getBalance();
        BigDecimal maxDd = BigDecimal.ZERO;

        for (EquityPoint point : points)
        {
            BigDecimal bal = point.getBalance();
            if (bal.compareTo(peak) > 0)
            {
                peak = bal;
            }

            BigDecimal dd = peak.subtract(bal);
            if (dd.compareTo(maxDd) > 0)
            {
                maxDd = dd;
            }
        }

        return maxDd.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Vypočíta aktuálny drawdown oproti doterajšiemu maximu
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param points body equity krivky
     * @return aktuálny drawdown
     */
    public BigDecimal calculateCurrentDrawdown(List<EquityPoint> points)
    {
        if (points == null || points.isEmpty())
        {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal peak = points.get(0).getBalance();
        for (EquityPoint point : points)
        {
            if (point.getBalance().compareTo(peak) > 0)
            {
                peak = point.getBalance();
            }
        }

        BigDecimal last = points.get(points.size() - 1).getBalance();
        return peak.subtract(last).setScale(2, RoundingMode.HALF_UP);
    }
}
