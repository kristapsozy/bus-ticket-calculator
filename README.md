# Bus Ticket Pricing Service

A Spring Boot REST API for calculating draft bus ticket prices with detailed breakdowns for passengers and luggage.


## How it works:

1. **API receives request**: Route, purchase date, and passenger list (each with type ADULT/CHILD and luggage count)

2. **Data retrieval**: Base price and tax rates are fetched from services:
   - Currently configured to use **mock services** in `application.yml`
   - For production, change configuration to `api` and implement real external service integrations

3. **Price calculation**:
   - **Adults**: Pay full base price
   - **Children**: Pay 50% of base price  
   - **Luggage**: Each item costs 30% of base price

4. **Tax application**: Multiple tax rates are summed together and applied to all calculated prices

5. **Response with breakdown**: Returns detailed passenger price breakdown with itemized costs and total price


## API Endpoint

### Calculate Draft Price

**Example Request:**
```http
POST /api/v1/draft-price/calculate
Authorization: Basic ZHJhZnQtcHJpY2UtdXNlcjp0ZXN0LXNlY3JldA==
Content-Type: application/json

{
  "route": "Vilnius, Lithuania",
  "purchaseDate": "2024-01-15",
  "passengers": [
    {
      "type": "ADULT",
      "luggageCount": 2
    },
    {
      "type": "CHILD", 
      "luggageCount": 1
    }
  ]
}
```

### Request Parameters

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `route` | String | ✅ Yes | Route identifier for base price lookup |
| `purchaseDate` | String (ISO Date) | ✅ Yes | Date for tax rate calculation (YYYY-MM-DD) |
| `passengers` | Array of Passenger Objects | ✅ Yes | List of passengers (minimum 1) |

### Passenger Object

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `type` | String | ✅ Yes | Passenger type: `ADULT` or `CHILD` |
| `luggageCount` | Integer | ✅ Yes | Number of luggage items (0 or positive) |

### Validation Rules

- Route cannot be blank
- Purchase date must be valid ISO date format
- At least one passenger required
- Passenger type must be ADULT or CHILD
- Luggage count cannot be negative

**Example Response:**
```json
{
  "totalPrice": 29.04,
  "passengerPrices": [
    {
      "type": "ADULT",
      "subtotal": 19.36,
      "items": [
        {
          "description": "Adult Ticket",
          "basePrice": 10.00,
          "taxAmount": 2.10,
          "totalPrice": 12.10
        },
        {
          "description": "Luggage 1",
          "basePrice": 3.00,
          "taxAmount": 0.63,
          "totalPrice": 3.63
        },
        {
          "description": "Luggage 2",
          "basePrice": 3.00,
          "taxAmount": 0.63,
          "totalPrice": 3.63
        }
      ]
    },
    {
      "type": "CHILD",
      "subtotal": 9.68,
      "items": [
        {
          "description": "Child Ticket",
          "basePrice": 5.00,
          "taxAmount": 1.05,
          "totalPrice": 6.05
        },
        {
          "description": "Luggage 1",
          "basePrice": 3.00,
          "taxAmount": 0.63,
          "totalPrice": 3.63
        }
      ]
    }
  ]
}
```

## Quick Start

### Prerequisites
- Java 17+
- Gradle

### Run Application
```bash
./gradlew bootRun
```

### Run Tests
```bas
./gradlew test
```

### Build
```bash
./gradlew build
```

## Authentication

Default credentials:
- Username: `draft-price-user`
- Password: `test-secret`

## Configuration

Service implementations can be switched via `application.yml`:

```yaml
pricing:
  base-price:
    provider: mock  # or 'api'
  tax-rate:
    provider: mock  # or 'api'
```