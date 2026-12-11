package com.pluralsight.data;

import com.pluralsight.models.Supplier;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// All the database code for the Suppliers table lives in this class.
// The rest of the program calls its methods and never sees SQL.
public class SupplierDao {
    // The pool of connections. This class does not build it: Main builds it once
    // and hands it over through the constructor.
    private final DataSource dataSource;

    public SupplierDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Finds one supplier by its id.
    // Returns the supplier, or null when no supplier has that id.
    public Supplier getById(int supplierId) {
        // Only the four columns we need. The id is a ? placeholder, never glued into the text.
        String sql = "SELECT SupplierID, CompanyName, ContactName, Country FROM Suppliers WHERE SupplierID = ?";

        // Everything opened inside the parentheses is closed automatically when the
        // block ends, even if an error happens.
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Fill the first (and only) ? with the id. Placeholders are counted from 1.
            statement.setInt(1, supplierId);

            // The ? must be filled before the query runs, so the results get their own try.
            try (ResultSet results = statement.executeQuery()) {
                // An id belongs to one row at most, so an if is enough: no loop needed.
                // next() answers true when there is a row to read.
                if (results.next()) {
                    // Copy the columns of the row into a Supplier object.
                    // The getter matches the type of the column: int for the id, text for the rest.
                    return new Supplier(
                            results.getInt("SupplierID"),
                            results.getString("CompanyName"),
                            results.getString("ContactName"),
                            results.getString("Country"));
                }
            }
        } catch (SQLException e) {
            // The message says what went wrong: a wrong password, a misspelled column, MySQL not running.
            System.out.println("getById failed: " + e.getMessage());
        }

        // No row was found (or the query failed): there is no supplier to give back.
        return null;
    }
}
