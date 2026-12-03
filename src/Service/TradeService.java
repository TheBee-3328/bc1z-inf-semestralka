package Service;

import Model.Trade;
import Model.TradeFilter;
import Model.TradeStatus;
import Repository.TradeRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Služba pre správu obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class TradeService
{
    // Asociácie
    private TradeRepository tradeRepository;

    /**
     * Konštruktor objektov triedy TradeService
     *
     * @param tradeRepository repozitár obchodov
     */
    public TradeService(TradeRepository tradeRepository)
    {
        this.tradeRepository = tradeRepository;
    }

    /**
     * Pridá nový obchod
     *
     * @param trade obchod na pridanie
     */
    public void addTrade(Trade trade)
    {
        validateTrade(trade);

        if (trade.getId() == null)
        {
            trade.setId(UUID.randomUUID());
        }

        if (trade.getStatus() == TradeStatus.CLOSED)
        {
            trade.calculatePnl();
        }

        tradeRepository.save(trade);
    }

    /**
     * Aktualizuje existujúci obchod
     *
     * @param trade obchod na aktualizáciu
     */
    public void updateTrade(Trade trade)
    {
        validateTrade(trade);

        if (trade.getId() == null)
        {
            throw new IllegalArgumentException("Aktualizovany obchod musi mat id");
        }

        if (trade.getStatus() == TradeStatus.CLOSED)
        {
            trade.calculatePnl();
        }

        tradeRepository.save(trade);
    }

    /**
     * Vymaže obchod
     *
     * @param id identifikátor obchodu
     */
    public void deleteTrade(UUID id)
    {
        if (id == null)
        {
            throw new IllegalArgumentException("Id obchodu nesmie byt null");
        }
        tradeRepository.delete(id);
    }

    /**
     * Vráti všetky obchody daného účtu
     *
     * @param accountId identifikátor účtu
     * @return zoznam obchodov
     */
    public List<Trade> getTrades(UUID accountId)
    {
        if (accountId == null)
        {
            throw new IllegalArgumentException("accountId nesmie byt null");
        }
        return tradeRepository.findAllByAccountId(accountId);
    }

    /**
     * Vyfiltruje obchody
     *
     * @param filter filter obchodov
     * @return vyfiltrovaný zoznam obchodov
     */
    public List<Trade> filterTrades(TradeFilter filter)
    {
        if (filter == null)
        {
            throw new IllegalArgumentException("Filter nesmie byt null");
        }

        if (filter.getAccountId() == null)
        {
            throw new IllegalArgumentException("Filter musi obsahovat accountId");
        }

        List<Trade> trades = tradeRepository.findAllByAccountId(filter.getAccountId());
        List<Trade> result = new ArrayList<Trade>();
        for (Trade trade : trades)
        {
            if (filter.matches(trade))
            {
                result.add(trade);
            }
        }
        return result;
    }

    /**
     * Overí správnosť údajov obchodu
     *
     * @param trade obchod na validáciu
     */
    public void validateTrade(Trade trade)
    {
        if (trade == null)
        {
            throw new IllegalArgumentException("Obchod nesmie byt null");
        }

        if (trade.getAccountId() == null)
        {
            throw new IllegalArgumentException("Obchod musi mat accountId");
        }

        if (trade.getSymbol() == null || trade.getSymbol().isBlank())
        {
            throw new IllegalArgumentException("Symbol obchodu je povinny");
        }

        if (trade.getDirection() == null)
        {
            throw new IllegalArgumentException("Smer obchodu je povinny");
        }

        if (trade.getStatus() == null)
        {
            throw new IllegalArgumentException("Stav obchodu je povinny");
        }

        if (trade.getEntryPrice() == null
                || trade.getEntryPrice().compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new IllegalArgumentException("Vstupna cena musi byt kladne cislo");
        }

        if (trade.getVolume() == null
                || trade.getVolume().compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new IllegalArgumentException("Objem musi byt kladne cislo");
        }

        if (trade.getOpenTime() == null)
        {
            throw new IllegalArgumentException("Cas otvorenia je povinny");
        }

        if (trade.getCommission() != null
                && trade.getCommission().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new IllegalArgumentException("Komisia nemoze byt zaporna");
        }

        if (trade.getStatus() == TradeStatus.CLOSED)
        {
            if (trade.getExitPrice() == null
                    || trade.getExitPrice().compareTo(BigDecimal.ZERO) <= 0)
            {
                throw new IllegalArgumentException("Zatvoreny obchod musi mat vystupnu cenu");
            }

            if (trade.getCloseTime() == null)
            {
                throw new IllegalArgumentException("Zatvoreny obchod musi mat cas zatvorenia");
            }

            if (trade.getCloseTime().isBefore(trade.getOpenTime()))
            {
                throw new IllegalArgumentException("Cas zatvorenia nemoze byt pred otvorenim");
            }
        }
    }
}
