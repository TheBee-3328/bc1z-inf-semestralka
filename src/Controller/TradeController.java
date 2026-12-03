package Controller;

import Model.Trade;
import Service.TradeService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Kontroler pre pohľad obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class TradeController
{
    // Asociácie
    private TradeService tradeService;

    private UUID selectedAccountId;
    private Trade selectedTrade;
    private Trade draftTrade;
    private List<Trade> trades;

    /**
     * Konštruktor objektov triedy TradeController
     *
     * @param tradeService služba pre správu obchodov
     */
    public TradeController(TradeService tradeService)
    {
        this.tradeService = tradeService;
        this.trades = new ArrayList<Trade>();
    }

    /**
     * Pridá nový obchod
     */
    public void addTrade()
    {
        if (draftTrade == null)
        {
            throw new IllegalStateException("Nie je pripraveny draft obchod");
        }

        if (draftTrade.getAccountId() == null)
        {
            draftTrade.setAccountId(selectedAccountId);
        }

        tradeService.addTrade(draftTrade);
        draftTrade = null;
        refreshTrades();
    }

    /**
     * Upraví vybraný obchod
     */
    public void editTrade()
    {
        if (selectedTrade == null)
        {
            throw new IllegalStateException("Nie je vybrany obchod na upravu");
        }

        tradeService.updateTrade(selectedTrade);
        refreshTrades();
    }

    /**
     * Vymaže vybraný obchod
     */
    public void deleteTrade()
    {
        if (selectedTrade == null || selectedTrade.getId() == null)
        {
            throw new IllegalStateException("Nie je vybrany obchod na zmazanie");
        }

        tradeService.deleteTrade(selectedTrade.getId());
        selectedTrade = null;
        refreshTrades();
    }

    /**
     * Obnoví zoznam obchodov
     */
    public void refreshTrades()
    {
        if (selectedAccountId == null)
        {
            trades = new ArrayList<Trade>();
            return;
        }

        trades = tradeService.getTrades(selectedAccountId);
    }

    public void setSelectedAccountId(UUID selectedAccountId)
    {
        this.selectedAccountId = selectedAccountId;
    }

    public UUID getSelectedAccountId()
    {
        return selectedAccountId;
    }

    public void setSelectedTrade(Trade selectedTrade)
    {
        this.selectedTrade = selectedTrade;
    }

    public Trade getSelectedTrade()
    {
        return selectedTrade;
    }

    public void setDraftTrade(Trade draftTrade)
    {
        this.draftTrade = draftTrade;
    }

    public Trade getDraftTrade()
    {
        return draftTrade;
    }

    public List<Trade> getTrades()
    {
        return trades;
    }
}
