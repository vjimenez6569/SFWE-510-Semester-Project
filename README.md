# Wynter Market — Semester Project Phase 3

**Course:** SFWE 510 — Cloud Native Software Engineering  
**Project:** Wynter Market — E-Commerce Microservices Application  
**Phase:** 3 — Asynchronous Messaging, Distributed Tracing, and Cloud Deployment  

## About

Wynter Market is an e-commerce application built using Spring Boot microservices. Phase 3 focuses on implementing asynchronous communication between microservices, collecting and visualizing distributed traces, performing stress testing, and deploying the completed application to the cloud.

This phase builds upon the functionality implemented in Phases 1 and 2, including centralized configuration, service discovery, API routing, authentication, and authorization.

Phase 3 demonstrates:

- **Asynchronous Messaging:** Apache Kafka and Spring Cloud Stream enable event-driven communication between the Order Service and Customer Service.
- **Distributed Tracing:** Micrometer Tracing and Zipkin collect and visualize requests across microservices.
- **Stress Testing:** Gatling generates concurrent requests and measures application performance.
- **Cloud Deployment:** The completed application is deployed to AWS EC2 using Docker Compose.
- **Public Accessibility:** Nginx, DuckDNS, and Let's Encrypt provide public access through HTTPS.

## Technologies Used

| Technology | Purpose |
|---|---|
| Spring Boot | Microservice development |
| Spring Cloud Config | Centralized configuration |
| Netflix Eureka | Service discovery |
| Spring Cloud Gateway | API routing |
| Keycloak | Authentication and authorization |
| PostgreSQL | Application data storage |
| Apache Kafka | Asynchronous messaging |
| Apache Zookeeper | Kafka coordination |
| Spring Cloud Stream | Message production and consumption |
| Micrometer Tracing | Distributed trace collection |
| Zipkin | Distributed trace visualization |
| Gatling | Performance and stress testing |
| Docker Compose | Container orchestration |
| AWS EC2 | Cloud hosting |
| Nginx | Frontend hosting and reverse proxy |
| DuckDNS | Public domain name |
| Let's Encrypt | HTTPS certificate |

## Prerequisites

Make sure the following are installed:

- Java 21
- Apache Maven
- Docker and Docker Compose
- Git
- Postman (for API testing)
- AWS account (for cloud deployment)

## Project Structure

```text
WynterMarket-Semester-Project/
├── configserver/
├── eurekaserver/
├── gatewayserver/
├── product-service/
├── customer-service/
├── order-service/
├── frontend/
├── performance-tests/
├── docker/
│   ├── keycloak/
│   ├── docker-compose.yml
│   ├── docker-compose.aws.yml
│   ├── init.sql
│   └── data.sql
├── pom.xml
└── README.md
```

## Run the Application

Run the following commands from the **project root** unless otherwise specified.

### 1. Build the Application

Make sure Docker is running and the required environment variables are configured in `docker/.env`.

```powershell
mvn clean package -DskipTests
```

### 2. Build the Docker Images

```powershell
docker compose --env-file docker/.env -f docker/docker-compose.yml build
```

### 3. Start Docker Containers

```powershell
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d
```

Allow the services time to initialize and register with Eureka.

### 4. Verify Containers

```powershell
docker ps -a
```

### 5. Access the Services

| Service | Local URL |
|---|---|
| Wynter Market Frontend | http://localhost:3000 |
| Keycloak | http://localhost:8080 |
| Config Server | http://localhost:8071 |
| Eureka Dashboard | http://localhost:8073 |
| Gateway Server | http://localhost:8072 |
| Zipkin Dashboard | http://localhost:9411 |

## AWS Cloud Deployment

The completed application is deployed to an AWS EC2 instance using Docker Compose.

### Deployment Configuration

| Resource | Configuration |
|---|---|
| Cloud Provider | Amazon Web Services (AWS) |
| Service | EC2 |
| Region | US East (Ohio) — us-east-2 |
| Instance Type | m7i-flex.large |
| Operating System | Ubuntu 24.04 LTS |
| Memory | 8 GiB |
| Storage | 40 GiB |
| Public Domain | wyntermarket.duckdns.org |
| Reverse Proxy | Nginx |
| HTTPS Certificate | Let's Encrypt |

The AWS deployment uses an additional Docker Compose configuration file to configure memory allocation, authentication URLs, and deployment-specific settings.

### Start the AWS Deployment

From the project directory on the EC2 instance:

```bash
mvn clean package -DskipTests

docker compose --env-file docker/.env \
  -f docker/docker-compose.yml \
  -f docker/docker-compose.aws.yml build

docker compose --env-file docker/.env \
  -f docker/docker-compose.yml \
  -f docker/docker-compose.aws.yml up -d
```

The AWS environment requires the corresponding Keycloak realm, frontend authentication, SMTP, Nginx, DNS, and HTTPS configurations.

### Public Application

The deployed application can be accessed at:

https://wyntermarket.duckdns.org

The application is publicly accessible through HTTPS, while supporting services such as Eureka, Kafka, PostgreSQL, Config Server, and Zipkin are not directly exposed to the internet.

### Verify the Deployment

```bash
docker ps -a
```

Test the public Product API:

```bash
curl -i https://wyntermarket.duckdns.org/api/v1/product
```

A successful request returns `200 OK` and the available products.

## Test Authentication Using Postman

### 1. Generate an Access Token

Create a POST request:

```http
POST https://wyntermarket.duckdns.org/auth/realms/wyntermarket/protocol/openid-connect/token
```

Under **Body**, select `x-www-form-urlencoded`:

| Key | Value |
|---|---|
| `grant_type` | `password` |
| `client_id` | `wyntermarket-project` |
| `username` | CUSTOMER or ADMIN test username |
| `password` | Corresponding test password |

Save the returned access token and use it as a Bearer Token for protected API requests.

### 2. Test Public Product Endpoint

```http
GET https://wyntermarket.duckdns.org/api/v1/product
```

No authentication is required for this request.

## Test Asynchronous Messaging Using Kafka

Apache Kafka enables asynchronous communication between the Order Service and Customer Service. When an order is created, the Order Service publishes an `ORDER_CREATED` event, which is consumed by the Customer Service.

### 1. Verify Kafka Topics

```bash
docker exec docker-kafka-1 kafka-topics \
  --bootstrap-server kafka:9092 \
  --list
```

### 2. Monitor Producer and Consumer Logs

```bash
docker compose --env-file docker/.env \
  -f docker/docker-compose.yml \
  -f docker/docker-compose.aws.yml \
  logs -f --tail 0 orderservice customer-service
```

### 3. Create an Order

Using Postman, send the following request with a valid CUSTOMER Bearer Token:

```http
POST https://wyntermarket.duckdns.org/api/v1/order
Content-Type: application/json
```

Example request body:

```json
{
  "items": [
    {
      "productId": "11111111-1111-1111-1111-111111111111",
      "quantity": 1
    }
  ]
}
```

Make sure the product exists and has sufficient inventory.

### 4. Verify Message Production and Consumption

Return to the terminal and verify that both services display the corresponding event.

Example:

```text
[kafka PRODUCER] ORDER_CREATED: <ORDER_ID>
[KAFKA CONSUMER] ORDER_CREATED: <ORDER_ID>
```

Both messages should contain the same order ID, demonstrating successful asynchronous communication between the microservices.

## Test Performance Using Gatling

Gatling is used to evaluate the performance of the application deployed on AWS and generate requests for distributed tracing.

### 1. Run the Simulation

Navigate to the `performance-tests` directory:

```powershell
cd performance-tests
```

The simulation supports a configurable product endpoint through the `productPath` property.

Execute the stress test:

```powershell
mvn gatling:test "-Dgatling.simulationClass=com.wyntermarket.performance.ProductSimulation" "-DbaseUrl=https://wyntermarket.duckdns.org" "-DproductPath=/api/v1/product" "-Dusers=25" "-Dduration=60"
```

### 2. Test Configuration

| Parameter | Value |
|---|---|
| Virtual Users per Second | 25 |
| Duration | 60 seconds |
| Expected Requests | 1,500 |
| Maximum Failure Rate | Below 1% |
| 95th Percentile Response Time | Below 2,000 ms |

### 3. Review the Results

Open the generated HTML report located under:

```text
performance-tests/target/gatling/
```

Review the following metrics:

- Total requests
- Successful and failed requests
- Average response time
- Percentile response times
- Requests per second
- Performance assertion results

## Test Distributed Tracing Using Zipkin

Micrometer Tracing and Zipkin are used to collect and visualize requests across the microservices.

### 1. Access Zipkin

For the AWS deployment, establish an SSH tunnel from PowerShell:

```powershell
ssh -i "<PATH_TO_SSH_KEY>" -N -L 8073:127.0.0.1:8073 -L 9411:127.0.0.1:9411 ubuntu@<EC2_PUBLIC_IP>
```

Open the following dashboards:

| Service | URL |
|---|---|
| Eureka | http://localhost:8073 |
| Zipkin | http://localhost:9411 |

### 2. Generate Distributed Traces

Send requests through Postman or execute the Gatling stress test against the public Product API.

### 3. Visualize Distributed Traces

In the Zipkin dashboard:

1. Select `gatewayserver` as the service name.
2. Select a lookback period covering the stress test.
3. Click **Run Query**.
4. Open a trace containing the Gateway Server and Product Service.
5. Review the trace ID, spans, service names, and execution times.

A specific request can also be located by copying its trace ID from the application logs into Zipkin.

Distributed tracing provides visibility into communication between microservices and helps identify performance bottlenecks and troubleshoot requests.

## Stop the Application

### Local Deployment

```powershell
docker compose --env-file docker/.env -f docker/docker-compose.yml stop
```

### AWS Deployment

```bash
docker compose --env-file docker/.env \
  -f docker/docker-compose.yml \
  -f docker/docker-compose.aws.yml stop
```

Use `start` instead of `stop` to restart the existing containers.

The EC2 instance can also be stopped through the AWS Console when the application is not needed.

**Note:** The public IP address may change when the EC2 instance is restarted. Update the DuckDNS configuration if necessary.

Do not use `down -v` unless you intentionally want to remove persistent database volumes.

## Rebuild After Changes

After modifying Java source code:

```powershell
mvn clean package -DskipTests
```

Rebuild and recreate the affected containers using the appropriate Docker Compose configuration.

Frontend changes do not require rebuilding the Java microservices because the frontend files are mounted directly into the Nginx container.

## Conclusion

Phase 3 completes the development and cloud deployment of Wynter Market. The application demonstrates a cloud-native microservice architecture with centralized configuration, service discovery, authentication, asynchronous messaging, performance testing, and distributed tracing.

The completed application is deployed on AWS and publicly accessible through HTTPS.