package id.ac.stis.pbo.projectakhirpbo;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class testConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/projectpbo";
        String user = "root";
        String password = "";

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connection Established!");
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Connection Failed! Check output console");
        }
    }
}
