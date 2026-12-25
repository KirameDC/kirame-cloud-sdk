// Android: call from a worker thread. Keep sessionId and csrfToken in
// Android Keystore-backed storage; never hardcode credentials.
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;

public final class KirameSync {
    private static final String ENDPOINT = "https://cloud.kirame.uz/api/external_import.php";
    public static String syncProducts(String sessionId, String csrfToken, int storeId) throws Exception {
        HttpURLConnection contractConnection = (HttpURLConnection) new URL(ENDPOINT + "?open=1").openConnection();
        contractConnection.setConnectTimeout(10000); contractConnection.setReadTimeout(15000);
        int contractStatus = contractConnection.getResponseCode();
        if (contractStatus < 200 || contractStatus >= 300) throw new IllegalStateException("Contract request failed: " + contractStatus);
        String contractText = new String(contractConnection.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        JSONObject contract = new JSONObject(contractText);
        if (!contract.getBoolean("inbound_online")) throw new IllegalStateException("Kirame inbound import is offline");

        JSONObject product = new JSONObject().put("external_id", "SKU-1001").put("name", "Wireless Mechanical Keyboard")
            .put("category", "Electronics").put("barcode", "4780001234567").put("sale_price", 450000)
            .put("currency", "UZS").put("quantity", 18).put("unit", "dona")
            .put("image", "https://cdn.example.com/keyboard.jpg");
        JSONObject payload = new JSONObject().put("action", "sync").put("api_version", contract.getString("version"))
            .put("store_id", storeId).put("marketplace_key", "custom_api").put("products", new JSONArray().put(product));
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        connection.setConnectTimeout(10000); connection.setReadTimeout(15000); connection.setRequestMethod("POST"); connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("X-CSRF-Token", csrfToken);
        connection.setRequestProperty("Cookie", "PHPSESSID=" + sessionId);
        connection.getOutputStream().write(payload.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        int status = connection.getResponseCode();
        java.io.InputStream stream = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
        String body = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        if (status < 200 || status >= 300) throw new IllegalStateException("Sync failed (" + status + "): " + body);
        return body;
    }
}
