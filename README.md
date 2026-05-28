# 📦 Driver Delivery Application
This application is built to intake a CSV file containing a list of drivers and information about them.

A set of API endpoints can be used to then record delivery events and a third API can be used to query the data and find out more information.

## AI Disclaimer
I built and iterated over the controller, service and repository directories myself. I commented there my thoughts as I went through to give a good picture of my thought process. Any files generated with AI, like the token refresh classes (as they are QoL), are explicitly marked as AI generated. The tables in this README.md are AI generated. I followed the pattern used on the Hacker news API github page.

Our company does encourage the use of AI, so to me, not using it would not demonstrate my ability to use appropriate and relevant tools. But not admitting to using it would be disingenuous. I still also need to demonstrate my programming abilities through the project though. It's a tool like any other and I did use it to springboard ideas and ensure I was doing best practices (eg. how to hand this over and not expose my API keys, SQS queue links on github).

As I used my personal laptop for this coding challenge and not my work laptop, which has a more complete development environment from over the past few years like Brew, JVM, ZSH terminal. I did run into installation and setup issues, so I occasionally used AI to triage errors in installing drivers, packages, and general set up.

I'm happy to talk more about how I have used AI extensively in my day-to-day work during the interview. I recognise my approach here might have been more conservative than others' submissions.

## Setup

### System reqs:
1. Java 17
2. Maven
3. PostgreSQL
4. AWS Account: With RDS, SQS, and IAM permissions
5. Postman: For testing API endpoints

### Steps:
1. Clone the repo
2. Copy `.env.example` values to `.env` and fill in `.env` with your AWS credentials and RDS endpoint (values will be shared in email)
3. `mvn clean install`
4. `mvn spring-boot:run`. The app will start on http://localhost:8080

## API Endpoints

### Drivers
#### Create Driver
POST - http://localhost:8080/api/drivers

| Field    | Type   | Description                                                 |
|----------|--------|-------------------------------------------------------------|
| `name`   | string | Driver or contact name.                                     |
| `email`  | string | Email address.                                              |
| `phone`  | string | Phone number.                                               |
| `region` | string | Service region. One of: `NORTH`, `SOUTH`, `EAST`, or `WEST` |

Example request body:
```json
{
    "name": "Penelope Pasta",
    "email": "penelope.pasta@rigatoni.com",
    "phone": "0871122334",
    "region": "NORTH"
}
```

#### Get All Drivers
GET - http://localhost:8080/api/drivers

#### Get One Driver (by ID)
GET - http://localhost:8080/api/drivers/1

#### Import Drivers (by CSV file)
GET - http://localhost:8080/api/drivers/import

See files at root folder for dataset. I had AI generate me 2 CSV datasets, small and large.

---

### Delivery Events
#### Create Delivery Event
POST - http://localhost:8080/api/events

#### Request Body

| Field       | Type                           | Description                                                                           |
|-------------|--------------------------------|---------------------------------------------------------------------------------------|
| `packageId` | Long (Should use UUID in prod) | The package identifier. Will fail if invalid.                                         |
| `driverId`  | Integer                        | Valid driver ID. Request fails if driver not found.                                   |
| `status`    | string                         | Delivery status. One of: `PICKED_UP`, `IN_TRANSIT`, `DELIVERED`, `FAILED`, `RETURNED` |
| `timestamp` | timestamp                      | Created automatically server-side. Overwritten if not specified.                      |

Example request body:
```json
{
"packageId": 2000,
"driverId": 1,
"status": "PICKED_UP",
"timestamp": "2026-05-21T17:45:00.000Z"
}
```

---

### Analytics
#### Request Body

| Field       |             Type | Required | Description                                                                                   |
|-------------|-----------------:|----------|-----------------------------------------------------------------------------------------------|
| `driverIds` | List of integers | No       | One or more driver IDs. Comma-separated                                                       |
| `regions`   |  List of strings | No       | One or more regions. One of: `NORTH`, `SOUTH`, `EAST`, or `WEST`. Comma separated or repeated |
| `fromDate`  |    LocalDateTime | No       | Filter deliveries on or after this date. Format: `2026-05-22T08:00:00`                        |
| `toDate`    |    LocalDateTime | No       | Filter deliveries on or before this date. Format: `2026-05-22T18:00:00`                       |

#### Query by Driver(s)
GET - http://localhost:8080/api/analytics?driverIds=1,2

#### Query by Regions(s)
GET - http://localhost:8080/api/analytics?regions=North,West

#### Query by Driver(s) & Region(s)
GET - http://localhost:8080/api/analytics?driverIds=1,2&regions=North

#### Query by Date Range
GET - http://localhost:8080/api/analytics?fromDate=2026-05-22T08:00:00&toDate=2026-05-22T18:00:00

#### Combined: Drivers + Regions + Dates
GET - http://localhost:8080/api/analytics?driverIds=1,5&regions=NORTH&fromDate=2026-05-22T08:00:00&toDate=2026-05-22T18:00:00

#### Query for all delivery events (default fallback)
GET - http://localhost:8080/api/analytics

### Metrics
#### Request Parameters

| Field          |             Type | Required | Description                                                                                  |
|----------------|-----------------:|----------|----------------------------------------------------------------------------------------------|
| `driverIds`    | List of integers | No       | One or more driver IDs. Comma-separated                                                      |
| `regions`      |  List of strings | No       | One or more regions. One of: `NORTH`, `SOUTH`, `EAST`, or `WEST`. Comma-separated |
| `metricToTrack` |       string | **Yes**  | Metric to calculate. One of: `delivery_rate`, `delivered_per_day`, `total_deliveries`        |
| `fromDate`     |    LocalDateTime | No       | Filter deliveries on or after this date. Format: `2026-05-22T08:00:00`                       |
| `toDate`       |    LocalDateTime | No       | Filter deliveries on or before this date. Format: `2026-05-22T18:00:00`                      |

#### Get Delivery Rate for Drivers
GET - http://localhost:8080/api/metrics?driverIds=1,3&metricToTrack=delivery_rate

Example response:
```json
{
    "value": 0.67,
    "metricName": "delivery_rate",
    "driverIds": [1, 3],
    "regions": null,
    "fromDate": null,
    "toDate": null
}
```

#### Get Delivered Per Day by Region
GET - http://localhost:8080/api/metrics?regions=North,South&metricToTrack=delivered_avg_per_day&fromDate=2026-05-21T00:00:00&toDate=2026-05-22T23:59:59

Example response:
```json
{
    "value": 12.5,
    "metricName": "delivered_avg_per_day",
    "driverIds": null,
    "regions": ["NORTH", "SOUTH"],
    "fromDate": "2026-05-21T00:00:00",
    "toDate": "2026-05-22T23:59:59"
}
```

#### Get Total Deliveries
GET - http://localhost:8080/api/metrics?driverIds=5&metricToTrack=total_deliveries

Example response:
```json
{
   "value": 4,
   "metricName": "total_deliveries",
   "driverIds": [5],
   "regions": null,
   "fromDate": null,
   "toDate": null
}
```

### Bonus SQS Email Notification
![SQS Email upon deliveryEvent](./SQSEmail.PNG)
