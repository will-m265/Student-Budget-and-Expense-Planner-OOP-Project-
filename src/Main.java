package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        boolean running = true;

        System.out.println("===================================");
        System.out.println(" STUDENT BUDGET AND EXPENSE PLANNER");
        System.out.println("===================================");

        try (Scanner input = new Scanner(System.in)) {
            while (running) {
                System.out.println("Main Menu");
                System.out.println("1. Add Income");
                System.out.println("2. Add Recurring Expense");
                System.out.println("3. Add One-Time Expense");
                System.out.println("4. View All Transactions & Balance");
                System.out.printf("5. Set Balance Alert Threshold (Current: $%.2f)%n", Expense.getAlertThreshold());
                System.out.println("6. Exit");
                System.out.print("Choose an option (1-6): ");

                int choice;
                try {
                    choice = Integer.parseInt(input.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a number between 1 and 5");
                    continue;
                }
                if (choice < 1 || choice > 6) {
                    System.out.println("Please enter a number between 1 and 5");
                    continue;
                }

                try {
                    switch (choice) {
                        case 1:
                            System.out.print("Enter Transaction ID (e.g. INC-001): ");
                            String incId = input.nextLine();

                            System.out.print("Enter Amount (GHS): ");
                            double incAmount = parseDoubleInput(input);

                            System.out.print("Enter Date (YYYY-MM-DD): ");
                            String incDate = input.nextLine();

                            System.out.print("Enter Transaction Description: ");
                            String incDesc = input.nextLine();

                            Category incCategory = promptCategory(input);

                            System.out.print("Enter Income Source: ");
                            String incSource = input.nextLine();

                            transactions.add(new Income(incId, incAmount, incDate, incDesc, incCategory, incSource));
                            System.out.println("Income added successfully.");
                            break;

                        case 2:
                            System.out.print("Enter Transaction ID (e.g. REC-EXP-001): ");
                            String recId = input.nextLine();

                            System.out.print("Enter Amount (GHS): ");
                            double recAmount = parseDoubleInput(input);

                            System.out.print("Enter Date (YYYY-MM-DD): ");
                            String recDate = input.nextLine();

                            System.out.print("Enter Transaction Description: ");
                            String recDesc = input.nextLine();

                            Category recCategory = promptCategory(input);

                            System.out.print("Enter Payment Method: ");
                            String recPayment = input.nextLine();

                            System.out.println("Enter Billing Cycle Days (e.g. 30): ");
                            int recDays = parsePositiveIntInput(input, 30);

                            System.out.println("Is It An Auto-Renewal? (true/false): ");
                            boolean recAutoRenewal = parseBooleanInput(input);

                            RecurringExpense recExpense = new RecurringExpense(recPayment, recId, recAmount, recDate,
                                    recDesc,
                                    recCategory, recDays, recAutoRenewal);
                            transactions.add(recExpense);
                            System.out.println("Recurring expense added successfully.");
                            displayExpenseAlert(recExpense, transactions);
                            break;

                        case 3:
                            System.out.print("Enter Transaction ID (e.g. ONE-EXP-001): ");
                            String oneId = input.nextLine();

                            System.out.print("Enter Amount (GHS): ");
                            double oneAmount = parseDoubleInput(input);

                            System.out.print("Enter Date (YYYY-MM-DD): ");
                            String oneDate = input.nextLine();

                            System.out.print("Enter Transaction Description: ");
                            String oneDesc = input.nextLine();

                            Category oneCategory = promptCategory(input);

                            System.out.print("Enter Payment Method: ");
                            String onePayment = input.nextLine();

                            System.out.print("Enter Business Name: ");
                            String oneVendor = input.nextLine();

                            System.out.print("Is It An Essential Expense? (true/false): ");
                            boolean oneEssential = parseBooleanInput(input);

                            OneTimeExpense oneExpense = new OneTimeExpense( onePayment, oneId, oneAmount, oneDate,
                                    oneDesc,
                                    oneCategory, oneVendor, oneEssential);
                            transactions.add(oneExpense);
                            System.out.println("One-Time expense added successfully.");
                            displayExpenseAlert(oneExpense, transactions);
                            break;

                        case 4:
                            printSummary(transactions);
                            break;

                        case 5:
                            updateAlertThreshold(input);
                            if (!transactions.isEmpty()) {
                                String alert = Expense.evaluateBalanceAlert(calculateNetBalance(transactions));
                                if (alert != null) {
                                    System.out.println(alert);
                                }
                            }
                            break;

                        case 6:
                            running = false;
                            System.out.println("Exiting...");
                            break;
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Input Stream closed unexpectedly. Exiting...");
                } catch (Exception e) {
                    System.out.println("An unexpected error occurred: " + e.getMessage());
                }
            }
        }
    }

    private static double calculateNetBalance(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null.");
        }
        double netBalance = 0.0;
        for (Transaction t : transactions) {
            if (t != null) {
                netBalance += t.calculateEffectiveAmount();
            }
        }
        return netBalance;
    }

    private static void displayExpenseAlert(Expense expense, List<Transaction> transactions) {
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null.");
        }
        String alert = expense.getBalanceAlert(calculateNetBalance(transactions));
        if (alert != null) {
            System.out.println(alert);
        }
    }

    private static void updateAlertThreshold(Scanner scanner) {
        System.out.print("Enter new low-balance alert threshold (GHS): ");
        String input = scanner.nextLine().trim();
        try {
            double newThreshold = Double.parseDouble(input);
            Expense.setAlertThreshold(newThreshold);
            System.out.printf("Alert threshold updated to GHS%.2f.%n", Expense.getAlertThreshold());
        } catch (NumberFormatException e) {
            System.out.printf(" Invalid numeric input '%s'. Threshold remains GHS%.2f.%n",
                    input, Expense.getAlertThreshold());
        }
    }

    private static void printSummary(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions cannot be null");
        }

        System.out.println("\n--- STUDENT BUDGET AND EXPENSE PLANNER SUMMARY ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions recorded yet.");
            return;
        }

        for (Transaction t : transactions) {
            if (t == null) {
                continue;
            }
            System.out.printf("%n[%s] %s | Date: %s | Desc : %s | Category : %s | Amount: GHs%.2f | " +
                    "Effective: GHS%.2f%n", t.getTransactionId(), t.getTransactionType(), t.getDate(),
                    t.getTransactionDescription(), t.getCategory(), t.getAmount(),
                    t.calculateEffectiveAmount());

            switch (t) {
                case Income inc -> System.out.println("  -> Source: " + inc.getSource());
                case RecurringExpense rec ->
                        System.out.printf("  -> Payment: %s | Cycle: %d days | Auto-Renew: %b | Annualized: GHS%.2f%n",
                                rec.getPaymentMethod(), rec.getBillingCycleDays(), rec.isAutoRenew(),
                                rec.getAnnualizedCost());
                case OneTimeExpense one -> System.out.printf("  -> Payment: %s | Vendor: %s | Essential: %b%n",
                        one.getPaymentMethod(), one.getVendor(), one.isEssential());
                case Expense exp -> System.out.println("  -> Payment: " + exp.getPaymentMethod());
                default -> {
                }
            }
        }

        double netBalance = calculateNetBalance(transactions);
        System.out.println("\n----------------------------------------");
        System.out.printf("Current Net Balance: GHS%.2f (Alert Threshold: GHS%.2f)%n", netBalance,
                Expense.getAlertThreshold());

        String alert = Expense.evaluateBalanceAlert(netBalance);
        if (alert != null) {
            System.out.println(alert);
        }
    }

    private static double parseDoubleInput(Scanner scanner) {
        String input = scanner.nextLine().trim();
        try {
            double value = Double.parseDouble(input);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                System.out.println("Numeric input must be finite. Defaulting to 0.0.");
                return 0.0;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric input '" + input + "'. Defaulting to 0.0.");
            return 0.0;
        }
    }

    private static int  parsePositiveIntInput(Scanner scanner, int defaultValue) {
        String input = scanner.nextLine().trim();
        try {
            int value = Integer.parseInt(input);
            if (value <= 0) {
                System.out.println("Value must be positive. Defaulting to " + defaultValue + ".");
                return defaultValue;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Invalid integer input '" + input + "'. Defaulting to " + defaultValue + ".");
            return defaultValue;
        }
    }

    private static boolean parseBooleanInput(Scanner scanner) {
        String input = scanner.nextLine().trim().toLowerCase();
        if (input.equals("true")) {
            return true;
        }
        if (!input.equals("false")) {
            System.out.println("Invalid input. Defaulting to false.");
        }
        return false;
    }

    private static Category promptCategory(Scanner scanner) {
        Category[] categories = Category.values();
        System.out.println("Select Category:");
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }
        System.out.print("Enter choice number (1-" + categories.length + "): ");

        int choice = parsePositiveIntInput(scanner, categories.length);
        try {
            return categories[choice - 1];
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Selection out of range. Defaulting to OTHER.");
            return Category.OTHER;
        }
    }
}
