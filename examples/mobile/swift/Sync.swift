// Swift 5.9+ / iOS 15+. Store credentials in Keychain; never hardcode them.
import Foundation

struct Contract: Decodable {
    let inbound_online: Bool
    let version: String
}

func syncProducts(sessionId: String, csrfToken: String, storeId: Int) async throws -> Data {
    guard !sessionId.isEmpty, !csrfToken.isEmpty, storeId > 0 else {
        throw NSError(domain: "KirameAPI", code: 0, userInfo: [NSLocalizedDescriptionKey: "Valid session, CSRF token, and positive store ID are required"])
    }
    let endpoint = URL(string: "https://cloud.kirame.uz/api/external_import.php")!
    let contractURL = URL(string: endpoint.absoluteString + "?open=1")!
    var contractRequest = URLRequest(url: contractURL)
    contractRequest.timeoutInterval = 15
    let (contractData, contractResponse) = try await URLSession.shared.data(for: contractRequest)
    guard let contractHTTP = contractResponse as? HTTPURLResponse,
          (200..<300).contains(contractHTTP.statusCode) else { throw URLError(.badServerResponse) }
    let contract = try JSONDecoder().decode(Contract.self, from: contractData)
    guard contract.inbound_online else { throw NSError(domain: "KirameAPI", code: 1, userInfo: [NSLocalizedDescriptionKey: "Inbound import is offline"]) }
    guard !contract.version.isEmpty else { throw NSError(domain: "KirameAPI", code: 2, userInfo: [NSLocalizedDescriptionKey: "Contract has no API version"]) }

    let product: [String: Any] = [
        "external_id": "SKU-1001", "name": "Wireless Mechanical Keyboard", "category": "Electronics",
        "barcode": "4780001234567", "sale_price": 450000, "currency": "UZS", "quantity": 18,
        "unit": "dona", "image": "https://cdn.example.com/keyboard.jpg"
    ]
    let payload: [String: Any] = ["action": "sync", "api_version": contract.version, "store_id": storeId,
                                  "marketplace_key": "custom_api", "products": [product]]
    var request = URLRequest(url: endpoint)
    request.timeoutInterval = 15
    request.httpMethod = "POST"
    request.setValue("application/json", forHTTPHeaderField: "Content-Type")
    request.setValue(csrfToken, forHTTPHeaderField: "X-CSRF-Token")
    request.setValue("PHPSESSID=\(sessionId)", forHTTPHeaderField: "Cookie")
    request.httpBody = try JSONSerialization.data(withJSONObject: payload)
    let (data, response) = try await URLSession.shared.data(for: request)
    guard let status = (response as? HTTPURLResponse)?.statusCode, (200..<300).contains(status) else {
        throw NSError(domain: "KirameAPI", code: 3, userInfo: [NSLocalizedDescriptionKey: String(data: data, encoding: .utf8) ?? "Sync failed"])
    }
    return data
}
