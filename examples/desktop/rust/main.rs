// Uses curl as the TLS-capable HTTP transport. Set KIRAME_API_VERSION from the
// `version` field returned by GET /api/external_import.php?open=1.
use std::{env, io::Write, process::{Command, Stdio}};

const ENDPOINT: &str = "https://cloud.kirame.uz/api/external_import.php";
fn required(name: &str) -> String { env::var(name).unwrap_or_else(|_| panic!("missing {name}")) }
fn curl_escape(value: &str) -> String { value.replace('\\', "\\\\").replace('"', "\\\"").replace('\n', "\\n") }
fn main() -> Result<(), Box<dyn std::error::Error>> {
    let session = required("KIRAME_SESSION_ID");
    let csrf = required("KIRAME_CSRF_TOKEN");
    let version = required("KIRAME_API_VERSION");
    let store_id: i64 = required("KIRAME_STORE_ID").parse()?;
    if store_id <= 0 { return Err("KIRAME_STORE_ID must be positive".into()); }
    let body = format!(r#"{{"action":"sync","api_version":"{}","store_id":{},"marketplace_key":"custom_api","products":[{{"external_id":"SKU-1001","name":"Wireless Mechanical Keyboard","category":"Electronics","barcode":"4780001234567","sale_price":450000,"currency":"UZS","quantity":18,"unit":"dona","image":"https://cdn.example.com/keyboard.jpg"}}]}}"#, version, store_id);
    let config = format!("url = \"{ENDPOINT}\"\nrequest = \"POST\"\nheader = \"Content-Type: application/json\"\nheader = \"X-CSRF-Token: {}\"\nheader = \"Cookie: PHPSESSID={}\"\ndata = \"{}\"\n", curl_escape(&csrf), curl_escape(&session), curl_escape(&body));
    let mut child = Command::new("curl").args(["--silent", "--show-error", "--fail-with-body", "--config", "-"])
        .stdin(Stdio::piped()).stdout(Stdio::piped()).stderr(Stdio::inherit()).spawn()?;
    child.stdin.take().unwrap().write_all(config.as_bytes())?;
    let output = child.wait_with_output()?;
    if !output.status.success() { return Err("Kirame API request failed".into()); }
    print!("{}", String::from_utf8(output.stdout)?);
    Ok(())
}
