package Repository;

import Model.Account;
import Storage.JsonStorage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JSON implementácia repozitára účtov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class JsonAccountRepository implements AccountRepository
{
    private static final String ACCOUNTS_FILE = "accounts.json";

    // Asociácie
    private JsonStorage jsonStorage;

    /**
     * Konštruktor objektov triedy JsonAccountRepository
     *
     * @param jsonStorage úložisko JSON súborov
     */
    public JsonAccountRepository(JsonStorage jsonStorage)
    {
        this.jsonStorage = jsonStorage;
    }

    /**
     * {@inheritDoc}
     */
    public List<Account> findAll()
    {
        return loadAccounts();
    }

    /**
     * {@inheritDoc}
     */
    public Optional<Account> findById(UUID id)
    {
        if (id == null)
        {
            return Optional.empty();
        }

        for (Account account : loadAccounts())
        {
            if (id.equals(account.getId()))
            {
                return Optional.of(account);
            }
        }

        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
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

        List<Account> accounts = loadAccounts();
        boolean updated = false;
        for (int i = 0; i < accounts.size(); i++)
        {
            if (account.getId().equals(accounts.get(i).getId()))
            {
                accounts.set(i, account);
                updated = true;
                break;
            }
        }

        if (!updated)
        {
            accounts.add(account);
        }

        writeAccounts(accounts);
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

        List<Account> accounts = loadAccounts();
        boolean removed = false;
        Iterator<Account> iterator = accounts.iterator();
        while (iterator.hasNext())
        {
            Account account = iterator.next();
            if (id.equals(account.getId()))
            {
                iterator.remove();
                removed = true;
            }
        }

        if (removed)
        {
            writeAccounts(accounts);
        }
    }

    private List<Account> loadAccounts()
    {
        if (!jsonStorage.exists(ACCOUNTS_FILE))
        {
            return new ArrayList<Account>();
        }

        return deserializeAccounts(jsonStorage.read(ACCOUNTS_FILE));
    }

    private void writeAccounts(List<Account> accounts)
    {
        jsonStorage.write(ACCOUNTS_FILE, serializeAccounts(accounts));
    }

    private String serializeAccounts(List<Account> accounts)
    {
        StringBuilder builder = new StringBuilder();
        builder.append("[\n");
        for (int i = 0; i < accounts.size(); i++)
        {
            if (i > 0)
            {
                builder.append(",\n");
            }
            builder.append(serializeAccount(accounts.get(i)));
        }
        builder.append("\n]");
        return builder.toString();
    }

    private String serializeAccount(Account account)
    {
        StringBuilder builder = new StringBuilder();
        builder.append("  {\n");
        appendField(builder, "id", account.getId() == null ? null : account.getId().toString(), true);
        appendField(builder, "name", account.getName(), true);
        appendField(builder, "broker", account.getBroker(), true);
        appendField(builder, "initialBalance",
                account.getInitialBalance() == null ? null : account.getInitialBalance().toPlainString(), true);
        appendField(builder, "currency", account.getCurrency(), false);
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

    private List<Account> deserializeAccounts(String content)
    {
        List<Account> accounts = new ArrayList<Account>();
        if (content == null || content.isBlank())
        {
            return accounts;
        }

        String trimmed = content.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]"))
        {
            return accounts;
        }

        String body = trimmed.substring(1, trimmed.length() - 1).trim();
        if (body.isEmpty())
        {
            return accounts;
        }

        for (String object : splitObjects(body))
        {
            accounts.add(deserializeAccount(object));
        }

        return accounts;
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

    private Account deserializeAccount(String object)
    {
        Account account = new Account();
        account.setId(parseUuid(readString(object, "id")));
        account.setName(readString(object, "name"));
        account.setBroker(readString(object, "broker"));
        account.setInitialBalance(parseDecimal(readString(object, "initialBalance")));
        account.setCurrency(readString(object, "currency"));
        return account;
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
}
