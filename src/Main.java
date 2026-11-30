package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        List<Transaction> transactions = new ArrayList<>();
        boolean running = true;

        System.out.println("===================================");
        System.out.println(" STUDENT BUDGET AND EXPENSE PLANNER");
        System.out.println("===================================");

        while (running) {
            System.out.println("Main Menu");
            System.out.println("1. Add Income");
            System.out.println("2. Add Recurring Expense");
            System.out.println("3. Add One-Time Expense");
            System.out.println("4. View All Transactions & Balance");
            System.out.println("5. Exit");
            System.out.print("Choose an option (1-5): ");

            String choiceStr = input.nextLine().trim();
            if (choiceStr.length() != 1 || choiceStr.charAt(0) < '1' || choiceStr.charAt(0) > '5') {
                System.out.println("Warning: Invalid choiceStr. Please select one option displayed.");
                continue;
            }

            int choiceNum = choiceStr.charAt(0) - '0';
            switch (choiceNum) {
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

                    System.out.println("Enter Billing Cycle Days (e.g. 30/15): ");
                    int recDays = parsePositiveIntInput(input, 30);

                    System.out.println("Is It An Auto-Renewal? (true/false): ");
                    boolean recAutoRenewal = parseBooleanInput(input);

                    transactions.add(new RecurringExpense(recPayment, recId, recAmount, recDate, recDesc, recCategory,
                            recDays, recAutoRenewal));
                    System.out.println("Recurring expense added successfully.");
                    break;

                case 3:
                    System.out.print("Enter Transaction ID (e.g. ONE-EXP-001): ");
                    String oneiD =  input.nextLine();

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
                    String oneVendor =  input.nextLine();

                    System.out.print("Is It An Essential Expense? (true/false): ");
                    boolean oneEssential = parseBooleanInput(input);

                    transactions.add(new OneTimeExpense(onePayment, oneiD, oneAmount, oneDate, oneDesc, oneCategory,
                            oneVendor, oneEssential));
                    System.out.println("One-Time expense added successfully.");
                    break;

                case 4:
                    printSummary(transactions);
                    break;

                case 5:
                    running = false;
                    System.out.println("Exiting...");
                    break;
            }
        }
        input.close();
    }

    private static void printSummary(List<Transaction> transactions) {
        System.out.println("\n--- STUDENT BUDGET AND EXPENSE PLANNER SUMMARY ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        double netBalance = 0.0;
        for (Transaction t : transactions) {
            System.out.printf("%n[%s] %s | Date: %s | Desc : %s | Category : %s | Amount: GHs%.2f | " +
                    "Effective: GHS%.2f%n", t.getTransactionId(), t.getTransactionType(), t.getDate(),
                    t.getTransactionDescription(), t.getCategory(), t.getAmount(),
                    t.calculateEffectiveAmount());

            if (t instanceof Income) {
                Income inc =  (Income) t;
                System.out.println("  -> Source: " + inc.getSource());
            } else if (t instanceof RecurringExpense) {
                RecurringExpense rec =  (RecurringExpense) t;
                System.out.printf("  -> Payment: %s | Cycle: %d days | Auto-Renew: %b | Annualized: GHS%.2f%n",
                        rec.getPaymentMethod(), rec.getBillingCycleDays(), rec.isAutoRenew(), rec.getAnnualizedCost());
            } else if (t instanceof OneTimeExpense) {
                OneTimeExpense one = (OneTimeExpense) t;
                System.out.printf("  -> Payment: %s | Vendor: %s | Essential: %b%n",
                        one.getPaymentMethod(), one.getVendor(), one.isEssential());
            } else if (t instanceof Expense) {
                Expense exp = (Expense) t;
                System.out.println("  -> Payment: " + exp.getPaymentMethod());
            }
            netBalance += t.calculateEffectiveAmount()  ;
        }

        System.out.println("\n----------------------------------------");
        System.out.printf("Current Net Balance: GHS%.2f%n", netBalance);
    }

    private static double parseDoubleInput(Scanner scanner) {
        String input = scanner.nextLine();
        if (input.isEmpty() || input.length() > 15) {
            System.out.println("Invalid input. Defaulting to 0.0.");
            return 0.0;
        }

        boolean isValid = true;
        boolean hasDigit = false;
        int decimalPoints = 0;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (i == 0 && c == '-') {
                continue;
            } if (c == '.') {
                decimalPoints++;
                if (decimalPoints > 1) {
                    isValid = false;
                }
            } else if (c >= '0' && c <= '9') {
                hasDigit = true;
            } else {
                isValid = false;
            }
        }

        if (isValid && hasDigit) {
            return Double.parseDouble(input);
        } else {
            System.out.println("Invalid input. Defaulting to 0.0.");
            return 0.0;
        }
    }

    private static int  parsePositiveIntInput(Scanner scanner, int defaultValue) {
        String input = scanner.nextLine();
        if (input.isEmpty() || input.length() > 9) {
            System.out.println("Invalid input. Defaulting to " + defaultValue + ".");
            return defaultValue;
        }

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c < '0' || c > '9') {
                System.out.println("Invalid integer input. Defaulting to " + defaultValue + ".");
                return defaultValue;
            }
        }
        int value = Integer.parseInt(input);
        if (value <= 0) {
            System.out.println("Value must be positive. Defaulting to " + defaultValue + ".");
            return defaultValue;
        }
        return value;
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
        if (choice >= 1 && choice <= categories.length) {
            return categories[choice - 1];
        } else {
            System.out.println("Selection out of range. Defaulting to OTHER.");
            return Category.OTHER;
        }
    }
}
