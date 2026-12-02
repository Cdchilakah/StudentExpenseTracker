import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class TrackerTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        System.out.println("PASS: " + message);
    }

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("tracker-test");
        Path file = folder.resolve("transactions.txt");
        try {
            ExpenseTracker tracker = new ExpenseTracker(file);
            tracker.load();
            check(tracker.getTransactions().isEmpty(), "New tracker is empty");
            tracker.add(new Transaction("Paycheck", "Income", new BigDecimal("800")));
            tracker.add(new Transaction("Groceries", "Expense", new BigDecimal("75.50")));
            check(tracker.getBalance().compareTo(new BigDecimal("724.50")) == 0, "Balance is correct");
            ExpenseTracker reopened = new ExpenseTracker(file);
            reopened.load();
            check(reopened.getTransactions().size() == 2, "Records reload from file");
            reopened.delete(1);
            check(reopened.getBalance().compareTo(new BigDecimal("800")) == 0, "Deletion updates balance");
            tracker.load();
            check(tracker.getTransactions().size() == 1, "Deletion is saved");
            try {
                new Transaction("Invalid", "Expense", new BigDecimal("-5"));
                throw new AssertionError("Negative amount was accepted");
            } catch (IllegalArgumentException e) { check(true, "Negative amount rejected"); }
            try {
                new Transaction("", "Income", BigDecimal.ONE);
                throw new AssertionError("Empty description was accepted");
            } catch (IllegalArgumentException e) { check(true, "Empty description rejected"); }
            try {
                new Transaction("Invalid", "Income", new BigDecimal("1.234"));
                throw new AssertionError("Fractional cents accepted");
            } catch (IllegalArgumentException e) { check(true, "Fractional cents rejected"); }
            Files.writeString(file, "bad record");
            try { tracker.load(); throw new AssertionError("Corrupt file accepted"); }
            catch (java.io.IOException e) { check(true, "Corrupt file detected"); }
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(folder);
        }
    }
}
