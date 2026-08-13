package medical_store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.Scanner;

import static medical_store.MSM2.cart;

class CartItem  {
    private int medId;
    private String medName;
    private double price;
    private int quantity;

    public CartItem(int medId, String medName, double price, int quantity) {
        this.medId = medId;
        this.medName = medName;
        this.price = price;
        this.quantity = quantity;
    }

    public int getMedId() {
        return medId;
    }

    public String getMedName() {
        return medName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotal() {
        return price * quantity;
    }
}

public class CartManager extends medical_store.Register_staff {
    static Scanner sc = new Scanner(System.in);
     static LinkedList<CartItem> cart = new LinkedList<>();

    public void addCart(Connection con) {
        try {
            System.out.print("Enter Medicine Name to add: ");
            String medName = sc.nextLine().trim();

            if (medName.isEmpty()) {
                System.out.println(" Invalid input, medicine name cannot be empty.");
                return;
            }

            PreparedStatement pst = con.prepareStatement("SELECT * FROM medicines WHERE med_name = ?");
            pst.setString(1, medName);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double price = rs.getDouble("med_price");
                int stock = rs.getInt("quantity");
                int medId = rs.getInt("med_id");

                System.out.println("Medicine: " + medName + " | Price: " + price + " | Stock: " + stock);
                System.out.print("Enter quantity: ");

                int qty;
                try {
                    qty = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException ex) {
                    System.out.println(" Invalid number entered.");
                    return;
                }

                if (qty <= 0 || qty > stock) {
                    System.out.println(" Invalid quantity.");
                    return;
                }

                boolean found = false;
                for (CartItem item : cart) {
                    if (item.getMedId() == medId) {
                        int newQty = item.getQuantity() + qty;
                        if (newQty > stock) {
                            System.out.println(" Not enough stock available (Current stock: " + stock + ").");
                            return;
                        }
                        item.setQuantity(newQty);
                        found = true;
                        System.out.println(medName + " added to cart!");
                    }
                }

                if (!found) {
                    cart.add(new CartItem(medId, medName, price, qty));
                    System.out.println(medName + " added to cart!");
                }

                System.out.println("Your Cart:");
                viewCart();
                System.out.println("--------------------------------");

            } else {
                System.out.println(" Medicine not found!");
            }
        } catch (SQLException e) {
            System.out.println("Error while adding to cart: " + e.getMessage());
        }
    }

    void editCart() {
        if (cart.isEmpty()) {
            System.out.println(" Cart is empty!");
            return;
        }

        System.out.print("Enter Medicine Name to edit: ");
        String medName = sc.nextLine();

        for (CartItem item : cart) {
            if (item.getMedName().equals(medName)) {
                int newQty = 0;
                try {
                    System.out.print("Enter new quantity: ");
                    newQty = sc.nextInt();
                } catch (Exception e) {
                    System.out.println("Enter Valid Input Please");
                }

                if (newQty == 0) {
                    cart.remove(item);
                }

                if (newQty < 0) {
                    System.out.println(" Quantity must be greater than 0.");
                    return;
                }

                item.setQuantity(newQty);
                System.out.println(" Quantity updated successfully!");
                return;
            }
        }

        System.out.println(" Medicine not found in cart!");
    }

    void viewCart() {
        if (cart.isEmpty()) {
            System.out.println(" Cart is empty!");
            return;
        }

        System.out.println("\n---------- Your Cart ----------");
        double total = 0;
        for (CartItem item : cart) {
            System.out.println("ID: " + item.getMedId() + " | " + item.getMedName() +
                    " | Qty: " + item.getQuantity() +
                    " | Price: " + item.getPrice() +
                    " | Subtotal: " + item.getTotal());
            total += item.getTotal();
        }
        System.out.println("--------------------------------");
        System.out.println("TOTAL = " + total);
    }

    public void checkout(Connection con, String custEmail) throws SQLException {
        PreparedStatement pst;
        ResultSet rs;

        pst = con.prepareStatement("SELECT customer_id, customer_name FROM customer WHERE customer_email_id=?");
        pst.setString(1, custEmail);
        rs = pst.executeQuery();

        int customerId = 0;
        String customerName = "";
        if (rs.next()) {
            customerId = rs.getInt("customer_id");
            customerName = rs.getString("customer_name");
        } else {
            System.out.println("Customer not found!");
            return;
        }

        pst = con.prepareStatement("SELECT IFNULL(MAX(bill_id),0)+1 AS nextId FROM bill");
        rs = pst.executeQuery();
        int billId = 1;
        if (rs.next()) {
            billId = rs.getInt("nextId");
        }

        System.out.println("Enter Payment Method (Cash/UPI/Card):");
        String paymentMethod = sc.next();

        double totalAmount = 0.0;
        StringBuilder purchasedItems = new StringBuilder();

        for (CartItem item : cart) {
            double itemTotal = item.getTotal();
            totalAmount += itemTotal;

            purchasedItems.append(item.getMedName())
                    .append(" x").append(item.getQuantity())
                    .append(" @").append(item.getPrice())
                    .append(" = ").append(itemTotal)
                    .append("\n");
        }

        java.sql.Timestamp currentTimestamp = new java.sql.Timestamp(System.currentTimeMillis());

        try {
            pst = con.prepareStatement(
                    "INSERT INTO bill (bill_id, customer_id, purchase_date, total_amount, payment_method, customer_email_id, purchased_items) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            pst.setInt(1, billId);
            pst.setInt(2, customerId);
            pst.setTimestamp(3, currentTimestamp);
            pst.setDouble(4, totalAmount);
            pst.setString(5, paymentMethod);
            pst.setString(6, custEmail);
            pst.setString(7, purchasedItems.toString());
            pst.executeUpdate();

            for (CartItem item : cart) {
                pst = con.prepareStatement(
                        "INSERT INTO sales_history (customer_id, med_id, quantity, total_price, sale_date, med_name) " +
                                "VALUES (?, ?, ?, ?, ?, ?)"
                );
                pst.setInt(1, customerId);
                pst.setInt(2, item.getMedId());
                pst.setInt(3, item.getQuantity());
                pst.setDouble(4, item.getTotal());
                pst.setTimestamp(5, currentTimestamp);
                pst.setString(6, item.getMedName());
                pst.executeUpdate();

                pst = con.prepareStatement(
                        "UPDATE medicines SET quantity = quantity - ? WHERE med_id = ?"
                );
                pst.setInt(1, item.getQuantity());
                pst.setInt(2, item.getMedId());
                pst.executeUpdate();
            }

            System.out.println("\n=====================================");
            System.out.println("          PHARMACY BILL");
            System.out.println("=====================================");
            System.out.println("Bill ID     : " + billId);
            System.out.println("Customer    : " + customerName + " (" + custEmail + ")");
            System.out.println("Date        : " + currentTimestamp);
            System.out.println("Payment Mode: " + paymentMethod);
            System.out.println("-------------------------------------");
            System.out.println("Items Purchased:");
            System.out.println(purchasedItems.toString());
            System.out.println("-------------------------------------");
            System.out.println("TOTAL AMOUNT: " + totalAmount);
            System.out.println("=====================================");
            System.out.println("   Thank You For Shopping With Us!");
            System.out.println("=====================================\n");

            cart.clear();

        } catch (SQLException e) {
            System.out.println("Error during checkout: " + e.getMessage());
        }
    }
}

