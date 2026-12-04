package budget;

import java.util.ArrayList;
import java.util.List;

//Represents outflow of funds and manages the wallet of the user
//Inherits from Transaction
public class Expense extends Transaction {
    //Fields specific to each individual expense
    private String paymentMethod;
    private boolean recorded;  //Prevents the same expense from being deducted twice

    //Fields to determine current wallet attributes
    private static double totalIncome = 0;
    private static double totalSpent = 0;
    private static double budget = 0;
    private static double walletAlertPercent = 80; //Default warning for total wallet usage
    private static double categoryAlertPercent = 80; //Default warning when a category passes its threshold

    private static double[] categoryPercent = new double[Category.values().length];
    private static double[] categorySpent = new double[Category.values().length];

    //An Array List which stores all the recorded expenses
    private static List<Expense> expenses = new ArrayList<>();

    //Constructors for the expense class
    public Expense(){
        super();
        super.setTransactionId("EXP-000");
        this.paymentMethod = "Cash";
        this.recorded = false;
    }

    public Expense(String paymentMethod, String transactionId, double amount, String date,
                   String transactionDescription, Category category) {
        super(transactionId, amount, date, transactionDescription, category);
        this.paymentMethod = "Cash";
        this.recorded = false;
        setPaymentMethod(paymentMethod);
    }

    //Returns payment method
    public String getPaymentMethod() {
        return (paymentMethod != null && !paymentMethod.trim().isEmpty()) ? paymentMethod : "Cash";
    }


    //Validates and sets the payment method.
    public void setPaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty.");
        }
        this.paymentMethod = paymentMethod.trim().toUpperCase();
    }


    //Maps a Category constant to its corresponding index in the parallel
    //categoryPercent and categorySpent arrays.

    private static int getCategoryIndex(Category category) {
        return (category != null) ? category.ordinal() : -1;
    }

    //Sets the overall budget limit
    public static void setBudget(double newBudget) {
        if (Double.isNaN(newBudget) || Double.isInfinite(newBudget) || newBudget < 0) {
            throw new IllegalArgumentException("Your budget can't be negative");
        }
        budget = newBudget;
    }

    //Sets the % total of wallet funds at which the usage alert is triggered
    public static void setWalletAlertPercent(double percent) {
        if (Double.isNaN(percent) || Double.isInfinite(percent) || percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        walletAlertPercent = percent;
    }

    //Sets the percentage of a category's allocation at which an alert is triggered
    public static void setCategoryAlertPercent(double percent) {
        if (Double.isNaN(percent) || Double.isInfinite(percent) || percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        categoryAlertPercent = percent;
    }


    //Give a category a percentage of the wallet. All percentages together can't pass 100.
    //Returns true if it worked, false if it didn't.
    public static boolean setCategoryPercent(Category category, double percent) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        if (Double.isNaN(percent) || Double.isInfinite(percent)) {
            throw new IllegalArgumentException("Percentage must be a finite number.");
        }
        int index = getCategoryIndex(category);
        if (index == -1) {
            return false;
        }

        //Sum percentage assigned to all other categories
        double others = 0;
        for (int i = 0; i < categoryPercent.length; i++) {
            if (i != index) {
                others += categoryPercent[i];
            }
        }
        if (percent < 0 || others + percent > 100) {
            return false;
        }
        categoryPercent[index] = percent;
        return true;
    }

    //Credits an amount to the wallet's total income
    public static void addIncome(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Amount must be 0 or greater.");
        }
        if (amount > 0) {
            totalIncome += amount;
        }
    }

    //Credits the amount declared in a Income object tot the wallet
    public static void addIncome(Income income) {
        if (income == null) {
            throw new IllegalArgumentException("Income cannot be null.");
        }
        addIncome(income.getAmount());
    }

    //Getters for the wallet
    public static double getBalance() {
        return totalIncome - totalSpent;
    }

    public static double getBudget() {
        return budget;
    }

    public static double getWalletAlertPercent() {
        return walletAlertPercent;
    }

    public static double getCategoryAlertPercent() {
        return categoryAlertPercent;
    }

    public static double getCategoryPercent(Category category) {
        int index = getCategoryIndex(category);
        if (index == -1) {
            return 0;
        }
        return categoryPercent[index];
    }

    // A category's value = its percentage of all the money put in the wallet
    //Computes the GHS spending limit for a category based on its allocated percentage of total wallet income
    public static double getCategoryLimit(Category category) {
        int index = getCategoryIndex(category);
        if (index == -1) {
            return 0;
        }
        return totalIncome * categoryPercent[index] / 100.0;
    }

    //Returns the total amount already spent in a category
    public static double getCategorySpent(Category category) {
        int index = getCategoryIndex(category);
        if (index == -1) {
            return 0;
        }
        return categorySpent[index];
    }

    //The alerts
    //The expense's category, or NOT_PROVIDED if it was never set

    //Safely retrieves this expense's category, defaulting to Category.NOT_PROVIDED if null
    private Category safeCategory() {
        if (getCategory() == null) {
            return Category.NOT_PROVIDED;
        }
        return getCategory();
    }

    //Checks whether this expense exceeds the current available wallet balance.
    public boolean exceedsWallet() {
        return getAmount() > getBalance();
    }

    //Determines whether this expense triggers any alert condition (insufficient funds, over budget,
    // wallet usage threshold, or category usage/over-allocation threshold).
    protected boolean hasAnyAlert() {
        if (exceedsWallet()) {
            return true;
        }

        double amount = getAmount();
        double newTotalSpent = totalSpent + amount;

        if (budget > 0 && newTotalSpent > budget) {
            return true;
        }

        double walletLimit = totalIncome * walletAlertPercent / 100.0;
        if (totalIncome > 0 && newTotalSpent >= walletLimit) {
            return true;
        }

        Category cat = safeCategory();
        double catAllocation = getCategoryLimit(cat);
        if (catAllocation > 0) {
            double newCatSpent = getCategorySpent(cat) + amount;
            if (newCatSpent >= catAllocation * categoryAlertPercent / 100.0) {
                return true;
            }
        }
        return false;
    }

    //Evaluates and prints all applicable spending alerts for this expense before it is recorded.
    //If the expense exceeds the available wallet balance, prints an insufficient-funds alert and exits
    // early because the transaction will be blocked.
    public void checkAlerts() {
        double amount = getAmount();

        // Trying to spend more than the wallet
        if (exceedsWallet()) {
            System.out.printf("[INSUFFICIENT FUNDS ALERT] Blocked! GHS %.2f is more than your wallet (GHS %.2f).%n",
                    amount, getBalance());
            return;
        }

        double newTotalSpent = totalSpent + amount;

        // Crossed budget
        if (budget > 0 && newTotalSpent > budget) {
            System.out.printf("[BUDGET ALERT] You are over your budget of GHS %.2f (spent GHS %.2f).%n",
                    budget, newTotalSpent);
        }

        // Crossed the wallet limit student set
        double walletLimit = totalIncome * walletAlertPercent / 100.0;
        if (totalIncome > 0 && newTotalSpent >= walletLimit) {
            System.out.printf("[WALLET LIMIT ALERT] You have used %.1f%% or more of your wallet.%n",
                    walletAlertPercent);
        }

        // Crossed a category limit
        Category cat = safeCategory();
        double catAllocation = getCategoryLimit(cat);
        if (catAllocation > 0) {
            double newCatSpent = getCategorySpent(cat) + amount;
            if (newCatSpent > catAllocation) {
                System.out.printf("[CATEGORY OVER ALLOCATION ALERT] You went over your %s allocation (GHS %.2f of GHS %.2f).%n",
                        cat.getCategoryString(), newCatSpent, catAllocation);
            } else if (newCatSpent >= catAllocation * categoryAlertPercent / 100.0) {
                System.out.printf("[CATEGORY LIMIT ALERT] You have used %.1f%% or more of your %s allocation.%n",
                        categoryAlertPercent, cat.getCategoryString());
            }
        }
    }

    //Runs alert checks and records this expense into the wallet totals, category totals, and expense
    // history unless it was already recorded or exceeds available funds.
    public boolean recordExpense() {
        if (recorded) {
            return false;
        }
        checkAlerts();
        if (exceedsWallet()) {
            return false; // blocked, not recorded
        }

        totalSpent += getAmount();
        categorySpent[getCategoryIndex(safeCategory())] += getAmount();
        expenses.add(this);
        recorded = true;
        return true;
    }


    //Appends the payment method to the base transaction summary.
    @Override
    public String getSummary() {
        return super.getSummary() + " | paid by " + getPaymentMethod();
    }

    //Summary of everything: income, spending, budget, categories and every expense
    //Generates a multisection report of the entire wallet state, including totals, budget, alert rules,
    // active category breakdowns, and every recorded expense.
    public static String getWalletSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("===== STUDENT PLANNER SUMMARY =====\n");
        summary.append(String.format("Total income: GHS %.2f%n", totalIncome));
        summary.append(String.format("Total spent:  GHS %.2f%n", totalSpent));
        summary.append(String.format("Balance:      GHS %.2f%n", getBalance()));
        summary.append(String.format("Budget:       GHS %.2f%n", budget));
        summary.append(String.format("Alert Rules:  Wallet >= %.1f%% | Category >= %.1f%%%n",
                walletAlertPercent, categoryAlertPercent));

        summary.append("\n--- Categories ---\n");
        Category[] allCategories = Category.values();
        boolean hasCategoryActivity = false;
        for (int i = 0; i < allCategories.length; i++) {
            if (categoryPercent[i] > 0 || categorySpent[i] > 0) {
                hasCategoryActivity = true;
                summary.append(String.format("%s: %.1f%% = GHS %.2f allocated, GHS %.2f spent%n",
                        allCategories[i].getCategoryString(),
                        categoryPercent[i],
                        totalIncome * categoryPercent[i] / 100.0,
                        categorySpent[i]));
            }
        }
        if (!hasCategoryActivity) {
            summary.append("No category allocations or spending yet.\n");
        }

        summary.append("\n--- Expenses ---\n");
        if (expenses.isEmpty()) {
            summary.append("No expenses recorded yet.\n");
        } else {
            for (Expense expense : expenses) {
                summary.append(expense.getSummary()).append("\n");
            }
        }
        return summary.toString();
    }

    //Validates and sets the Expense transaction ID, enforcing the EXP-### pattern.
    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim().toUpperCase();
        if (!trimmed.matches("^EXP-\\d{3}$")) {
            throw new IllegalArgumentException(
                    "Invalid Expense ID '" + trimmed + "'. Expected format: EXP-### (e.g., EXP-101).");
        }
        super.setTransactionId(trimmed);
    }


    //Identifies this transaction as a general Expense entry.
    @Override
    public String getTransactionType() {
        return "Expense";
    }

    //Returns a negative amount because expenses reduce the net balance.
    @Override
    public double calculateEffectiveAmount() {
        return -getAmount();
    }
}
