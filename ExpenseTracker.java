import java.util.ArrayList;
import java.math.BigDecimal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Manages the collection, totals and saved records.
public class ExpenseTracker {
    private ArrayList<Transaction> transactions = new ArrayList<>();
    private final Path file;

    public ExpenseTracker(Path file) { this.file = file; }

    public ArrayList<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void add(Transaction transaction) throws IOException {
        transactions.add(transaction);
        try { save(); }
        catch (IOException e) {
            transactions.remove(transactions.size() - 1);
            throw e;
        }
    }

    public void delete(int index) throws IOException {
        Transaction removed = transactions.remove(index);
        try { save(); }
        catch (IOException e) {
            transactions.add(index, removed);
            throw e;
        }
    }

    public BigDecimal getTotal(String type) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction t : transactions) {
            if (t.getType().equals(type)) total = total.add(t.getAmount());
        }
        return total;
    }

    public BigDecimal getBalance() {
        return getTotal("Income").subtract(getTotal("Expense"));
    }

    public void load() throws IOException {
        ArrayList<Transaction> loaded = new ArrayList<>();
        if (Files.notExists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] parts = line.split("\t", -1);
            if (parts.length != 3) throw new IOException("Invalid saved record.");
            try {
                loaded.add(new Transaction(parts[0], parts[1], new BigDecimal(parts[2])));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid saved record.", e);
            }
        }
        transactions = loaded;
    }

    private void save() throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        for (Transaction t : transactions) {
            lines.add(t.getDescription() + "\t" + t.getType() + "\t" + t.getAmount());
        }
        // Write a temporary file first so failed writes do not erase the records.
        Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "expenses-", ".tmp");
        try {
            Files.write(temporary, lines);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
