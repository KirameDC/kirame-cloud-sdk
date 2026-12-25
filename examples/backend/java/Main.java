// JDK 17 LTS+ server-side example; uses only the Java standard library.
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    static final String ENDPOINT = "https://cloud.kirame.uz/api/external_import.php";
    static String requireEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalStateException("Missing " + key);
        return value;
    }
    public static void main(String[] args) throws Exception {
        String session = requireEnv("KIRAME_SESSION_ID");
        String csrf = requireEnv("KIRAME_CSRF_TOKEN");
        int storeId = Integer.parseInt(requireEnv("KIRAME_STORE_ID"));
        if (storeId <= 0) throw new IllegalArgumentException("KIRAME_STORE_ID must be positive");
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpRequest contractRequest = HttpRequest.newBuilder(URI.create(ENDPOINT + "?open=1"))
            .timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> contractResponse = client.send(contractRequest, HttpResponse.BodyHandlers.ofString());
        if (contractResponse.statusCode() / 100 != 2) throw new IllegalStateException("Contract request failed: " + contractResponse.body());
        Matcher versionMatch = Pattern.compile("\\\"version\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(contractResponse.body());
        if (!versionMatch.find()) throw new IllegalStateException("Contract did not contain version");
        if (Pattern.compile("\\\"inbound_online\\\"\\s*:\\s*false").matcher(contractResponse.body()).find())
            throw new IllegalStateException("Kirame inbound import is offline");
        String payload = """
            {"action":"sync","api_version":"%s","store_id":%d,"marketplace_key":"custom_api","products":[{"external_id":"SKU-1001","name":"Wireless Mechanical Keyboard","category":"Electronics","barcode":"4780001234567","sale_price":450000,"currency":"UZS","quantity":18,"unit":"dona","image":"https://cdn.example.com/keyboard.jpg"}]}
            """.formatted(versionMatch.group(1), storeId);
        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT)).timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/json").header("X-CSRF-Token", csrf)
            .header("Cookie", "PHPSESSID=" + session)
            .POST(HttpRequest.BodyPublishers.ofString(payload)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) throw new IllegalStateException("Sync failed: " + response.body());
        System.out.println(response.body());
    }
}
