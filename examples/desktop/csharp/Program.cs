using System.Net;
using System.Net.Http.Json;
using System.Text.Json;

const string endpoint = "https://cloud.kirame.uz/api/external_import.php";
var sessionId = Environment.GetEnvironmentVariable("KIRAME_SESSION_ID") ?? throw new Exception("Missing KIRAME_SESSION_ID");
var csrfToken = Environment.GetEnvironmentVariable("KIRAME_CSRF_TOKEN") ?? throw new Exception("Missing KIRAME_CSRF_TOKEN");
var storeId = int.Parse(Environment.GetEnvironmentVariable("KIRAME_STORE_ID") ?? throw new Exception("Missing KIRAME_STORE_ID"));
var cookies = new CookieContainer();
cookies.Add(new Uri(endpoint), new Cookie("PHPSESSID", sessionId, "/", "cloud.kirame.uz"));
using var client = new HttpClient(new HttpClientHandler { CookieContainer = cookies });

using var contractResponse = await client.GetAsync(endpoint + "?open=1");
contractResponse.EnsureSuccessStatusCode();
using var contract = JsonDocument.Parse(await contractResponse.Content.ReadAsStringAsync());
var root = contract.RootElement;
if (!root.GetProperty("inbound_online").GetBoolean()) throw new Exception("Kirame inbound import is offline");

var payload = new {
    action = "sync", api_version = root.GetProperty("version").GetString(), store_id = storeId,
    marketplace_key = "custom_api", products = new[] { new {
        external_id = "SKU-1001", name = "Wireless Mechanical Keyboard", category = "Electronics",
        barcode = "4780001234567", sale_price = 450000, currency = "UZS", quantity = 18,
        unit = "dona", image = "https://cdn.example.com/keyboard.jpg"
    }}
};
using var request = new HttpRequestMessage(HttpMethod.Post, endpoint) { Content = JsonContent.Create(payload) };
request.Headers.Add("X-CSRF-Token", csrfToken);
using var response = await client.SendAsync(request);
var body = await response.Content.ReadAsStringAsync();
if (!response.IsSuccessStatusCode) throw new Exception($"Sync failed ({(int)response.StatusCode}): {body}");
Console.WriteLine(body);
