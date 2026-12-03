package Model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Obchod (trade)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class Trade
{
    private UUID id;
    private UUID accountId;
    private String symbol;
    private TradeDirection direction;
    private TradeStatus status;
    private TradingSession session;
    private BigDecimal entryPrice;
    private BigDecimal exitPrice;
    private BigDecimal volume;
    private BigDecimal pnl;
    private BigDecimal commission;
    private LocalDateTime openTime;
    private LocalDateTime closeTime;
    private String note;

    /**
     * Konštruktor objektov triedy Trade
     */
    public Trade()
    {
        this.id = UUID.randomUUID();
        this.status = TradeStatus.OPEN;
        this.commission = BigDecimal.ZERO;
        this.openTime = LocalDateTime.now();
    }

    /**
     * Kalkulácia profit/loss obchodu
     *
     * @return hodnota PnL
     */
    public BigDecimal calculatePnl()
    {
        if (entryPrice == null || exitPrice == null || volume == null || direction == null)
        {
            return pnl != null ? pnl : BigDecimal.ZERO;
        }

        BigDecimal diff;
        if (direction == TradeDirection.LONG)
        {
            diff = exitPrice.subtract(entryPrice);
        }
        else
        {
            diff = entryPrice.subtract(exitPrice);
        }

        BigDecimal result = diff.multiply(volume);
        if (commission != null)
        {
            result = result.subtract(commission);
        }

        this.pnl = result.setScale(2, RoundingMode.HALF_UP);
        return this.pnl;
    }

    /**
     * Zistí či je obchod ziskový
     *
     * @return true ak je obchod ziskový
     */
    public boolean isWinning()
    {
        BigDecimal value = pnl != null ? pnl : calculatePnl();
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Dĺžka obchodu
     *
     * @return trvanie obchodu
     */
    public Duration getDuration()
    {
        if (openTime == null)
        {
            return Duration.ZERO;
        }

        LocalDateTime end = closeTime != null ? closeTime : LocalDateTime.now();
        return Duration.between(openTime, end);
    }

    public UUID getId()
    {
        return id;
    }

    public void setId(UUID id)
    {
        this.id = id;
    }

    public UUID getAccountId()
    {
        return accountId;
    }

    public void setAccountId(UUID accountId)
    {
        this.accountId = accountId;
    }

    public String getSymbol()
    {
        return symbol;
    }

    public void setSymbol(String symbol)
    {
        this.symbol = symbol;
    }

    public TradeDirection getDirection()
    {
        return direction;
    }

    public void setDirection(TradeDirection direction)
    {
        this.direction = direction;
    }

    public TradeStatus getStatus()
    {
        return status;
    }

    public void setStatus(TradeStatus status)
    {
        this.status = status;
    }

    public TradingSession getSession()
    {
        return session;
    }

    public void setSession(TradingSession session)
    {
        this.session = session;
    }

    public BigDecimal getEntryPrice()
    {
        return entryPrice;
    }

    public void setEntryPrice(BigDecimal entryPrice)
    {
        this.entryPrice = entryPrice;
    }

    public BigDecimal getExitPrice()
    {
        return exitPrice;
    }

    public void setExitPrice(BigDecimal exitPrice)
    {
        this.exitPrice = exitPrice;
    }

    public BigDecimal getVolume()
    {
        return volume;
    }

    public void setVolume(BigDecimal volume)
    {
        this.volume = volume;
    }

    public BigDecimal getPnl()
    {
        return pnl;
    }

    public void setPnl(BigDecimal pnl)
    {
        this.pnl = pnl;
    }

    public BigDecimal getCommission()
    {
        return commission;
    }

    public void setCommission(BigDecimal commission)
    {
        this.commission = commission;
    }

    public LocalDateTime getOpenTime()
    {
        return openTime;
    }

    public void setOpenTime(LocalDateTime openTime)
    {
        this.openTime = openTime;
    }

    public LocalDateTime getCloseTime()
    {
        return closeTime;
    }

    public void setCloseTime(LocalDateTime closeTime)
    {
        this.closeTime = closeTime;
    }

    public String getNote()
    {
        return note;
    }

    public void setNote(String note)
    {
        this.note = note;
    }
}
