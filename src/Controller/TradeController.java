package Controller;

import Model.Trade;
import Service.TradeService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Controller pre pohľad obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class TradeController
{
    private TradeService tradeService;
    private UUID selectedAccountId;
    private Trade selectedTrade;
    private Trade draftTrade;
    private List<Trade> trades;

    /**
     * @param tradeService služba pre správu obchodov
     */
    public TradeController(TradeService tradeService)
    {
        this.tradeService = tradeService;
        this.trades = new ArrayList<>();
    }

    /**
     * Pridá pripravený draft obchod do vybraného účtu a obnoví zoznam
     */
    public void addTrade()
    {
        if (draftTrade == null)
        {
            throw new IllegalStateException("Nie je pripraveny novy obchod");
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
     * Uloží zmeny v aktuálne vybranom obchode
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
     * Vymaže aktuálne vybraný obchod a obnoví zoznam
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
     * Znova načíta obchody pre aktuálne zvolený účet
     */
    public void refreshTrades()
    {
        if (selectedAccountId == null)
        {
            trades = new ArrayList<>();
            return;
        }
        trades = tradeService.getTrades(selectedAccountId);
    }

    public UUID getSelectedAccountId()
    {
        return selectedAccountId;
    }

    public void setSelectedAccountId(UUID selectedAccountId)
    {
        this.selectedAccountId = selectedAccountId;
    }

    public Trade getSelectedTrade()
    {
        return selectedTrade;
    }

    public void setSelectedTrade(Trade selectedTrade)
    {
        this.selectedTrade = selectedTrade;
    }

    public Trade getDraftTrade()
    {
        return draftTrade;
    }

    public void setDraftTrade(Trade draftTrade)
    {
        this.draftTrade = draftTrade;
    }

    public List<Trade> getTrades()
    {
        return trades;
    }
}
