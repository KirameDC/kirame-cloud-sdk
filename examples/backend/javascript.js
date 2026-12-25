// Node.js 20+ backend example. Keep credentials in the sending server's secret store.
const endpoint = "https://cloud.kirame.uz/api/external_import.php";

function requiredEnv(name) {
  const value = process.env[name];
  if (!value) throw new Error(`Missing ${name}`);
  return value;
}

export async function syncProducts(products) {
  const sessionId = requiredEnv("KIRAME_SESSION_ID");
  const csrfToken = requiredEnv("KIRAME_CSRF_TOKEN");
  const storeId = Number(requiredEnv("KIRAME_STORE_ID"));
  if (!Number.isSafeInteger(storeId) || storeId <= 0) throw new Error("KIRAME_STORE_ID must be a positive integer");
  if (!Array.isArray(products) || products.length === 0) throw new Error("products must be a non-empty array");

  const contractResponse = await fetch(`${endpoint}?open=1`, { signal: AbortSignal.timeout(15000) });
  if (!contractResponse.ok) throw new Error(`Contract request failed: ${contractResponse.status}`);
  const contract = await contractResponse.json();
  if (!contract.inbound_online) throw new Error("Kirame inbound import is offline");
  if (!contract.version) throw new Error("Contract response did not include an API version");

  const response = await fetch(endpoint, {
    method: "POST",
    signal: AbortSignal.timeout(15000),
    headers: {
      "Content-Type": "application/json",
      "X-CSRF-Token": csrfToken,
      Cookie: `PHPSESSID=${sessionId}`,
    },
    body: JSON.stringify({
      action: "sync", api_version: contract.version, store_id: storeId,
      marketplace_key: "custom_api", products,
    }),
  });
  const body = await response.text();
  if (!response.ok) throw new Error(`Sync failed (${response.status}): ${body}`);
  return JSON.parse(body);
}
