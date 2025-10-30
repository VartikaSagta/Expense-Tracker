import java.io.*;
import java.util.*;
public class ExpenseTracker {

    private static final String CSV_FILE = "expenses.csv";

    private static class Expense {
        String category;
        double amount;
        String description;

        Expense(String category, double amount, String description) {
            this.category = category;
            this.amount = amount;
            this.description = description;
        }
    }

    private final List<Expense> expenses = new ArrayList<>();
    public void loadExpenses() {
        expenses.clear();
        File f = new File(CSV_FILE);
        if (!f.exists()) {
            // nothing to load
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine(); 
            if (line == null) return;
            if (line.trim().toLowerCase().startsWith("category,")) {
            } else {
                parseAndAddLine(line);
            }
            while ((line = br.readLine()) != null) {
                parseAndAddLine(line);
            }
        } catch (IOException e) {
            System.out.println("Error loading expenses: " + e.getMessage());
        }
    }
    private void parseAndAddLine(String line) {
        String[] parts = line.split(",", 3);
        if (parts.length < 2) return; 
        String category = parts[0].trim();
        double amount = 0.0;
        try {
            amount = Double.parseDouble(parts[1].trim());
        } catch (NumberFormatException ignored) {
            return;
        }
        String description = parts.length >= 3 ? parts[2].trim() : "";
        expenses.add(new Expense(category, amount, description));
    }
    public void saveExpenses() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CSV_FILE))) {
            bw.write("category,amount,description");
            bw.newLine();
            for (Expense e : expenses) {
                String safeCategory = e.category.replace("\n", " ").replace(",", " ");
                String safeDescription = e.description.replace("\n", " ").replace(",", " ");
                bw.write(safeCategory + "," + String.format(Locale.US, "%.2f", e.amount) + "," + safeDescription);
                bw.newLine();
            }
            System.out.println("Expenses saved to " + CSV_FILE);
        } catch (IOException e) {
            System.out.println("Error saving expenses: " + e.getMessage());
        }
    }
    public void addExpense(Scanner sc) {
        System.out.print("Category (e.g. Food, Travel) [default: Misc]: ");
        String category = sc.nextLine().trim();
        if (category.isEmpty()) category = "Misc";

        double amount;
        while (true) {
            System.out.print("Amount (e.g. 250.50): ");
            String s = sc.nextLine().trim();
            try {
                amount = Double.parseDouble(s);
                if (amount < 0) {
                    System.out.println("Amount must be non-negative. Try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number for amount.");
            }
        }

        System.out.print("Description (optional): ");
        String description = sc.nextLine().trim();

        expenses.add(new Expense(category, amount, description));
        System.out.println("Expense added.\n");
    }
    public void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded.\n");
            return;
        }
        System.out.println("\n--- All Expenses ---");
        for (int i = 0; i < expenses.size(); i++) {
            Expense e = expenses.get(i);
            System.out.printf("%d. %s - ₹%.2f (%s)%n", i + 1, e.category, e.amount,
                    e.description.isEmpty() ? "No description" : e.description);
        }
        System.out.println();
    }
    public void summary() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses to summarize.\n");
            return;
        }
        double total = 0.0;
        Map<String, Double> byCat = new LinkedHashMap<>();
        for (Expense e : expenses) {
            total += e.amount;
            byCat.put(e.category, byCat.getOrDefault(e.category, 0.0) + e.amount);
        }
        System.out.println("\n--- Summary ---");
        System.out.printf("Total: ₹%.2f%n", total);
        byCat.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .forEach(entry -> System.out.printf("%s: ₹%.2f%n", entry.getKey(), entry.getValue()));
        System.out.println();
    }
    public void removeExpense(Scanner sc) {
        if (expenses.isEmpty()) {
            System.out.println("No expenses to remove.\n");
            return;
        }
        viewExpenses();
        while (true) {
            System.out.print("Enter expense number to remove (or 'c' to cancel): ");
            String s = sc.nextLine().trim();
            if (s.equalsIgnoreCase("c")) {
                System.out.println("Cancelled.\n");
                return;
            }
            try {
                int idx = Integer.parseInt(s);
                if (idx >= 1 && idx <= expenses.size()) {
                    Expense removed = expenses.remove(idx - 1);
                    System.out.printf("Removed: %s - ₹%.2f%n%n", removed.category, removed.amount);
                    return;
                } else {
                    System.out.println("Index out of range. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number or 'c' to cancel.");
            }
        }
    }
    public void run() {
        Scanner sc = new Scanner(System.in);
        loadExpenses();
        System.out.println("=== Expense Tracker (Java) ===\n");

        while (true) {
            System.out.println("1. Add Expense");
            System.out.println("2. View Expenses");
            System.out.println("3. Summary");
            System.out.println("4. Remove Expense");
            System.out.println("5. Save Now");
            System.out.println("6. Load From File");
            System.out.println("7. Exit");
            System.out.print("Choose (1-7): ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> addExpense(sc);
                case "2" -> viewExpenses();
                case "3" -> summary();
                case "4" -> removeExpense(sc);
                case "5" -> saveExpenses();
                case "6" -> {
                    loadExpenses();
                    System.out.println("Loaded from file.\n");
                }
                case "7" -> {
                    System.out.println("Saving before exit...");
                    saveExpenses();
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice. Enter 1-7.\n");
            }
        }
    }
    public static void main(String[] args) {
        new ExpenseTracker().run();
    }
}
