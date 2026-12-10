package com.pluralsight.data;

import com.pluralsight.models.Product;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// A DAO (Data Access Object) keeps all the database code of one table in one class.
// All the SQL for the Products table lives here; the rest of the program calls
// these methods and never sees a line of SQL.
public class ProductDao {
    // The shared pool of connections. This class does not build its own.
    private final DataSource dataSource;

    // The pool is built once in Main and handed in through the constructor.
    // This is called constructor injection: one pool, however many DAOs use it.
    public ProductDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Read: executeQuery gives back a ResultSet.
    // Every method follows the same five stops: borrow a connection, prepare the
    // SQL, fill the ?, read the rows, and let try-with-resources give the
    // connection back.
    public List<Product> getUnderPrice(BigDecimal maxPrice) {
        List<Product> products = new ArrayList<>();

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
            System.out.println("getUnderPrice failed: " + e.getMessage());
        }

        return products;
    }

    // Write: executeUpdate gives back the number of rows changed, not a ResultSet.
    // Every value still goes through a ?.
    public void add(String name, BigDecimal price, int categoryId) {
        String sql = "INSERT INTO Products (ProductName, UnitPrice, CategoryID) VALUES (?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setBigDecimal(2, price);
            statement.setInt(3, categoryId);

            int rowsAffected = statement.executeUpdate();
            System.out.println("Added product. Rows affected: " + rowsAffected);

        } catch (SQLException e) {
            System.out.println("add failed: " + e.getMessage());
        }
    }

    public void updatePrice(int productId, BigDecimal newPrice) {
        String sql = "UPDATE Products SET UnitPrice = ? WHERE ProductID = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, newPrice);
            statement.setInt(2, productId);

            int rowsAffected = statement.executeUpdate();
            System.out.println("Updated. Rows affected: " + rowsAffected);

        } catch (SQLException e) {
            System.out.println("updatePrice failed: " + e.getMessage());
        }
    }

    public void delete(int productId) {
        String sql = "DELETE FROM Products WHERE ProductID = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);

            int rowsAffected = statement.executeUpdate();
            System.out.println("Deleted. Rows affected: " + rowsAffected);

        } catch (SQLException e) {
            System.out.println("delete failed: " + e.getMessage());
        }
    }
}
