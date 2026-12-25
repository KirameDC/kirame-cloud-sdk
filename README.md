# Kirame Cloud API client examples

Apache-2.0 licensed examples for integrating with the Kirame Cloud inbound product-import API. These are **15 platform-oriented client examples**, not 15 separate server APIs: the documentation describes one endpoint, `POST /api/external_import.php`.

## API flow

1. Read the public contract from `GET https://cloud.kirame.uz/api/external_import.php?open=1`. Check `inbound_online` and use its current `version` as `api_version`.
2. Send `POST https://cloud.kirame.uz/api/external_import.php` with JSON fields `action: "sync"`, `api_version`, `store_id`, `marketplace_key: "custom_api"`, and `products` in the documented canonical store-card shape.
3. For the authenticated POST, send `X-CSRF-Token` and the `PHPSESSID` cookie from an authorized Kirame Cloud session. The docs do not specify a separate OAuth/API-token issuance flow, so these examples do not invent one.

The samples demonstrate inbound product import only; they do not call marketplace APIs or fetch data from external marketplaces. Replace the sample product and store ID with values you are authorized to import. The documented session and CSRF values are credentials: never commit them or embed static values in distributed applications. Web examples need an authorized browser session and a CORS-allowed origin. Desktop/mobile integrations must obtain and protect session values through an approved login flow and secure storage; that login flow is outside the supplied API contract.

## Examples

| Platform | Language / target | Example |
| --- | --- | --- |
| Web | JavaScript (browser) | [`examples/web/javascript.js`](examples/web/javascript.js) |
| Web | TypeScript (Node 18+) | [`examples/web/typescript.ts`](examples/web/typescript.ts) |
| Web | Python | [`examples/web/python.py`](examples/web/python.py) |
| Web | PHP | [`examples/web/php.php`](examples/web/php.php) |
| Web | Ruby | [`examples/web/ruby.rb`](examples/web/ruby.rb) |
| Desktop | C# | [`examples/desktop/csharp/Program.cs`](examples/desktop/csharp/Program.cs) |
| Desktop | Java 17+ | [`examples/desktop/java/Main.java`](examples/desktop/java/Main.java) |
| Desktop | C++ with libcurl | [`examples/desktop/cpp/main.cpp`](examples/desktop/cpp/main.cpp) |
| Desktop | Go | [`examples/desktop/go/main.go`](examples/desktop/go/main.go) |
| Desktop | Rust using the curl executable | [`examples/desktop/rust/main.rs`](examples/desktop/rust/main.rs) |
| Mobile | Kotlin / Android | [`examples/mobile/kotlin/Main.kt`](examples/mobile/kotlin/Main.kt) |
| Mobile | Swift / iOS | [`examples/mobile/swift/Sync.swift`](examples/mobile/swift/Sync.swift) |
| Mobile | Dart / Flutter | [`examples/mobile/dart/main.dart`](examples/mobile/dart/main.dart) |
| Mobile | Objective-C / iOS | [`examples/mobile/objective-c/Sync.m`](examples/mobile/objective-c/Sync.m) |
| Mobile | Java / Android | [`examples/mobile/java-android/MainActivity.java`](examples/mobile/java-android/MainActivity.java) |

## Running examples

Most server-side and desktop examples read credentials from `KIRAME_SESSION_ID`, `KIRAME_CSRF_TOKEN`, and `KIRAME_STORE_ID`; the TypeScript function accepts them as arguments. Set credentials only in a trusted local environment; do not paste live values into source code or logs. C++ additionally requires libcurl. Rust requires the `curl` executable and `KIRAME_API_VERSION` set to the current `version` from the public contract. Android examples need the `INTERNET` permission and must run off the UI thread. The TypeScript sample uses the Node 18+ built-in `fetch`.

## License

Licensed under Apache-2.0; see [LICENSE](LICENSE).
