# Kirame Cloud SDK examples

[![SDK examples version](https://img.shields.io/badge/SDK%20examples-1.0.0-blue)](#versioning)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![Examples: 15](https://img.shields.io/badge/examples-15-orange.svg)](#supported-example-targets)

**SDK examples version:** `1.0.0` (see [`VERSION`](VERSION))  
**License:** Apache-2.0  
**API:** Kirame Cloud External Import, version discovered at runtime

## What this is

Kirame Cloud SDK is a set of small client examples showing how an authorized integration can submit product records to the Kirame Store using the Kirame Cloud inbound import API. The goal is to help developers connect their own systems to Kirame with familiar web, desktop, and mobile languages.

This repository contains **15 language/platform examples** (5 web, 5 desktop, 5 mobile). It is not 15 different APIs and is not currently a packaged library with generated bindings: the supplied Kirame documentation describes one API endpoint, and these examples show how to call it from different environments.

## What it does

1. Reads the public contract from `GET https://cloud.kirame.uz/api/external_import.php?open=1`.
2. Checks `inbound_online` and uses the returned `version` as `api_version` in the import request.
3. Sends product data to `POST https://cloud.kirame.uz/api/external_import.php` using `action: "sync"`, `store_id`, `marketplace_key: "custom_api"`, and `products` in the documented canonical store-card shape.
4. Reports non-success HTTP responses as errors rather than treating them as successful imports.

The samples demonstrate **inbound product import to Kirame Store only**. They do not retrieve products from marketplaces, call marketplace APIs, or provide a login/credential-issuance flow. The provided contract authenticates the POST with an authorized Kirame Cloud session (`PHPSESSID`) and `X-CSRF-Token`; it does not document OAuth or standalone API keys. Only use session and CSRF values obtained through an approved Kirame login flow, and never commit or embed live credentials in source code. For browser examples, the browser must already have the authorized session and the origin must be allowed by Kirame CORS policy. Mobile and desktop apps must protect session values using platform secure storage and should use an approved server-side integration where exposing a session to a distributed app is not acceptable.

## Supported example targets

The versions below are **minimum example targets / practical baselines**, not a guarantee that every release of Kirame Cloud supports these runtimes. They are intentionally pinned to commonly deployed, maintained toolchain generations. Use the runtime appropriate to your own application and check its vendor support policy.

| Platform | Language | Example target | Example |
| --- | --- | --- | --- |
| Web | JavaScript | Browser with Fetch; ES2022+ | [`examples/web/javascript.js`](examples/web/javascript.js) |
| Web | TypeScript | TypeScript 5.7+, Node.js 20+ | [`examples/web/typescript.ts`](examples/web/typescript.ts) |
| Web/server | Python | Python 3.11+ (stdlib only) | [`examples/web/python.py`](examples/web/python.py) |
| Web/server | PHP | PHP 8.2+, cURL extension | [`examples/web/php.php`](examples/web/php.php) |
| Web/server | Ruby | Ruby 3.3+ (stdlib only) | [`examples/web/ruby.rb`](examples/web/ruby.rb) |
| Desktop | C# | .NET 8 LTS | [`examples/desktop/csharp/Program.cs`](examples/desktop/csharp/Program.cs) |
| Desktop | Java | JDK 17 LTS+ | [`examples/desktop/java/Main.java`](examples/desktop/java/Main.java) |
| Desktop | C++ | C++17+, libcurl 8+ | [`examples/desktop/cpp/main.cpp`](examples/desktop/cpp/main.cpp) |
| Desktop | Go | Go 1.22+ | [`examples/desktop/go/main.go`](examples/desktop/go/main.go) |
| Desktop | Rust | Rust 1.78+ and curl CLI | [`examples/desktop/rust/main.rs`](examples/desktop/rust/main.rs) |
| Mobile | Kotlin | Kotlin 1.9+, Android API 26+ | [`examples/mobile/kotlin/Main.kt`](examples/mobile/kotlin/Main.kt) |
| Mobile | Swift | Swift 5.9+, iOS 15+ | [`examples/mobile/swift/Sync.swift`](examples/mobile/swift/Sync.swift) |
| Mobile | Dart | Dart 3.3+, Flutter 3.19+ | [`examples/mobile/dart/main.dart`](examples/mobile/dart/main.dart) |
| Mobile | Objective-C | ARC, iOS 15+ SDK | [`examples/mobile/objective-c/Sync.m`](examples/mobile/objective-c/Sync.m) |
| Mobile | Java | JDK 17 toolchain, Android API 26+ | [`examples/mobile/java-android/MainActivity.java`](examples/mobile/java-android/MainActivity.java) |

## Versioning

`VERSION` identifies this repository's example bundle and follows Semantic Versioning. It is **not** the Kirame API version. The API version can change independently and must be read from the public `?open=1` contract when running an example. The C++ and Rust samples currently accept that returned API version through `KIRAME_API_VERSION` because they intentionally avoid adding a JSON parsing dependency.

## Configuration and running

Server-side and desktop examples generally read `KIRAME_SESSION_ID`, `KIRAME_CSRF_TOKEN`, and `KIRAME_STORE_ID` from the process environment. The TypeScript and mobile functions receive credentials as arguments. Configure these only in a trusted local environment; do not print them or commit them. Replace the sample product with data you are authorized to import. C++ requires libcurl; Rust requires the `curl` executable. Android samples need the `INTERNET` permission and must run off the UI thread. The TypeScript sample uses Node.js built-in `fetch`.

## License

The examples and documentation in this repository are licensed under Apache-2.0. See [`LICENSE`](LICENSE).
