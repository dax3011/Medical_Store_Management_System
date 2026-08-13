package medical_store;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.InputMismatchException;
import java.util.Scanner;

import static medical_store.MSM2.cart;

public class Login_page extends Register_cust{
    static  Scanner sc = new Scanner(System.in);
    public static void login(Connection con) throws SQLException{
            System.out.println("\n--- Login ---");
            System.out.print("Enter Email ID: ");
            String email = sc.next();
        long contact = 0;
        try {
            System.out.print("Enter Contact Number: ");
            contact = sc.nextLong();
        } catch (Exception e) {
            System.out.println("Enter Valid Input Please");
        }

        PreparedStatement pst = con.prepareStatement(
                    "SELECT * FROM staff WHERE staff_email_id=? AND contact_no=?");
            pst.setString(1, email);
            pst.setLong(2, contact);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String name = rs.getString("staff_name");
                String role = rs.getString("designation");
                System.out.println("Welcome " + name + " (" + role + ")");
                if (role.equalsIgnoreCase("Manager")) managerMenu(con);
                else pharmacistMenu(con, email);
                return;
            }

            pst = con.prepareStatement("SELECT * FROM customer WHERE customer_email_id=? AND contact_no=?");
            pst.setString(1, email);
            pst.setLong(2, contact);
            rs = pst.executeQuery();

            if (rs.next()) {
                String name = rs.getString("customer_name");
                System.out.println("Welcome " + name + " (Customer)");
                customerMenu(con, email);
                return;
            }

            System.out.println("Invalid credentials.");
    }



    public static void managerMenu(Connection con) throws SQLException {
        Login_page msm2 = new Login_page();
        while (true) {
            System.out.println("\n--- Manager Menu ---");
            System.out.println("1. Add Medicine");
            System.out.println("2. Remove Medicine");
            System.out.println("3. Update Medicine");
            System.out.println("4. Download Stock List");
            System.out.println("5. Download Total Sales Report");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    msm2.addMedicine(con);
                    break;
                case 2:
                    msm2.removeMedicine(con);
                    break;
                case 3:
                    msm2.updateMedicine(con);
                    break;
                case 4:
                    msm2.downloadStockList(con);
                    break;
                case 5 :
                    msm2.viewTodaysSalesAndSave(con);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid Choice");
            }
        }
    }

    public static void pharmacistMenu(Connection con, String staffEmail) throws SQLException {
        Login_page msm2 = new Login_page();
        while (true) {
            System.out.println("\n--- Pharmacist Menu ---");
            System.out.println("1. Sell Product");
            System.out.println("2. View Sales History");
            System.out.println("3. Edit Sale");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    msm2.sellProduct(con, staffEmail);
                    break;
                case 2:
                    msm2.viewSalesHistory(con);
                    break;
                case 3:
                    msm2.editSale(con);
                    break;
                case 4:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid Choice");
            }
        }
    }


    public static void customerMenu(Connection con, String custEmail) throws SQLException {
        CartManager obj = new CartManager();
        Login_page msm2 = new Login_page();
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Add To Cart");
            System.out.println("2. Edit Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Checkout");
            System.out.println("5. Purchase History");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    obj.addCart(con);
                    break;
                case 2:
                    obj.editCart();
                    break;
                case 3:
                    obj.viewCart();
                    break;
                case 4:
                    obj.checkout(con, custEmail);
                    break;
                case 5:
                    msm2.purchaseHistory(con, custEmail);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid Choice");
            }
        }
    }

    static public void addMedicine(Connection con) throws SQLException {
        System.out.print("Enter Medicine Name: ");
        sc.nextLine();
        String mName = sc.nextLine();

        System.out.print("Enter Manufacture: ");
        String mfgName = sc.nextLine();

        System.out.print("Enter Medicine Type: ");
        String mType = sc.nextLine();

        double price = 0.0;
        int qty = 0;
        Date mfgDate = null;
        Date expDate = null;

        try {
            System.out.print("Enter Price: ");
            price = sc.nextDouble();
            if (price <= 0) {
                System.out.println("Price cannot be zero or negative.");
                return;
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input for Price.");
            return;
        }

        try {
            System.out.print("Enter Quantity: ");
            qty = sc.nextInt();
            if (qty <= 0) {
                System.out.println("Quantity cannot be zero or negative.");
                return;
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input for Quantity.");
            return;
        }

        try {
            System.out.print("Enter Manufacture Date (YYYY-MM-DD): ");
            String mfgInput = sc.next();
            mfgDate = java.sql.Date.valueOf(mfgInput);
            if (mfgDate.after(new java.sql.Date(new Date().getTime()))) {
                System.out.println("Manufacture Date cannot be in the future.");
                return;
            }
            if (mfgDate.after(new java.sql.Date(new Date().getTime()))) {
                System.out.println("Manufacture Date cannot be in the future.");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input for Manufacture Date.");
            return;
        }

        try {
            System.out.print("Enter Expiry Date (YYYY-MM-DD): ");
            String expInput = sc.next();
            expDate = java.sql.Date.valueOf(expInput);
            if (expDate.before(mfgDate)) {
                System.out.println("Expiry Date cannot be before Manufacture Date.");
                return;
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input for Expiry Date.");
            return;
        }

        sc.nextLine();
        System.out.print("Enter Description: ");
        String desc = sc.nextLine();

        try {
            CallableStatement cs = con.prepareCall("{CALL insert_medicine(?,?,?,?,?,?,?,?)}");
            cs.setString(1, mName);
            cs.setString(2, mfgName);
            cs.setString(3, mType);
            cs.setDouble(4, price);
            cs.setInt(5, qty);
            cs.setDate(6, (java.sql.Date) mfgDate);
            cs.setDate(7, (java.sql.Date) expDate);
            cs.setString(8, desc);

            cs.execute();
            System.out.println("Medicine Inserted Successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Medicine already exists.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    public void removeMedicine(Connection con) {
        try {
            System.out.print("Enter Medicine name to remove: ");
            sc.nextLine();
            String medName = sc.nextLine();

            PreparedStatement pst = con.prepareStatement("DELETE FROM medicines WHERE med_name=?");
            pst.setString(1, medName);

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Medicine '" + medName + "' removed successfully!");
            } else {
                System.out.println("Medicine not found or could not be removed.");
            }
        } catch (SQLException e) {
            System.out.println("Error removing medicine: " + e.getMessage());
        }
    }

    public void updateMedicine(Connection con) {
        try {
            int medId = 0;
            try {
                System.out.print("Enter Medicine ID to update: ");
                medId = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Enter Valid Input Please");
            }

            PreparedStatement checkStmt = con.prepareStatement("SELECT * FROM medicines WHERE med_id=?");
            checkStmt.setInt(1, medId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Medicine with ID " + medId + " not found.");
                return;
            }

            System.out.println("Current details:");
            System.out.println("Name: " + rs.getString("med_name"));
            System.out.println("Price: " + rs.getDouble("med_price"));
            System.out.println("Quantity: " + rs.getInt("quantity"));

            System.out.println("\nEnter new details (press Enter to keep current value):");
            sc.nextLine();

            System.out.print("New Price (" + rs.getDouble("med_price") + "): ");
            String priceInput = sc.nextLine();
            double newPrice = priceInput.isEmpty() ? rs.getDouble("med_price") : Double.parseDouble(priceInput);

            System.out.print("New Quantity (" + rs.getInt("quantity") + "): ");
            String qtyInput = sc.nextLine();
            int newQty = qtyInput.isEmpty() ? rs.getInt("quantity") : Integer.parseInt(qtyInput);

            PreparedStatement pst = con.prepareStatement("UPDATE medicines SET med_price=?, quantity=? WHERE med_id=?");
            pst.setDouble(1, newPrice);
            pst.setInt(2, newQty);
            pst.setInt(3, medId);

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Medicine updated successfully!");
            } else {
                System.out.println("Failed to update medicine.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating medicine: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Please enter valid numbers.");
        }
    }

    public void downloadStockList(Connection con) {
        try {
            PreparedStatement pst = con.prepareStatement("SELECT * FROM medicines ORDER BY med_name");
            ResultSet rs = pst.executeQuery();

            File downloadsDir = new File(System.getProperty("user.home") + "/Downloads/MedicalStore");
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File file = new File(downloadsDir, "StockList_" + timestamp + ".txt");

            FileWriter writer = new FileWriter(file);
            writer.write("MEDICAL STORE STOCK LIST\n");
            writer.write("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");
            writer.write("================================================================================\n\n");

            int totalMedicines = 0;
            double totalValue = 0;

            while (rs.next()) {
                writer.write("Medicine ID: " + rs.getInt("med_id") + "\n");
                writer.write("Name: " + rs.getString("med_name") + "\n");
                writer.write("Manufacturer: " + rs.getString("manufacture_name") + "\n");
                writer.write("Type: " + rs.getString("med_type") + "\n");
                writer.write("Price: ₹" + rs.getDouble("med_price") + "\n");
                writer.write("Quantity: " + rs.getInt("quantity") + "\n");
                writer.write("Stock Value: ₹" + (rs.getDouble("med_price") * rs.getInt("quantity")) + "\n");
                writer.write("Mfg Date: " + rs.getDate("mfg_date") + "\n");
                writer.write("Exp Date: " + rs.getDate("exp_date") + "\n");
                writer.write("Description: " + rs.getString("description") + "\n");
                writer.write("--------------------------------------------------------------------------------\n");

                totalMedicines++;
                totalValue += (rs.getDouble("med_price") * rs.getInt("quantity"));
            }

            writer.write("\nSUMMARY:\n");
            writer.write("Total Medicines: " + totalMedicines + "\n");
            writer.write("Total Stock Value: ₹" + totalValue + "\n");
            writer.write("================================================================================\n");

            writer.close();
            System.out.println("Stock list downloaded successfully to: " + file.getAbsolutePath());
        } catch (SQLException | IOException e) {
            System.out.println("Error downloading stock list: " + e.getMessage());
        }
    }

    public void sellProduct(Connection con, String staffEmail) throws SQLException {
        try{
            System.out.print("Enter Customer Email: ");
            String custEmail = sc.next();

            PreparedStatement pst = con.prepareStatement("SELECT * FROM customer WHERE customer_email_id=?");
            pst.setString(1, custEmail);
            ResultSet rs = pst.executeQuery();
            if (!rs.next()) {
                System.out.println(" Customer not found!");
                return;
            }
            int customerId = rs.getInt("customer_id");

            System.out.print("Enter Medicine Name: ");
            sc.nextLine();
            String medName = sc.nextLine();

            pst = con.prepareStatement("SELECT * FROM medicines WHERE med_name=?");
            pst.setString(1, medName);
            rs = pst.executeQuery();

            if (rs.next()) {
                int medId = rs.getInt("med_id");
                int stock = rs.getInt("quantity");
                double price = rs.getDouble("med_price");

                System.out.println("Available Stock: " + stock + " | Price: " + price);
                System.out.print("Enter Quantity: ");
                int qty = 0;
                try {
                    qty = sc.nextInt();
                } catch (Exception e) {
                    System.out.println("Enter Valid Input Please");
                }

                if (qty <= 0 || qty > stock) {
                    System.out.println("Invalid quantity");
                    return;
                }

                double total = qty * price;

                pst = con.prepareStatement("UPDATE medicines SET quantity=quantity-? WHERE med_id=?");
                pst.setInt(1, qty);
                pst.setInt(2, medId);
                pst.executeUpdate();

                pst = con.prepareStatement("SELECT staff_id FROM Staff WHERE staff_email_id=?");
                pst.setString(1, staffEmail);
                ResultSet rs2 = pst.executeQuery();
                rs2.next();
                int staffId = rs2.getInt("staff_id");

                pst = con.prepareStatement("INSERT INTO sales_history (customer_id, staff_id, med_id, quantity, total_price, med_name) VALUES (?,?,?,?,?,?)");
                pst.setInt(1, customerId);
                pst.setInt(2, staffId);
                pst.setInt(3, medId);
                pst.setInt(4, qty);
                pst.setDouble(5, total);
                pst.setString(6, medName);
                pst.executeUpdate();

                pst = con.prepareStatement("INSERT INTO bill (customer_id, staff_id, purchase_date, total_amount, payment_method, customer_email_id) VALUES (?,?,CURDATE(),?,?,?)");
                pst.setInt(1, customerId);
                pst.setInt(2, staffId);
                pst.setDouble(3, total);
                System.out.print("Enter Payment Method (Cash/UPI/Card): ");
                pst.setString(4, sc.next());
                pst.setString(5, custEmail);
                pst.executeUpdate();

                System.out.println("Sale completed! Total: " + total);
            } else {
                System.out.println("Medicine not found!");
            }
        } catch (SQLException  e) {
            System.out.println("Error while processing sale: " + e.getMessage());
        }

    }

    public void viewTodaysSalesAndSave(Connection con) {
        try {
            String sql = "SELECT bill_id, customer_email_id, total_amount, payment_method, purchase_date, purchased_items " +
                    "FROM bill WHERE DATE(purchase_date) = CURDATE()";

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();


            File downloadsDir = new File(System.getProperty("user.home") + "/Downloads/MedicalStore");
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }

            LocalDate today = LocalDate.now();
            File file = new File(downloadsDir, "StockList_" + today + ".txt");
            FileWriter writer = new FileWriter(file);

            writer.write("=====================================\n");
            writer.write("         TODAY'S SALES REPORT\n");
            writer.write("=====================================\n");

            double grandTotal = 0.0;
            boolean found = false;

            while (rs.next()) {
                found = true;

                int billId = rs.getInt("bill_id");
                String custEmail = rs.getString("customer_email_id");
                double total = rs.getDouble("total_amount");
                String payment = rs.getString("payment_method");
                java.sql.Timestamp date = rs.getTimestamp("purchase_date");
                String items = rs.getString("purchased_items");

                writer.write("Bill ID     : " + billId + "\n");
                writer.write("Customer    : " + custEmail + "\n");
                writer.write("Amount      : " + total + "\n");
                writer.write("Payment     : " + payment + "\n");
                writer.write("Date        : " + date + "\n");
                writer.write("Items       :\n");

                if (items != null && !items.isEmpty()) {
                    writer.write("   - " + items.replace("\n", "\n   - ") + "\n");
                }

                writer.write("-------------------------------------\n");

                grandTotal += total;
            }

            if (!found) {
                writer.write("No sales today.\n");
            } else {
                writer.write("TOTAL SALES TODAY: " + grandTotal + "\n");
            }

            writer.write("=====================================\n");

            writer.close();
            System.out.println("Sales report saved to C:/Sales_Today.txt");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    public void viewSalesHistory(Connection con) throws SQLException {

        try {
            PreparedStatement pst = con.prepareStatement("SELECT * FROM sales_history");
            ResultSet rs = pst.executeQuery();
            System.out.println("\n---------- Sales History ----------");
            while (rs.next()) {
                System.out.println("Sale ID: " + rs.getInt("sale_id") +
                        " | Customer ID: " + rs.getInt("customer_id") +
                        " | Medicine ID: " + rs.getInt("med_id") +
                        " | Medicine Name: " + rs.getString("med_name") +   // NEW
                        " | Qty: " + rs.getInt("quantity") +
                        " | Total: " + rs.getDouble("total_price") +
                        " | Date: " + rs.getTimestamp("sale_date"));

            }
        } catch (SQLException e) {
            System.out.println("Error fetching sales history: " + e.getMessage());
        }

    }

    public void editSale(Connection con) throws SQLException {
        try{
            System.out.print("Enter Sale ID to edit: ");
            int saleId = 0;
            try {
                saleId = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Enter Valid Input Please");
            }

            PreparedStatement pst = con.prepareStatement("SELECT * FROM sales_history WHERE sale_id=?");
            pst.setInt(1, saleId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int oldQty = rs.getInt("quantity");
                int medId = rs.getInt("med_id");
                double pricePerUnit = rs.getDouble("total_price") / oldQty;

                System.out.print("Enter new quantity: ");
                int newQty = 0;
                try {
                    newQty = sc.nextInt();
                } catch (Exception e) {
                    System.out.println("Enter Valid Input Please");
                }

                int diff = newQty - oldQty;
                pst = con.prepareStatement("UPDATE medicines SET quantity=quantity-? WHERE med_id=?");
                pst.setInt(1, diff);
                pst.setInt(2, medId);
                pst.executeUpdate();

                pst = con.prepareStatement("UPDATE sales_history SET quantity=?, total_price=? WHERE sale_id=?");
                pst.setInt(1, newQty);
                pst.setDouble(2, newQty * pricePerUnit);
                pst.setInt(3, saleId);
                pst.executeUpdate();

                System.out.println(" Sale updated successfully!");
            } else {
                System.out.println(" Sale not found!");
            }
        }
        catch (SQLException e) {
            System.out.println("Error updating sale: " + e.getMessage());
        }
    }

    void purchaseHistory(Connection con, String custEmail) throws SQLException {
        PreparedStatement pst = con.prepareStatement(
                "SELECT b.bill_id, b.purchase_date, b.total_amount, b.payment_method FROM bill b WHERE b.customer_email_id=? ORDER BY b.purchase_date DESC"
        );
        pst.setString(1, custEmail);
        ResultSet rs = pst.executeQuery();

        if (!rs.next()) {
            System.out.println("You have not purchased any medicines.");
            return;
        }

        System.out.println("\n---------- Purchase History ----------");
        while (rs.next()) {
            System.out.println("Bill ID: " + rs.getInt("bill_id") +
                    " | Date: " + rs.getDate("purchase_date") +
                    " | Total: " + rs.getDouble("total_amount") +
                    " | Payment: " + rs.getString("payment_method"));
        }
    }
}
