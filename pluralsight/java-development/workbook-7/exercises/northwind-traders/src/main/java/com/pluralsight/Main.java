package com.pluralsight;

import com.pluralsight.data.SupplierDao;
import com.pluralsight.models.Supplier;
import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.util.Scanner;

public class Main {
    // Where the database is, and who we log in as.
    // jdbc:mysql = the kind of database, localhost:3306 = this computer and MySQL's port,
    // northwind = the database to use.
    private static final String URL = "jdbc:mysql://localhost:3306/northwind";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "yearup26";

    public static void main(String[] args) {
        // The pool of connections is built once and handed to the DAO.
        DataSource dataSource = createDataSource();
        SupplierDao supplierDao = new SupplierDao(dataSource);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a supplier id: ");
        int supplierId = scanner.nextInt();

        // Main does not know any SQL: it asks the DAO for the supplier.
        Supplier supplier = supplierDao.getById(supplierId);

        // The DAO gives back null when no supplier has that id.
        if (supplier == null) {
            System.out.println("No supplier with that id.");
        } else {
            System.out.println("Id:      " + supplier.getId());
            System.out.println("Company: " + supplier.getCompanyName());
            System.out.println("Contact: " + supplier.getContactName());
            System.out.println("Country: " + supplier.getCountry());
        }
    }

    // Builds the pool of connections with the address, the user and the password.
    private static DataSource createDataSource() {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl(URL);
        dataSource.setUsername(USERNAME);
        dataSource.setPassword(PASSWORD);
        return dataSource;
    }
}
