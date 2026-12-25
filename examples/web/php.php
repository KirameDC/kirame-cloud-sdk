<?php
$endpoint = 'https://cloud.kirame.uz/api/external_import.php';
$sessionId = getenv('KIRAME_SESSION_ID');
$csrfToken = getenv('KIRAME_CSRF_TOKEN');
$storeId = (int) getenv('KIRAME_STORE_ID');
if (!$sessionId || !$csrfToken || !$storeId) {
    throw new RuntimeException('Set KIRAME_SESSION_ID, KIRAME_CSRF_TOKEN, and KIRAME_STORE_ID.');
}

function requestJson(string $url, ?array $payload = null, ?string $sessionId = null, ?string $csrfToken = null): array {
    $ch = curl_init($url);
    $headers = ['Accept: application/json'];
    if ($payload !== null) {
        $headers[] = 'Content-Type: application/json';
        $headers[] = 'X-CSRF-Token: ' . $csrfToken;
        $headers[] = 'Cookie: PHPSESSID=' . $sessionId;
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($payload, JSON_THROW_ON_ERROR));
    }
    curl_setopt_array($ch, [CURLOPT_RETURNTRANSFER => true, CURLOPT_HTTPHEADER => $headers, CURLOPT_TIMEOUT => 15]);
    $body = curl_exec($ch);
    $status = curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    if ($body === false) throw new RuntimeException(curl_error($ch));
    curl_close($ch);
    if ($status < 200 || $status >= 300) throw new RuntimeException("Request failed ($status): $body");
    return json_decode($body, true, 512, JSON_THROW_ON_ERROR);
}

$contract = requestJson($endpoint . '?open=1');
if (empty($contract['inbound_online'])) throw new RuntimeException('Kirame inbound import is offline.');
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
