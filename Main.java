import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

    static class Account {
        String no;
        String name;
        String type;
        String pin;
        double bal;
        double min;
        List<String> notes = new ArrayList<>();

        Account(String no, String name, String type,
                String pin, double bal, double min) {
            this.no = no;
            this.name = name;
            this.type = type;
            this.pin = pin;
            this.bal = bal;
            this.min = min;
        }
    }

    static class Rule {
        String type;
        double minBal;

        Rule(String type, double minBal) {
            this.type = type;
            this.minBal = minBal;
        }
    }

    static Map<String, Account> ACCOUNTS = new HashMap<>();
    static Map<String, Rule> RULES = new HashMap<>();

    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();

    static final DateTimeFormatter DTF =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        RULES.put("1", new Rule("Savings", 1000.0));
        RULES.put("2", new Rule("Current", 5000.0));
        RULES.put("3", new Rule("Zero-Balance", 0.0));
    }

    static String now() {
        return LocalDateTime.now().format(DTF);
    }

    static void logPrint(String msg) {
        System.out.println("[" + now() + "] " + msg);
    }

    static void addNote(Account acc, String msg) {
        acc.notes.add("[" + now() + "] " + msg);
    }

    static double readAmount(String prompt) {
        System.out.print(prompt);

        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Create New Account
    static Account createAccount() {

        System.out.print("Enter holder name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            logPrint("Name cannot be empty.");
            return null;
        }

        System.out.println("\nAccount Type:");
        System.out.println("1. Savings (Min Rs.1000)");
        System.out.println("2. Current (Min Rs.5000)");
        System.out.println("3. Zero-Balance (Min Rs.0)");

        System.out.print("Select type (1/2/3): ");
        String choice = scanner.nextLine().trim();

        if (!RULES.containsKey(choice)) {
            logPrint("Invalid account type.");
            return null;
        }

        Rule rule = RULES.get(choice);

        String pin;

        while (true) {
            System.out.print("Set 4-digit passcode: ");
            pin = scanner.nextLine().trim();

            if (pin.matches("\\d{4}")) {
                break;
            }

            logPrint("Passcode must contain exactly 4 digits.");
        }

        double dep;

        while (true) {
            System.out.printf(
                    "Initial deposit (Min Rs.%.2f): ",
                    rule.minBal
            );

            try {
                dep = Double.parseDouble(scanner.nextLine().trim());

                if (Double.isFinite(dep) && dep >= rule.minBal) {
                    break;
                }

                logPrint(
                        String.format(
                                "Minimum deposit is Rs.%.2f",
                                rule.minBal
                        )
                );

            } catch (NumberFormatException e) {
                logPrint("Enter a valid amount.");
            }
        }

        String accNo;

        do {
            accNo = String.valueOf(
                    100000 + random.nextInt(900000)
            );
        } while (ACCOUNTS.containsKey(accNo));

        Account newAcc = new Account(
                accNo,
                name,
                rule.type,
                pin,
                dep,
                rule.minBal
        );

        ACCOUNTS.put(accNo, newAcc);

        addNote(
                newAcc,
                String.format(
                        "ACCOUNT CREATED | %s | Initial Deposit: Rs.%.2f",
                        rule.type,
                        dep
                )
        );

        logPrint("Account created successfully!");
        logPrint("Your Account Number: " + accNo);

        return newAcc;
    }

    // Demo Account
    static void seedDemo() {

        Account demo = new Account(
                "100001",
                "Rahul",
                "Savings",
                "1234",
                5000.0,
                1000.0
        );

        ACCOUNTS.put("100001", demo);

        addNote(
                demo,
                "ACCOUNT CREATED | Savings | Initial Deposit: Rs.5000.00"
        );
    }

    // Login
    static Account login() {

        System.out.print("Enter Account No or Name: ");
        String key = scanner.nextLine().trim();

        Account acc = ACCOUNTS.get(key);

        if (acc == null) {
            for (Account a : ACCOUNTS.values()) {
                if (a.name.equalsIgnoreCase(key)) {
                    acc = a;
                    break;
                }
            }
        }

        if (acc == null) {
            System.out.println("Account not found.");
            System.out.print("Create a new account? (y/n): ");

            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                return createAccount();
            }

            return null;
        }

        System.out.printf(
                "Enter 4-digit passcode for %s: ",
                acc.name
        );

        if (!scanner.nextLine().trim().equals(acc.pin)) {

            addNote(
                    acc,
                    "SECURITY ALERT | Failed login attempt"
            );

            logPrint("Wrong passcode.");
            return null;
        }

        addNote(acc, "LOGIN | Logged into account");

        logPrint("Login successful! Welcome, " + acc.name);

        return acc;
    }

    // Balance Check
    static void checkBalance(Account acc) {

        addNote(
                acc,
                String.format(
                        "BALANCE CHECK | Rs.%.2f",
                        acc.bal
                )
        );

        logPrint(
                String.format(
                        "Balance: Rs.%.2f | Minimum Required: Rs.%.2f",
                        acc.bal,
                        acc.min
                )
        );
    }

    // Deposit
    static void deposit(Account acc) {

        double amt = readAmount("Deposit Rs.: ");

        System.out.print("Note: ");
        String note = scanner.nextLine().trim();

        if (note.isEmpty()) {
            note = "Deposit";
        }

        if (amt > 0 && Double.isFinite(amt)
                && Double.isFinite(acc.bal + amt)) {

            acc.bal += amt;

            addNote(
                    acc,
                    String.format(
                            "DEPOSIT | +Rs.%.2f | %s | Bal: Rs.%.2f",
                            amt,
                            note,
                            acc.bal
                    )
            );

            logPrint(
                    String.format(
                            "Deposited Rs.%.2f. New Balance: Rs.%.2f",
                            amt,
                            acc.bal
                    )
            );

        } else {

            addNote(
                    acc,
                    "FAILED DEPOSIT | Invalid amount"
            );

            logPrint("Invalid deposit amount.");
        }
    }

    // Withdraw
    static void withdraw(Account acc) {

        double amt = readAmount("Withdraw Rs.: ");

        System.out.print("Note: ");
        String note = scanner.nextLine().trim();

        if (note.isEmpty()) {
            note = "Withdraw";
        }

        if (amt <= 0 || !Double.isFinite(amt)
                || acc.bal - amt < acc.min) {

            addNote(
                    acc,
                    String.format(
                            "FAILED WITHDRAWAL | Attempted Rs.%.2f | Denied",
                            amt
                    )
            );

            logPrint(
                    String.format(
                            "Denied. Minimum balance required: Rs.%.2f",
                            acc.min
                    )
            );

        } else {

            acc.bal -= amt;

            addNote(
                    acc,
                    String.format(
                            "WITHDRAWAL | -Rs.%.2f | %s | Bal: Rs.%.2f",
                            amt,
                            note,
                            acc.bal
                    )
            );

            logPrint(
                    String.format(
                            "Withdrew Rs.%.2f. New Balance: Rs.%.2f",
                            amt,
                            acc.bal
                    )
            );
        }
    }

    // Transfer
    static void transfer(Account acc) {

        System.out.print("Recipient Acc No: ");
        String toNo = scanner.nextLine().trim();

        Account toAcc = ACCOUNTS.get(toNo);

        if (toAcc == null || toNo.equals(acc.no)) {

            addNote(
                    acc,
                    "FAILED TRANSFER | Invalid recipient: " + toNo
            );

            logPrint("Invalid recipient account.");
            return;
        }

        double amt = readAmount(
                "Transfer to " + toAcc.name + " Rs.: "
        );

        System.out.print("Transfer Note: ");
        String note = scanner.nextLine().trim();

        if (note.isEmpty()) {
            note = "Transfer";
        }

        System.out.print("Confirm 4-digit passcode: ");
        String confirmPin = scanner.nextLine().trim();

        if (!confirmPin.equals(acc.pin)) {

            addNote(
                    acc,
                    "SECURITY ALERT | Failed transfer to " + toNo
            );

            logPrint("Wrong passcode.");
            return;
        }

        if (amt <= 0 || !Double.isFinite(amt)
                || acc.bal - amt < acc.min
                || !Double.isFinite(toAcc.bal + amt)) {

            addNote(
                    acc,
                    String.format(
                            "FAILED TRANSFER | Rs.%.2f to %s | Denied",
                            amt,
                            toNo
                    )
            );

            logPrint(
                    String.format(
                            "Transfer denied. Minimum balance required: Rs.%.2f",
                            acc.min
                    )
            );

            return;
        }

        // Update both account balances
        acc.bal -= amt;
        toAcc.bal += amt;

        // Sender transaction history
        addNote(
                acc,
                String.format(
                        "TRANSFER SENT | -Rs.%.2f to %s (%s) | %s | Bal: Rs.%.2f",
                        amt,
                        toAcc.name,
                        toNo,
                        note,
                        acc.bal
                )
        );

        // Receiver transaction history
        addNote(
                toAcc,
                String.format(
                        "TRANSFER RECEIVED | +Rs.%.2f from %s (%s) | %s | Bal: Rs.%.2f",
                        amt,
                        acc.name,
                        acc.no,
                        note,
                        toAcc.bal
                )
        );

        logPrint("Transfer successful!");

        logPrint(
                String.format(
                        "Amount Transferred: Rs.%.2f",
                        amt
                )
        );

        logPrint(
                String.format(
                        "Your New Balance: Rs.%.2f",
                        acc.bal
                )
        );
    }

    // Activity Log
    static void showActivity(Account acc) {

        System.out.println("\n========== ACTIVITY LOG ==========");
        System.out.println("Account Holder: " + acc.name);
        System.out.println("Account Number: " + acc.no);

        if (acc.notes.isEmpty()) {
            System.out.println("No activities found.");
        } else {
            for (String note : acc.notes) {
                System.out.println(note);
            }
        }

        System.out.println("==================================");
    }

    // Dashboard
    static void dashboard(Account acc) {

        while (true) {

            System.out.printf(
                    "\n[%s | Acc: %s]\n",
                    acc.name,
                    acc.no
            );

            System.out.println("1. Balance Check");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Activity Log");
            System.out.println("6. Logout");

            System.out.print("Option: ");

            String op = scanner.nextLine().trim();

            switch (op) {

                case "1":
                    checkBalance(acc);
                    break;

                case "2":
                    deposit(acc);
                    break;

                case "3":
                    withdraw(acc);
                    break;

                case "4":
                    transfer(acc);
                    break;

                case "5":
                    showActivity(acc);
                    break;

                case "6":
                    addNote(acc, "LOGOUT | Logged out");
                    logPrint("Logged out successfully.");
                    return;

                default:
                    logPrint("Invalid option. Please try again.");
            }
        }
    }

    // Main Method
    public static void main(String[] args) {

        seedDemo();

        logPrint(
                "=== Banking App Started ==="
        );

        logPrint(
                "Demo Account: 100001 | Name: Rahul | PIN: 1234"
        );

        while (true) {

            System.out.println("\n========== BANKING SYSTEM ==========");
            System.out.println("1. Login");
            System.out.println("2. Create Account");
            System.out.println("3. Exit");

            System.out.print("Choice: ");

            String ch = scanner.nextLine().trim();

            switch (ch) {

                case "1": {
                    Account acc = login();

                    if (acc != null) {
                        dashboard(acc);
                    }

                    break;
                }

                case "2": {
                    Account acc = createAccount();

                    if (acc != null) {
                        dashboard(acc);
                    }

                    break;
                }

                case "3":
                    logPrint("Application closed. Goodbye!");
                    scanner.close();
                    return;

                default:
                    logPrint("Invalid choice. Select 1, 2 or 3.");
            }
        }
    }
}