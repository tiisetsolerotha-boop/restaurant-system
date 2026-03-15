package com.example.restaurant;

import java.sql.*;
import java.util.List;

public class DBHelper {

    private static final String URL  = "jdbc:mysql://localhost:3306/restaurant_db";
    private static final String USER = "root";
    private static final String PASS = "57505743";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);


    }

    public static int saveOrder(String customerName,
                                double subtotal,
                                double tax,
                                double total,
                                double cashPaid,
                                double change,
                                List<OrderItem> items) throws SQLException {

        String insertOrder =
                "INSERT INTO orders " +
                        "(customer_name, order_date, subtotal, tax, total, cash_paid, change_amount) " +
                        "VALUES (?, NOW(), ?, ?, ?, ?, ?)";

        String insertItem =
                "INSERT INTO order_items (order_id, item_name, item_type, price) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(
                    insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, customerName);
                ps.setDouble(2, subtotal);
                ps.setDouble(3, tax);
                ps.setDouble(4, total);
                ps.setDouble(5, cashPaid);
                ps.setDouble(6, change);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                orderId = rs.getInt(1);
            }


            try (PreparedStatement ps = conn.prepareStatement(insertItem)) {
                for (OrderItem item : items) {
                    ps.setInt(1, orderId);
                    ps.setString(2, item.name);
                    ps.setString(3, item.type);
                    ps.setDouble(4, item.price);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return orderId;
        }
    }


    public static class OrderItem {
        public final String name;
        public final String type;
        public final double price;

        public OrderItem(String name, String type, double price) {
            this.name  = name;
            this.type  = type;
            this.price = price;
        }
    }
}