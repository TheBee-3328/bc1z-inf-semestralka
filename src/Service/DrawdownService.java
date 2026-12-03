package Service;

import Model.EquityPoint;
import Model.Trade;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Služba pre výpočet equity a drawdownu
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class DrawdownService
{
    /**
     * Konštruktor objektov triedy DrawdownService
     */
    public DrawdownService()
    {
    }

    /**
     * Vypočíta equity krivku
     *
     * @param trades          zoznam obchodov
     * @param initialBalance  počiatočný zostatok
     * @return body equity krivky
     */
    public List<EquityPoint> calculateEquityCurve(List<Trade> trades, BigDecimal initialBalance)
    {
        return new ArrayList<EquityPoint>();
    }

    /**
     * Vypočíta maximálny drawdown
     *
     * @param points body equity krivky
     * @return maximálny drawdown
     */
    public BigDecimal calculateMaxDrawdown(List<EquityPoint> points)
    {
        return null;
    }

    /**
     * Vypočíta aktuálny drawdown
     *
     * @param points body equity krivky
     * @return aktuálny drawdown
     */
    public BigDecimal calculateCurrentDrawdown(List<EquityPoint> points)
    {
        return null;
    }
}
