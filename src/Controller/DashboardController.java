package Controller;

import Model.DashboardStatistics;
import Model.EquityPoint;
import Model.Trade;
import Service.DrawdownService;
import Service.StatisticsService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller pre dashboard
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class DashboardController
{
    private DrawdownService drawdownService;
    private StatisticsService statisticsService;

    private List<Trade> trades;
    private BigDecimal initialBalance;
    private DashboardStatistics statistics;
    private List<EquityPoint> equityCurve;
    private BigDecimal maxDrawdown;
    private BigDecimal currentDrawdown;

    /**
     * @param drawdownService služba pre výpočet equity krivky a drawdownu
     * @param statisticsService služba pre výpočet štatistík
     */
    public DashboardController(DrawdownService drawdownService, StatisticsService statisticsService)
    {
        this.drawdownService = drawdownService;
        this.statisticsService = statisticsService;
        this.trades = new ArrayList<>();
        this.initialBalance = BigDecimal.ZERO;
        this.statistics = new DashboardStatistics();
        this.equityCurve = new ArrayList<>();
        this.maxDrawdown = BigDecimal.ZERO;
        this.currentDrawdown = BigDecimal.ZERO;
    }

    /**
     * Inicializuje dashboard a načíta počiatočné dáta
     */
    public void initialize()
    {
        refreshDashboard();
    }

    /**
     * Prepočíta štatistiky, equity krivku a drawdown pre dashboard
     */
    public void refreshDashboard()
    {
        statistics = statisticsService.calculateDashboardStatistics(trades);
        equityCurve = drawdownService.calculateEquityCurve(trades, initialBalance);
        maxDrawdown = drawdownService.calculateMaxDrawdown(equityCurve);
        currentDrawdown = drawdownService.calculateCurrentDrawdown(equityCurve);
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
