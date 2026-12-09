package Service;

import Model.Trade;
import Parser.CsvParser;

import java.io.File;
import java.util.List;
import java.util.UUID;

/**
 * Služba pre import obchodov z CSV súboru
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class ImportService
{
    private CsvParser csvParser;
    private TradeService tradeService;

    /**
     * @param csvParser parser CSV súborov
     * @param tradeService služba pre validáciu a uloženie obchodov
     */
    public ImportService(CsvParser csvParser, TradeService tradeService)
    {
        this.csvParser = csvParser;
        this.tradeService = tradeService;
    }

    /**
     * Načíta obchody z CSV súboru, priradí im accountId, zvaliduje ich a uloží
     *
     * @param file CSV súbor s obchodmi
     * @param accountId ID účtu, ku ktorému obchody patria
     */
    public void importTrades(File file, UUID accountId)
    {
        if (accountId == null)
        {
            throw new IllegalArgumentException("accountId nesmie byt null");
        }

        List<Trade> trades = previewImport(file);
        for (Trade trade : trades)
        {
            if (trade != null && trade.getAccountId() == null)
            {
                trade.setAccountId(accountId);
            }
        }

        validateImportData(trades);

        for (Trade trade : trades)
        {
            tradeService.addTrade(trade);
        }
    }

    /**
     * Vráti náhľad obchodov načítaných z CSV bez ich uloženia
     *
     * @param file CSV súbor
     * @return zoznam naparsovaných obchodov
     */
    public List<Trade> previewImport(File file)
    {
        if (file == null)
        {
            throw new IllegalArgumentException("Subor na import nesmie byt null");
        }
        return csvParser.parse(file);
    }

    /**
     * Overí všetky obchody pred samotným uložením importu
     *
     * @param trades zoznam obchodov na kontrolu
     */
    public void validateImportData(List<Trade> trades)
    {
        if (trades == null)
        {
            throw new IllegalArgumentException("Zoznam obchodov nesmie byt null");
        }
        for (Trade trade : trades)
        {
            tradeService.validateTrade(trade);
        }
    }
}
