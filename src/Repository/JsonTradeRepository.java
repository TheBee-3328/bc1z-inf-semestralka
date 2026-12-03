package Repository;

import Model.Trade;
import Model.TradeDirection;
import Model.TradeStatus;
import Model.TradingSession;
import Storage.JsonStorage;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JSON pre repozitár obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class JsonTradeRepository implements TradeRepository
{
    private static final String TRADES_DIR = "trades";

    // Asociácie
    private JsonStorage jsonStorage;

    /**
     * Konštruktor objektov triedy JsonTradeRepository
     *
     * @param jsonStorage úložisko JSON súborov
     */
    public JsonTradeRepository(JsonStorage jsonStorage)
    {
        this.jsonStorage = jsonStorage;
    }

    /**
     * {@inheritDoc}
     */
    public List<Trade> findAllByAccountId(UUID accountId)
    {
        if (accountId == null)
        {
            return new ArrayList<Trade>();
        }
        return loadTrades(accountId);
    }

    /**
     * {@inheritDoc}
     */
    public Optional<Trade> findById(UUID id)
    {
        if (id == null)
        {
            return Optional.empty();
        }

        for (UUID accountId : listAccountIds())
        {
            for (Trade trade : loadTrades(accountId))
            {
                if (id.equals(trade.getId()))
                {
                    return Optional.of(trade);
                }
            }
        }

        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    public void save(Trade trade)
    {
        if (trade == null || trade.getAccountId() == null)
        {
            throw new IllegalArgumentException("Obchod musi mat accountId");
        }

        if (trade.getId() == null)
        {
            trade.setId(UUID.randomUUID());
        }

        // Ak sa obchod presunul medzi uctami, zmaz ho zo stareho suboru
        Optional<Trade> existing = findById(trade.getId());
        if (existing.isPresent()
                && existing.get().getAccountId() != null
                && !existing.get().getAccountId().equals(trade.getAccountId()))
        {
            removeFromAccount(existing.get().getAccountId(), trade.getId());
        }

        List<Trade> trades = loadTrades(trade.getAccountId());
        boolean updated = false;
        for (int i = 0; i < trades.size(); i++)
        {
            if (trade.getId().equals(trades.get(i).getId()))
            {
                trades.set(i, trade);
                updated = true;
                break;
            }
        }

        if (!updated)
        {
            trades.add(trade);
        }

        writeTrades(trade.getAccountId(), trades);
    }

    /**
     * {@inheritDoc}
     */
    public void delete(UUID id)
    {
        if (id == null)
        {
            return;
        }

        for (UUID accountId : listAccountIds())
        {
            if (removeFromAccount(accountId, id))
            {
                return;
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    public void saveAll(List<Trade> trades)
    {
        if (trades == null)
        {
            return;
        }

        for (Trade trade : trades)
        {
            save(trade);
        }
    }

    private boolean removeFromAccount(UUID accountId, UUID tradeId)
    {
        List<Trade> trades = loadTrades(accountId);
        boolean removed = false;
        Iterator<Trade> iterator = trades.iterator();
        while (iterator.hasNext())
        {
            Trade trade = iterator.next();
            if (tradeId.equals(trade.getId()))
            {
                iterator.remove();
                removed = true;
            }
        }

        if (removed)
        {
            writeTrades(accountId, trades);
        }

        return removed;
    }

    private List<Trade> loadTrades(UUID accountId)
    {
        String path = filePath(accountId);
        if (!jsonStorage.exists(path))
        {
            return new ArrayList<Trade>();
        }

        String content = jsonStorage.read(path);
        return deserializeTrades(content, accountId);
    }

    private void writeTrades(UUID accountId, List<Trade> trades)
    {
        jsonStorage.write(filePath(accountId), serializeTrades(trades));
    }

    private String filePath(UUID accountId)
    {
        return TRADES_DIR + "/" + accountId.toString() + ".json";
    }

    private List<UUID> listAccountIds()
    {
        List<UUID> ids = new ArrayList<UUID>();
        Path dir = jsonStorage.resolve(TRADES_DIR);
        if (!Files.isDirectory(dir))
        {
            return ids;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.json"))
        {
            for (Path file : stream)
            {
                String name = file.getFileName().toString();
                String raw = name.substring(0, name.length() - 5);
                try
                {
                    ids.add(UUID.fromString(raw));
                }
                catch (IllegalArgumentException ignored)
                {
                }
            }
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nepodarilo sa nacitat adresar obchodov", e);
        }

        return ids;
    }

    private String serializeTrades(List<Trade> trades)
    {
        StringBuilder builder = new StringBuilder();
        builder.append("[\n");
        for (int i = 0; i < trades.size(); i++)
        {
            if (i > 0)
            {
                builder.append(",\n");
            }
            builder.append(serializeTrade(trades.get(i)));
        }
        builder.append("\n]");
        return builder.toString();
    }

    private String serializeTrade(Trade trade)
    {
        StringBuilder builder = new StringBuilder();
        builder.append("  {\n");
        appendField(builder, "id", trade.getId() == null ? null : trade.getId().toString(), true);
        appendField(builder, "accountId", trade.getAccountId() == null ? null : trade.getAccountId().toString(), true);
        appendField(builder, "symbol", trade.getSymbol(), true);
        appendField(builder, "direction", trade.getDirection() == null ? null : trade.getDirection().name(), true);
        appendField(builder, "status", trade.getStatus() == null ? null : trade.getStatus().name(), true);
        appendField(builder, "session", trade.getSession() == null ? null : trade.getSession().name(), true);
        appendField(builder, "entryPrice", trade.getEntryPrice() == null ? null : trade.getEntryPrice().toPlainString(), true);
        appendField(builder, "exitPrice", trade.getExitPrice() == null ? null : trade.getExitPrice().toPlainString(), true);
        appendField(builder, "volume", trade.getVolume() == null ? null : trade.getVolume().toPlainString(), true);
        appendField(builder, "pnl", trade.getPnl() == null ? null : trade.getPnl().toPlainString(), true);
        appendField(builder, "commission", trade.getCommission() == null ? null : trade.getCommission().toPlainString(), true);
        appendField(builder, "openTime", trade.getOpenTime() == null ? null : trade.getOpenTime().toString(), true);
        appendField(builder, "closeTime", trade.getCloseTime() == null ? null : trade.getCloseTime().toString(), true);
        appendField(builder, "note", trade.getNote(), false);
        builder.append("\n  }");
        return builder.toString();
    }

    private void appendField(StringBuilder builder, String name, String value, boolean comma)
    {
        builder.append("    \"").append(name).append("\": ");
        if (value == null)
        {
            builder.append("null");
        }
        else
        {
            builder.append("\"").append(escape(value)).append("\"");
        }
        if (comma)
        {
            builder.append(",");
        }
        builder.append("\n");
    }

    private String escape(String value)
    {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private List<Trade> deserializeTrades(String content, UUID accountId)
    {
        List<Trade> trades = new ArrayList<Trade>();
        if (content == null || content.isBlank())
        {
            return trades;
        }

        String trimmed = content.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]"))
        {
            return trades;
        }

        String body = trimmed.substring(1, trimmed.length() - 1).trim();
        if (body.isEmpty())
        {
            return trades;
        }

        List<String> objects = splitObjects(body);
        for (String object : objects)
        {
            Trade trade = deserializeTrade(object);
            if (trade.getAccountId() == null)
            {
                trade.setAccountId(accountId);
            }
            trades.add(trade);
        }

        return trades;
    }

    private List<String> splitObjects(String body)
    {
        List<String> objects = new ArrayList<String>();
        int depth = 0;
        int start = -1;
        boolean inString = false;
        boolean escaped = false;

        for (int i = 0; i < body.length(); i++)
        {
            char c = body.charAt(i);
            if (inString)
            {
                if (escaped)
                {
                    escaped = false;
                }
                else if (c == '\\')
                {
                    escaped = true;
                }
                else if (c == '"')
                {
                    inString = false;
                }
                continue;
            }

            if (c == '"')
            {
                inString = true;
            }
            else if (c == '{')
            {
                if (depth == 0)
                {
                    start = i;
                }
                depth++;
            }
            else if (c == '}')
            {
                depth--;
                if (depth == 0 && start >= 0)
                {
                    objects.add(body.substring(start, i + 1));
                    start = -1;
                }
            }
        }

        return objects;
    }

    private Trade deserializeTrade(String object)
    {
        Trade trade = new Trade();
        trade.setId(parseUuid(readString(object, "id")));
        trade.setAccountId(parseUuid(readString(object, "accountId")));
        trade.setSymbol(readString(object, "symbol"));
        trade.setDirection(parseEnum(TradeDirection.class, readString(object, "direction")));
        trade.setStatus(parseEnum(TradeStatus.class, readString(object, "status")));
        trade.setSession(parseEnum(TradingSession.class, readString(object, "session")));
        trade.setEntryPrice(parseDecimal(readString(object, "entryPrice")));
        trade.setExitPrice(parseDecimal(readString(object, "exitPrice")));
        trade.setVolume(parseDecimal(readString(object, "volume")));
        trade.setPnl(parseDecimal(readString(object, "pnl")));
        trade.setCommission(parseDecimal(readString(object, "commission")));
        trade.setOpenTime(parseDateTime(readString(object, "openTime")));
        trade.setCloseTime(parseDateTime(readString(object, "closeTime")));
        trade.setNote(readString(object, "note"));
        return trade;
    }

    private String readString(String object, String field)
    {
        String key = "\"" + field + "\"";
        int keyIndex = object.indexOf(key);
        if (keyIndex < 0)
        {
            return null;
        }

        int colon = object.indexOf(':', keyIndex + key.length());
        if (colon < 0)
        {
            return null;
        }

        int i = colon + 1;
        while (i < object.length() && Character.isWhitespace(object.charAt(i)))
        {
            i++;
        }

        if (i >= object.length())
        {
            return null;
        }

        if (object.startsWith("null", i))
        {
            return null;
        }

        if (object.charAt(i) != '"')
        {
            return null;
        }

        StringBuilder value = new StringBuilder();
        boolean escaped = false;
        for (int j = i + 1; j < object.length(); j++)
        {
            char c = object.charAt(j);
            if (escaped)
            {
                switch (c)
                {
                    case 'n':
                        value.append('\n');
                        break;
                    case 'r':
                        value.append('\r');
                        break;
                    case 't':
                        value.append('\t');
                        break;
                    case '"':
                        value.append('"');
                        break;
                    case '\\':
                        value.append('\\');
                        break;
                    default:
                        value.append(c);
                        break;
                }
                escaped = false;
            }
            else if (c == '\\')
            {
                escaped = true;
            }
            else if (c == '"')
            {
                return value.toString();
            }
            else
            {
                value.append(c);
            }
        }

        return null;
    }

    private UUID parseUuid(String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }
        return UUID.fromString(value);
    }

    private BigDecimal parseDecimal(String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }
        return new BigDecimal(value);
    }

    private LocalDateTime parseDateTime(String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }
        return LocalDateTime.parse(value);
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }
        return Enum.valueOf(type, value);
    }
}
