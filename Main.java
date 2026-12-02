import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.Locale;

// Builds the window and handles button clicks.
public class Main extends JFrame {
    private final ExpenseTracker tracker = new ExpenseTracker(Paths.get("transactions.txt"));
    private final JTextField description = new JTextField(18);
    private final JTextField amount = new JTextField(10);
    private final JLabel income = new JLabel();
    private final JLabel expenses = new JLabel();
    private final JLabel balance = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Description", "Type", "Amount"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final NumberFormat money = NumberFormat.getCurrencyInstance(Locale.US);

    public Main() {
        super("Student Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 500);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setContentPane(root);

        JPanel top = new JPanel(new GridLayout(2, 1, 8, 8));
        JLabel heading = new JLabel("Student Expense Tracker");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        top.add(heading);
        JPanel totals = new JPanel(new GridLayout(1, 3, 8, 0));
        totals.add(income); totals.add(expenses); totals.add(balance);
        top.add(totals);
        root.add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(3, 1, 4, 4));
        JPanel fields = new JPanel();
        fields.add(new JLabel("Description:")); fields.add(description);
        fields.add(new JLabel("Amount ($):")); fields.add(amount);
        controls.add(fields);
        JPanel buttons = new JPanel();
        JButton addIncome = new JButton("Add income");
        JButton addExpense = new JButton("Add expense");
        JButton delete = new JButton("Delete selected");
        buttons.add(addIncome); buttons.add(addExpense); buttons.add(delete);
        controls.add(buttons);
        controls.add(new JLabel("Transactions are saved automatically on this computer.", SwingConstants.CENTER));
        root.add(controls, BorderLayout.SOUTH);

        addIncome.addActionListener(e -> addTransaction("Income"));
        addExpense.addActionListener(e -> addTransaction("Expense"));
        delete.addActionListener(e -> deleteTransaction());
        try {
            tracker.load();
        } catch (IOException e) {
            // Disable changes to avoid overwriting unreadable saved data.
            addIncome.setEnabled(false); addExpense.setEnabled(false); delete.setEnabled(false);
            showError("Could not load saved records. Changes are disabled: " + e.getMessage());
        }
        refresh();
    }

    private void addTransaction(String type) {
        try {
            BigDecimal value = new BigDecimal(amount.getText().trim());
            Transaction t = new Transaction(description.getText(), type, value);
            tracker.add(t);
            description.setText(""); amount.setText("");
            refresh();
        } catch (NumberFormatException e) {
            showError("Enter a valid number, such as 25.50.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("Could not save transaction: " + e.getMessage());
        }
    }

    private void deleteTransaction() {
        int index = table.getSelectedRow();
        if (index == -1) { showError("Select a transaction first."); return; }
        try {
            tracker.delete(index);
            refresh();
        } catch (IOException e) { showError("Could not save changes: " + e.getMessage()); }
    }

    private void refresh() {
        model.setRowCount(0);
        for (Transaction t : tracker.getTransactions()) {
            model.addRow(new Object[]{t.getDescription(), t.getType(), money.format(t.getAmount())});
        }
        income.setText("Income: " + money.format(tracker.getTotal("Income")));
        expenses.setText("Expenses: " + money.format(tracker.getTotal("Expense")));
        balance.setText("Balance: " + money.format(tracker.getBalance()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Expense Tracker", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
