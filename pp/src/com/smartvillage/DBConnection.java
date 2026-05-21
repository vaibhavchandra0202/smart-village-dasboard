package com.smartvillage;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static Connection con;

    public static Connection getConnection() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/village_management",
                    "root",
                    "root"
            );

            System.out.println("Database Connected");

        } catch (Exception e) {

            e.printStackTrace();
        }

        return con;
    }
}
