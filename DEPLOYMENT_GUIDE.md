# Deployment Guide - Score Service

A comprehensive guide for deploying the Score Service to AWS Lambda with DynamoDB.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Local Setup](#local-setup)
3. [Build and Test](#build-and-test)
4. [Manual Deployment](#manual-deployment)
5. [GitHub Actions Deployment](#github-actions-deployment)
6. [Verification](#verification)
7. [Rollback](#rollback)

---

## Prerequisites

### AWS Account Setup

1. **Create AWS Account** (if not already done)
   - Go to https://aws.amazon.com
   - Click "Create an AWS Account"
   - Complete account setup

2. **Create IAM User**
   ```bash
   # In AWS Console:
   # - Go to IAM → Users → Create user
   # - User name: score-service-deployment
   # - Attach policies: 
   #   - AWSLambda_FullAccess
   #   - AmazonDynamoDBFullAccess
   #   - AmazonAPIGatewayAdministrator
   #   - CloudFormationFullAccess
   #   - IAMFullAccess
   #   - CloudWatchLogsFullAccess
   ```

3. **Create Access Keys**
   - Go to Users → score-service-deployment → Security credentials
   - Create access key
   - Save Access Key ID and Secret Access Key

### Local Tools

```bash
# Install Java 21
# Check: java -version

# Install Maven (v3.9.0+)
# Check: mvn -version

# Install AWS CLI v2
# https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html
# Check: aws --version

# Install AWS SAM CLI
# https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-install.html
# Check: sam --version

# Install Docker (optional, for SAM local)
# https://www.docker.com/products/docker-desktop
```

---

## Local Setup

### 1. Configure AWS CLI

```bash
# Configure AWS credentials
aws configure

# You'll be prompted for:
# AWS Access Key ID: [paste your access key]
# AWS Secret Access Key: [paste your secret key]
# Default region name: us-east-1
# Default output format: json

# Verify configuration
aws sts get-caller-identity
# Output should show your Account ID, User ARN, and UserId
```

### 2. Clone and Setup Project

```bash
# Clone repository
git clone https://github.com/your-org/score-service.git
cd score-service

# Verify project structure
ls -la
# Should see: pom.xml, template.yaml, README.md, etc.
```

---

## Build and Test

### 1. Build the Project

```bash
# Full build with tests
mvn clean package

# Output should show:
# [INFO] Building jar: .../target/score-service.jar
# [INFO] BUILD SUCCESS

# Verify artifact
ls -lh target/score-service.jar
# Should be around 30-50 MB
```

### 2. Run Local Spring Boot

```bash
# Start the application
mvn spring-boot:run

# In another terminal, test endpoints:
curl http://localhost:8080/api/health
# Should return: {"status":"UP","service":"score-service",...}

# Test create score
curl -X POST http://localhost:8080/api/points \
  -H "Content-Type: application/json" \
  -d '{"userId":"test-user","points":100,"description":"test"}'

# Stop the application: Ctrl+C
```

### 3. Test Lambda Locally (Optional)

```bash
# Build first
mvn clean package

# Start SAM local API
sam local start-api

# In another terminal:
curl http://127.0.0.1:3000/health

# Stop SAM: Ctrl+C
```

---

## Manual Deployment

### Step 1: Build for Deployment

```bash
# Clean build
mvn clean package

# Verify JAR exists and is correct size
file target/score-service.jar
```

### Step 2: Deploy DynamoDB and Lambda

```bash
# Deploy to development environment
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name score-service-dev \
  --parameter-overrides Environment=dev \
  --capabilities CAPABILITY_IAM \
  --region us-east-1

# This will:
# - Create DynamoDB table (scores-dev)
# - Create Lambda function
# - Create API Gateway
# - Create IAM role
# - Create CloudWatch log group

# Wait for deployment to complete (usually 2-5 minutes)
# Status: CREATE_IN_PROGRESS → CREATE_COMPLETE
```

### Step 3: Get API Endpoint

```bash
# Get the API Gateway endpoint
aws cloudformation describe-stacks \
  --stack-name score-service-dev \
  --region us-east-1 \
  --query 'Stacks[0].Outputs' \
  --output table

# Output includes:
# - ApiEndpoint: https://xxx.execute-api.us-east-1.amazonaws.com/dev
# - ScoreLambdaFunctionName: score-service-dev
# - ScoresTableName: scores-dev
```

### Step 4: Test the Deployed API

```bash
# Set API endpoint (replace with your actual endpoint)
API_ENDPOINT="https://xxx.execute-api.us-east-1.amazonaws.com/dev"

# Test health check
curl -X GET "$API_ENDPOINT/health"

# Create a score
curl -X POST "$API_ENDPOINT/api/points" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-prod-1",
    "points": 500,
    "description": "First production score"
  }'

# Verify with GET
curl -X GET "$API_ENDPOINT/api/points/user-prod-1"

# Update the score
curl -X PUT "$API_ENDPOINT/api/points/user-prod-1" \
  -H "Content-Type: application/json" \
  -d '{"points": 750}'

# Add more points
curl -X POST "$API_ENDPOINT/api/points/user-prod-1/add" \
  -H "Content-Type: application/json" \
  -d '{"pointsToAdd": 100}'
```

### Step 5: Deploy to Production

```bash
# Same process, different stack name
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name score-service-prod \
  --parameter-overrides Environment=prod \
  --capabilities CAPABILITY_IAM \
  --region us-east-1

# Get production endpoint
aws cloudformation describe-stacks \
  --stack-name score-service-prod \
  --region us-east-1 \
  --query 'Stacks[0].Outputs[?OutputKey==`ApiEndpoint`].OutputValue' \
  --output text
```

---

## GitHub Actions Deployment

### 1. Setup GitHub Repository

```bash
# Initialize git repository (if not already done)
git init

# Add remote
git remote add origin https://github.com/your-org/score-service.git

# Create main and develop branches
git checkout -b main
git checkout -b develop
```

### 2. Configure GitHub Secrets

1. Go to GitHub repository
2. Settings → Secrets and variables → Actions
3. Create secrets:
   - `AWS_ACCESS_KEY_ID`: Your IAM user's access key
   - `AWS_SECRET_ACCESS_KEY`: Your IAM user's secret key

### 3. Push Code and Trigger Pipeline

```bash
# Commit all changes
git add .
git commit -m "Initial commit: Score Service with Lambda and DynamoDB"

# Push to develop (triggers dev deployment)
git push origin develop

# Or push to main (triggers prod deployment)
git push origin main
```

### 4. Monitor Deployment

1. Go to GitHub repository
2. Click "Actions" tab
3. View the running workflow
4. Check logs for any errors
5. Wait for completion (usually 3-5 minutes)

---

## Verification

### Check CloudFormation Stack

```bash
# List all stacks
aws cloudformation list-stacks \
  --region us-east-1 \
  --query 'StackSummaries[?contains(StackName, `score-service`)].{Name:StackName,Status:StackStatus}' \
  --output table

# Get stack events (useful for debugging)
aws cloudformation describe-stack-events \
  --stack-name score-service-dev \
  --region us-east-1 \
  --query 'StackEvents[*].[Timestamp,ResourceStatus,ResourceType,LogicalResourceId]' \
  --output table
```

### Check Lambda Function

```bash
# Get function details
aws lambda get-function \
  --function-name score-service-dev \
  --region us-east-1

# Get function configuration
aws lambda get-function-configuration \
  --function-name score-service-dev \
  --region us-east-1 \
  --query '{FunctionName:FunctionName,Runtime:Runtime,MemorySize:MemorySize,Timeout:Timeout,Environment:Environment}'
```

### Check DynamoDB Table

```bash
# List tables
aws dynamodb list-tables --region us-east-1

# Get table details
aws dynamodb describe-table \
  --table-name scores-dev \
  --region us-east-1 \
  --query 'Table.{Name:TableName,Status:TableStatus,ItemCount:ItemCount,Keys:KeySchema}' \
  --output table

# Scan items (caution: can be expensive for large tables)
aws dynamodb scan \
  --table-name scores-dev \
  --region us-east-1 \
  --limit 10
```

### Check CloudWatch Logs

```bash
# View recent logs
aws logs tail /aws/lambda/score-service-dev \
  --follow \
  --region us-east-1

# Get log groups
aws logs describe-log-groups \
  --region us-east-1 \
  --query 'logGroups[?contains(logGroupName, `score-service`)].logGroupName' \
  --output table
```

### Check API Gateway

```bash
# Get all APIs
aws apigateway get-rest-apis \
  --region us-east-1 \
  --query 'items[*].[name,id,createdDate]' \
  --output table

# Get stages
aws apigateway get-stages \
  --rest-api-id <api-id-from-above> \
  --region us-east-1 \
  --query 'item[*].[stageName,deploymentId,lastUpdatedDate]' \
  --output table
```

---

## Rollback

### Rollback CloudFormation Stack

```bash
# If something went wrong, rollback the stack
# This will revert to the previous working state

aws cloudformation delete-stack \
  --stack-name score-service-dev \
  --region us-east-1

# Monitor the deletion
aws cloudformation wait stack-delete-complete \
  --stack-name score-service-dev \
  --region us-east-1

# Or redeploy with previous code
git checkout <previous-commit>
mvn clean package
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name score-service-dev \
  --parameter-overrides Environment=dev \
  --capabilities CAPABILITY_IAM \
  --region us-east-1
```

### Rollback GitHub Deployment

```bash
# Revert to previous commit
git revert <commit-hash>

# Push to trigger new deployment
git push origin main

# Or manually redeploy from AWS Console if urgent
```

---

## Cleanup

### Delete AWS Resources

```bash
# Delete development stack
aws cloudformation delete-stack \
  --stack-name score-service-dev \
  --region us-east-1

# Delete production stack
aws cloudformation delete-stack \
  --stack-name score-service-prod \
  --region us-east-1

# Monitor deletion
aws cloudformation list-stacks \
  --region us-east-1 \
  --query 'StackSummaries[?contains(StackName, `score-service`)].{Name:StackName,Status:StackStatus}'
```

---

## Troubleshooting

### Build Fails
```bash
# Clear Maven cache
mvn clean install -U

# Check Java version
java -version # Should be Java 21+

# Check Maven version
mvn -version # Should be 3.9.0+
```

### Deployment Fails
```bash
# Check IAM permissions
aws iam get-user

# Verify CloudFormation capabilities
aws cloudformation validate-template --template-body file://template.yaml

# Check AWS CLI credentials
aws sts get-caller-identity
```

### Lambda Errors
```bash
# View Lambda function logs
aws logs tail /aws/lambda/score-service-dev --follow

# Test Lambda directly
aws lambda invoke \
  --function-name score-service-dev \
  --payload '{"path":"/health","httpMethod":"GET"}' \
  --region us-east-1 \
  response.json && cat response.json
```

---

## Next Steps

1. ✅ Deployment complete!
2. Update Postman collection with your API endpoint
3. Configure additional alarms and monitoring
4. Set up automated backups for DynamoDB
5. Implement custom domain names
6. Add API authentication (API keys, OAuth2)
7. Set up API rate limiting

---

**Last Updated**: June 2026
**Version**: 1.0.0
