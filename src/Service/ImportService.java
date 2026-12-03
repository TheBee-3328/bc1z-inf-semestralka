package Service;

import Model.Trade;
import Parser.CsvParser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Služba pre import obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class ImportService
{
    // Asociácie
    private CsvParser csvParser;
    private TradeService tradeService;

    /**
     * Konštruktor objektov triedy ImportService
     *
     * @param csvParser    parser CSV súborov
     * @param tradeService služba obchodov
     */
    public ImportService(CsvParser csvParser, TradeService tradeService)
    {
        this.csvParser = csvParser;
        this.tradeService = tradeService;
    }

    /**
     * Importuje obchody zo súboru
     *
     * @param file      súbor s obchodmi
     * @param accountId identifikátor účtu
     */
    public void importTrades(File file, UUID accountId)
    {
    }

    /**
     * Zobrazí náhľad importu zo súboru
     *
     * @param file súbor s obchodmi
     * @return zoznam obchodov na import
     */
    public List<Trade> previewImport(File file)
    {
        return new ArrayList<Trade>();
    }

    /**
     * Overí dáta pred importom
     *
     * @param trades zoznam obchodov
     */
    public void validateImportData(List<Trade> trades)
    {
    }
}
