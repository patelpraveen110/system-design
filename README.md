1. Start Kafka Server (KRaft Mode)

cd C:\kafka
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
-------------------

2. Create the Kafka Topic (One-Time Setup)
   cd C:\kafka
   .\bin\windows\kafka-topics.bat --create --topic user-registered-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
----------------------------

3. Watch Live Events in Terminal (Console Consumer)


cd C:\kafka
.\bin\windows\kafka-console-consumer.bat `
  --bootstrap-server localhost:9092 `
--topic user-registered-events `
  --from-beginning `
--property print.key=true `
  --property print.partition=true `
--property print.offset=true
-----------------------------------
List all topics:
.\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
-----
Check if Kafka is listening on port 9092:
Test-NetConnection -ComputerName localhost -Port 9092
-----

