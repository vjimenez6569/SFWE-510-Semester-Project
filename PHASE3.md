# Phase 3 - Messaging, Tracing and Deployment

## Changes

Kafka and Spring Cloud Stream are used for order-created messages, following the messaging approach from class. The Order Service publishes the order ID after the transaction commits and the Customer Service logs the received ID. A separate ActiveMQ Classic option uses JmsTemplate and @JmsListener if the JMS requirement is literal. Only one producer/consumer path is selected at a time. Neither path changes inventory or customer records. Delivery is best effort; a broker outage is logged and does not undo an order. There is no transactional outbox.

Micrometer Tracing replaces Sleuth because this project uses Spring Boot 3. Zipkin collects spans from the gateway and the three business services. The existing Gatling simulation still browses the product catalog.

## Local setup

Requires Java 21, Maven and Docker Compose. Copy your existing Phase 2 docker/.env into docker/ (or copy .env.example and fill in the real values). Do not commit it. Keep your existing SMTP settings. If you previously used the demo inventory secret, both services must use the same replacement.

From the repository root:

```powershell
mvn clean package -DskipTests
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --build
docker compose -f docker/docker-compose.yml ps
```

Open http://localhost:3000 and sign in using the existing demo customer. Place an order with available stock. Check that the same order ID appears in both logs:

```powershell
docker compose -f docker/docker-compose.yml logs orderservice customer-service
```

For literal JMS, stop the stack without deleting volumes, set `ORDER_MESSAGING=jms` in docker/.env, and start again:

```powershell
docker compose -f docker/docker-compose.yml down
docker compose -f docker/docker-compose.yml --profile jms up -d --build
```

Wait until services are ready and place a new order. Look for `[JMS CONSUMER]` and `[jms PRODUCER]`. Kafka remains running in this mode but is not used for order messages. Switch back by setting `ORDER_MESSAGING=kafka` and recreating the stack. Kafka is not JMS; use the JMS mode unless the instructor accepts Kafka instead.

## Tracing and stress test

Open http://localhost:9411. From performance-tests run:

```powershell
mvn gatling:test '-Dgatling.simulationClass=com.wyntermarket.performance.ProductSimulation' '-Dusers=25' '-Dduration=60'
```

In Zipkin select gatewayserver or product-service and search recent traces. Open a trace and inspect the spans. Place another order manually and look for gateway, order and product spans in one trace. Compare the Gatling report under performance-tests/target/gatling with the trace time window. Sampling defaults to 100% for the demo; reduce TRACE_SAMPLING for longer runs.

## AWS demo deployment (private access)

The current frontend and Keycloak use localhost URLs. To preserve login and redirect behavior without exposing development credentials, deploy all containers on a remote Linux x86-64 EC2 VM and access them with SSH port forwarding. This is a real cloud deployment, but not a publicly accessible storefront. Ask the instructor if public access is mandatory; public access would require HTTPS, production Keycloak settings, changed issuer/redirect URLs and hardened credentials.

1. Check AWS Free plan/credits and eligible instance types. Aim for 16 GB RAM, 4 vCPUs and 30 GB disk. Allow SSH only from your IP in the security group. Do not open application or infrastructure ports.
2. Install Java 21, Maven and Docker Engine with Compose v2 on the VM. Transfer the repository and your private docker/.env using SCP. Set `BIND_ADDRESS=127.0.0.1` in docker/.env. Check `docker compose -f docker/docker-compose.yml config` privately (it shows secrets).
3. On the VM build and start using the same commands above. For literal JMS include `--profile jms`. Check logs and `docker stats --no-stream`.
4. Stop any local containers that use the forwarded ports. On your PC run (replace key path and host):

```powershell
ssh -i path/to/key.pem -N -L 3000:127.0.0.1:3000 -L 8080:127.0.0.1:8080 -L 8072:127.0.0.1:8072 -L 9411:127.0.0.1:9411 ubuntu@EC2_PUBLIC_IP
```

5. Keep SSH open. Browse localhost:3000, place an order, inspect remote logs and run Gatling through the forwarded gateway. The requests and spans are processed on EC2. Show the EC2 console and remote `docker compose ps` during the video as deployment evidence.
6. After grading, stop or terminate the VM and remove unused storage/public IP resources as appropriate. Back up data first. Check AWS billing. Free credits and instance eligibility depend on your account.

## Demo checklist

- Show the cloud VM and running services.
- Sign in and place an order; compare producer and consumer order IDs.
- Run Gatling and show its report.
- Search Zipkin and open a multi-service trace.
- Confirm inventory and order history still work.

The Phase 3 additions have not been built or run in the preparation environment. Run the local steps before deploying. The original SQL and frontend were kept unchanged. Existing development credentials and seed accounts are for private demonstration only.
