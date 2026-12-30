
package com.givetrack.util;

import java.sql.Connection;
import java.sql.SQLException;

public class TestDB {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("     GiveTrack Database Test");
        System.out.println("================================");

        try (Connection connection = DBConnection.getConnection()) {

            if (connection != null && !connection.isClosed()) {

                System.out.println("SUCCESS!");
                System.out.println("Database connected successfully.");
                System.out.println("Database: givetrack_db");
                System.out.println("Connection: " + connection.getCatalog());

            }

        } catch (SQLException e) {

            System.out.println("FAILED!");
            System.out.println("Unable to connect to MySQL.");
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();

        } catch (Exception e) {

            System.out.println("Unexpected error occurred.");
            e.printStackTrace();

        }

        System.out.println("================================");
    }
}
