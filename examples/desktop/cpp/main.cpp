// Build with a system libcurl installation; set KIRAME_API_VERSION to the version
// returned by GET /api/external_import.php?open=1.
#include <curl/curl.h>
#include <cstdlib>
#include <iostream>
#include <stdexcept>
#include <string>

static size_t appendResponse(char* data, size_t size, size_t count, void* output) {
    static_cast<std::string*>(output)->append(data, size * count);
    return size * count;
}
static std::string env(const char* key) {
    const char* value = std::getenv(key);
    if (!value || !*value) throw std::runtime_error(std::string("Missing ") + key);
    return value;
}
int main() {
    const auto session = env("KIRAME_SESSION_ID"), csrf = env("KIRAME_CSRF_TOKEN");
    const auto version = env("KIRAME_API_VERSION");
    const auto storeId = std::to_string(std::stoll(env("KIRAME_STORE_ID")));
    std::string body = R"({"action":"sync","api_version":"VERSION","store_id":STORE,"marketplace_key":"custom_api","products":[{"external_id":"SKU-1001","name":"Wireless Mechanical Keyboard","category":"Electronics","barcode":"4780001234567","sale_price":450000,"currency":"UZS","quantity":18,"unit":"dona","image":"https://cdn.example.com/keyboard.jpg"}]})";
    body.replace(body.find("VERSION"), 7, version);
    body.replace(body.find("STORE"), 5, storeId);
    curl_global_init(CURL_GLOBAL_DEFAULT);
    CURL* curl = curl_easy_init();
    if (!curl) throw std::runtime_error("curl initialization failed");
    curl_slist* headers = nullptr;
    headers = curl_slist_append(headers, "Content-Type: application/json");
    headers = curl_slist_append(headers, ("X-CSRF-Token: " + csrf).c_str());
    headers = curl_slist_append(headers, ("Cookie: PHPSESSID=" + session).c_str());
    std::string responseBody;
    curl_easy_setopt(curl, CURLOPT_URL, "https://cloud.kirame.uz/api/external_import.php");
    curl_easy_setopt(curl, CURLOPT_HTTPHEADER, headers);
    curl_easy_setopt(curl, CURLOPT_POSTFIELDS, body.c_str());
    curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, appendResponse);
    curl_easy_setopt(curl, CURLOPT_WRITEDATA, &responseBody);
    curl_easy_setopt(curl, CURLOPT_TIMEOUT, 15L);
    const auto result = curl_easy_perform(curl);
    long status = 0;
    curl_easy_getinfo(curl, CURLINFO_RESPONSE_CODE, &status);
    curl_slist_free_all(headers);
    curl_easy_cleanup(curl);
    curl_global_cleanup();
    if (result != CURLE_OK || status < 200 || status >= 300) throw std::runtime_error(responseBody);
    std::cout << responseBody << '\n';
}
