package Controller;

import Model.DashboardStatistics;
import Model.EquityPoint;
import Model.Trade;
import Service.DrawdownService;
import Service.StatisticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller pre pohľad analytiky
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class AnalyticsController
{
    private StatisticsService statisticsService;
    private DrawdownService drawdownService;

    private List<Trade> trades;
    private List<Trade> filteredTrades;
    private BigDecimal initialBalance;
    private LocalDate periodFrom;
    private LocalDate periodTo;
    private DashboardStatistics statistics;
    private List<EquityPoint> equityCurve;
    private BigDecimal maxDrawdown;
    private BigDecimal currentDrawdown;

    /**
     * @param statisticsService služba pre výpočet štatistík
     * @param drawdownService služba pre výpočet equity krivky a drawdownu
     */
    public AnalyticsController(StatisticsService statisticsService, DrawdownService drawdownService)
    {
        this.statisticsService = statisticsService;
        this.drawdownService = drawdownService;
        this.trades = new ArrayList<>();
        this.filteredTrades = new ArrayList<>();
        this.initialBalance = BigDecimal.ZERO;
        this.statistics = new DashboardStatistics();
        this.equityCurve = new ArrayList<>();
        this.maxDrawdown = BigDecimal.ZERO;
        this.currentDrawdown = BigDecimal.ZERO;
    }

    /**
     * Znova vyfiltruje obchody podľa nastaveného obdobia a prepočíta analytiku
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     */
    public void refreshAnalytics()
    {
        filteredTrades = filterByDateRange();
        statistics = statisticsService.calculateDashboardStatistics(filteredTrades);
        equityCurve = drawdownService.calculateEquityCurve(filteredTrades, initialBalance);
        maxDrawdown = drawdownService.calculateMaxDrawdown(equityCurve);
        currentDrawdown = drawdownService.calculateCurrentDrawdown(equityCurve);
    }

    /**
     * Nastaví časové obdobie a aktualizuje štatistiky
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param from začiatok obdobia (môže byť null)
     * @param to koniec obdobia (môže byť null)
     */
    public void filterByPeriod(LocalDate from, LocalDate to)
    {
        if (from != null && to != null && from.isAfter(to))
        {
            throw new IllegalArgumentException("Datum 'od' nemoze byt po datume 'do'");
        }
        this.periodFrom = from;
        this.periodTo = to;
        refreshAnalytics();
    }

    private List<Trade> filterByDateRange()
    {
        if (periodFrom == null && periodTo == null)
        {
            return new ArrayList<>(trades);
        }

        List<Trade> result = new ArrayList<>();
        for (Trade trade : trades)
        {
            if (trade.getOpenTime() == null)
            {
                continue;
            }
            LocalDate date = trade.getOpenTime().toLocalDate();
            if (periodFrom != null && date.isBefore(periodFrom))
            {
                continue;
            }
            if (periodTo != null && date.isAfter(periodTo))
            {
                continue;
            }
            result.add(trade);
        }
        return result;
    }

    public List<Trade> getTrades()
    {
        return trades;
    }

    public void setTrades(List<Trade> trades)
    {
        if (trades == null)
        {
            this.trades = new ArrayList<>();
        }
        else
        {
            this.trades = trades;
        }
    }

    public List<Trade> getFilteredTrades()
    {
        return filteredTrades;
    }

    public BigDecimal getInitialBalance()
    {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance)
    {
        if (initialBalance == null)
        {
            this.initialBalance = BigDecimal.ZERO;
        }
        else
        {
            this.initialBalance = initialBalance;
        }
    }

    public LocalDate getPeriodFrom()
    {
        return periodFrom;
    }

    public LocalDate getPeriodTo()
    {
        return periodTo;
    }

    public DashboardStatistics getStatistics()
    {
        return statistics;
    }

    public List<EquityPoint> getEquityCurve()
    {
        return equityCurve;
    }

    public BigDecimal getMaxDrawdown()
    {
        return maxDrawdown;
    }

    public BigDecimal getCurrentDrawdown()
    {
        return currentDrawdown;
    }
}
