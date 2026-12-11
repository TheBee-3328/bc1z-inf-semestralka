package Storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Čítanie a zápis JSON súborov (bez externých knižníc)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class JsonStorage
{
    private Path basePath;

    /**
     * @param basePath základný priečinok, kam sa budú ukladať dáta
     */
    public JsonStorage(Path basePath)
    {
        this.basePath = basePath;
    }

    /**
     * Načíta obsah súboru ako text. Ak súbor neexistuje, vráti null
     *
     * @param path relatívna cesta k súboru
     * @return obsah súboru alebo null
     */
    public String read(String path)
    {
        try
        {
            Path fullPath = resolve(path);
            if (!Files.exists(fullPath))
            {
                return null;
            }
            return Files.readString(fullPath, StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nepodarilo sa precitat subor: " + path, e);
        }
    }

    /**
     * Zapíše text do súboru (ak priečinky neexistujú, vytvorí ich)
     *
     * @param path relatívna cesta k súboru
     * @param content text na uloženie
     */
    public void write(String path, String content)
    {
        try
        {
            Path fullPath = resolve(path);
            Path parent = fullPath.getParent();
            if (parent != null)
            {
                Files.createDirectories(parent);
            }
            if (content == null)
            {
                content = "";
            }
            Files.writeString(fullPath, content, StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nepodarilo sa zapisat subor: " + path, e);
        }
    }

    /**
     * Skontroluje, či súbor na danej ceste existuje
     *
     * @param path relatívna cesta k súboru
     * @return true ak súbor existuje
     */
    public boolean exists(String path)
    {
        return Files.exists(resolve(path));
    }

    /**
     * Poskladá plnú cestu voči základnému priečinku
     *
     * @param path relatívna cesta
     * @return normalizovaná cesta
     */
    public Path resolve(String path)
    {
        return basePath.resolve(path).normalize();
    }

    public Path getBasePath()
    {
        return basePath;
    }

    // jednoduché pomocné metódy pre JSON, keďže nepoužívame Gson ani Jackson

    /**
     * Pridá jedno JSON pole vo formáte "kluc": "hodnota" do StringBuildera
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param sb cieľový StringBuilder
     * @param key názov poľa
     * @param value hodnota (môže byť null)
     * @param last true ak je to posledné pole v objekte (bez čiarky)
     */
    public static void appendField(StringBuilder sb, String key, String value, boolean last)
    {
        sb.append("    \"").append(key).append("\": ");
        if (value == null)
        {
            sb.append("null");
        }
        else
        {
            String escaped = value
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
            sb.append("\"").append(escaped).append("\"");
        }

        if (!last)
        {
            sb.append(",");
        }
        sb.append("\n");
    }

    /**
     * Rozdelí JSON pole objektov na zoznam jednotlivých objektov {...}
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param json celý obsah JSON súboru
     * @return zoznam JSON objektov ako text
     */
    public static List<String> splitObjects(String json)
    {
        List<String> objects = new ArrayList<>();
        if (json == null || json.isBlank())
        {
            return objects;
        }

        int depth = 0;
        int start = -1;
        boolean inQuotes = false;

        for (int i = 0; i < json.length(); i++)
        {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\'))
            {
                inQuotes = !inQuotes;
            }
            else if (!inQuotes)
            {
                if (c == '{')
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
                    if (depth == 0 && start != -1)
                    {
                        objects.add(json.substring(start, i + 1));
                        start = -1;
                    }
                }
            }
        }
        return objects;
    }

    /**
     * Vytiahne hodnotu jedného poľa z JSON objektu
     * Zdroj (AI:W): vygenerované s pomocou AI (podrobnosti v AI_USAGE.md)
     *
     * @param object text JSON objektu
     * @param field názov hľadaného poľa
     * @return hodnota poľa alebo null
     */
    public static String readField(String object, String field)
    {
        String key = "\"" + field + "\"";
        int idx = object.indexOf(key);
        if (idx == -1)
        {
            return null;
        }

        int colon = object.indexOf(':', idx + key.length());
        if (colon == -1)
        {
            return null;
        }

        int pos = colon + 1;
        while (pos < object.length() && Character.isWhitespace(object.charAt(pos)))
        {
            pos++;
        }

        if (pos >= object.length() || object.startsWith("null", pos) || object.charAt(pos) != '"')
        {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = pos + 1; i < object.length(); i++)
        {
            char c = object.charAt(i);
            if (c == '\\' && i + 1 < object.length())
            {
                char next = object.charAt(++i);
                if (next == 'n')
                {
                    sb.append('\n');
                }
                else if (next == 'r')
                {
                    sb.append('\r');
                }
                else if (next == 't')
                {
                    sb.append('\t');
                }
                else
                {
                    sb.append(next);
                }
            }
            else if (c == '"')
            {
                return sb.toString();
            }
            else
            {
                sb.append(c);
            }
        }
        return null;
    }
}
