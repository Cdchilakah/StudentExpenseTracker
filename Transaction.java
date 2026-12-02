import java.math.BigDecimal;

// Represents one income or expense record.
public class Transaction {
    private final String description;
    private final String type;
    private final BigDecimal amount;

    public Transaction(String description, String type, BigDecimal amount) {
        if (description.trim().isEmpty() || description.contains("\t") || description.contains("\n") || description.contains("\r")) {
            throw new IllegalArgumentException("Enter a valid description.");
        }
        if (!type.equals("Income") && !type.equals("Expense")) {
            throw new IllegalArgumentException("Invalid transaction type.");
        }
        if (amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Enter a positive amount with up to two decimal places.");
        }
        this.description = description.trim();
        this.type = type;
        this.amount = amount.setScale(2);
    }

    public String getDescription() { return description; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
}
