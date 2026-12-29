#!/usr/bin/env bash
set -e
echo "Creating Apache Kafka topics for University Placement Management System..."
TOPICS=(
  "user-registered"
  "student-profile-updated"
  "company-approved"
  "placement-drive-published"
  "eligibility-evaluated"
  "application-submitted"
  "application-status-updated"
  "interview-scheduled"
  "student-selected"
  "student-rejected"
  "notification-requested"
)
for topic in "${TOPICS[@]}"; do
  kafka-topics --bootstrap-server "${KAFKA_BOOTSTRAP_SERVERS:-kafka:9092}" \
    --create --if-not-exists --topic "$topic" --partitions 3 --replication-factor 1
  echo "  ✔ Topic ready: $topic"
done
