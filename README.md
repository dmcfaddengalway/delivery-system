# 📦 Driver Delivery Application
This application is built to intake a CSV file containing a list of drivers and information about them.

A set of API endpoints can be used to then record delivery events and a third API can be used to query the data and find out more information.

## First Thoughts
The document specifies we are building the application for a logistics company, I took this to mean the company itself and not for consumers to use.

One of my first thoughts was to use a RDS since the ID of the driver is used in both the DB for drivers and also in the package delivery DB. Their ID is the PK. I used postgres in AWS for this as I have used it before.

I was going to try to use a package for reading the CSV file, but instead I looked back at notes from college (yes I saved every lecture slide), on buffered reader and file inputs. I thought using a package would be more robust and reliable than what I could do alone, but the FileReader did just fine with the simple data structure.

I did do a bit of extra work with AWS in the case that this app was for consumers. When a DeliveryEvent is made, it gets published to a SQS queue, this then is picked up by a Lambda and fans out via SNS to customers through email. I only got email working, as a notification. I asked for an SMS limit increase, but AWS support never got around to it. You can also do app notification, but there is no UI for this POC to enable that. 

As well, if this app was for consumers, I would prioritise consistency of the information over availability. Albeit, many times An Post has told me my package is in transit, when yesterday it said it was delivered, yet I always get my package somehow. So everyone expects this data to be slightly inaccurate. Figured an inaccurate reading is better than none at all.

## Queries
I referenced this Spring Boot JPA documentation: https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html for the queries and how to name the methods.

Given the explicit instructions: "A query should define", and not "must", I thought there might be some flexibility in what info a user queries with. A user may not specify dates (should have a default fallback though), or region and just want a big overview of every deliveryEvent.

## AI
I built and iterated over the controller, service and repository directories myself. I commented there my thoughts as I went through to give a good picture of my thought process. Any files generated with AI, like the token refresh classes (as they are QoL), are explicitly marked as AI generated. The tables in this README.md are AI generated. I followed the pattern used on the Hacker news API github page.

Our company does encourage the use of AI, so to me, not using it would not demonstrate my ability to use appropriate and relevant tools. But not admitting to using it would be a lie. I still also need to demonstrate my programming abilities through the project though. It's a tool like any other and I did use it to springboard ideas and ensure I was doing best practices (eg. how to hand this over and not expose my API keys, queue links on github).

As I used my personal laptop for this coding challenge and not my work laptop, which has a more complete development environment from over the past few years like Brew, JVM, ZSH terminal. I did run into installation and setup issues, so I occasionally used AI to triage errors in installing drivers, packages, and general set up. 

## Setup

### Reqs:
1. AWS acct (w/ RDS, SQS permission)
2. Postman acct to use the API endpoints
3. Java 17
4. Maven

### Steps:
1. Clone the repo
2. Copy `.env.example` to `.env`
3. Fill in the AWS values (will share in email)
4. export AWS_SQS_QUEUE_URL="your-queue-url"
   export AWS_REGION="us-east-1"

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
```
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

See files in github (root folder) for dataset. I had AI generate me a CSV dataset. 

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
```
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
#### Request Body

| Field       |               Type | Required | Description                                                                                   |
|-------------|-------------------:|----------|-----------------------------------------------------------------------------------------------|
| `driverIds` |   List of integers | No       | One or more driver IDs. Comma-separated                                                       |
| `regions`   |    List of strings | No       | One or more regions. One of: `NORTH`, `SOUTH`, `EAST`, or `WEST`. Comma separated or repeated |
| `fromDate`  | ISO 8601 timestamp | No       | Filter deliveries on or after this date. Format: `2026-05-22T08:00:00`                        |
| `toDate`    | ISO 8601 timestamp | No       | Filter deliveries on or before this date. Format: `2026-05-22T18:00:00`                       |

#### Total Deliveries (no driver, no region filter)
GET - https://localhost:8080/api/metrics

Example response:
```
{
    "region": [],
    "totalNumOfDeliveries": 49,
    "totalDelivered": 10,
    "totalFailed": 5,
    "driverId": null
}
```

#### Metrics filtered by driver. NOT filtered by region
GET - https://localhost:8080/api/metrics?driverIds=1

#### Metrics filtered by region. NOT filtered by driver
GET - https://localhost:8080/api/metrics?regions=North

#### Metrics filtered by driver AND region
GET - https://localhost:8080/api/metrics?driverIds=1,3&regions=North

### Bonus SQS Email Notification
![SQS Email upon deliveryEvent](./SQSEmail.PNG)

