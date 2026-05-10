import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.sql.*;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Main {

    public static void main(String[] args) throws Exception {

        HttpServer server =
                HttpServer.create(
                        new InetSocketAddress(8081), 0);

        server.createContext("/login",
                new LoginHandler());

        server.createContext("/register",
                new RegisterHandler());

        server.createContext("/save",
                new SaveHandler());

        server.createContext("/get",
                new GetHandler());

        server.createContext("/delete",
                new DeleteHandler());

        server.createContext("/update",
                new UpdateHandler());

        server.setExecutor(null);

        server.start();

        System.out.println(
                "Server started at http://localhost:8081");
    }
}

/* ---------------- REGISTER ---------------- */

class RegisterHandler implements HttpHandler {

    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            Utils.sendResponse(exchange, "", 204);
            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            Utils.sendResponse(exchange,
                    "Only POST allowed", 405);

            return;
        }

        String body =
                Utils.readRequestBody(exchange);

        String username = "";
        String password = "";

        for (String pair : body.split("&")) {

            String[] kv = pair.split("=");

            if (kv[0].equals("username")) {
                username = kv[1];
            }

            if (kv[0].equals("password")) {
                password = kv[1];
            }
        }

        try {

            Connection con =
                    DBConnection.getConnection();

            String query =
                    "INSERT INTO users(username, password) VALUES (?, ?)";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setString(1, username);
            ps.setString(2, password);

            ps.executeUpdate();

            con.close();

            Utils.sendResponse(exchange,
                    "User registered successfully",
                    200);

        } catch (Exception e) {

            e.printStackTrace();

            Utils.sendResponse(exchange,
                    "Error registering user",
                    500);
        }
    }
}

/* ---------------- LOGIN ---------------- */

class LoginHandler implements HttpHandler {

    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            Utils.sendResponse(exchange, "", 204);
            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            Utils.sendResponse(exchange,
                    "Only POST allowed", 405);

            return;
        }

        String body =
                Utils.readRequestBody(exchange);

        String username = "";
        String password = "";

        for (String pair : body.split("&")) {

            String[] kv = pair.split("=");

            if (kv[0].equals("username")) {
                username = kv[1];
            }

            if (kv[0].equals("password")) {
                password = kv[1];
            }
        }

        try {

            Connection con =
                    DBConnection.getConnection();

            String query =
                    "SELECT * FROM users WHERE username=? AND password=?";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs =
                    ps.executeQuery();

            if (rs.next()) {

                Utils.sendResponse(exchange,
                        "Login SUCCESS",
                        200);

            } else {

                Utils.sendResponse(exchange,
                        "Invalid credentials",
                        401);
            }

            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            Utils.sendResponse(exchange,
                    "Error during login",
                    500);
        }
    }
}

/* ---------------- SAVE PASSWORD ---------------- */

class SaveHandler implements HttpHandler {

    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            Utils.sendResponse(exchange, "", 204);
            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            Utils.sendResponse(exchange,
                    "Only POST allowed", 405);

            return;
        }

        String body =
                Utils.readRequestBody(exchange);

        try {

            Connection con =
                    DBConnection.getConnection();

            String website =
                    body.split("\"website\":\"")[1]
                            .split("\"")[0];

            String username =
                    body.split("\"username\":\"")[1]
                            .split("\"")[0];

            String password =
                    body.split("\"password\":\"")[1]
                            .split("\"")[0];

            String owner =
                    body.split("\"owner\":\"")[1]
                            .split("\"")[0];

            // AES ENCRYPTION
            String encryptedPassword =
                    Utils.encrypt(password);

            String query =
                    "INSERT INTO passwords(website, username, password, owner) VALUES (?, ?, ?, ?)";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setString(1, website);
            ps.setString(2, username);
            ps.setString(3, encryptedPassword);
            ps.setString(4, owner);

            ps.executeUpdate();

            con.close();

            Utils.sendResponse(exchange,
                    "Password saved!",
                    200);

        } catch (Exception e) {

            e.printStackTrace();

            Utils.sendResponse(exchange,
                    "Error saving password",
                    500);
        }
    }
}

/* ---------------- GET PASSWORDS ---------------- */

class GetHandler implements HttpHandler {

    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            Utils.sendResponse(exchange, "", 204);
            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            Utils.sendResponse(exchange,
                    "Only GET allowed", 405);

            return;
        }

        String owner = "";

        try {

            String queryStr =
                    exchange.getRequestURI().getQuery();

            if (queryStr != null) {

                for (String param : queryStr.split("&")) {

                    String[] kv = param.split("=");

                    if (kv.length == 2 &&
                            kv[0].equals("owner")) {

                        owner = kv[1];
                    }
                }
            }

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "SELECT * FROM passwords WHERE owner=?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, owner);

            ResultSet rs =
                    ps.executeQuery();

            StringBuilder response =
                    new StringBuilder("[");

            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    response.append(",");
                }

                response.append("{")
                        .append("\"id\":\"")
                        .append(rs.getInt("id"))
                        .append("\",")

                        .append("\"website\":\"")
                        .append(rs.getString("website"))
                        .append("\",")

                        .append("\"username\":\"")
                        .append(rs.getString("username"))
                        .append("\",")

                        // AES DECRYPTION
                        .append("\"password\":\"")
                        .append(
                                Utils.decrypt(
                                        rs.getString("password")
                                )
                        )
                        .append("\"")

                        .append("}");

                first = false;
            }

            response.append("]");

            con.close();

            exchange.getResponseHeaders()
                    .add("Content-Type",
                            "application/json");

            Utils.sendResponse(exchange,
                    response.toString(),
                    200);

        } catch (Exception e) {

            e.printStackTrace();

            Utils.sendResponse(exchange,
                    "Error fetching passwords",
                    500);
        }
    }
}

/* ---------------- DELETE PASSWORD ---------------- */

class DeleteHandler implements HttpHandler {

    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            Utils.sendResponse(exchange, "", 204);
            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("DELETE")) {

            Utils.sendResponse(exchange,
                    "Only DELETE allowed", 405);

            return;
        }

        try {

            String query =
                    exchange.getRequestURI().getQuery();

            int id =
                    Integer.parseInt(
                            query.split("=")[1]);

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "DELETE FROM passwords WHERE id=?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setInt(1, id);

            ps.executeUpdate();

            con.close();

            Utils.sendResponse(exchange,
                    "Password deleted!",
                    200);

        } catch (Exception e) {

            e.printStackTrace();

            Utils.sendResponse(exchange,
                    "Error deleting password",
                    500);
        }
    }
}

/* ---------------- UPDATE PASSWORD ---------------- */

class UpdateHandler implements HttpHandler {

    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            Utils.sendResponse(exchange, "", 204);
            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("PUT")) {

            Utils.sendResponse(exchange,
                    "Only PUT allowed", 405);

            return;
        }

        String body =
                Utils.readRequestBody(exchange);

        try {

            Connection con =
                    DBConnection.getConnection();

            int id =
                    Integer.parseInt(
                            body.split("\"id\":")[1]
                                    .split(",")[0]);

            String website =
                    body.split("\"website\":\"")[1]
                            .split("\"")[0];

            String username =
                    body.split("\"username\":\"")[1]
                            .split("\"")[0];

            String password =
                    body.split("\"password\":\"")[1]
                            .split("\"")[0];

            // AES ENCRYPTION
            String encryptedPassword =
                    Utils.encrypt(password);

            String sql =
                    "UPDATE passwords SET website=?, username=?, password=? WHERE id=?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, website);
            ps.setString(2, username);
            ps.setString(3, encryptedPassword);
            ps.setInt(4, id);

            ps.executeUpdate();

            con.close();

            Utils.sendResponse(exchange,
                    "Password updated!",
                                       200);

        } catch (Exception e) {

            e.printStackTrace();

            Utils.sendResponse(exchange,
                    "Error updating password",
                    500);
        }
    }
}

/* ---------------- UTILS ---------------- */

class Utils {

    // EXACTLY 16 CHARACTERS
    private static final String SECRET_KEY =
            "MySuperSecret123";

    public static String readRequestBody(
            HttpExchange exchange)
            throws IOException {

        BufferedReader br =
                new BufferedReader(
                        new InputStreamReader(
                                exchange.getRequestBody()));

        StringBuilder body =
                new StringBuilder();

        String line;

        while ((line = br.readLine()) != null) {

            body.append(line);
        }

        return body.toString();
    }

    /* ---------------- AES ENCRYPT ---------------- */

    public static String encrypt(String text) {

        try {

            SecretKeySpec secretKey =
                    new SecretKeySpec(
                            SECRET_KEY.getBytes(),
                            "AES"
                    );

            Cipher cipher =
                    Cipher.getInstance("AES");

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey
            );

            byte[] encryptedBytes =
                    cipher.doFinal(text.getBytes());

            return Base64.getEncoder()
                    .encodeToString(encryptedBytes);

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    /* ---------------- AES DECRYPT ---------------- */

    public static String decrypt(String text) {

        try {

            SecretKeySpec secretKey =
                    new SecretKeySpec(
                            SECRET_KEY.getBytes(),
                            "AES"
                    );

            Cipher cipher =
                    Cipher.getInstance("AES");

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey
            );

            byte[] decryptedBytes =
                    cipher.doFinal(
                            Base64.getDecoder()
                                    .decode(text)
                    );

            return new String(decryptedBytes);

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    public static void sendResponse(
            HttpExchange exchange,
            String response,
            int status)
            throws IOException {

        exchange.getResponseHeaders()
                .add("Access-Control-Allow-Origin",
                        "*");

        exchange.getResponseHeaders()
                .add("Access-Control-Allow-Methods",
                        "GET, POST, PUT, DELETE, OPTIONS");

        exchange.getResponseHeaders()
                .add("Access-Control-Allow-Headers",
                        "Content-Type");

        byte[] bytes =
                response.getBytes();

        exchange.sendResponseHeaders(
                status,
                bytes.length
        );

        OutputStream os =
                exchange.getResponseBody();

        os.write(bytes);

        os.close();
    }
}