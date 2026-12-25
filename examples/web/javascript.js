const endpoint = "https://cloud.kirame.uz/api/external_import.php";

export async function syncProducts({ csrfToken, storeId, products }) {
  const contractResponse = await fetch(`${endpoint}?open=1`, { credentials: "include" });
  if (!contractResponse.ok) throw new Error(`Contract request failed: ${contractResponse.status}`);
  const contract = await contractResponse.json();
  if (!contract.inbound_online) throw new Error("Kirame inbound import is offline");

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
  return JSON.parse(body);
}
