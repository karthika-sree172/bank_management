import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Main {

    static final String URL = "jdbc:mysql://localhost:3306/bankdb";
    static final String USER = "root";
    static final String PASSWORD = "Karthika@1712";


    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== BANK MANAGEMENT SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> createAccount(sc);
                case 2 -> deposit(sc);
                case 3 -> withdraw(sc);
                case 4 -> checkBalance(sc);
                case 5 -> {
                    System.out.println("Thank you for using Bank Management System!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // -------- CREATE ACCOUNT --------
    static void createAccount(Scanner sc) {

        sc.nextLine();
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();

        System.out.print("Enter initial balance: ");
        double balance = sc.nextDouble();

        String sql = "INSERT INTO accounts(name, balance) VALUES (?, ?)";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, name);
            ps.setDouble(2, balance);
            ps.executeUpdate();

            System.out.println("Account created successfully!");

        } catch (Exception e) {
            System.out.println("❌ Unable to create account. Please try again.");
        }
    }

    // -------- DEPOSIT --------
    static void deposit(Scanner sc) {

        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();

        System.out.print("Enter amount to deposit: ");
        double amount = sc.nextDouble();

        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setDouble(1, amount);
            ps.setInt(2, accNo);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Amount deposited successfully!");
            } else {
                System.out.println("Account not found!");
            }

        } catch (Exception e) {
            System.out.println("❌ Deposit failed. Please try again.");
        }
    }

    // -------- WITHDRAW --------
    static void withdraw(Scanner sc) {

        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();

        System.out.print("Enter amount to withdraw: ");
        double amount = sc.nextDouble();

        String checkSql = "SELECT balance FROM accounts WHERE account_no = ?";
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_no = ?";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement checkPs = con.prepareStatement(checkSql)
        ) {
            checkPs.setInt(1, accNo);

            try (ResultSet rs = checkPs.executeQuery()) {

                if (rs.next()) {
                    double currentBalance = rs.getDouble("balance");

                    if (currentBalance >= amount) {

                        try (PreparedStatement updatePs = con.prepareStatement(updateSql)) {
                            updatePs.setDouble(1, amount);
                            updatePs.setInt(2, accNo);
                            updatePs.executeUpdate();
                            System.out.println("Withdrawal successful!");
                        }

                    } else {
                        System.out.println("Insufficient balance!");
                    }

                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Withdrawal failed. Please try again.");
        }
    }

    // -------- CHECK BALANCE --------
    static void checkBalance(Scanner sc) {

        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();

        String sql = "SELECT name, balance FROM accounts WHERE account_no = ?";

        try (
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, accNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\nCustomer Name : " + rs.getString("name"));
                    System.out.println("Current Balance: " + rs.getDouble("balance"));
                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Unable to fetch balance. Please try again.");
        }
    }
}
