# Score Service - Spring Boot AWS Lambda with DynamoDB

A production-ready Spring Boot application that runs on AWS Lambda with API Gateway and DynamoDB. This project demonstrates a complete end-to-end flow from local development to AWS resource creation.

## 📋 Project Overview

- **Framework**: Spring Boot 3.3.0
- **Java Version**: Java 21 (LTS)
- **AWS Services**: Lambda, API Gateway, DynamoDB, CloudFormation
- **Build Tool**: Maven 3.9.0+
- **IaC**: CloudFormation + SAM (Serverless Application Model)
- **CI/CD**: GitHub Actions
- **Database**: AWS DynamoDB (NoSQL)

## 🚀 Features

- ✅ Spring Boot REST API endpoints
- ✅ AWS Lambda handler for serverless execution
- ✅ DynamoDB for persistent data storage
- ✅ API Gateway integration
- ✅ CloudFormation/SAM templates for infrastructure as code
- ✅ GitHub Actions CI/CD pipeline
- ✅ Comprehensive error handling and logging
- ✅ Postman collection for API testing
- ✅ Health check and monitoring endpoints

## 📁 Project Structure

```
score-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/scoreservice/
│   │   │   ├── ScoreServiceApplication.java          # Main application entry
│   │   │   ├── controller/
│   │   │   │   └── PointsController.java             # REST endpoints
│   │   │   ├── service/
│   │   │   │   ├── ScoreService.java                 # Business logic
│   │   │   │   └── HealthCheckService.java           # Health checks
│   │   │   ├── lambda/
│   │   │   │   └── StreamLambdaHandler.java          # Lambda handler
│   │   │   ├── model/
│   │   │   │   └── Score.java                        # DynamoDB entity
│   │   │   └── repository/
│   │   │       └── ScoreRepository.java              # DynamoDB operations
│   │   └── resources/
│   │       └── application.properties                 # Configuration
│   └── test/                                          # Unit tests
├── .github/workflows/
│   └── deploy.yml                                     # GitHub Actions CI/CD
├── template.yaml                                      # SAM/CloudFormation template
├── pom.xml                                            # Maven dependencies
├── Score_Service_API.postman_collection.json          # Postman collection
└── README.md                                          # This file
```

## 🔧 Prerequisites

### Required
- Java 21 JDK
- Maven 3.9.0+
- AWS Account with IAM User credentials
- AWS CLI v2 installed and configured
- AWS SAM CLI installed

### Optional
- Docker (for local testing)
- Postman (for API testing)
- Git (for version control)

## 📝 Setup & Configuration

### 1. Local Development Setup

```bash
# Clone the repository
git clone https://github.com/your-org/score-service.git
cd score-service

# Build the project
mvn clean package

# Run locally (Spring Boot)
mvn spring-boot:run

# Access the API
curl http://localhost:8080/api/health
```

### 2. AWS Configuration

```bash
# Configure AWS CLI with your credentials
aws configure
# Enter:
# AWS Access Key ID: <your-access-key>
# AWS Secret Access Key: <your-secret-key>
# Default region: us-east-1
# Default output format: json

# Verify configuration
aws sts get-caller-identity
```

### 3. Building for Lambda

```bash
# Build the JAR file optimized for Lambda
mvn clean package

# Verify the artifact
ls -lh target/score-service.jar
```

## 🌐 API Endpoints

### Health & Status
- `GET /health` - Service health check
- `GET /api/status` - Service status with runtime info

### Score Operations
- `POST /api/points` - Create a new score entry
- `GET /api/points/{userId}` - Get user's score
- `PUT /api/points/{userId}` - Update user's score
- `POST /api/points/{userId}/add` - Add points to user's score
- `DELETE /api/points/{userId}` - Delete user's score
- `GET /api/points` - Get endpoint information

### Example Requests

#### Create a Score
```bash
curl -X POST http://localhost:8080/api/points \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "points": 100,
    "description": "Initial score"
  }'
```

#### Get User Score
```bash
curl -X GET http://localhost:8080/api/points/user123
```

#### Update Score
```bash
curl -X PUT http://localhost:8080/api/points/user123 \
  -H "Content-Type: application/json" \
  -d '{
    "points": 250
  }'
```

#### Add Points
```bash
curl -X POST http://localhost:8080/api/points/user123/add \
  -H "Content-Type: application/json" \
  -d '{
    "pointsToAdd": 50
  }'
```

#### Delete Score
```bash
curl -X DELETE http://localhost:8080/api/points/user123
```

## 📊 DynamoDB Schema

**Table Name**: `scores-{environment}`
**Partition Key**: `userId` (String)

**Attributes**:
- `userId` (String) - User identifier (Partition Key)
- `points` (Number) - User's points
- `description` (String) - Description of the score
- `createdAt` (String) - Timestamp when created (ISO format)
- `updatedAt` (String) - Last update timestamp (ISO format)

**Billing Mode**: Pay per request (On-demand)

## 🚢 Deployment

### Local Lambda Testing (SAM)

```bash
# Build the project first
mvn clean package

# Test locally with SAM
sam local start-api

# Test the endpoint
curl http://127.0.0.1:3000/health
```

### Deploy to AWS (Development)

```bash
# Deploy to AWS using CloudFormation
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name score-service-dev \
  --parameter-overrides Environment=dev \
  --capabilities CAPABILITY_IAM \
  --region us-east-1

# Get the API endpoint
aws cloudformation describe-stacks \
  --stack-name score-service-dev \
  --region us-east-1 \
  --query 'Stacks[0].Outputs[?OutputKey==`ApiEndpoint`].OutputValue' \
  --output text
```

### Deploy to AWS (Production)

```bash
# Deploy to production
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name score-service-prod \
  --parameter-overrides Environment=prod \
  --capabilities CAPABILITY_IAM \
  --region us-east-1

# Verify deployment
aws cloudformation describe-stacks \
  --stack-name score-service-prod \
  --region us-east-1 \
  --query 'Stacks[0].Outputs'
```

### Using GitHub Actions

1. **Set up GitHub Secrets**:
   - `AWS_ACCESS_KEY_ID`: Your AWS access key
   - `AWS_SECRET_ACCESS_KEY`: Your AWS secret key

2. **Push to GitHub**:
   ```bash
   git push origin main    # Deploys to production
   git push origin develop # Deploys to development
   ```

3. **Monitor Deployment**:
   - Go to Actions tab in GitHub
   - View workflow run logs
   - Check CloudFormation stack in AWS Console

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### API Testing with Postman

1. **Import the Postman collection**:
   - Open Postman
   - Click "Import" → "File" → Select `Score_Service_API.postman_collection.json`

2. **Set the BASE_URL variable**:
   - Local: `http://localhost:8080`
   - AWS: `https://{api-id}.execute-api.us-east-1.amazonaws.com/dev`

3. **Run the requests** in the collection

### Manual Testing
```bash
# Health check
curl -X GET http://localhost:8080/api/health

# Create score
curl -X POST http://localhost:8080/api/points \
  -H "Content-Type: application/json" \
  -d '{"userId":"user1","points":100,"description":"test"}'

# Get score
curl -X GET http://localhost:8080/api/points/user1

# Update score
curl -X PUT http://localhost:8080/api/points/user1 \
  -H "Content-Type: application/json" \
  -d '{"points":150}'

# Delete score
curl -X DELETE http://localhost:8080/api/points/user1
```

## 📊 CloudFormation Resources

The `template.yaml` creates:

1. **Lambda Function**
   - Name: `score-service-{environment}`
   - Runtime: Java 21
   - Memory: 512 MB
   - Timeout: 60 seconds

2. **DynamoDB Table**
   - Name: `scores-{environment}`
   - Partition Key: `userId`
   - Billing: On-demand

3. **API Gateway**
   - Stage: `{environment}`
   - Tracing enabled
   - Logging enabled

4. **IAM Role**
   - Permissions for Lambda execution
   - DynamoDB read/write access

5. **CloudWatch**
   - Log groups with 30-day retention
   - Alarms for errors and throttling

## 📈 Monitoring & Logs

### View Lambda Logs
```bash
# Real-time logs
aws logs tail /aws/lambda/score-service-dev --follow

# Get specific logs
aws logs describe-log-streams \
  --log-group-name /aws/lambda/score-service-dev \
  --region us-east-1
```

### CloudWatch Metrics
- **Lambda**: Invocations, Duration, Errors, Throttles
- **DynamoDB**: ConsumedReadCapacity, ConsumedWriteCapacity, UserErrors

### AWS Console
1. Go to Lambda → Functions → score-service-{environment}
2. Monitor tab shows metrics and logs
3. CloudWatch → Logs for detailed logs

## 🔐 Security Best Practices

- ✅ IAM roles with least privilege
- ✅ Encrypted DynamoDB streams
- ✅ API Gateway request validation
- ✅ CloudWatch logging for audit trail
- ✅ Environment-specific deployments
- ✅ No hardcoded credentials in code

## 🔄 CI/CD Pipeline

The GitHub Actions workflow:

1. **Build**: Compile and run tests on every push
2. **Test**: Run unit tests and generate reports
3. **Deploy Dev**: Deploy to development on develop branch
4. **Deploy Prod**: Deploy to production on main branch
5. **Smoke Tests**: Run basic health checks after deployment
6. **Release**: Create GitHub release on successful prod deployment

## 📚 Dependencies

### Core
- Spring Boot 3.3.0
- Java 21 LTS

### AWS
- AWS Lambda Java Core 1.2.3
- AWS Lambda Java Events 3.11.4
- AWS SDK v2 (Core, DynamoDB) 2.24.13

### Utilities
- Gson 2.10.1
- Lombok (optional)

## 🐛 Troubleshooting

### Build Issues
```bash
# Clean and rebuild
mvn clean package -U

# Skip tests if blocked
mvn package -DskipTests
```

### Deployment Issues
```bash
# Check CloudFormation events
aws cloudformation describe-stack-events \
  --stack-name score-service-dev \
  --region us-east-1

# Check Lambda function
aws lambda get-function --function-name score-service-dev

# Test Lambda locally
sam local invoke ScoreServiceFunction -e events/event.json
```

### DynamoDB Issues
```bash
# List DynamoDB tables
aws dynamodb list-tables --region us-east-1

# Check table details
aws dynamodb describe-table \
  --table-name scores-dev \
  --region us-east-1

# Scan items (small tables only)
aws dynamodb scan \
  --table-name scores-dev \
  --region us-east-1
```

## 📞 Support

For issues and questions:
1. Check the troubleshooting section
2. Review CloudFormation and Lambda logs
3. Verify AWS credentials and permissions
4. Check if DynamoDB table exists

## 📄 License

MIT License - See LICENSE file for details

## 🔗 Useful Links

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [AWS Lambda Best Practices](https://docs.aws.amazon.com/lambda/latest/dg/best-practices.html)
- [DynamoDB Developer Guide](https://docs.aws.amazon.com/dynamodb/)
- [AWS SAM Documentation](https://docs.aws.amazon.com/serverless-application-model/)
- [CloudFormation Documentation](https://docs.aws.amazon.com/cloudformation/)

## 👨‍💻 Next Steps

1. **Customize**: Modify endpoints and business logic for your use case
2. **Add Authentication**: Implement API Key or OAuth2
3. **Add More Features**: Extend DynamoDB operations
4. **Configure Alerts**: Set up SNS notifications
5. **Scale**: Adjust Lambda memory and DynamoDB provisioning
6. **Monitor**: Set up CloudWatch dashboards

---

**Last Updated**: June 2026
**Version**: 1.0.0


## Prerequisites

- **Java 21** or later
- **Maven 3.6+**

## Project Structure

```
score-service/
├── src/main/java/com/example/scoreservice/
│   ├── ScoreServiceApplication.java       (Main application entry point)
│   └── controller/
│       └── PointsController.java          (REST controller with GET endpoints)
├── src/main/resources/
│   └── application.properties             (Spring Boot configuration)
└── pom.xml                                (Maven build configuration)
```

## Getting Started

### 1. Build the Project

```bash
cd score-service
mvn clean package
```

### 2. Run the Application

Using Maven plugin:
```bash
mvn spring-boot:run
```

Or run the JAR file directly:
```bash
java -jar target/score-service-1.0.0.jar
```

The application will start on **http://localhost:8080**

## API Endpoints

### 1. Get Total Points
```
GET /api/points
```
**Response:**
```json
{
  "points": 100,
  "message": "Total points retrieved successfully"
}
```

### 2. Get Points by User ID
```
GET /api/points/{userId}
```
**Example:**
```
GET /api/points/user123
```
**Response:**
```json
{
  "userId": "user123",
  "points": 250,
  "message": "Points retrieved for user: user123"
}
```

### 3. Health Check
```
GET /api/health
```
**Response:**
```json
{
  "status": "UP",
  "service": "Score Service"
}
```

## Testing with cURL

```bash
# Get total points
curl http://localhost:8080/api/points

# Get points for a user
curl http://localhost:8080/api/points/john

# Health check
curl http://localhost:8080/api/health
```

## Key Features

- ✅ **Java 21** — Latest LTS version
- ✅ **Spring Boot 3.3.0** — Latest stable version
- ✅ **No Database** — Simple in-memory responses
- ✅ **Embedded Tomcat** — No external application server needed
- ✅ **Maven Build** — Convention-based project structure
- ✅ **REST API** — Clean and simple endpoints

## Configuration

Edit `src/main/resources/application.properties` to customize:
- Server port (default: 8080)
- Logging levels
- Application name

## Development

### Enable Debug Logging
In `application.properties`, change:
```properties
logging.level.com.example.scoreservice=DEBUG
```

### Hot Reload (with spring-boot-devtools)
The project includes `spring-boot-devtools` for automatic application restart during development.

## Troubleshooting

**Port Already in Use:**
```bash
# Run on a different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

**Build Errors:**
```bash
# Clear cache and rebuild
mvn clean install
```

## License

This project is provided as-is for educational purposes.
