package Storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Úložisko pre čítanie a zápis JSON súborov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class JsonStorage
{
    private Path basePath;

    /**
     * Konštruktor objektov triedy JsonStorage
     *
     * @param basePath základná cesta úložiska
     */
    public JsonStorage(Path basePath)
    {
        this.basePath = basePath;
    }

    /**
     * Prečíta obsah súboru
     *
     * @param path relatívna cesta k súboru
     * @return obsah súboru
     */
    public String read(String path) // I just hate Java...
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
     * Zapíše do súboru
     *
     * @param path    relatívna cesta k súboru
     * @param content obsah na zápis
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
            Files.writeString(fullPath, content == null ? "" : content, StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nepodarilo sa zapisat subor: " + path, e);
        }
    }

    /**
     * Existuje oný?
     *
     * @param path relatívna cesta k súboru
     * @return true ak súbor existuje
     */
    public boolean exists(String path)
    {
        return Files.exists(resolve(path));
    }

    /**
     * Vráti absolútnu path voči basePath
     *
     * @param path relatívna cesta
     * @return absolútna cesta
     */
    public Path resolve(String path)
    {
        return basePath.resolve(path).normalize();
    }

    public Path getBasePath()
    {
        return basePath;
    }
}
