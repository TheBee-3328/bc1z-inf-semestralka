package Model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Filter pre vyhľadávanie obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class TradeFilter
{
    private UUID accountId;
    private String symbol;
    private TradeDirection direction;
    private TradeStatus status;
    private TradingSession session;
    private LocalDateTime fromOpenTime;
    private LocalDateTime toOpenTime;

    public TradeFilter()
    {
    }

    /**
     * Overí, či daný obchod vyhovuje všetkým nastaveným podmienkam filtra
     *
     * @param trade obchod na kontrolu
     * @return true ak obchod spĺňa filter
     */
    public boolean matches(Trade trade)
    {
        if (trade == null)
        {
            return false;
        }
        if (accountId != null && !accountId.equals(trade.getAccountId()))
        {
            return false;
        }
        if (symbol != null && !symbol.isEmpty())
        {
            if (trade.getSymbol() == null || !symbol.equalsIgnoreCase(trade.getSymbol()))
            {
                return false;
            }
        }
        if (direction != null && direction != trade.getDirection())
        {
            return false;
        }
        if (status != null && status != trade.getStatus())
        {
            return false;
        }
        if (session != null && session != trade.getSession())
        {
            return false;
        }
        if (fromOpenTime != null)
        {
            if (trade.getOpenTime() == null || trade.getOpenTime().isBefore(fromOpenTime))
            {
                return false;
            }
        }
        if (toOpenTime != null)
        {
            if (trade.getOpenTime() == null || trade.getOpenTime().isAfter(toOpenTime))
            {
                return false;
            }
        }
        return true;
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

    public LocalDateTime getFromOpenTime()
    {
        return fromOpenTime;
    }

    public void setFromOpenTime(LocalDateTime fromOpenTime)
    {
        this.fromOpenTime = fromOpenTime;
    }

    public LocalDateTime getToOpenTime()
    {
        return toOpenTime;
    }

    public void setToOpenTime(LocalDateTime toOpenTime)
    {
        this.toOpenTime = toOpenTime;
    }
}
