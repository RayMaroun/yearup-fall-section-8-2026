package com.pluralsight;

import com.pluralsight.data.ProductDao;
import com.pluralsight.models.Product;
import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * Demo 01 - JDBC with Northwind
 *
 * One small program, built in steps, that talks to the Northwind database
 * from Java. Every database call takes the same five stops:
 *
 *   DataSource         a pool of connections, opened ahead of time
 *   Connection         one connection borrowed from the pool
 *   PreparedStatement  the SQL to run, with ? where a value goes
 *   ResultSet          the rows that come back, read one at a time
 *   close              the connection goes back to the pool
 *
 * The program was built in this order. The earlier versions are still in
 * this file, switched off inside comment blocks, so you can read how the
 * code grew:
 *
 *   1. Connect, the long way: try, catch, finally, close by hand.
 *   2. Connect with try-with-resources: Java closes the connection.
 *   3. A real query: every product, read row by row.
 *   4. The query in its own method, with the user's price glued into the
 *      SQL. This is the wrong way: typing 0 OR 1=1 returns every product.
 *   5. The fix: a ? placeholder, filled with setBigDecimal.
 *   6. Each row becomes a Product object; the method returns a list.
 *   7. The database code moves into ProductDao. Main keeps no SQL.
 *   8. Writing: add, updatePrice and delete in the DAO.
 *
 * The version that runs is step 7: it asks for a price and lists the
 * products under it. The three writing blocks of step 8 are switched off;
 * switch them on one at a time.
 *
 * Before you run it: MySQL must be running with the northwind database,
 * and PASSWORD below must be your own MySQL password.
 *
 * To run an earlier version, switch its block back on and switch the
 * later ones off.
 */
public class Main {

    // Where the database is, and who we log in as.
    // jdbc:mysql = the kind of database, localhost:3306 = this computer and the
    // port MySQL listens on, northwind = the database to use.
    private static final String URL = "jdbc:mysql://localhost:3306/northwind";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "yearup26";

    public static void main(String[] args) {
        // The pool is built ONCE, here, and shared by everything that needs the database.
        DataSource dataSource = createDataSource();
        Scanner scanner = new Scanner(System.in);

        // Step 1. Connect, the long way with finally.
        // A connection must always be closed, or it never goes back to the pool.
        // Before try-with-resources, that meant a finally block and a second try.
        /*
        Connection connection = null;

        try {
            connection = dataSource.getConnection();
            System.out.println("Connected to the database!");
        } catch (SQLException e) {
            System.out.println("Could not connect: " + e.getMessage());
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    System.out.println("Error closing: " + e.getMessage());
                }
            }
        }
        */

        // Step 2. try-with-resources.
        // Whatever is opened inside the parentheses is closed automatically when
        // the block ends, even when an exception is thrown. Same result, far less code.
        /*
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("Connected to the database!");
        } catch (SQLException e) {
            System.out.println("Could not connect: " + e.getMessage());
        }
        */

        // Step 3. A real query, rows read one at a time.
        // next() moves to the following row and answers false when there are none left.
        // On a row, each column is read by its name, with the getter that matches
        // its type: getString for text, getBigDecimal for money.
        /*
        String sql = "SELECT ProductID, ProductName, UnitPrice FROM Products";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                String name = results.getString("ProductName");
                BigDecimal price = results.getBigDecimal("UnitPrice");
                System.out.println(name + " - $" + price);
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        }
        */

        // Steps 4 and 5. The query moved into its own method (see searchProducts below).
        // searchProducts(scanner, dataSource);

        // Step 6. The method returns a list of Product objects, and main prints them.
        /*
        List<Product> found = searchProducts(scanner, dataSource);

        for (Product product : found) {
            System.out.println(product.getName() + " - $" + product.getPrice());
        }
        */

        // Step 7. The DAO gets the pool through its constructor.
        // From here on, main only asks and prints: it has no SQL left.
        ProductDao productDao = new ProductDao(dataSource);

        System.out.println("Show products under what price?");
        BigDecimal maxPrice = scanner.nextBigDecimal();
        scanner.nextLine();   // clear the leftover newline

        List<Product> found = productDao.getUnderPrice(maxPrice);

        for (Product product : found) {
            System.out.println(product.getName() + " - $" + product.getPrice());
        }

        System.out.println("==============================================================");

        // Step 8. Writing. Each block below changes the Products table: switch ONE
        // block on, run, and look at the table in Workbench. A new product gets the
        // next free id (78 on a fresh Northwind); use the id you see in your own table
        // for the update and the delete.

        // Add a product.
        /*
        System.out.println("Enter the name of the product: ");
        String name = scanner.nextLine();

        System.out.println("Enter the price of the product: ");
        BigDecimal price = scanner.nextBigDecimal();

        System.out.println("Enter the category id of the product: ");
        int categoryId = scanner.nextInt();

        productDao.add(name, price, categoryId);
        */

        // Change the price of a product.
        /*
        System.out.println("Enter the product id of the product you want to update: ");
        int productId = scanner.nextInt();

        System.out.println("Enter the new price of the product you want to update: ");
        BigDecimal newPrice = scanner.nextBigDecimal();

        productDao.updatePrice(productId, newPrice);
        */

        // Delete a product. Delete only a product you added yourself: a product that
        // appears in an order cannot be deleted, and the DAO prints why.
        /*
        System.out.println("Enter the product id of the product you want to delete: ");
        int productId = scanner.nextInt();

        productDao.delete(productId);
        */
    }

    // The pool: built once, shared by everything that talks to the database.
    // Opening a connection is slow, so the pool keeps a few open and lends them out.
    private static DataSource createDataSource() {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl(URL);
        dataSource.setUsername(USERNAME);
        dataSource.setPassword(PASSWORD);
        return dataSource;
    }

    // Step 4. The tempting wrong way: the user's text is glued onto the SQL.
    // Type 10 and it works. Type 0 OR 1=1 and the SQL becomes
    //   ... WHERE UnitPrice < 0 OR 1=1
    // 1=1 is always true, so every product comes back: the user's text was run as SQL.
    // This is SQL injection. Never build SQL this way.
    /*
    public static void searchProducts(Scanner scanner, DataSource dataSource) {
        System.out.print("Show products under what price? ");
        String input = scanner.nextLine();

        String sql = "SELECT ProductID, ProductName, UnitPrice FROM Products WHERE UnitPrice < " + input;
        System.out.println(sql);

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                String name = results.getString("ProductName");
                BigDecimal price = results.getBigDecimal("UnitPrice");
                System.out.println(name + " - $" + price);
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        }
    }
    */

    // Step 5. The fix: a ? placeholder, filled in separately.
    // The SQL is fixed, and the value travels beside it. Whatever goes through a ?
    // is only ever a value, never SQL. Placeholders are counted from 1.
    // The ? must be filled before the query runs, so the results get their own try.
    /*
    public static void searchProducts(Scanner scanner, DataSource dataSource) {
        System.out.print("Show products under what price? ");
        // String input = scanner.nextLine();
        BigDecimal maxPrice = scanner.nextBigDecimal();

        String sql = "SELECT ProductID, ProductName, UnitPrice FROM Products WHERE UnitPrice < ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, maxPrice);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    String name = results.getString("ProductName");
                    BigDecimal price = results.getBigDecimal("UnitPrice");
                    System.out.println(name + " - $" + price);
                }
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        }
    }
    */

    // Step 6. One row, one Product: the method returns a list.
    // Copying the columns of a row into an object is called mapping.
    /*
    public static List<Product> searchProducts(Scanner scanner, DataSource dataSource) {
        List<Product> products = new ArrayList<>();

        System.out.print("Show products under what price? ");
        // String input = scanner.nextLine();
        BigDecimal maxPrice = scanner.nextBigDecimal();

        String sql = "SELECT ProductID, ProductName, UnitPrice FROM Products WHERE UnitPrice < ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, maxPrice);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    products.add(new Product(
                            results.getInt("ProductID"),
                            results.getString("ProductName"),
                            results.getBigDecimal("UnitPrice")));
                }
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        }

        return products;
    }
    */
}
