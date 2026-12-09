package Model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Obchodný účet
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

    public Account()
    {
        this.id = UUID.randomUUID();
        this.initialBalance = BigDecimal.ZERO;
        this.currency = "USD";
        this.trades = new ArrayList<>();
    }

    /**
     * Vypočíta aktuálny zostatok účtu zo zoznamu priradených obchodov
     *
     * @return aktuálny zostatok zaokrúhlený na 2 desatinné miesta
     */
    public BigDecimal getCurrentBalance()
    {
        BigDecimal balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        for (Trade trade : trades)
        {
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
     * Pridá obchod k účtu (ak obchod s rovnakým ID už existuje, nahradí ho)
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
            if (trade.getId() != null && trade.getId().equals(trades.get(i).getId()))
            {
                trades.set(i, trade);
                return;
            }
        }
        trades.add(trade);
    }

    /**
     * Odstráni obchod z účtu podľa jeho ID
     *
     * @param tradeId ID obchodu
     */
    public void removeTrade(UUID tradeId)
    {
        if (tradeId == null)
        {
            return;
        }
        for (int i = trades.size() - 1; i >= 0; i--)
        {
            if (tradeId.equals(trades.get(i).getId()))
            {
                trades.remove(i);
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
        if (trades == null)
        {
            this.trades = new ArrayList<>();
        }
        else
        {
            this.trades = trades;
        }
    }
}
