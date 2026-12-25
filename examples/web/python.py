# Python 3.11+; standard library only. Keep credentials in a trusted environment.
import json
import os
from urllib.request import Request, urlopen

ENDPOINT = "https://cloud.kirame.uz/api/external_import.php"
SESSION_ID = os.environ["KIRAME_SESSION_ID"]
CSRF_TOKEN = os.environ["KIRAME_CSRF_TOKEN"]
STORE_ID = int(os.environ["KIRAME_STORE_ID"])
if STORE_ID <= 0:
    raise ValueError("KIRAME_STORE_ID must be a positive integer")


def request_json(url, payload=None):
    headers = {"Accept": "application/json"}
    data = None
    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        headers.update({"Content-Type": "application/json", "X-CSRF-Token": CSRF_TOKEN, "Cookie": f"PHPSESSID={SESSION_ID}"})
    request = Request(url, data=data, headers=headers)
    with urlopen(request, timeout=15) as response:
        return json.loads(response.read().decode("utf-8"))


contract = request_json(f"{ENDPOINT}?open=1")
if not contract.get("inbound_online"):
    raise RuntimeError("Kirame inbound import is offline")
if not contract.get("version"):
    raise RuntimeError("Contract response did not include an API version")

payload = {
    "action": "sync",
    "api_version": contract["version"],
    "store_id": STORE_ID,
    "marketplace_key": "custom_api",
    "products": [{
        "external_id": "SKU-1001", "name": "Wireless Mechanical Keyboard",
        "category": "Electronics", "barcode": "4780001234567",
        "sale_price": 450000, "currency": "UZS", "quantity": 18,
        "unit": "dona", "image": "https://cdn.example.com/keyboard.jpg",
    }],
}
print(request_json(ENDPOINT, payload))
