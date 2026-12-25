# Kirame Cloud backend SDK examples

[![SDK examples version](https://img.shields.io/badge/SDK%20examples-1.0.0-blue)](#versioning)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![Backend examples: 10](https://img.shields.io/badge/backend%20examples-10-orange.svg)](#backend-examples)
[![Author: @KBRDevUz](https://img.shields.io/badge/Author-%40KBRDevUz-181717?logo=github&logoColor=white)](https://github.com/KBRDevUz)

[![JavaScript](https://img.shields.io/badge/JavaScript-ES2022%2B-F7DF1E?logo=javascript&logoColor=000)](#backend-examples)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.7%2B-3178C6?logo=typescript&logoColor=white)](#backend-examples)
[![Python](https://img.shields.io/badge/Python-3.11%2B-3776AB?logo=python&logoColor=white)](#backend-examples)
[![PHP](https://img.shields.io/badge/PHP-8.2%2B-777BB4?logo=php&logoColor=white)](#backend-examples)
[![Ruby](https://img.shields.io/badge/Ruby-3.3%2B-CC342D?logo=ruby&logoColor=white)](#backend-examples)
[![CSharp](https://img.shields.io/badge/C%23-.NET%208-512BD4?logo=csharp&logoColor=white)](#backend-examples)
[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)](#backend-examples)
[![C++](https://img.shields.io/badge/C%2B%2B-17%2B-00599C?logo=cplusplus&logoColor=white)](#backend-examples)
[![Go](https://img.shields.io/badge/Go-1.22%2B-00ADD8?logo=go&logoColor=white)](#backend-examples)
[![Rust](https://img.shields.io/badge/Rust-1.78%2B-000000?logo=rust&logoColor=white)](#backend-examples)

**Author:** [@KBRDevUz](https://github.com/KBRDevUz)  
**SDK examples version:** `1.0.0` (see [`VERSION`](VERSION))  
**License:** Apache-2.0  
**Integration type:** backend-to-backend product import

## Purpose

This repository contains backend client examples for a system that sends product records from a second server to Kirame Cloud, which imports them into the authorized Kirame Store. It is intended for server integrations, not browser, desktop-app, or mobile-app clients.

The repository provides 10 language examples for the same documented Kirame endpoint. They are examples, not separate APIs or a packaged SDK library with generated bindings.

## Request flow

1. The sending server reads the public contract from `GET https://cloud.kirame.uz/api/external_import.php?open=1`.
2. It checks `inbound_online` and takes the current `version` from that response.
3. It sends `POST https://cloud.kirame.uz/api/external_import.php` with `action: "sync"`, `api_version`, `store_id`, `marketplace_key: "custom_api"`, and `products` in the documented canonical store-card shape.
4. The POST uses an authorized Kirame Cloud server session (`PHPSESSID`) and `X-CSRF-Token`; non-success HTTP responses must be treated as failures.

This integration sends data **into Kirame**. These examples do not log in, issue credentials, fetch marketplace products, or call marketplace APIs. The supplied API contract does not document OAuth or standalone API keys. Obtain session and CSRF values through an approved Kirame server-side login flow. Store credentials in a secret manager or protected server environment; never commit them, expose them to client apps, or include them in logs. Only import product data the sending system is authorized to submit.

## Backend examples

The versions below are example baselines, not a guarantee of compatibility for every Kirame deployment. Use supported versions in your production environment.

| Language | Example target | Example |
| --- | --- | --- |
| JavaScript | Node.js 20+ | [`examples/backend/javascript.js`](examples/backend/javascript.js) |
| TypeScript | TypeScript 5.7+, Node.js 20+ | [`examples/backend/typescript.ts`](examples/backend/typescript.ts) |
| Python | Python 3.11+ (standard library) | [`examples/backend/python.py`](examples/backend/python.py) |
| PHP | PHP 8.2+ with cURL | [`examples/backend/php.php`](examples/backend/php.php) |
| Ruby | Ruby 3.3+ (standard library) | [`examples/backend/ruby.rb`](examples/backend/ruby.rb) |
| C# | .NET 8 LTS | [`examples/backend/csharp/Program.cs`](examples/backend/csharp/Program.cs) |
| Java | JDK 17 LTS+ | [`examples/backend/java/Main.java`](examples/backend/java/Main.java) |
| C++ | C++17+ with libcurl 8+ | [`examples/backend/cpp/main.cpp`](examples/backend/cpp/main.cpp) |
| Go | Go 1.22+ | [`examples/backend/go/main.go`](examples/backend/go/main.go) |
| Rust | Rust 1.78+ and curl CLI | [`examples/backend/rust/main.rs`](examples/backend/rust/main.rs) |

## Versioning

`VERSION` identifies this repository's example bundle; it is not the Kirame API version. The API version can change independently and should be read from the public `?open=1` contract. C++ and Rust take that returned value through `KIRAME_API_VERSION` because their examples avoid adding a JSON parsing dependency.

## Configuration

Examples use `KIRAME_SESSION_ID`, `KIRAME_CSRF_TOKEN`, and `KIRAME_STORE_ID` from the server environment. Configure these securely on the sending server, replace the sample product with authorized data, and do not expose credentials to a browser or mobile/desktop client. C++ requires libcurl; Rust requires the `curl` executable.

## License

The examples and documentation in this repository are licensed under Apache-2.0. See [`LICENSE`](LICENSE).
