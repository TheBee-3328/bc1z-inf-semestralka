package Model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Účet
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class Account
{
    private UUID id;
    private String name;
    private String broker;
    private BigDecimal initialBalance;
    private String currency;
    private List<Trade> trades;

    /**
     * Konštruktor objektov triedy Account
     */
    public Account()
    {
        this.id = UUID.randomUUID();
        this.initialBalance = BigDecimal.ZERO;
        this.currency = "USD";
        this.trades = new ArrayList<Trade>();
    }

    /**
     * Vráti aktuálny zostatok účtu
     *
     * @return aktuálny zostatok
     */
    public BigDecimal getCurrentBalance()
    {
        BigDecimal balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;

        for (Trade trade : trades)
        {
            if (trade == null)
            {
                continue;
            }

            BigDecimal pnl = trade.getPnl();
            if (pnl == null && trade.getStatus() == TradeStatus.CLOSED)
            {
                pnl = trade.calculatePnl();
            }

            if (pnl != null)
            {
                balance = balance.add(pnl);
            }
        }

        return balance.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Pridá obchod do účtu
     *
     * @param trade obchod na pridanie
     */
    public void addTrade(Trade trade)
    {
        if (trade == null)
        {
            throw new IllegalArgumentException("Obchod nesmie byt null");
        }

        trade.setAccountId(id);

        for (int i = 0; i < trades.size(); i++)
        {
            Trade existing = trades.get(i);
            if (existing.getId() != null && existing.getId().equals(trade.getId()))
            {
                trades.set(i, trade);
                return;
            }
        }

        trades.add(trade);
    }

    /**
     * Odstráni obchod z účtu
     *
     * @param tradeId identifikátor obchodu
     */
    public void removeTrade(UUID tradeId)
    {
        if (tradeId == null)
        {
            return;
        }

        Iterator<Trade> iterator = trades.iterator();
        while (iterator.hasNext())
        {
            Trade trade = iterator.next();
            if (tradeId.equals(trade.getId()))
            {
                iterator.remove();
            }
        }
    }

    public UUID getId()
    {
        return id;
    }

    public void setId(UUID id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getBroker()
    {
        return broker;
    }

    public void setBroker(String broker)
    {
        this.broker = broker;
    }

    public BigDecimal getInitialBalance()
    {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance)
    {
        this.initialBalance = initialBalance;
    }

    public String getCurrency()
    {
        return currency;
    }

    public void setCurrency(String currency)
    {
        this.currency = currency;
    }

    public List<Trade> getTrades()
    {
        return trades;
    }

    public void setTrades(List<Trade> trades)
    {
        this.trades = trades != null ? trades : new ArrayList<Trade>();
    }
}
