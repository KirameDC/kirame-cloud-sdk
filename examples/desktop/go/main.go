// Go 1.22+; standard library only.
package main

import (
	"bytes"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"os"
	"strconv"
	"time"
)

const endpoint = "https://cloud.kirame.uz/api/external_import.php"

type contract struct {
	Online  bool   `json:"inbound_online"`
	Version string `json:"version"`
}

func env(key string) string {
	v := os.Getenv(key)
	if v == "" { panic("missing " + key) }
	return v
}

func main() {
	client := &http.Client{Timeout: 15 * time.Second}
	contractResp, err := client.Get(endpoint + "?open=1")
	if err != nil { panic(err) }
	defer contractResp.Body.Close()
	if contractResp.StatusCode < 200 || contractResp.StatusCode >= 300 { panic("contract request failed") }
	var c contract
	if err := json.NewDecoder(contractResp.Body).Decode(&c); err != nil { panic(err) }
	if !c.Online { panic("Kirame inbound import is offline") }
	if c.Version == "" { panic("contract did not include an API version") }
	storeId, err := strconv.Atoi(env("KIRAME_STORE_ID")); if err != nil || storeId <= 0 { panic("KIRAME_STORE_ID must be a positive integer") }
	payload := map[string]any{
		"action": "sync", "api_version": c.Version, "store_id": storeId,
		"marketplace_key": "custom_api", "products": []map[string]any{{
			"external_id": "SKU-1001", "name": "Wireless Mechanical Keyboard", "category": "Electronics",
			"barcode": "4780001234567", "sale_price": 450000, "currency": "UZS", "quantity": 18,
			"unit": "dona", "image": "https://cdn.example.com/keyboard.jpg",
		}},
	}
	data, err := json.Marshal(payload); if err != nil { panic(err) }
	req, err := http.NewRequest(http.MethodPost, endpoint, bytes.NewReader(data)); if err != nil { panic(err) }
	req.Header.Set("Content-Type", "application/json")
	req.Header.Set("X-CSRF-Token", env("KIRAME_CSRF_TOKEN"))
	req.AddCookie(&http.Cookie{Name: "PHPSESSID", Value: env("KIRAME_SESSION_ID")})
	resp, err := client.Do(req); if err != nil { panic(err) }; defer resp.Body.Close()
	body, err := io.ReadAll(resp.Body); if err != nil { panic(err) }
	if resp.StatusCode < 200 || resp.StatusCode >= 300 { panic(fmt.Sprintf("sync failed (%d): %s", resp.StatusCode, body)) }
	fmt.Println(string(body))
}
