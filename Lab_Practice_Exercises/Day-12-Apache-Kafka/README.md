# Day-12-Apache-Kafka: Event-Driven Microservices using Apache Kafka

## Exercises Completed

1. **Exercises 1–2:** KRaft Kafka broker (`docker-compose.yml`) and topic `student-events`.
2. **Exercises 3–7:** `StudentEventProducer` (Student Service) and `StudentEventConsumer` (Marks Service).


## How to Run / Verify
```bash

docker compose up -d
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh \
  --create --topic student-events --bootstrap-server localhost:9092 \
  --partitions 3 --replication-factor 1

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
