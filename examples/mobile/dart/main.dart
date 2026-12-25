// Dart 3.3+ / Flutter 3.19+. Call from an async context; keep credentials in secure storage.
import 'dart:convert';
import 'dart:io';

const endpoint = 'https://cloud.kirame.uz/api/external_import.php';

Future<String> syncProducts({required String sessionId, required String csrfToken, required int storeId}) async {
  if (sessionId.isEmpty || csrfToken.isEmpty) throw ArgumentError('An authorized session and CSRF token are required');
  if (storeId <= 0) throw ArgumentError.value(storeId, 'storeId', 'Must be positive');
  final client = HttpClient()
    ..connectionTimeout = const Duration(seconds: 10)
    ..idleTimeout = const Duration(seconds: 15);
  try {
    final contractRequest = await client.getUrl(Uri.parse('$endpoint?open=1')).timeout(const Duration(seconds: 15));
    final contractResponse = await contractRequest.close().timeout(const Duration(seconds: 15));
    final contractText = await utf8.decoder.bind(contractResponse).join().timeout(const Duration(seconds: 15));
    if (contractResponse.statusCode < 200 || contractResponse.statusCode >= 300) {
      throw HttpException('Contract request failed (${contractResponse.statusCode}): $contractText');
    }
    final contract = jsonDecode(contractText) as Map<String, dynamic>;
    if (contract['inbound_online'] != true) throw StateError('Kirame inbound import is offline');
    final version = contract['version'];
    if (version is! String || version.isEmpty) throw FormatException('Contract response did not include an API version');

    final request = await client.postUrl(Uri.parse(endpoint)).timeout(const Duration(seconds: 15));
    request.headers.set(HttpHeaders.contentTypeHeader, 'application/json');
    request.headers.set('X-CSRF-Token', csrfToken);
    request.headers.set(HttpHeaders.cookieHeader, 'PHPSESSID=$sessionId');
    request.write(jsonEncode({
      'action': 'sync', 'api_version': version, 'store_id': storeId,
      'marketplace_key': 'custom_api',
      'products': [{
        'external_id': 'SKU-1001', 'name': 'Wireless Mechanical Keyboard', 'category': 'Electronics',
        'barcode': '4780001234567', 'sale_price': 450000, 'currency': 'UZS', 'quantity': 18,
        'unit': 'dona', 'image': 'https://cdn.example.com/keyboard.jpg',
      }],
    }));
    final response = await request.close().timeout(const Duration(seconds: 15));
    final body = await utf8.decoder.bind(response).join().timeout(const Duration(seconds: 15));
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw HttpException('Sync failed (${response.statusCode}): $body');
    }
    return body;
  } finally {
    client.close(force: true);
  }
}
