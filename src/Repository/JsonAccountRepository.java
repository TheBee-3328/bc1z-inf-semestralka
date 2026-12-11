package Repository;

import Model.Account;
import Storage.JsonStorage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repozitár účtov ukladaný do accounts.json
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class JsonAccountRepository implements AccountRepository
{
    private static final String ACCOUNTS_FILE = "accounts.json";

    private JsonStorage jsonStorage;

    /**
     * @param jsonStorage úložisko pre prácu so súbormi
     */
    public JsonAccountRepository(JsonStorage jsonStorage)
    {
        this.jsonStorage = jsonStorage;
    }

    /**
     * Načíta všetky uložené účty z accounts.json
     *
     * @return zoznam účtov
     */
    @Override
    public List<Account> findAll()
    {
        if (!jsonStorage.exists(ACCOUNTS_FILE))
        {
            return new ArrayList<>();
        }
        return parseAccounts(jsonStorage.read(ACCOUNTS_FILE));
    }

    /**
     * Vyhľadá účet podľa ID
     *
     * @param id identifikátor účtu
     * @return Optional s účtom, ak sa našiel
     */
    @Override
    public Optional<Account> findById(UUID id)
    {
        if (id == null)
        {
            return Optional.empty();
        }

        for (Account account : findAll())
        {
            if (id.equals(account.getId()))
            {
                return Optional.of(account);
            }
        }
        return Optional.empty();
    }

    /**
     * Uloží nový účet alebo prepíše existujúci s rovnakým ID
     *
     * @param account účet na uloženie
     */
    @Override
    public void save(Account account)
    {
        if (account == null)
        {
            throw new IllegalArgumentException("Ucet nesmie byt null");
        }
        if (account.getId() == null)
        {
            account.setId(UUID.randomUUID());
        }

        List<Account> accounts = findAll();
        boolean found = false;
        for (int i = 0; i < accounts.size(); i++)
        {
            if (account.getId().equals(accounts.get(i).getId()))
            {
                accounts.set(i, account);
                found = true;
                break;
            }
        }

        if (!found)
        {
            accounts.add(account);
        }

        jsonStorage.write(ACCOUNTS_FILE, toJson(accounts));
    }

    /**
     * Odstráni účet podľa ID
     *
     * @param id identifikátor účtu
     */
    @Override
    public void delete(UUID id)
    {
        if (id == null)
        {
            return;
        }

        List<Account> accounts = findAll();
        boolean changed = false;
        for (int i = accounts.size() - 1; i >= 0; i--)
        {
            if (id.equals(accounts.get(i).getId()))
            {
                accounts.remove(i);
                changed = true;
            }
        }

        if (changed)
        {
            jsonStorage.write(ACCOUNTS_FILE, toJson(accounts));
        }
    }

    /**
     * Serializuje zoznam účtov do JSON formátu
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     */
    private String toJson(List<Account> accounts)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < accounts.size(); i++)
        {
            Account a = accounts.get(i);
            sb.append("  {\n");
            JsonStorage.appendField(sb, "id", toStr(a.getId()), false);
            JsonStorage.appendField(sb, "name", a.getName(), false);
            JsonStorage.appendField(sb, "broker", a.getBroker(), false);
            JsonStorage.appendField(sb, "initialBalance",
                    a.getInitialBalance() != null ? a.getInitialBalance().toPlainString() : null, false);
            JsonStorage.appendField(sb, "currency", a.getCurrency(), true);
            sb.append("  }");
            if (i < accounts.size() - 1)
            {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Načíta zoznam účtov z JSON textu
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     */
    private List<Account> parseAccounts(String json)
    {
        List<Account> accounts = new ArrayList<>();
        for (String obj : JsonStorage.splitObjects(json))
        {
            Account account = new Account();

            String id = JsonStorage.readField(obj, "id");
            if (id != null && !id.isEmpty())
            {
                account.setId(UUID.fromString(id));
            }

            account.setName(JsonStorage.readField(obj, "name"));
            account.setBroker(JsonStorage.readField(obj, "broker"));

            String balance = JsonStorage.readField(obj, "initialBalance");
            if (balance != null && !balance.isEmpty())
            {
                account.setInitialBalance(new BigDecimal(balance));
            }

            account.setCurrency(JsonStorage.readField(obj, "currency"));
            accounts.add(account);
        }
        return accounts;
    }

    private String toStr(Object obj)
    {
        if (obj == null)
        {
            return null;
        }
        return obj.toString();
    }
}
