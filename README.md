# Spring Boot REST API Template

A clean, minimal Spring Boot 3 REST API template using Java 21 and Maven.

## Project Structure

```
src/
├── main/
│   ├── java/com/example/template/
│   │   ├── TemplateApplication.java       # Entry point
│   │   ├── controller/
│   │   │   ├── HealthController.java      # GET /api/health
│   │   │   └── ItemController.java        # CRUD endpoints for items
│   │   ├── service/
│   │   │   ├── ItemService.java           # Service interface
│   │   │   └── ItemServiceImpl.java       # In-memory implementation
│   │   ├── model/
│   │   │   └── Item.java                  # Domain model
│   │   ├── dto/
│   │   │   ├── CreateItemRequest.java     # POST request body with validation
│   │   │   ├── ItemResponse.java          # Item response body
│   │   │   ├── HealthResponse.java        # Health response body
│   │   │   └── ErrorResponse.java         # Structured error body
│   │   └── exception/
│   │       ├── ItemNotFoundException.java # Domain exception
│   │       └── GlobalExceptionHandler.java# @RestControllerAdvice
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/example/template/
        ├── controller/
        │   ├── HealthControllerTest.java
        │   └── ItemControllerTest.java    # MockMvc tests
        └── service/
            └── ItemServiceTest.java       # Unit tests
```

## Prerequisites

- Java 21
- Maven 3.9+
- Node.js 18+ and npm (required for AWS CDK)

## AWS CDK Setup

Install the AWS CDK CLI globally before deploying infrastructure:

```bash
npm install -g aws-cdk
cdk --version
```

## Run Locally

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

## Run Tests

```bash
mvn test
```

## API Endpoints

### Health

```bash
curl http://localhost:8080/api/health
```

```json
{ "status": "UP", "version": "1.0.0" }
```

### List all items

```bash
curl http://localhost:8080/api/items
```

```json
[
  { "id": 1, "name": "Widget", "description": "A useful widget", "price": 9.99 },
  { "id": 2, "name": "Gadget", "description": "A handy gadget", "price": 24.99 },
  { "id": 3, "name": "Doohickey", "description": "A mysterious doohickey", "price": 4.99 }
]
```

### Get item by ID

```bash
curl http://localhost:8080/api/items/1
```

```json
{ "id": 1, "name": "Widget", "description": "A useful widget", "price": 9.99 }
```

### Create an item

```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "Thingamajig", "description": "A new thing", "price": 12.50}'
```

```json
{ "id": 4, "name": "Thingamajig", "description": "A new thing", "price": 12.5 }
```

### Validation error example

```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "", "price": -1}'
```

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/items",
  "timestamp": "2024-01-01T00:00:00Z",
  "fieldErrors": {
    "name": "Name is required",
    "price": "Price must be positive"
  }
}
```

## CI/CD

GitHub Actions runs on every push and pull request to `main`. See `.github/workflows/ci.yml`.

---

## First-Time Deployment

### 1. Install tools

- [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/install-cliv2.html)
- [Docker](https://docs.docker.com/get-docker/)
- kubectl
- Node.js 18+ and npm
- AWS CDK CLI: `npm install -g aws-cdk`

### 2. Configure AWS credentials

```bash
aws configure
```

Enter your Access Key ID, Secret Access Key, region (`eu-central-1`), and output format (`json`).
Verify with:

```bash
aws sts get-caller-identity
```

Note the `Account` value — you'll need it in the next step.

### 3. Install CDK dependencies

```bash
cd cdk
npm install
```

### 4. Bootstrap CDK (one-time per AWS account/region)

```bash
cdk bootstrap aws://YOUR_ACCOUNT_ID/eu-central-1
```

### 5. Deploy all stacks

```bash
cdk deploy --all
```

This provisions three stacks (EKS cluster creation takes ~20–30 minutes):

- **EcrStack** — ECR repository for Docker images
- **EksStack** — VPC, EKS cluster, and node group
- **GitHubActionsStack** — IAM role with OIDC trust for GitHub Actions

At the end of the deploy, CDK prints a `GitHubActionsRoleArn` output. Copy that value.

### 6. Configure GitHub Actions secret

1. Go to your GitHub repository → **Settings** tab
2. In the left sidebar under **Security**, click **Secrets and variables** → **Actions**
3. Click **New repository secret** and add:
   - **Name:** `AWS_ROLE_ARN`
   - **Value:** the `GitHubActionsRoleArn` ARN from Step 5 (e.g. `arn:aws:iam::123456789012:role/GitHubActionsRole`)

### 7. Trigger the first deployment

Push to `main` to kick off the GitHub Actions pipeline:

```bash
git push origin main
```

Watch progress in the **Actions** tab of your GitHub repository.

### 8. Get the application URL

```bash
aws eks update-kubeconfig --name aws-java-template --region eu-central-1
kubectl get ingress
```

The `ADDRESS` column shows the public load balancer URL.

---

## Teardown (cut costs when not in use)

> **Warning:** This permanently deletes all deployed resources. Docker images in ECR will also be deleted.

### Delete application resources from Kubernetes

```bash
aws eks update-kubeconfig --name aws-java-template --region eu-central-1
kubectl delete -f k8s/
```

### Destroy all CDK stacks

```bash
cd cdk
cdk destroy --all
```

Confirm each stack deletion when prompted. Order of deletion is handled automatically.

### (Optional) Remove CDK bootstrap resources

The bootstrap stack (`CDKToolkit`) is shared across all CDK apps in the account/region. Only remove it if you are no longer using CDK in this account:

```bash
aws cloudformation delete-stack --stack-name CDKToolkit --region eu-central-1
```

Then manually delete the S3 bucket named `cdk-hnb659fds-assets-YOUR_ACCOUNT_ID-eu-central-1` from the AWS console (it must be emptied first).
