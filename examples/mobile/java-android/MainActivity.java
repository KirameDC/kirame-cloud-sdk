// JDK 17 toolchain / Android API 26+. Call from a worker thread; store credentials securely.
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class MainActivity {
    private static final String ENDPOINT = "https://cloud.kirame.uz/api/external_import.php";
    private static String readAll(InputStream input) throws Exception {
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = stream.read(buffer)) != -1) output.write(buffer, 0, count);
            return output.toString("UTF-8");
        }
    }
    public static String syncProducts(String sessionId, String csrfToken, int storeId) throws Exception {
        if (sessionId == null || sessionId.trim().isEmpty() || csrfToken == null || csrfToken.trim().isEmpty() || storeId <= 0)
            throw new IllegalArgumentException("Valid session, CSRF token, and positive store ID are required");
        HttpURLConnection contractConnection = (HttpURLConnection) new URL(ENDPOINT + "?open=1").openConnection();
        contractConnection.setConnectTimeout(10000); contractConnection.setReadTimeout(15000);
        int contractStatus = contractConnection.getResponseCode();
        InputStream contractStream = contractStatus >= 200 && contractStatus < 300 ? contractConnection.getInputStream() : contractConnection.getErrorStream();
        String contractText = readAll(contractStream);
        contractConnection.disconnect();
        if (contractStatus < 200 || contractStatus >= 300) throw new IllegalStateException("Contract request failed: " + contractText);
        JSONObject contract = new JSONObject(contractText);
        if (!contract.getBoolean("inbound_online")) throw new IllegalStateException("Kirame inbound import is offline");
        String version = contract.optString("version");
        if (version.trim().isEmpty()) throw new IllegalStateException("Contract did not include an API version");

        JSONObject product = new JSONObject().put("external_id", "SKU-1001").put("name", "Wireless Mechanical Keyboard")
            .put("category", "Electronics").put("barcode", "4780001234567").put("sale_price", 450000)
            .put("currency", "UZS").put("quantity", 18).put("unit", "dona")
            .put("image", "https://cdn.example.com/keyboard.jpg");
        JSONObject payload = new JSONObject().put("action", "sync").put("api_version", version)
            .put("store_id", storeId).put("marketplace_key", "custom_api").put("products", new JSONArray().put(product));
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        connection.setConnectTimeout(10000); connection.setReadTimeout(15000); connection.setRequestMethod("POST"); connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("X-CSRF-Token", csrfToken);
        connection.setRequestProperty("Cookie", "PHPSESSID=" + sessionId);
        connection.getOutputStream().write(payload.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        int status = connection.getResponseCode();
        InputStream stream = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
        String body = readAll(stream);
        connection.disconnect();
        if (status < 200 || status >= 300) throw new IllegalStateException("Sync failed (" + status + "): " + body);
        return body;
    }
}
