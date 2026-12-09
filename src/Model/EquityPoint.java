package Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO bodu equity krivky
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class EquityPoint
{
    private LocalDateTime timestamp;
    private BigDecimal balance;

    public EquityPoint()
    {
    }

    /**
     * @param timestamp časový údaj bodu
     * @param balance   zostatok v danom čase
     */
    public EquityPoint(LocalDateTime timestamp, BigDecimal balance)
    {
        this.timestamp = timestamp;
        this.balance = balance;
    }

    public LocalDateTime getTimestamp()
    {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp)
    {
        this.timestamp = timestamp;
    }

    public BigDecimal getBalance()
    {
        return balance;
    }

    public void setBalance(BigDecimal balance)
    {
        this.balance = balance;
    }
}
