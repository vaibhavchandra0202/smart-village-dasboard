package com.smartvillage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private static final String URL =
        "jdbc:mysql://localhost:3306/smart_village";

    private static final String USER =
        "root";

    private static final String PASSWORD =
        "root123";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            URL,
            USER,
            PASSWORD
        );

    }

    public static void init() {

        try {

            Connection con =
                getConnection();

            System.out.println(
                "Database Connected Successfully"
            );

            con.close();

        }

        catch(Exception e) {

            e.printStackTrace();

        }

    }

}