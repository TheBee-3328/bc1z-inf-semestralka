import Controller.AccountController;
import Controller.AnalyticsController;
import Controller.DashboardController;
import Controller.MainController;
import Controller.TradeController;
import Parser.CsvParser;
import Repository.AccountRepository;
import Repository.JsonAccountRepository;
import Repository.JsonTradeRepository;
import Repository.TradeRepository;
import Service.AccountService;
import Service.DrawdownService;
import Service.ImportService;
import Service.StatisticsService;
import Service.TradeService;
import Storage.JsonStorage;
import View.MainFrame;
import View.Theme;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

/**
 * Vstupný bod aplikácie TheBee Trading Journal
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 1.0.0
 */
public class Main
{
    private static final String DATA_DIR = "data";

    /**
     * Umožňuje spustiť aplikáciu aj cez "new Main()" v BlueJ
     */
    public Main()
    {
        launch();
    }

    public static void main(String[] args)
    {
        launch();
    }

    public static void launch()
    {
        Theme.applyGlobalDefaults();

        JsonStorage storage = new JsonStorage(Path.of(DATA_DIR));
        AccountRepository accountRepository = new JsonAccountRepository(storage);
        TradeRepository tradeRepository = new JsonTradeRepository(storage);

        AccountService accountService = new AccountService(accountRepository, tradeRepository);
        TradeService tradeService = new TradeService(tradeRepository);
        StatisticsService statisticsService = new StatisticsService();
        DrawdownService drawdownService = new DrawdownService();
        CsvParser csvParser = new CsvParser();
        ImportService importService = new ImportService(csvParser, tradeService);

        AccountController accountController = new AccountController(accountService);
        TradeController tradeController = new TradeController(tradeService);
        DashboardController dashboardController = new DashboardController(drawdownService, statisticsService);
        AnalyticsController analyticsController = new AnalyticsController(statisticsService, drawdownService);
        MainController mainController = new MainController(
                dashboardController,
                tradeController,
                analyticsController,
                accountController
        );

        SwingUtilities.invokeLater(() ->
        {
            MainFrame frame = new MainFrame(
                    mainController,
                    accountController,
                    tradeController,
                    dashboardController,
                    analyticsController,
                    accountService,
                    tradeService,
                    importService
            );
            frame.setVisible(true);
        });
    }
}
