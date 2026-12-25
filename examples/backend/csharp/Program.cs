// .NET 8 LTS backend example. Supply credentials through the server environment.
using System.Net;
using System.Net.Http.Json;
using System.Text.Json;

const string endpoint = "https://cloud.kirame.uz/api/external_import.php";
var sessionId = Environment.GetEnvironmentVariable("KIRAME_SESSION_ID") ?? throw new Exception("Missing KIRAME_SESSION_ID");
var csrfToken = Environment.GetEnvironmentVariable("KIRAME_CSRF_TOKEN") ?? throw new Exception("Missing KIRAME_CSRF_TOKEN");
if (!int.TryParse(Environment.GetEnvironmentVariable("KIRAME_STORE_ID"), out var storeId) || storeId <= 0)
    throw new Exception("KIRAME_STORE_ID must be a positive integer");
var cookies = new CookieContainer();
cookies.Add(new Uri(endpoint), new Cookie("PHPSESSID", sessionId, "/", "cloud.kirame.uz"));
using var handler = new HttpClientHandler { CookieContainer = cookies };
using var client = new HttpClient(handler) { Timeout = TimeSpan.FromSeconds(15) };

using var contractResponse = await client.GetAsync(endpoint + "?open=1");
var contractBody = await contractResponse.Content.ReadAsStringAsync();
if (!contractResponse.IsSuccessStatusCode) throw new Exception($"Contract request failed ({(int)contractResponse.StatusCode}): {contractBody}");
using var contract = JsonDocument.Parse(contractBody);
var root = contract.RootElement;
if (!root.GetProperty("inbound_online").GetBoolean()) throw new Exception("Kirame inbound import is offline");
var apiVersion = root.GetProperty("version").GetString() ?? throw new Exception("Contract has no API version");

var payload = new {
    action = "sync", api_version = apiVersion, store_id = storeId,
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
