# Ruby 3.3+; standard library only. Keep credentials in a trusted environment.
require 'json'
require 'net/http'
require 'uri'

ENDPOINT = URI('https://cloud.kirame.uz/api/external_import.php')
SESSION_ID = ENV.fetch('KIRAME_SESSION_ID')
CSRF_TOKEN = ENV.fetch('KIRAME_CSRF_TOKEN')
STORE_ID = Integer(ENV.fetch('KIRAME_STORE_ID'))
raise 'KIRAME_STORE_ID must be positive' unless STORE_ID.positive?

def request_json(uri, payload = nil)
  request = payload ? Net::HTTP::Post.new(uri) : Net::HTTP::Get.new(uri)
  request['Accept'] = 'application/json'
  if payload
    request['Content-Type'] = 'application/json'
    request['X-CSRF-Token'] = CSRF_TOKEN
    request['Cookie'] = "PHPSESSID=#{SESSION_ID}"
    request.body = JSON.generate(payload)
  end
  response = Net::HTTP.start(uri.host, uri.port, use_ssl: true, open_timeout: 10, read_timeout: 15) { |http| http.request(request) }
  raise "Request failed (#{response.code}): #{response.body}" unless response.is_a?(Net::HTTPSuccess)
  JSON.parse(response.body)
end

contract = request_json(URI("#{ENDPOINT}?open=1"))
raise 'Kirame inbound import is offline' unless contract.fetch('inbound_online')
raise 'Contract response did not include an API version' unless contract['version']
payload = {
  action: 'sync', api_version: contract.fetch('version'), store_id: STORE_ID,
  marketplace_key: 'custom_api', products: [{
    external_id: 'SKU-1001', name: 'Wireless Mechanical Keyboard', category: 'Electronics',
    barcode: '4780001234567', sale_price: 450000, currency: 'UZS', quantity: 18,
    unit: 'dona', image: 'https://cdn.example.com/keyboard.jpg'
  }]
}
puts JSON.pretty_generate(request_json(ENDPOINT, payload))
