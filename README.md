# 📦 Driver Delivery Application
This application is built to intake a CSV file containing a list of drivers and information about them.

A set of API endpoints can be used to then record delivery events and a third API can be used to query the data and find out more information.

## First Thoughts
The document specifies we are building the application for a logistics company, I took this to mean the company itself and not for consumers to use. This made me choose availability over consistency in the CAP theorem. Partition Tolerance we have to account always.

One of my first thoughts was to use a RDS since the ID of the driver is used in both the DB for drivers and also in the package delivery DB. Their ID is the PK. I used postgres in AWS for this as I have used it before. 

I was going to try to use a package for reading the CSV file, but instead I looked back at notes from college (yes I saved every lecture slide), on buffered reader and file inputs. I thought using a package would be more robust and reliable than what I could do alone, but the FileReader did just fine given the simple data.

For querying the data, given the example searches on the document. I thought of elasticsearch, but seems super overkill for a POC. 

I did a bit extra work in case this app was for consumers. I added SQS to receive delivery events, which fans out to SNS through a Lambda consumer to notify the customers. I only got email working, as a notification. I asked for an SMS limit increase, but AWS support never got around to it. You can also do app notification, but there is no UI for this POC to enable that. 

As well, if this app was for consumers, I would prioritise consistency of the information over availability. Albeit, many times An Post hs told me my package is in transit, when yesterday it said it was delivered, yet I always get my package somehow. So everyone expects this data to be slightly inacurate. Figured an innacurate reading is better than none at all. 

## Queries
I referenced this Spring Boot JPA documentation: https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html as the IntelliJ editor gave me hints in the <Driver/DeliveryEvent>Repository method were so simple with no body.

Given the explicit instructions: "A query should define", and not "must", I thought there might be some flexibility in what info a user queries with. A user may not specify dates (given a default interval), or region and just want a big overview.

## AI
I built and iterated over the controller, service and repository directories myself. I commented there my thoughts as I went through to give a good picture of my thought process. Any files generated with AI, like the token refresh classes to save me from refreshing my access token every 15mins, are explicitly marked as AI generated.

Our company does encourage the use of AI, so to me not using it like one would for documentation, would be a mistake too. But not admitting to using it would be a lie. It's a tool like any other and I did use it to springboard ideas and ensure I was doing best practices (eg. how to hand this over and not expose my API keys, queue links on github)

As I expected to not be able to access my work laptop, the downloaded packages over the years like Brew, JVM, ZSH terminal etc... I did this on my personal laptop. I didn't have anything downloaded on this, so I ocassionally had to use AI to triage errors in what I needed to install. 

## Setup

### Reqs:
1. Need an AWS acct
2. Postman acct to use the API endpoints
2. Java 17
3. Maven

### Steps:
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
    "phone": 0871122334,
    "region": "NORTH"
}
```

#### Upload Driver CSV
POST - http://localhost:8080/api/import

See files in github (root folder) for small and large dataset.

---

### Delivery Events
#### Create Delivery Event
POST - http://localhost:8080/api/events

### Request Body

| Field       | Type               | Description                                                                           |
|-------------|--------------------|---------------------------------------------------------------------------------------|
| `packageId` | UUID (Long in dev) | The package identifier. Will fail if invalid.                                         |
| `driverId`  | string             | Valid driver ID. Request fails if driver not found.                                   |
| `status`    | string             | Delivery status. One of: `PICKED_UP`, `IN_TRANSIT`, `DELIVERED`, `FAILED`, `RETURNED` |
| `timestamp` | timestamp          | Created automatically server-side. Overwritten if specified.                          |

Example request body:
```
{
"packageId": 150000000,
"driverId": 1,
"status": "PICKED_UP",
"timestamp": "2026-05-21T17:45:00.000Z"
}
```

---

### Analytics
#### Query by Driver(s)
GET - http://localhost:8080/api/analytics?driverIds=1,2

#### Query by Regions(s)
GET - http://localhost:8080/api/analytics?regions=North,West

#### Query by Driver(s) & Region(s)
GET - http://localhost:8080/api/analytics?driverIds=1,2&regions=North

#### Query for all delivery events (default fallback)
GET - http://localhost:8080/api/analytics

### Query Params
| Field       | Type               | Required | Description                                                                       |
|-------------|--------------------:|----------|-----------------------------------------------------------------------------------|
| `driverIds` | List of integers   | No       | One or more driver IDs. Comma-separated                 |
| `regions`   | List of strings    | No       | One or more regions. One of: `NORTH`, `SOUTH`, `EAST`, or `WEST`. Comma separated |

### Stats:
ID of each driver in each region:
NORTH: 1
SOUTH: 2
EAST: 3
WEST: 5, 6, 7
ALL regions: 4, 8