// Kotlin 1.9+ / Android API 26+. Run on a background dispatcher/thread and use secure credential storage.
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val endpoint = "https://cloud.kirame.uz/api/external_import.php"

fun syncProducts(sessionId: String, csrfToken: String, storeId: Int): String {
    require(sessionId.isNotBlank() && csrfToken.isNotBlank()) { "An authorized session and CSRF token are required" }
    require(storeId > 0) { "storeId must be positive" }
    val contractConnection = URL("$endpoint?open=1").openConnection() as HttpURLConnection
    contractConnection.requestMethod = "GET"
    contractConnection.connectTimeout = 10000
    contractConnection.readTimeout = 15000
    val contractStatus = contractConnection.responseCode
    val contractStream = if (contractStatus in 200..299) contractConnection.inputStream else contractConnection.errorStream
    val contractText = contractStream.bufferedReader().use { it.readText() }
    contractConnection.disconnect()
    if (contractStatus !in 200..299) error("Contract request failed ($contractStatus): $contractText")
    val contract = JSONObject(contractText)
    check(contract.getBoolean("inbound_online")) { "Kirame inbound import is offline" }
    val version = contract.optString("version")
    check(version.isNotBlank()) { "Contract response did not include an API version" }
    val product = JSONObject().apply {
        put("external_id", "SKU-1001"); put("name", "Wireless Mechanical Keyboard")
        put("category", "Electronics"); put("barcode", "4780001234567")
        put("sale_price", 450000); put("currency", "UZS"); put("quantity", 18)
        put("unit", "dona"); put("image", "https://cdn.example.com/keyboard.jpg")
    }
    val payload = JSONObject().apply {
        put("action", "sync"); put("api_version", version); put("store_id", storeId)
        put("marketplace_key", "custom_api"); put("products", org.json.JSONArray().put(product))
    }
    val connection = URL(endpoint).openConnection() as HttpURLConnection
    connection.connectTimeout = 10000; connection.readTimeout = 15000; connection.requestMethod = "POST"; connection.doOutput = true
    connection.setRequestProperty("Content-Type", "application/json")
    connection.setRequestProperty("X-CSRF-Token", csrfToken)
    connection.setRequestProperty("Cookie", "PHPSESSID=$sessionId")
    connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
    val status = connection.responseCode
    val stream = if (status in 200..299) connection.inputStream else connection.errorStream
    val body = stream.bufferedReader().use { it.readText() }
    connection.disconnect()
    if (status !in 200..299) error("Sync failed ($status): $body")
    return body
}
