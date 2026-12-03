package Parser;

import Model.Trade;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser CSV súborov s obchodmi
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class CsvParser
{
    /**
     * Konštruktor objektov triedy CsvParser
     */
    public CsvParser()
    {
    }

    /**
     * Parsuje CSV súbor na zoznam obchodov
     *
     * @param file CSV súbor
     * @return zoznam obchodov
     */
    public List<Trade> parse(File file)
    {
        return new ArrayList<Trade>();
    }

    /**
     * Deteguje formát CSV súboru
     *
     * @param file CSV súbor
     * @return názov formátu
     */
    public String detectFormat(File file)
    {
        return null;
    }
}
