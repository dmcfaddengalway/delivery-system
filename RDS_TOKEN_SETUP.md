# RDS IAM Authentication Token Refresh Setup

This guides you through setting up automatic RDS IAM authentication token refresh in Spring Boot. Tokens expire after 15 minutes, so we refresh them every 14 minutes automatically.

## Why This Matters

- **Before**: You manually run `aws rds generate-db-auth-token` every 15 minutes and update `application.properties`
- **After**: The app generates tokens automatically in the background every 14 minutes. No manual work needed.

## Setup Steps

### 2. Copy the Java Classes

Copy these files into your project's `config` package (adjust package name as needed):

- **RdsTokenProvider.java** - Generates and manages the token (refreshes every 14 min)
- **RdsDataSourceConfig.java** - Configures the datasource to use the token

Adjust the package name from `com.yourcompany.config` to match your actual package structure.

### 3. Update `application.properties`

Replace your hardcoded DB connection with environment variable references:

```properties
aws.rds.hostname=${RDS_HOSTNAME}
aws.rds.port=${RDS_PORT:5432}
aws.rds.username=${RDS_USERNAME}
aws.rds.database=${RDS_DATABASE}
aws.rds.region=${AWS_REGION:us-east-1}
```

Or copy from `application.properties.example`.

### 4. Set Environment Variables

Before running your app, set these env vars (use actual values):

```bash
export RDS_HOSTNAME=your-rds-endpoint.us-east-1.rds.amazonaws.com
export RDS_PORT=5432
export RDS_USERNAME=postgres
export RDS_DATABASE=postgres
export AWS_REGION=us-east-1
```

**For your AWS credentials**, the code uses `DefaultCredentialsProvider`, which looks for credentials in this order:
1. Environment variables: `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`
2. AWS credentials file: `~/.aws/credentials`
3. IAM role (if running on EC2/ECS/Lambda)

### 5. Run Your Spring Boot App

```bash
mvn spring-boot:run
```

You should see logs like:
```
[RDS Token] Token refreshed at 1684000000000
```

This confirms the token was generated. Every 14 minutes, you'll see this message again.

## How It Works

1. **RdsTokenProvider** is a Spring component that:
   - Generates the initial token when the app starts
   - Uses `@Scheduled` to refresh the token every 14 minutes automatically
   - Stores the token in an `AtomicReference` (thread-safe)

2. **RdsDataSourceConfig** creates a datasource that:
   - Calls `tokenProvider.getToken()` to get the current valid token
   - Uses it as the database password
   - Connects to your RDS instance with IAM authentication enabled

3. **Token Refresh**: Happens automatically in the background every 14 minutes (840 seconds)
   - No manual intervention needed
   - Existing connections stay alive
   - New connections use the fresh token

## For the Team (GitHub Review)

When the team reviews this on GitHub:

1. They need to set the same environment variables in their local environment
2. They also need AWS credentials with RDS permissions (or use an IAM role)
3. No hardcoded secrets in the code — everything comes from env vars

**Required IAM permissions** (for whoever connects):
```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "rds-db:connect"
      ],
      "Resource": [
        "arn:aws:rds:us-east-1:ACCOUNT_ID:db/postgres"
      ]
    }
  ]
}
```

## Troubleshooting

**"Token failed to refresh"**
- Check AWS credentials are set correctly
- Verify RDS hostname/port/username are correct
- Ensure your IAM user/role has RDS token generation permissions

**"SSL required for RDS IAM"**
- The config automatically enables SSL (`sslmode=require`)
- Your PostgreSQL driver needs SSL support (included with modern versions)

**"Connection timeout after 15 minutes"**
- This shouldn't happen — the token refreshes at 14 minutes
- If it does, check logs for refresh errors

## Notes

- This example assumes **PostgreSQL**. If using MySQL/MariaDB, adjust the JDBC URL format
- The token provider logs when it refreshes (good for debugging)
- Connection pool size is configurable in `application.properties`
- No more manual `aws rds generate-db-auth-token` commands needed!
