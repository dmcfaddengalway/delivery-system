# 📦 Driver Delivery Application
This application is built to intake a CSV file containing a list of drivers and information about them.
A set of API endpoints can be used to then record delivery events.

## Setup

1. Clone the repo
2. Copy `.env.example` to `.env`
3. Fill in your AWS values (will show in the interview)
4. export AWS_SQS_QUEUE_URL="your-queue-url"
   export AWS_REGION="us-east-1"

## API Endpoints

### Drivers
#### Get All Drivers
GET - http://localhost:8080/api/drivers

#### Get One Driver (by ID)
GET - http://localhost:8080/api/drivers/1

#### Create Driver
POST - http://localhost:8080/api

#### Upload Driver CSV
POST - http://localhost:8080/api/import

---

### Delivery Events
#### Create Delivery Event
POST - http://localhost:8080/api/events

```
{
    "packageId": UUID,
    "driverId": <valid_driverId>,
    "status": STATUS.<PICKED_UP/IN_TRANSIT/DELIVERED/FAILED/RETURNED>,
    "timestamp": now()
}
```

```
{
"packageId": 150000000L,
"driverId": 1,
"status": "PICKED_UP",
"timestamp": "2026-05-21T17:45:00.000Z"
}
```