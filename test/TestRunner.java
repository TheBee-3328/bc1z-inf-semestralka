import java.math.BigDecimal;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

/**
 * Lightweight zero-dependency test runner.
 * Runs any available project suites, including RegressionTest.
 */
public class TestRunner
{
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args)
    {
        runSuite("ModelTest");
        runSuite("ServiceTest");
        runSuite("RepositoryTest");
        runSuite("ControllerTest");
        runSuite("RegressionTest");

        System.out.println();
        System.out.println("========================================");
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        System.out.println("========================================");

        if (failed > 0)
        {
            System.exit(1);
        }
    }

    private static void runSuite(String name)
    {
        try
        {
            Class<?> suite = Class.forName(name);
            System.out.println("--- Running " + name + " ---");
            suite.getMethod("runAll").invoke(null);
        }
        catch (ClassNotFoundException e)
        {
            System.out.println("--- Skipping " + name + " (not present) ---");
        }
        catch (InvocationTargetException e)
        {
            failed++;
            Throwable cause = e.getCause() == null ? e : e.getCause();
            System.err.println("[FAIL] Suite " + name + ": " + cause.getMessage());
            cause.printStackTrace(System.err);
        }
        catch (ReflectiveOperationException e)
        {
            failed++;
            System.err.println("[FAIL] Could not execute suite " + name + ": " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    public static void test(String name, Runnable body)
    {
        try
        {
            body.run();
            passed++;
            System.out.println("[PASS] " + name);
        }
        catch (Throwable t)
        {
            failed++;
            System.err.println("[FAIL] " + name + ": " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message)
    {
        if (!Objects.equals(expected, actual))
        {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }

    public static void assertBigDecimalEquals(String expected, BigDecimal actual, String message)
    {
        BigDecimal exp = new BigDecimal(expected);
        if (actual == null || exp.compareTo(actual) != 0)
        {
            throw new AssertionError(message + " | expected=" + exp + ", actual=" + actual);
        }
    }

    public static void assertTrue(boolean condition, String message)
    {
        if (!condition)
        {
            throw new AssertionError(message + " | expected=true, actual=false");
        }
    }

    public static void assertFalse(boolean condition, String message)
    {
        if (condition)
        {
            throw new AssertionError(message + " | expected=false, actual=true");
        }
    }

    public static void assertNotNull(Object obj, String message)
    {
        if (obj == null)
        {
            throw new AssertionError(message + " | expected non-null");
        }
    }

    public static void assertNull(Object obj, String message)
    {
        if (obj != null)
        {
            throw new AssertionError(message + " | expected null, actual=" + obj);
        }
    }

    public static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message)
    {
        try
        {
            action.run();
        }
        catch (Throwable t)
        {
            if (expectedType.isInstance(t))
            {
                return;
            }
            throw new AssertionError(message + " | expected=" + expectedType.getSimpleName()
                    + ", actual=" + t.getClass().getSimpleName());
        }

        throw new AssertionError(message + " | expected exception "
                + expectedType.getSimpleName() + " was not thrown");
    }
}
