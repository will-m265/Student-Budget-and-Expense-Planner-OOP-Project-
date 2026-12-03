package src;

import java.util.ArrayList;
import java.util.List;

public class Expense extends Transaction {
    private String paymentMethod;
    private boolean recorded;

    private static double totalIncome = 0;
    private static double totalSpent = 0;
    private static double budget = 0;
    private static double walletAlertPercent = 80;
    private static double categoryAlertPercent = 80;

    private static double[] categoryPercent = new double[Category.values().length];
    private static double[] categorySpent = new double[Category.values().length];

    private static List<Expense> expenses = new ArrayList<>();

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

    public String getPaymentMethod() {
        return (paymentMethod != null && !paymentMethod.trim().isEmpty()) ? paymentMethod : "Cash";
    }

    public void setPaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty.");
        }
        this.paymentMethod = paymentMethod.trim();
    }

    // this finds which slot in the arrays belongs to a category (and gives -1 if it couldn't find)
    //im not sure what it can be used for but seems useful
    private static int getCategoryIndex(Category category) {
        return (category != null) ? category.ordinal() : -1;
    }

    //setting up wallet i noticed we didn't have wallet
    public static void setBudget(double newBudget) {
        if (Double.isNaN(newBudget) || Double.isInfinite(newBudget) || newBudget < 0) {
            throw new IllegalArgumentException("Your budget can't be negative");
        }
        budget = newBudget;
    }

    public static void setWalletAlertPercent(double percent) {
        if (Double.isNaN(percent) || Double.isInfinite(percent) || percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        walletAlertPercent = percent;
    }

    public static void setCategoryAlertPercent(double percent) {
        if (Double.isNaN(percent) || Double.isInfinite(percent) || percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        categoryAlertPercent = percent;
    }

    // Give a category a percentage of the wallet. All percentages together can't pass 100.
    // Returns true if it worked, false if it didn't.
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

        //others is how much percent has already been taken by the other categories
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

    public static void addIncome(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Amount must be 0 or greater.");
        }
        if (amount > 0) {
            totalIncome += amount;
        }
    }

    public static void addIncome(Income income) {
        if (income == null) {
            throw new IllegalArgumentException("Income cannot be null.");
        }
        addIncome(income.getAmount());
    }

    //these are just getters
    public static double getBalance() {
        return totalIncome - totalSpent;
    }

    public static double getTotalIncome() {
        return totalIncome;
    }

    public static double getTotalSpent() {
        return totalSpent;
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
    public static double getCategoryLimit(Category category) {
        int index = getCategoryIndex(category);
        if (index == -1) {
            return 0;
        }
        return totalIncome * categoryPercent[index] / 100.0;
    }

    public static double getCategorySpent(Category category) {
        int index = getCategoryIndex(category);
        if (index == -1) {
            return 0;
        }
        return categorySpent[index];
    }

    // the alerts

    // The expense's category, or NOT_PROVIDED if it was never set (i need to learn how to do)
    private Category safeCategory() {
        if (getCategory() == null) {
            return Category.NOT_PROVIDED;
        }
        return getCategory();
    }

    public boolean exceedsWallet() {
        return getAmount() > getBalance();
    }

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

    // should print any alerts, and records it unless it is more than the wallet idk how to test though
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

    // summary part, also couldnt see this method in anyone's uml

    @Override
    public String getSummary() {
        return super.getSummary() + " | paid by " + getPaymentMethod();
    }

    // Summary of everything: income, spending, budget, categories and every expense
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

    @Override
    public void setTransactionId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        String trimmed = id.trim();
        if (!trimmed.matches("^EXP-\\d{3}$")) {
            throw new IllegalArgumentException(
                    "Invalid Expense ID '" + trimmed + "'. Expected format: EXP-### (e.g., EXP-101).");
        }
        super.setTransactionId(trimmed);
    }

    //older methods that dont do much
    @Override
    public String getTransactionType() {
        return "Expense";
    }

    @Override
    public double calculateEffectiveAmount() {
        return -getAmount();
    }
}
