package src;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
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
                System.out.println("5. Configure Budget & Alert Settings");
                System.out.println("6. Save All Information to File");
                System.out.println("7. Exit");
                System.out.print("Choose an option (1-7): ");

                int choice;
                try {
                    choice = Integer.parseInt(input.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("[Menu Error] Invalid input. Please enter a number between 1 and 6.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        try {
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

                            Income income = new Income(incId, incAmount, incDate, incDesc, incCategory, incSource);
                            income.recordIncome();
                            transactions.add(income);
                            System.out.printf("Income added successfully! New Wallet Balance: GHS %.2f%n",
                                    Expense.getBalance());
                        } catch (NumberFormatException e) {
                            System.out.println("[Income Error] Invalid number entered. Income was not added.");
                        } catch (IllegalArgumentException e) {
                            System.out.println("[Income Error] " + e.getMessage() + " Income was not added.");
                        }
                        break;

                    case 2:
                        try {
                            System.out.print("Enter Transaction ID (e.g. EXP-101): ");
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

                            System.out.print("Enter Billing Cycle Days (e.g. 30): ");
                            int recDays = parsePositiveIntInput(input);

                            System.out.print("Is It An Auto-Renewal? (true/false): ");
                            boolean recAutoRenewal = parseBooleanInput(input);

                            RecurringExpense recExpense = new RecurringExpense(recPayment, recId, recAmount, recDate,
                                    recDesc, recCategory, recDays, recAutoRenewal);

                            if (recExpense.recordExpense()) {
                                transactions.add(recExpense);
                                System.out.println("Recurring Expense recorded successfully!");
                            } else {
                                System.out.println("Recurring Expense was not recorded.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("[Recurring Expense Error] Invalid numeric input (amount or billing days). Expense was not added.");
                        } catch (IllegalArgumentException | IllegalStateException e) {
                            System.out.println("[Recurring Expense Error] " + e.getMessage() + " Expense was not added.");
                        }
                        break;

                    case 3:
                        try {
                            System.out.print("Enter Transaction ID (e.g. EXP-201): ");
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
                                    oneDesc, oneCategory, oneVendor, oneEssential);

                            if (oneExpense.recordExpense()) {
                                transactions.add(oneExpense);
                                System.out.println("One-Time Expense recorded successfully!");
                            } else {
                                System.out.println("One-Time Expense was not recorded.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("[One-Time Expense Error] Invalid numeric input. Expense was not added.");
                        } catch (IllegalArgumentException e) {
                            System.out.println("[One-Time Expense Error] " + e.getMessage() + " Expense was not added.");
                        }
                        break;

                    case 4:
                        try {
                            printSummary(transactions);
                        } catch (IllegalArgumentException | IllegalStateException e) {
                            System.out.println("[Summary Error] Unable to get summary: " + e.getMessage());
                        }
                        break;

                    case 5:
                        configureBudgetAndAlerts(input);
                        break;

                    case 6:
                        try {
                            System.out.print("Enter file name: ");
                            String fileName = input.nextLine().trim();
                            if (fileName.isEmpty()) {
                                fileName = "student_budget_report.txt";
                            } else if (!fileName.contains(".")) {
                                fileName += ".txt";
                            }
                            File savedFile = saveToFile(transactions, fileName);
                            System.out.println("All information successfully to: " + savedFile.getAbsolutePath());
                        } catch (IllegalArgumentException e) {
                            System.out.println("[File Error] " + e.getMessage());
                        } catch (IOException e) {
                            System.out.println("[File Error] Could not write to file: " + e.getMessage());
                        }
                        break;

                    case 7:
                        running = false;
                        System.out.println("Exiting...");
                        break;

                    default:
                        System.out.println("[Menu Error] Invalid menu choice. Please select between 1 and 6.");
                        break;
                }
            }
        } catch (NoSuchElementException | IllegalStateException e) {
            System.out.println("\n[Input Error] Input stream closed unexpectedly. Exiting application.");
        } catch (Exception e) {
            System.err.println("[Fatal Error] An unexpected error occurred: " + e.getMessage());
        }
    }

    private static double parseDoubleInput(Scanner input) {
        String raw = input.nextLine().trim();
        double value = Double.parseDouble(raw);
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Numeric input must be finite.");
        }
        return value;
    }

    private static int parsePositiveIntInput(Scanner input) {
        String raw = input.nextLine().trim();
        int value = Integer.parseInt(raw);
        if (value <= 0) {
            throw new IllegalArgumentException("Value must be greater than 0.");
        }
        return value;
    }

    private static boolean parseBooleanInput(Scanner input) {
        String raw = input.nextLine().trim().toLowerCase();
        if (raw.equals("true")) {
            return true;
        }
        if (raw.equals("false")) {
            return false;
        }
        throw new IllegalArgumentException("Invalid boolean input '" + raw + "'. Expected 'true' or 'false'.");
    }

    private static Category promptCategory(Scanner input) {
        List<Category> selectable = new ArrayList<>();
        for (Category c : Category.values()) {
            if (c != Category.NOT_PROVIDED) {
                selectable.add(c);
            }
        }

        System.out.println("Select Category:");
        for (int i = 0; i < selectable.size(); i++) {
            System.out.println((i + 1) + ". " + selectable.get(i).getCategoryString());
        }
        System.out.print("Enter choice number (1-" + selectable.size() + "): ");

        int choice = parsePositiveIntInput(input);
        if (choice > selectable.size()) {
            throw new IllegalArgumentException("Category choice must be between 1 and " + selectable.size() + ".");
        }
        return selectable.get(choice - 1);
    }

    private static void printSummary(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null.");
        }

        System.out.println("\n" + Expense.getWalletSummary());

        System.out.println("--- All Recorded Transactions (Income & Expenses) ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions recorded yet.");
            return;
        }

        double netBalance = 0.0;
        for (Transaction t : transactions) {
            if (t != null) {
                System.out.println(t.getSummary());
                netBalance += t.calculateEffectiveAmount();
            }
        }
        System.out.printf("Verified Net Balance: GHS %.2f%n", netBalance);
    }

    private static void configureBudgetAndAlerts(Scanner input) {
        System.out.println("\n--- BUDGET & ALERT SETTINGS ---");
        System.out.printf("1. Set Overall Budget (Current: GHS %.2f)%n", Expense.getBudget());
        System.out.printf("2. Set Wallet Alert Percentage (Current: %.1f%%)%n", Expense.getWalletAlertPercent());
        System.out.printf("3. Set Category Alert Percentage (Current: %.1f%%)%n", Expense.getCategoryAlertPercent());
        System.out.println("4. Set Category Allocation Percentage");
        System.out.println("5. Back to Main Menu");
        System.out.print("Choose an option (1-5): ");

        int subChoice;
        try {
            subChoice = Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[Settings Error] Invalid input. Please enter a number between 1 and 5.");
            return;
        }

        switch (subChoice) {
            case 1:
                try {
                    System.out.print("Enter new overall budget (GHS): ");
                    double newBudget = parseDoubleInput(input);
                    Expense.setBudget(newBudget);
                    System.out.printf("Budget updated to GHS %.2f.%n", Expense.getBudget());
                } catch (NumberFormatException e) {
                    System.out.println("[Settings Error] Invalid number entered. Budget unchanged.");
                } catch (IllegalArgumentException e) {
                    System.out.println("[Settings Error] " + e.getMessage());
                }
                break;

            case 2:
                try {
                    System.out.print("Enter wallet alert percentage (0-100): ");
                    double percent = parseDoubleInput(input);
                    Expense.setWalletAlertPercent(percent);
                    System.out.printf("Wallet alert threshold updated to %.1f%%.%n", Expense.getWalletAlertPercent());
                } catch (NumberFormatException e) {
                    System.out.println("[Settings Error] Invalid number entered. Wallet alert unchanged.");
                } catch (IllegalArgumentException e) {
                    System.out.println("[Settings Error] " + e.getMessage());
                }
                break;

            case 3:
                try {
                    System.out.print("Enter category alert percentage (0-100): ");
                    double percent = parseDoubleInput(input);
                    Expense.setCategoryAlertPercent(percent);
                    System.out.printf("Category alert threshold updated to %.1f%%.%n", Expense.getCategoryAlertPercent());
                } catch (NumberFormatException e) {
                    System.out.println("[Settings Error] Invalid number entered. Category alert unchanged.");
                } catch (IllegalArgumentException e) {
                    System.out.println("[Settings Error] " + e.getMessage());
                }
                break;

            case 4:
                try {
                    Category category = promptCategory(input);
                    System.out.printf("Enter allocation percentage for %s (0-100): ", category.getCategoryString());
                    double percent = parseDoubleInput(input);
                    if (Expense.setCategoryPercent(category, percent)) {
                        System.out.printf("%s allocation set to %.1f%% (GHS %.2f of current wallet).%n",
                                category.getCategoryString(), percent, Expense.getCategoryLimit(category));
                    } else {
                        System.out.println("[Settings Error] Could not set allocation. Ensure percentage is >= 0 and total allocations do not exceed 100%.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[Settings Error] Invalid number entered. Category allocation unchanged.");
                } catch (IllegalArgumentException e) {
                    System.out.println("[Settings Error] " + e.getMessage());
                }
                break;

            case 5:
                break;

            default:
                System.out.println("[Settings Error] Invalid option. Please select between 1 and 5.");
                break;
        }
    }

    private static File saveToFile(List<Transaction> transactions, String fileName) throws IOException {
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions cannot be null.");
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty.");
        }

        File file = new File(fileName.trim());
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String walletSummary = Expense.getWalletSummary().replace("\r\n", "\n").replace("\n",
                System.lineSeparator());

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Generated on: " + timestamp + "\n");
            writer.newLine();

            writer.write(walletSummary);
            writer.newLine();

            writer.write("--- All Recorded Transactions (Income & Expenses) ---");
            writer.newLine();
            if (transactions.isEmpty()) {
                writer.write("No transactions found.");
                writer.newLine();
            } else {
                for (Transaction transaction : transactions) {
                    if (transaction != null) {
                        writer.write(transaction.getSummary());
                        writer.newLine();
                    }
                }
            }

            writer.newLine();
            writer.write(String.format("Current Wallet Balance: GHS %.2f", Expense.getBalance()));
            writer.newLine();
        }
        return file;
    }
}