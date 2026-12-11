package Parser;

import Model.Trade;
import Model.TradeDirection;
import Model.TradeStatus;
import Model.TradingSession;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parser CSV súborov s obchodmi
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class CsvParser
{
    private static final DateTimeFormatter FORMAT_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FORMAT_MINUTES = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public CsvParser()
    {
    }

    /**
     * Načíta CSV súbor a rozparsuje riadky na objekty Trade
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param file CSV súbor na načítanie
     * @return zoznam načítaných obchodov
     */
    public List<Trade> parse(File file)
    {
        List<String> lines = readLines(file);
        List<Trade> trades = new ArrayList<>();
        if (lines.size() < 2)
        {
            return trades;
        }

        String delimiter = findDelimiter(lines.get(0));
        String[] headers = splitLine(lines.get(0), delimiter);

        Map<String, Integer> columns = new HashMap<>();
        for (int i = 0; i < headers.length; i++)
        {
            String key = headers[i].trim().toLowerCase().replace("_", "").replace(" ", "");
            columns.put(key, i);
        }

        for (int i = 1; i < lines.size(); i++)
        {
            String[] values = splitLine(lines.get(i), delimiter);
            trades.add(parseTrade(values, columns, i + 1));
        }

        return trades;
    }

    /**
     * Zistí formát CSV súboru podľa oddeľovača v prvom riadku
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param file CSV súbor
     * @return názov formátu (CSV_COMMA, CSV_SEMICOLON, CSV_TAB alebo EMPTY)
     */
    public String detectFormat(File file)
    {
        List<String> lines = readLines(file);
        if (lines.isEmpty())
        {
            return "EMPTY";
        }

        String delimiter = findDelimiter(lines.get(0));
        if (";".equals(delimiter))
        {
            return "CSV_SEMICOLON";
        }
        if ("\t".equals(delimiter))
        {
            return "CSV_TAB";
        }
        return "CSV_COMMA";
    }

    private Trade parseTrade(String[] values, Map<String, Integer> columns, int row)
    {
        Trade trade = new Trade();

        String symbol = getCol(values, columns, "symbol");
        if (symbol != null)
        {
            trade.setSymbol(symbol);
        }

        String dir = getCol(values, columns, "direction");
        if (dir != null)
        {
            String upper = dir.toUpperCase();
            if (upper.equals("LONG") || upper.equals("BUY"))
            {
                trade.setDirection(TradeDirection.LONG);
            }
            else if (upper.equals("SHORT") || upper.equals("SELL"))
            {
                trade.setDirection(TradeDirection.SHORT);
            }
            else
            {
                throw new IllegalArgumentException("Neplatny smer na riadku " + row + ": " + dir);
            }
        }

        String session = getCol(values, columns, "session");
        if (session != null)
        {
            trade.setSession(TradingSession.valueOf(session.toUpperCase()));
        }
        else
        {
            trade.setSession(TradingSession.OTHER);
        }

        String entry = getCol(values, columns, "entryprice");
        if (entry != null)
        {
            trade.setEntryPrice(parseNumber(entry, row));
        }

        String exit = getCol(values, columns, "exitprice");
        if (exit != null)
        {
            trade.setExitPrice(parseNumber(exit, row));
        }

        String volume = getCol(values, columns, "volume");
        if (volume != null)
        {
            trade.setVolume(parseNumber(volume, row));
        }

        String commission = getCol(values, columns, "commission");
        if (commission != null)
        {
            trade.setCommission(parseNumber(commission, row));
        }

        String openTime = getCol(values, columns, "opentime");
        if (openTime != null)
        {
            trade.setOpenTime(parseDate(openTime, row));
        }

        String closeTime = getCol(values, columns, "closetime");
        if (closeTime != null)
        {
            trade.setCloseTime(parseDate(closeTime, row));
        }

        String status = getCol(values, columns, "status");
        if (status != null)
        {
            trade.setStatus(TradeStatus.valueOf(status.toUpperCase()));
        }
        else if (trade.getExitPrice() != null || trade.getCloseTime() != null)
        {
            trade.setStatus(TradeStatus.CLOSED);
        }
        else
        {
            trade.setStatus(TradeStatus.OPEN);
        }

        String pnl = getCol(values, columns, "pnl");
        if (pnl != null)
        {
            trade.setPnl(parseNumber(pnl, row));
        }
        else if (trade.getStatus() == TradeStatus.CLOSED)
        {
            trade.calculatePnl();
        }

        String note = getCol(values, columns, "note");
        if (note != null)
        {
            trade.setNote(note);
        }

        return trade;
    }

    private List<String> readLines(File file)
    {
        if (file == null || !file.isFile())
        {
            throw new IllegalArgumentException("CSV subor neexistuje");
        }

        try
        {
            List<String> lines = new ArrayList<>();
            boolean first = true;
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8))
            {
                if (first && line.startsWith("\uFEFF"))
                {
                    line = line.substring(1);
                }
                first = false;
                if (!line.isBlank())
                {
                    lines.add(line);
                }
            }
            return lines;
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nepodarilo sa nacitat CSV subor: " + file.getPath(), e);
        }
    }

    private String findDelimiter(String header)
    {
        if (header.contains(";"))
        {
            return ";";
        }
        if (header.contains("\t"))
        {
            return "\t";
        }
        return ",";
    }

    private String[] splitLine(String line, String delimiter)
    {
        char sep = delimiter.charAt(0);
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++)
        {
            char c = line.charAt(i);
            if (inQuotes)
            {
                if (c == '"')
                {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"')
                    {
                        current.append('"');
                        i++;
                    }
                    else
                    {
                        inQuotes = false;
                    }
                }
                else
                {
                    current.append(c);
                }
            }
            else if (c == '"' && current.toString().isBlank())
            {
                current.setLength(0);
                inQuotes = true;
            }
            else if (c == sep)
            {
                parts.add(current.toString().trim());
                current.setLength(0);
            }
            else
            {
                current.append(c);
            }
        }
        parts.add(current.toString().trim());
        return parts.toArray(new String[0]);
    }

    private String getCol(String[] values, Map<String, Integer> columns, String name)
    {
        Integer idx = columns.get(name);
        if (idx == null || idx >= values.length || values[idx].isBlank())
        {
            return null;
        }
        return values[idx].trim();
    }

    private BigDecimal parseNumber(String raw, int row)
    {
        try
        {
            return new BigDecimal(raw.replace(",", "."));
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException("Neplatne cislo na riadku " + row + ": " + raw, e);
        }
    }

    private LocalDateTime parseDate(String raw, int row)
    {
        try
        {
            return LocalDateTime.parse(raw);
        }
        catch (DateTimeParseException ignored)
        {
        }

        try
        {
            return LocalDateTime.parse(raw, FORMAT_SECONDS);
        }
        catch (DateTimeParseException ignored)
        {
        }

        try
        {
            return LocalDateTime.parse(raw, FORMAT_MINUTES);
        }
        catch (DateTimeParseException e)
        {
            throw new IllegalArgumentException("Neplatny datum na riadku " + row + ": " + raw, e);
        }
    }
}
