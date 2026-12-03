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

    /**
     * Konštruktor objektov triedy EquityPoint
     */
    public EquityPoint()
    {
    }
}
