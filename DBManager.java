import java.sql.*;

public class DBManager {

    public static Connection getConnection() {

        Connection con = null;

        try {
            // Load Driver
            Class.forName("com.mysql.cj.jdbc.Driver"); //String url = "jdbc:mysql://localhost:3306/msd";

            // Database URL
            String url = "jdbc:mysql://localhost:3306/msd"; //String url = "jdbc:mysql://localhost:3306/msd";

            // DB Credentials
            String user = "root";
            String pass = "msd7781";

            // Create connection
            con = DriverManager.getConnection(url, user, pass);

        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
        }

        return con;
    }
}