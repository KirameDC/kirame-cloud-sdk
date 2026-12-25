#import <Foundation/Foundation.h>

static NSString * const endpoint = @"https://cloud.kirame.uz/api/external_import.php";

void syncProducts(NSString *sessionId, NSString *csrfToken, NSInteger storeId,
                  void (^completion)(NSData *, NSError *)) {
    NSURLSession *session = [NSURLSession sharedSession];
    NSURL *contractURL = [NSURL URLWithString:[endpoint stringByAppendingString:@"?open=1"]];
    [[session dataTaskWithURL:contractURL completionHandler:^(NSData *contractData, NSURLResponse *contractResponse, NSError *error) {
        if (error) { completion(nil, error); return; }
        NSInteger contractStatus = ((NSHTTPURLResponse *)contractResponse).statusCode;
        if (contractStatus < 200 || contractStatus >= 300) {
            completion(nil, [NSError errorWithDomain:@"KirameAPI" code:contractStatus userInfo:nil]); return;
        }
        NSError *jsonError = nil;
        NSDictionary *contract = [NSJSONSerialization JSONObjectWithData:contractData options:0 error:&jsonError];
        if (jsonError) { completion(nil, jsonError); return; }
        if (![contract[@"inbound_online"] boolValue]) {
            completion(nil, [NSError errorWithDomain:@"KirameAPI" code:1 userInfo:@{NSLocalizedDescriptionKey:@"Inbound import is offline"}]); return;
        }
        NSDictionary *product = @{@"external_id":@"SKU-1001", @"name":@"Wireless Mechanical Keyboard",
            @"category":@"Electronics", @"barcode":@"4780001234567", @"sale_price":@450000,
            @"currency":@"UZS", @"quantity":@18, @"unit":@"dona", @"image":@"https://cdn.example.com/keyboard.jpg"};
        NSDictionary *payload = @{@"action":@"sync", @"api_version":contract[@"version"], @"store_id":@(storeId),
            @"marketplace_key":@"custom_api", @"products":@[product]};
        NSData *body = [NSJSONSerialization dataWithJSONObject:payload options:0 error:&jsonError];
        if (jsonError) { completion(nil, jsonError); return; }
        NSMutableURLRequest *request = [NSMutableURLRequest requestWithURL:[NSURL URLWithString:endpoint]];
        request.HTTPMethod = @"POST"; request.HTTPBody = body;
        [request setValue:@"application/json" forHTTPHeaderField:@"Content-Type"];
        [request setValue:csrfToken forHTTPHeaderField:@"X-CSRF-Token"];
        [request setValue:[@"PHPSESSID=" stringByAppendingString:sessionId] forHTTPHeaderField:@"Cookie"];
        [[session dataTaskWithRequest:request completionHandler:^(NSData *data, NSURLResponse *response, NSError *postError) {
            if (postError) { completion(nil, postError); return; }
            NSInteger status = ((NSHTTPURLResponse *)response).statusCode;
            if (status < 200 || status >= 300) {
                completion(nil, [NSError errorWithDomain:@"KirameAPI" code:status userInfo:@{NSLocalizedDescriptionKey:[[NSString alloc] initWithData:data encoding:NSUTF8StringEncoding] ?: @"Sync failed"}]); return;
            }
            completion(data, nil);
        }] resume];
    }] resume];
}
