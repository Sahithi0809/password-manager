import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() throws Exception {

        String url = "jdbc:mysql://localhost:3306/password_manager?useSSL=false&allowPublicKeyRetrieval=true";
        String user = "javauser";
        String password = "1234";

        return DriverManager.getConnection(url, user, password);
    }
}