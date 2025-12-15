# korber-pharma-assignment
This contains 2 microservices developed for assignment given by korber pharma



API 1 : Find Batches By Product Id

curl --location --request GET 'localhost:8081/api/inventory/1005'

{
    "productId": 1005,
    "productName": "Smartwatch",
    "batches": [
        {
            "batchId": 5,
            "quantity": 36,
            "expiryDate": "2026-03-31"
        },
        {
            "batchId": 7,
            "quantity": 40,
            "expiryDate": "2026-04-24"
        },
        {
            "batchId": 2,
            "quantity": 52,
            "expiryDate": "2026-05-30"
        }
    ]
}

API 2 : Check Available quantities by product id
curl --location --request GET 'localhost:8081/api/inventory/check/1005'

{
    "productId": 1005,
    "productName": "Smartwatch",
    "availableQuantity": 128
}


API 3 : Place Order

curl --location --request POST 'localhost:8082/api/orders' \
--header 'Content-Type: application/json' \
--data '{
    "productId": 1005,
    "quantity": 3
}'

{
    "orderId": 13,
    "productId": 1005,
    "productName": "Smartwatch",
    "quantity": 3,
    "status": "PLACED",
    "orderDate": "2025-12-14"
}
