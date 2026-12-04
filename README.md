# Student-Budget-and-Expense-Planner-OOP-Project-
This is Group 12s repository for the Final Project assessment.


A console-based Java application designed to help students track income, manage recurring and one-time expenses in Ghana Cedis (GHS), monitor budget limits, and export timestamped financial reports.

Group Members: Benedicta Barimah, Claire Ezeilo, Enow Veron, William Mensah


## Features

- **Transaction Tracking:** Record income, recurring expenses (with annualized cost projections), and one-time purchases.
- **Wallet & Overdraft Protection:** Tracks total income, total spending, and remaining balance in real time, automatically blocking expenses that exceed available funds.
- **Budget & Alert Engine:** Triggers console alerts for insufficient funds, overall budget overruns, wallet usage percentage thresholds, category allocation limits, and non-essential purchases.
- **Input Validation:** Enforces case-normalized transaction ID patterns (`INC-###`, `EXP-1##`, `EXP-2##`), ISO-8601 calendar dates (`YYYY-MM-DD`), positive amounts, and strict boolean parsing.
- **File Export:** Saves a timestamped summary of wallet totals, category allocations, and all recorded transactions to a `.txt` report.


## Project Structure

```text
src/
└── budget/
    ├── Category.java          # Enum of predefined income and expense categories
    ├── Transaction.java       # Abstract base class for all transactions
    ├── Income.java            # Subclass representing inflows credited to the wallet
    ├── Expense.java           # Subclass managing spending, wallet totals, budgets, and alerts
    ├── RecurringExpense.java  # Expense subclass with billing cycle days and annualized cost
    ├── OneTimeExpense.java    # Expense subclass tracking vendor and essential status
    └── Main.java              # Interactive console driver and file export handler
```

## Class Hierarchy

```text
Transaction (abstract)
├── Income
└── Expense
    ├── RecurringExpense
    └── OneTimeExpense
```


## How to Run and Compile

**1. Compile the project:**
javac -d out src/budget/*.java

**2. Run the application:**
java -cp out budget.Main

## Notes
The wallet starts at GHS 0.00. Add at least one income entry before recording expenses, otherwise expenses will be blocked by the insufficient-funds check.

Transaction ID formats (case-insensitive; automatically normalized to uppercase):

    Income: INC-### (e.g., INC-101)

    Recurring Expense: EXP-1## (e.g., EXP-101)

    One-Time Expense: EXP-2## (e.g., EXP-201)

Date format: Enter valid calendar dates in YYYY-MM-DD format (e.g., 2026-12-04).

Selecting Option 6 exports your full summary to student_budget_report.txt by default, or to any custom filename you provide.


## Sample Test Cases

Run the following test cases in order from a fresh start of `budget.Main` (`Wallet Balance: GHS 0.00 | Budget: GHS 0.00`) to verify core functionality, alerts, and error handling.

### 1. Core Workflow & Alert Tests

| Test # | Feature Tested | Menu Path & Sample Inputs | Expected Output / Behavior |
| :--- | :--- | :--- | :--- |
| **TC-01** | Add Income & ID Case Normalization | Option `1` → ID: `inc-101`, Amount: `1000`, Date: `2026-12-01`, Desc: `Monthly Allowance`, Category: `9` (`ALLOWANCE`), Source: `Family` | ID is normalized to `INC-101`. Prints `Income added successfully! New Wallet Balance: GHS 1000.00`. |
| **TC-02** | Set Overall Budget | Option `5` → `1` → Budget: `600` | Prints `Budget updated to GHS 600.00.` |
| **TC-03** | Set Category Allocation & 100% Cap | Option `5` → `4` → Category: `5` (`FOOD`), Percent: `30`<br>Then Option `5` → `4` → Category: `3` (`RENT`), Percent: `80` | `FOOD` sets to `30.0% (GHS 300.00 of current wallet)`.<br>`RENT` is rejected with `[Settings Error]` because `30% + 80% > 100%`. |
| **TC-04** | Add Recurring Expense & Annualized Cost | Option `2` → ID: `EXP-101`, Amount: `200`, Date: `2026-12-02`, Desc: `Hostel Wi-Fi`, Category: `4` (`UTILITIES`), Payment: `Mobile Money`, Days: `30`, Auto-Renew: `yes` | Records cleanly with no alerts. Balance drops to `GHS 800.00`. Summary calculates annualized cost as `GHS 2433.33`. |
| **TC-05** | Category Alert & Non-Essential Note | Option `3` → ID: `EXP-201`, Amount: `250`, Date: `2026-12-03`, Desc: `Weekend Pizza`, Category: `5` (`FOOD`), Payment: `Cash`, Business: `Campus Grill`, Essential: `no` | Triggers `[CATEGORY LIMIT ALERT]` (`250 >= 80% of 300`) and prints `-> Note: Alert triggered by a non-essential purchase ("Weekend Pizza" at Campus Grill).` Balance drops to `GHS 550.00`. |
| **TC-06** | Budget & Wallet Limit Alerts | Option `3` → ID: `EXP-202`, Amount: `400`, Date: `2026-12-04`, Desc: `Data Structures Textbook`, Category: `2` (`TEXTBOOKS`), Payment: `Card`, Business: `University Bookshop`, Essential: `yes` | Cumulative spend reaches `GHS 850.00`, triggering both `[BUDGET ALERT]` (`> GHS 600.00`) and `[WALLET LIMIT ALERT]` (`>= 80.0%` of `GHS 1000.00`). No non-essential note appears. Balance drops to `GHS 150.00`. |
| **TC-07** | Insufficient Funds Block | Option `3` → ID: `EXP-203`, Amount: `300`, Date: `2026-12-04`, Desc: `Headphones`, Category: `10` (`OTHER`), Payment: `Cash`, Business: `Tech Hub`, Essential: `no` | Triggers `[INSUFFICIENT FUNDS ALERT] Blocked! GHS 300.00 is more than your wallet (GHS 150.00).` plus the non-essential note. Prints `One-Time Expense was not recorded.` Balance stays `GHS 150.00`. |
| **TC-08** | Summary & Balance Check | Option `4` | Displays `Total income: GHS 1000.00`, `Total spent: GHS 850.00`, `Balance: GHS 150.00`, active category breakdown, all 4 recorded transactions (`INC-101`, `EXP-101`, `EXP-201`, `EXP-202`), and `Verified Net Balance: GHS 150.00`. |
| **TC-09** | Report File Export | Option `6` → File name: `december_report` | Automatically appends `.txt`, writes a timestamped report to `december_report.txt`, and prints its full absolute path. (Pressing Enter blank defaults to `student_budget_report.txt`.) |

### 2. Input Validation & Error Handling Tests

| Test # | Validation Rule | Menu Path & Invalid Input | Expected Error Message |
| :--- | :--- | :--- | :--- |
| **TC-10** | Invalid Menu Choice | Main Menu → `abc` or `9` | `[Menu Error] Invalid input. Please enter a number between 1 and 7.` / `Invalid menu choice. Please select between 1 and 7.` |
| **TC-11** | Wrong Subclass ID Prefix | Option `2` (Recurring) → ID: `EXP-205` (with otherwise valid fields) | `[Recurring Expense Error] Invalid Recurring Expense ID 'EXP-205'. Expected format: EXP-1## (e.g., EXP-101). Expense was not added.` |
| **TC-12** | Impossible Calendar Date | Option `1` → Date: `2026-02-30` | `[Income Error] Invalid Date Format '2026-02-30'. Expected YYYY-MM-DD. Income was not added.` |
| **TC-13** | Non-Positive Amount | Option `1` → Amount: `-50` or `0` | `[Income Error] Amount must be positive Income was not added.` |
| **TC-14** | Boolean Parsing | Option `3` → Essential: `yeah` | `[One-Time Expense Error] Invalid boolean input 'yeah'. Expected 'yes' or 'no'. Expense was not added.` |
| **TC-15** | Non-Positive Billing Cycle | Option `2` → Billing Cycle Days: `0` | `[Recurring Expense Error] Value must be greater than 0. Expense was not added.` |

### 3. Sample Expected Summary Output (After TC-01 through TC-07)

```text
===== STUDENT PLANNER SUMMARY =====
Total income: GHS 1000.00
Total spent:  GHS 850.00
Balance:      GHS 150.00
Budget:       GHS 600.00
Alert Rules:  Wallet >= 80.0% | Category >= 80.0%

--- Categories ---
TEXTBOOKS: 0.0% = GHS 0.00 allocated, GHS 400.00 spent
UTILITIES: 0.0% = GHS 0.00 allocated, GHS 200.00 spent
FOOD: 30.0% = GHS 300.00 allocated, GHS 250.00 spent

--- Expenses ---
[EXP-101] Recurring Expense | GHS 200.00 | 2026-12-02 | UTILITIES | Hostel Wi-Fi | paid by Mobile Money | Cycle: 30 days | Auto-Renew: true | Annualized: GHS 2433.33
[EXP-201] One-Time Expense | GHS 250.00 | 2026-12-03 | FOOD | Weekend Pizza | paid by Cash | Vendor: Campus Grill | Essential: false
[EXP-202] One-Time Expense | GHS 400.00 | 2026-12-04 | TEXTBOOKS | Data Structures Textbook | paid by Card | Vendor: University Bookshop | Essential: true

--- All Recorded Transactions (Income & Expenses) ---
[INC-101] Income | GHS 1000.00 | 2026-12-01 | ALLOWANCE | Monthly Allowance | Source: Family
[EXP-101] Recurring Expense | GHS 200.00 | 2026-12-02 | UTILITIES | Hostel Wi-Fi | paid by Mobile Money | Cycle: 30 days | Auto-Renew: true | Annualized: GHS 2433.33
[EXP-201] One-Time Expense | GHS 250.00 | 2026-12-03 | FOOD | Weekend Pizza | paid by Cash | Vendor: Campus Grill | Essential: false
[EXP-202] One-Time Expense | GHS 400.00 | 2026-12-04 | TEXTBOOKS | Data Structures Textbook | paid by Card | Vendor: University Bookshop | Essential: true
Verified Net Balance: GHS 150.00