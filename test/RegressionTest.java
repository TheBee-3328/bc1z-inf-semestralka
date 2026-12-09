import Model.*;
import Parser.CsvParser;
import Repository.JsonAccountRepository;
import Repository.JsonTradeRepository;
import Service.*;
import Storage.JsonStorage;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Regression, boundary and malformed-input tests for the trading journal backend.
 * Tests exercise public APIs only; application sources are not modified.
 */
public class RegressionTest
{
    public static void runAll()
    {
        TestRunner.test("Trade PnL rounding and missing inputs", RegressionTest::tradePnlBoundaries);
        TestRunner.test("Trade duration without timestamps", RegressionTest::tradeDurationBoundaries);
        TestRunner.test("Account null and duplicate trade handling", RegressionTest::accountTradeEdges);
        TestRunner.test("TradeFilter null and inclusive date boundaries", RegressionTest::filterBoundaries);
        TestRunner.test("CsvParser BOM, semicolon, quoted delimiters and escaped quotes", RegressionTest::csvComplexRows);
        TestRunner.test("CsvParser empty file and invalid file", RegressionTest::csvEmptyAndInvalid);
        TestRunner.test("CsvParser malformed numeric value reports invalid input", RegressionTest::csvInvalidNumeric);
        TestRunner.test("StatisticsService empty and zero-loss datasets", RegressionTest::statisticsEdges);
        TestRunner.test("DrawdownService empty and monotonic equity", RegressionTest::drawdownEdges);
        TestRunner.test("TradeService rejects invalid records", RegressionTest::tradeServiceValidation);
        TestRunner.test("Json repositories preserve escaped text and update records", RegressionTest::repositoryRoundTripAndUpdate);
        TestRunner.test("Json repositories isolate accounts and handle null lookups", RegressionTest::repositoryIsolation);
        TestRunner.test("JsonStorage creates nested directories and handles null content", RegressionTest::storageEdges);
    }

    private static void tradePnlBoundaries()
    {
        Trade trade = new Trade();
        trade.setDirection(TradeDirection.LONG);
        trade.setEntryPrice(new BigDecimal("1"));
        trade.setExitPrice(new BigDecimal("1.005"));
        trade.setVolume(BigDecimal.ONE);
        trade.setCommission(new BigDecimal("0.001"));
        TestRunner.assertBigDecimalEquals("0.00", trade.calculatePnl(), "Rounded zero PnL");

        trade.setEntryPrice(new BigDecimal("1"));
        trade.setDirection(TradeDirection.SHORT);
        trade.setExitPrice(new BigDecimal("0.995"));
        trade.setCommission(null);
        TestRunner.assertBigDecimalEquals("0.01", trade.calculatePnl(), "SHORT half-cent rounds up");

        trade.setEntryPrice(null);
        BigDecimal previous = trade.getPnl();
        TestRunner.assertBigDecimalEquals(previous.toPlainString(), trade.calculatePnl(),
                "Missing input retains previous PnL");
    }

    private static void tradeDurationBoundaries()
    {
        Trade trade = new Trade();
        trade.setOpenTime(null);
        TestRunner.assertEquals(java.time.Duration.ZERO, trade.getDuration(),
                "Missing open time has zero duration");

        trade.setOpenTime(LocalDateTime.of(2026, 1, 1, 10, 0));
        trade.setCloseTime(null);
        TestRunner.assertTrue(!trade.getDuration().isNegative(), "Open duration should not be negative");
    }

    private static void accountTradeEdges()
    {
        Account account = new Account();
        TestRunner.assertThrows(IllegalArgumentException.class, () -> account.addTrade(null),
                "Null trade rejected");

        Trade original = new Trade();
        original.setId(UUID.randomUUID());
        account.addTrade(original);

        Trade replacement = new Trade();
        replacement.setId(original.getId());
        replacement.setPnl(new BigDecimal("3.00"));
        account.addTrade(replacement);

        TestRunner.assertEquals(1, account.getTrades().size(),
                "Adding same ID replaces rather than duplicates");
        TestRunner.assertBigDecimalEquals("3.00", account.getCurrentBalance(),
                "Replacement PnL counted");
        account.removeTrade(null);
        TestRunner.assertEquals(1, account.getTrades().size(), "Null removal is ignored");
    }

    private static void filterBoundaries()
    {
        Trade trade = new Trade();
        trade.setSymbol("EURUSD");
        LocalDateTime at = LocalDateTime.of(2026, 4, 1, 12, 0);
        trade.setOpenTime(at);

        TradeFilter filter = new TradeFilter();
        filter.setFromOpenTime(at);
        filter.setToOpenTime(at);
        TestRunner.assertTrue(filter.matches(trade), "Date range endpoints are inclusive");
        TestRunner.assertFalse(filter.matches(null), "Null trade never matches");

        trade.setOpenTime(null);
        TestRunner.assertFalse(filter.matches(trade), "Date filter rejects missing open time");
    }

    private static void csvComplexRows()
    {
        try
        {
            Path file = Files.createTempFile("csv-regression-", ".csv");
            String data = "\uFEFFsymbol;direction;status;session;entryPrice;exitPrice;volume;commission;openTime;closeTime;note\n"
                    + "EURUSD;BUY;CLOSED;LONDON;1.1000;1.1100;2;0.50;2026-04-01 09:00;2026-04-01 10:00;\"said \"\"hello\"\"; then left\"\n";
            Files.writeString(file, data, StandardCharsets.UTF_8);

            CsvParser parser = new CsvParser();
            TestRunner.assertEquals("STANDARD_CSV_SEMICOLON",
                    parser.detectFormat(file.toFile()), "Semicolon format");

            List<Trade> trades = parser.parse(file.toFile());
            TestRunner.assertEquals(1, trades.size(), "Single complex row");
            TestRunner.assertEquals(TradeDirection.LONG, trades.get(0).getDirection(), "BUY alias");
            TestRunner.assertEquals("said \"hello\"; then left", trades.get(0).getNote(),
                    "Escaped quotes and delimiter");
            TestRunner.assertBigDecimalEquals("-0.48", trades.get(0).getPnl(),
                    "Parsed PnL reflects supplied prices and commission");
            Files.deleteIfExists(file);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void csvEmptyAndInvalid()
    {
        try
        {
            Path file = Files.createTempFile("csv-empty-", ".csv");
            CsvParser parser = new CsvParser();
            TestRunner.assertEquals("EMPTY", parser.detectFormat(file.toFile()), "Empty file detection");
            TestRunner.assertEquals(0, parser.parse(file.toFile()).size(), "Empty file parse");
            Files.deleteIfExists(file);

            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> parser.parse(file.toFile()), "Missing file rejected");
            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> parser.parse(null), "Null file rejected");
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void csvInvalidNumeric()
    {
        try
        {
            Path file = Files.createTempFile("csv-invalid-", ".csv");
            Files.writeString(file, "symbol,direction,entryPrice\nEURUSD,LONG,not-a-number\n");
            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> new CsvParser().parse(file.toFile()), "Invalid numeric field rejected");
            Files.deleteIfExists(file);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void statisticsEdges()
    {
        StatisticsService service = new StatisticsService();
        DashboardStatistics empty = service.calculateDashboardStatistics(new ArrayList<Trade>());
        TestRunner.assertEquals(0, empty.getTotalTrades(), "Empty input has zero trades");
        TestRunner.assertBigDecimalEquals("0", empty.getNetProfit(), "Empty net profit");

        UUID accountId = UUID.randomUUID();
        List<Trade> trades = new ArrayList<Trade>();
        trades.add(closed(accountId, TradeDirection.LONG, "10", "12", "1", "0", 1));

        DashboardStatistics allWins = service.calculateDashboardStatistics(trades);
        TestRunner.assertBigDecimalEquals("100.00", allWins.getWinRate(), "All wins means 100 percent");
        TestRunner.assertNull(allWins.getProfitFactor(),
                "Profit factor is undefined when there are no losing trades");
    }

    private static void drawdownEdges()
    {
        DrawdownService service = new DrawdownService();
        TestRunner.assertEquals(0,
                service.calculateEquityCurve(new ArrayList<Trade>(), new BigDecimal("100")).size(),
                "Empty curve");

        List<EquityPoint> curve = new ArrayList<EquityPoint>();
        curve.add(new EquityPoint(LocalDateTime.of(2026, 1, 1, 0, 0), new BigDecimal("100")));
        curve.add(new EquityPoint(LocalDateTime.of(2026, 1, 2, 0, 0), new BigDecimal("110")));
        curve.add(new EquityPoint(LocalDateTime.of(2026, 1, 3, 0, 0), new BigDecimal("120")));

        TestRunner.assertBigDecimalEquals("0", service.calculateMaxDrawdown(curve),
                "Monotonic curve has zero drawdown");
        TestRunner.assertBigDecimalEquals("0", service.calculateCurrentDrawdown(curve),
                "At peak current drawdown zero");
    }

    private static void tradeServiceValidation()
    {
        TradeService service = new TradeService(new MemoryTrades());

        Trade blankSymbol = new Trade();
        blankSymbol.setAccountId(UUID.randomUUID());
        blankSymbol.setSymbol(" ");
        TestRunner.assertThrows(IllegalArgumentException.class,
                () -> service.addTrade(blankSymbol), "Blank symbol rejected");

        Trade missingAccount = new Trade();
        missingAccount.setSymbol("EURUSD");
        missingAccount.setDirection(TradeDirection.LONG);
        missingAccount.setStatus(TradeStatus.OPEN);
        missingAccount.setEntryPrice(BigDecimal.ONE);
        missingAccount.setVolume(BigDecimal.ONE);
        TestRunner.assertThrows(IllegalArgumentException.class,
                () -> service.addTrade(missingAccount), "Missing account rejected");

        TestRunner.assertThrows(IllegalArgumentException.class,
                () -> service.getTrades(null), "Null account query rejected");
    }

    private static void repositoryRoundTripAndUpdate()
    {
        try
        {
            Path directory = Files.createTempDirectory("repo-regression-");
            JsonStorage storage = new JsonStorage(directory);
            JsonTradeRepository trades = new JsonTradeRepository(storage);
            UUID accountId = UUID.randomUUID();

            Trade trade = closed(accountId, TradeDirection.SHORT, "200", "190", "2", "1.25", 2);
            trade.setNote("quote: \"x\"; slash \\; newline\nend");
            trades.save(trade);

            Trade loaded = trades.findById(trade.getId()).orElseThrow();
            TestRunner.assertEquals(trade.getNote(), loaded.getNote(), "Escaped note survives round trip");

            loaded.setNote("updated");
            trades.save(loaded);
            TestRunner.assertEquals(1, trades.findAllByAccountId(accountId).size(),
                    "Update does not duplicate");
            TestRunner.assertEquals("updated", trades.findById(trade.getId()).orElseThrow().getNote(),
                    "Updated note persisted");

            JsonAccountRepository accounts = new JsonAccountRepository(storage);
            Account account = new Account();
            account.setName("A \"quoted\"");
            account.setInitialBalance(new BigDecimal("123.45"));
            accounts.save(account);

            Account loadedAccount = accounts.findById(account.getId()).orElseThrow();
            TestRunner.assertEquals(account.getName(), loadedAccount.getName(),
                    "Account escaped name round-trip");
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void repositoryIsolation()
    {
        try
        {
            Path directory = Files.createTempDirectory("repo-isolation-");
            JsonTradeRepository repository = new JsonTradeRepository(new JsonStorage(directory));
            UUID accountA = UUID.randomUUID();
            UUID accountB = UUID.randomUUID();

            repository.save(closed(accountA, TradeDirection.LONG, "1", "2", "1", "0", 1));
            repository.save(closed(accountB, TradeDirection.LONG, "1", "3", "1", "0", 1));

            TestRunner.assertEquals(1, repository.findAllByAccountId(accountA).size(), "Account A isolation");
            TestRunner.assertEquals(1, repository.findAllByAccountId(accountB).size(), "Account B isolation");
            TestRunner.assertTrue(repository.findById(null).isEmpty(), "Null ID returns empty");
            TestRunner.assertEquals(0, repository.findAllByAccountId(null).size(), "Null account returns empty");
            TestRunner.assertTrue(repository.findById(UUID.randomUUID()).isEmpty(), "Unknown ID returns empty");
            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> repository.save(new Trade()), "Missing account ID rejected");
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void storageEdges()
    {
        try
        {
            Path directory = Files.createTempDirectory("storage-regression-");
            JsonStorage storage = new JsonStorage(directory);
            storage.write("a/b/c.txt", null);
            TestRunner.assertTrue(storage.exists("a/b/c.txt"), "Nested file is created");
            TestRunner.assertEquals("", storage.read("a/b/c.txt"), "Null content becomes empty text");
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private static Trade closed(UUID accountId, TradeDirection direction,
                                String entry, String exit, String volume, String commission, int day)
    {
        Trade trade = new Trade();
        trade.setAccountId(accountId);
        trade.setDirection(direction);
        trade.setStatus(TradeStatus.CLOSED);
        trade.setEntryPrice(new BigDecimal(entry));
        trade.setExitPrice(new BigDecimal(exit));
        trade.setVolume(new BigDecimal(volume));
        trade.setCommission(new BigDecimal(commission));
        trade.setOpenTime(LocalDateTime.of(2026, 1, day, 9, 0));
        trade.setCloseTime(LocalDateTime.of(2026, 1, day, 10, 0));
        trade.calculatePnl();
        return trade;
    }

    private static class MemoryTrades implements Repository.TradeRepository
    {
        public List<Trade> findAllByAccountId(UUID id) { return new ArrayList<Trade>(); }
        public java.util.Optional<Trade> findById(UUID id) { return java.util.Optional.empty(); }
        public void save(Trade trade) { }
        public void delete(UUID id) { }
        public void saveAll(List<Trade> trades) { }
    }
}
