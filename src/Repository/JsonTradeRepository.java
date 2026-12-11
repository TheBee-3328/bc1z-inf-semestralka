package Repository;

import Model.Trade;
import Model.TradeDirection;
import Model.TradeStatus;
import Model.TradingSession;
import Storage.JsonStorage;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repozitár obchodov - každý účet má vlastný JSON súbor v priečinku trades/
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class JsonTradeRepository implements TradeRepository
{
    private static final String TRADES_DIR = "trades";

    private JsonStorage jsonStorage;

    /**
     * @param jsonStorage úložisko pre prácu so súbormi
     */
    public JsonTradeRepository(JsonStorage jsonStorage)
    {
        this.jsonStorage = jsonStorage;
    }

    /**
     * Načíta všetky obchody patriace danému účtu
     *
     * @param accountId ID účtu
     * @return zoznam obchodov
     */
    @Override
    public List<Trade> findAllByAccountId(UUID accountId)
    {
        if (accountId == null)
        {
            return new ArrayList<>();
        }

        String path = tradeFile(accountId);
        if (!jsonStorage.exists(path))
        {
            return new ArrayList<>();
        }
        return parseTrades(jsonStorage.read(path), accountId);
    }

    /**
     * Vyhľadá obchod podľa ID naprieč všetkými súbormi účtov
     *
     * @param id ID obchodu
     * @return Optional s obchodom, ak existuje
     */
    @Override
    public Optional<Trade> findById(UUID id)
    {
        if (id == null)
        {
            return Optional.empty();
        }

        for (UUID accountId : getAccountIds())
        {
            for (Trade trade : findAllByAccountId(accountId))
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
     * Uloží obchod do JSON súboru príslušného účtu (pridá nový alebo aktualizuje existujúci)
     *
     * @param trade obchod na uloženie
     */
    @Override
    public void save(Trade trade)
    {
        if (trade == null || trade.getAccountId() == null)
        {
            throw new IllegalArgumentException("Obchod musi mat priradeny ucet");
        }
        if (trade.getId() == null)
        {
            trade.setId(UUID.randomUUID());
        }

        List<Trade> trades = findAllByAccountId(trade.getAccountId());
        boolean found = false;
        for (int i = 0; i < trades.size(); i++)
        {
            if (trade.getId().equals(trades.get(i).getId()))
            {
                trades.set(i, trade);
                found = true;
                break;
            }
        }

        if (!found)
        {
            trades.add(trade);
        }

        jsonStorage.write(tradeFile(trade.getAccountId()), toJson(trades));
    }

    /**
     * Vymaže obchod podľa ID
     *
     * @param id ID obchodu
     */
    @Override
    public void delete(UUID id)
    {
        if (id == null)
        {
            return;
        }

        for (UUID accountId : getAccountIds())
        {
            List<Trade> trades = findAllByAccountId(accountId);
            boolean removed = false;
            for (int i = trades.size() - 1; i >= 0; i--)
            {
                if (id.equals(trades.get(i).getId()))
                {
                    trades.remove(i);
                    removed = true;
                }
            }
            if (removed)
            {
                jsonStorage.write(tradeFile(accountId), toJson(trades));
                return;
            }
        }
    }

    /**
     * Uloží zoznam obchodov naraz
     *
     * @param trades zoznam obchodov
     */
    @Override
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

    private String tradeFile(UUID accountId)
    {
        return TRADES_DIR + "/" + accountId + ".json";
    }

    private List<UUID> getAccountIds()
    {
        List<UUID> ids = new ArrayList<>();
        File dir = jsonStorage.resolve(TRADES_DIR).toFile();
        File[] files = dir.listFiles();
        if (files == null)
        {
            return ids;
        }

        for (File file : files)
        {
            String name = file.getName();
            if (name.endsWith(".json"))
            {
                try
                {
                    ids.add(UUID.fromString(name.substring(0, name.length() - 5)));
                }
                catch (IllegalArgumentException ignored)
                {
                    // preskočíme súbory ktoré nie sú UUID
                }
            }
        }
        return ids;
    }

    /**
     * Serializuje zoznam obchodov do JSON formátu
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     */
    private String toJson(List<Trade> trades)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < trades.size(); i++)
        {
            Trade t = trades.get(i);
            sb.append("  {\n");
            JsonStorage.appendField(sb, "id", toStr(t.getId()), false);
            JsonStorage.appendField(sb, "accountId", toStr(t.getAccountId()), false);
            JsonStorage.appendField(sb, "symbol", t.getSymbol(), false);
            JsonStorage.appendField(sb, "direction", toStr(t.getDirection()), false);
            JsonStorage.appendField(sb, "status", toStr(t.getStatus()), false);
            JsonStorage.appendField(sb, "session", toStr(t.getSession()), false);
            JsonStorage.appendField(sb, "entryPrice", decStr(t.getEntryPrice()), false);
            JsonStorage.appendField(sb, "exitPrice", decStr(t.getExitPrice()), false);
            JsonStorage.appendField(sb, "volume", decStr(t.getVolume()), false);
            JsonStorage.appendField(sb, "pnl", decStr(t.getPnl()), false);
            JsonStorage.appendField(sb, "commission", decStr(t.getCommission()), false);
            JsonStorage.appendField(sb, "openTime", toStr(t.getOpenTime()), false);
            JsonStorage.appendField(sb, "closeTime", toStr(t.getCloseTime()), false);
            JsonStorage.appendField(sb, "note", t.getNote(), true);
            sb.append("  }");
            if (i < trades.size() - 1)
            {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Načíta zoznam obchodov z JSON textu
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     */
    private List<Trade> parseTrades(String json, UUID defaultAccountId)
    {
        List<Trade> trades = new ArrayList<>();
        for (String obj : JsonStorage.splitObjects(json))
        {
            Trade trade = new Trade();

            String id = JsonStorage.readField(obj, "id");
            if (id != null && !id.isEmpty())
            {
                trade.setId(UUID.fromString(id));
            }

            String accId = JsonStorage.readField(obj, "accountId");
            if (accId != null && !accId.isEmpty())
            {
                trade.setAccountId(UUID.fromString(accId));
            }
            else
            {
                trade.setAccountId(defaultAccountId);
            }

            trade.setSymbol(JsonStorage.readField(obj, "symbol"));

            String dir = JsonStorage.readField(obj, "direction");
            if (dir != null)
            {
                trade.setDirection(TradeDirection.valueOf(dir));
            }

            String status = JsonStorage.readField(obj, "status");
            if (status != null)
            {
                trade.setStatus(TradeStatus.valueOf(status));
            }

            String session = JsonStorage.readField(obj, "session");
            if (session != null)
            {
                trade.setSession(TradingSession.valueOf(session));
            }

            trade.setEntryPrice(toDecimal(JsonStorage.readField(obj, "entryPrice")));
            trade.setExitPrice(toDecimal(JsonStorage.readField(obj, "exitPrice")));
            trade.setVolume(toDecimal(JsonStorage.readField(obj, "volume")));
            trade.setPnl(toDecimal(JsonStorage.readField(obj, "pnl")));
            trade.setCommission(toDecimal(JsonStorage.readField(obj, "commission")));

            String openTime = JsonStorage.readField(obj, "openTime");
            if (openTime != null)
            {
                trade.setOpenTime(LocalDateTime.parse(openTime));
            }

            String closeTime = JsonStorage.readField(obj, "closeTime");
            if (closeTime != null)
            {
                trade.setCloseTime(LocalDateTime.parse(closeTime));
            }

            trade.setNote(JsonStorage.readField(obj, "note"));
            trades.add(trade);
        }
        return trades;
    }

    private String toStr(Object obj)
    {
        if (obj == null)
        {
            return null;
        }
        return obj.toString();
    }

    private String decStr(BigDecimal val)
    {
        if (val == null)
        {
            return null;
        }
        return val.toPlainString();
    }

    private BigDecimal toDecimal(String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }
        return new BigDecimal(value);
    }
}
