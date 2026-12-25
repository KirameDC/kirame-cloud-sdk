<?php
// PHP 8.2+ with cURL. Configure credentials in a trusted environment.
$endpoint = 'https://cloud.kirame.uz/api/external_import.php';
$sessionId = getenv('KIRAME_SESSION_ID');
$csrfToken = getenv('KIRAME_CSRF_TOKEN');
$storeId = filter_var(getenv('KIRAME_STORE_ID'), FILTER_VALIDATE_INT);
if (!$sessionId || !$csrfToken || $storeId === false || $storeId <= 0) {
    throw new RuntimeException('Set valid KIRAME_SESSION_ID, KIRAME_CSRF_TOKEN, and positive KIRAME_STORE_ID values.');
}

function requestJson(string $url, ?array $payload = null, ?string $sessionId = null, ?string $csrfToken = null): array {
    $ch = curl_init($url);
    if ($ch === false) throw new RuntimeException('Could not initialize cURL.');
    $headers = ['Accept: application/json'];
    $options = [CURLOPT_RETURNTRANSFER => true, CURLOPT_HTTPHEADER => $headers, CURLOPT_TIMEOUT => 15, CURLOPT_CONNECTTIMEOUT => 10];
    if ($payload !== null) {
        $headers[] = 'Content-Type: application/json';
        $headers[] = 'X-CSRF-Token: ' . $csrfToken;
        $headers[] = 'Cookie: PHPSESSID=' . $sessionId;
        $options[CURLOPT_HTTPHEADER] = $headers;
        $options[CURLOPT_POST] = true;
        $options[CURLOPT_POSTFIELDS] = json_encode($payload, JSON_THROW_ON_ERROR);
    }
    curl_setopt_array($ch, $options);
    try {
        $body = curl_exec($ch);
        if ($body === false) throw new RuntimeException(curl_error($ch));
        $status = curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
        if ($status < 200 || $status >= 300) throw new RuntimeException("Request failed ($status): $body");
        return json_decode($body, true, 512, JSON_THROW_ON_ERROR);
    } finally {
        curl_close($ch);
    }
}

$contract = requestJson($endpoint . '?open=1');
if (empty($contract['inbound_online'])) throw new RuntimeException('Kirame inbound import is offline.');
if (empty($contract['version'])) throw new RuntimeException('Contract response did not include an API version.');
$payload = [
    'action' => 'sync', 'api_version' => $contract['version'], 'store_id' => $storeId,
    'marketplace_key' => 'custom_api',
    'products' => [[
        'external_id' => 'SKU-1001', 'name' => 'Wireless Mechanical Keyboard',
        'category' => 'Electronics', 'barcode' => '4780001234567', 'sale_price' => 450000,
        'currency' => 'UZS', 'quantity' => 18, 'unit' => 'dona',
        'image' => 'https://cdn.example.com/keyboard.jpg',
    ]],
];
print_r(requestJson($endpoint, $payload, $sessionId, $csrfToken));
