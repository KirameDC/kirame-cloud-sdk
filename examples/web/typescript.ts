// Node.js 20+ / TypeScript 5.7+. Do not use this sample in an untrusted browser context.
const endpoint = "https://cloud.kirame.uz/api/external_import.php";

type Product = {
  external_id: string;
  name: string;
  category: string;
  barcode: string;
  sale_price: number;
  currency: string;
  quantity: number;
  unit: string;
  image: string;
};

type Contract = { inbound_online: boolean; version: string };

export async function syncProducts(storeId: number, sessionId: string, csrfToken: string, products: Product[]) {
  if (!Number.isInteger(storeId) || storeId <= 0) throw new Error("storeId must be a positive integer");
  if (!sessionId || !csrfToken) throw new Error("An authorized session ID and CSRF token are required");
  if (products.length === 0) throw new Error("At least one product is required");

  const contractResponse = await fetch(`${endpoint}?open=1`);
  if (!contractResponse.ok) throw new Error(`Contract request failed: ${contractResponse.status}`);
  const contract: Contract = await contractResponse.json();
  if (!contract.inbound_online) throw new Error("Kirame inbound import is offline");
  if (!contract.version) throw new Error("Contract response did not include an API version");

  const response = await fetch(endpoint, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "X-CSRF-Token": csrfToken,
      Cookie: `PHPSESSID=${sessionId}`,
    },
    body: JSON.stringify({ action: "sync", api_version: contract.version, store_id: storeId, marketplace_key: "custom_api", products }),
  });
  const body = await response.text();
  if (!response.ok) throw new Error(`Sync failed (${response.status}): ${body}`);
  return JSON.parse(body) as unknown;
}
