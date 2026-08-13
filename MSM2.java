package medical_store;

import java.sql.*;
import java.util.*;

import static medical_store.Login_page.login;


public class MSM2 extends CartManager{
    static Scanner sc = new Scanner(System.in);
    static LinkedList<CartItem> cart = new LinkedList<>();

    public static void main(String[] args) throws Exception {
        Connection con = null;
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/medical_store_management", "root", "");
            System.out.println(con != null ? "Connected" : "Not Connected");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return;
        }

        moveExpiredMedicines(con);
        System.out.println("Welcome To Medical Store Management");

        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Register as Customer");
            System.out.println("3. Register as Staff (Manager/Pharmacist)");
            System.out.println("4. Exit");

            int mainChoice;
            try {
                System.out.print("Enter choice: ");
                mainChoice = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
                continue;
            }


            switch (mainChoice) {
                case 1:
                    login(con);
                    break;
                case 2:
                    registerCustomer(con);
                    break;
                case 3:
                    registerStaff(con);
                    break;
                case 4:
                    System.out.println("Exiting...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        }
    }

    public static void moveExpiredMedicines(Connection con) {
        String selectQuery = "SELECT * FROM medicines WHERE exp_date < CURDATE()";
        String insertQuery = "INSERT INTO expired_medicines (med_id, med_name, manufacture_name, med_type, med_price, quantity, mfg_date, exp_date, description, expired_on) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURDATE())";
        String deleteQuery = "DELETE FROM medicines WHERE med_id = ?";

        try {
            PreparedStatement pst = con.prepareStatement(selectQuery);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                pst.close();
                pst = con.prepareStatement(insertQuery);
                pst.setLong(1, rs.getLong("med_id"));
                pst.setString(2, rs.getString("med_name"));
                pst.setString(3, rs.getString("manufacture_name"));
                pst.setString(4, rs.getString("med_type"));
                pst.setDouble(5, rs.getDouble("med_price"));
                pst.setLong(6, rs.getLong("quantity"));
                pst.setDate(7, rs.getDate("mfg_date"));
                pst.setDate(8, rs.getDate("exp_date"));
                pst.setString(9, rs.getString("description"));
                pst.executeUpdate();

                pst.close();
                pst = con.prepareStatement(deleteQuery);
                pst.setLong(1, rs.getLong("med_id"));
                pst.executeUpdate();
            }

            pst.close();

        } catch (Exception e) {
            System.out.println("Error while moving expired medicines: " + e.getMessage());
        }
    }
}