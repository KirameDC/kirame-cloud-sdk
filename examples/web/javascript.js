// Browser Fetch example; requires an existing Kirame Cloud login session.
const endpoint = "https://cloud.kirame.uz/api/external_import.php";

export async function syncProducts({ csrfToken, storeId, products }) {
  if (!csrfToken) throw new Error("csrfToken is required");
  if (!Number.isInteger(storeId) || storeId <= 0) throw new Error("storeId must be a positive integer");
  if (!Array.isArray(products) || products.length === 0) throw new Error("products must be a non-empty array");

  const contractResponse = await fetch(`${endpoint}?open=1`, { credentials: "include" });
  if (!contractResponse.ok) throw new Error(`Contract request failed: ${contractResponse.status}`);
  const contract = await contractResponse.json();
  if (!contract.inbound_online) throw new Error("Kirame inbound import is offline");
  if (!contract.version) throw new Error("Contract response did not include an API version");

  const response = await fetch(endpoint, {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json", "X-CSRF-Token": csrfToken },
    body: JSON.stringify({
      action: "sync",
      api_version: contract.version,
      store_id: storeId,
      marketplace_key: "custom_api",
      products,
    }),
  });
  const body = await response.text();
  if (!response.ok) throw new Error(`Sync failed (${response.status}): ${body}`);
  try {
    return JSON.parse(body);
  } catch (error) {
    throw new Error("Kirame API returned a successful response that was not valid JSON", { cause: error });
  }
}
