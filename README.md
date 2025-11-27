# Assignment 2 – Asynchronous Communication & Monitoring Microservice

**Distributed Systems – 2025–2026**

---

## Overview

Assignment 2 extends the Energy Management System from Assignment 1 by adding a **fully asynchronous, event-driven pipeline** for collecting, processing, storing, and visualizing energy consumption data.

This extension introduces:

* A **Device Data Simulator** (event producer)
* **RabbitMQ message queues** for device/user synchronization & measurement events
* A **Monitoring Microservice**
* Hourly aggregation of energy consumption
* A **React chart** for daily visualization

---

#  New Components Added in Assignment 2

---

## 1️ Device Data Simulator – *Event Producer*

A standalone **Spring Boot application** that runs **manually** (NOT in Docker).
It simulates IoT devices sending energy readings every **10 minutes**.

### ✔ What it does

* Allows to configure a device in application.properties
* Generates automatic readings every 10 minutes (instantly but with a gap of 10 min)
* Publishes JSON messages to RabbitMQ → `app.queue.name`
* Feeds the Monitoring Microservice with realistic sensor data

### ✔ Message Format

```json
{
  "timestamp": "2025-11-24 18:20:00",
  "device_id": "UUID",
  "measurement_value": 0.533
}
```

---

## 2️ RabbitMQ – *Asynchronous Message Transport*

Two groups of queues were introduced:

---

### **A) Synchronization Queues**

These queues ensure microservices stay consistent when users or devices are modified.

| Event             | Producer            | Consumers    |
| ----------------- |---------------------|--------------|
| **UserCreated**   | Auth Microservice   | User         |
| **UserCreated**   | User Microservice   | Device       |
| **UserDeleted**   | User Microservice   | Auth, Device |
| **DeviceCreated** | Device Microservice | Monitoring   |
| **DeviceDeleted** | Device Microservice | Monitoring   |

Each service declares queues via its own `RabbitConfig`:

```java
@Bean
public Queue deviceCreatedQueue(@Value("${app.queue.device-created}") String name) {
    return new Queue(name, true);
}
```

---

### **B) Measurement Queue**

Used exclusively for energy readings produced by the simulator:

```
device.data.queue
```

All consumption events are delivered here and processed asynchronously.

---

# 3️ Monitoring Microservice – *Event Consumer & Aggregator*

The Monitoring Microservice is responsible for:

* Listening to measurement events
* Validating and parsing incoming JSON
* Aggregating **six 10-minute measurements = 1 hour**
* Storing hourly totals in PostgreSQL
* Synchronizing devices via RabbitMQ messages
* Exposing REST endpoints for the frontend

---

##  Measurement Consumption & Accumulation

The core event listener:

```java
@RabbitListener(queues = "${app.queue.name}")
public void receiveMessage(String jsonMessage);
```

To compute hourly totals, the service uses:

```java
Map<String, HourAccumulator> accumulators;
```

Each entry tracks:

* hourStart
* sum of readings
* count (0 → 6)

When `count == 6`:

* Create an `HourlyEnergy` record
* Save to DB
* Remove accumulator

---

##  HourlyEnergy Entity

```java
@Entity
@Table(name = "hourly_energy")
public class HourlyEnergy {
    @Id @GeneratedValue private UUID id;
    private UUID deviceId;
    private LocalDateTime hourStart;
    private Double totalEnergy;
}
```

---

##  Efficient Daily Query

```java
@Query("""
    SELECT h FROM HourlyEnergy h
    WHERE h.deviceId = :deviceId
      AND DATE(h.hourStart) = :day
""")
List<HourlyEnergy> findForDay(UUID deviceId, LocalDate day);
```

---

##  REST Endpoint

```
GET /api/monitoring/devices/{deviceId}/energy?day=YYYY-MM-DD
```

### Example response:

```json
[
  {
    "hour": "2025-11-23T18:00:00",
    "totalEnergy": 3.54
  }
]
```

---

# 4 Frontend Monitoring Page (React)

A new page in the React UI allows the user to:

* See **only their assigned devices**
* Select a date
* Fetch hourly consumption for that device/day
* View an interactive **LineChart** (Recharts)

### Chart details

* **X-axis:** hour
* **Y-axis:** total energy (kWh)
* Automatically updates when device/day changes

---

# 5 Cross-Service Synchronization

The system now handles distributed consistency:

### ✔ When a USER is created/deleted:

User & Device microservices update their local tables.

Auth->User->Device

### ✔ When a DEVICE is created/deleted:

Monitoring microservice updates internal device references.

This avoids:

* Orphaned data
* Invalid readings
* Inconsistent DB states

---

#  How to Run Assignment 2

---

## 1. Start all microservices (Docker)

```bash
docker compose up --build
```

Services launched:

* Backend microservices
* RabbitMQ
* PostgreSQL DBs
* Traefik
* Frontend UI

---

## 2. Start the Data Simulator (Manual Run)

```bash
cd datasimulator
mvn spring-boot:run
```

This begins generating 10-minute measurement events.

---

## 3. Using the Application

1. Login
2. Go to the **Monitoring** page
3. Select a device
4. Select a date
5. View the generated **hourly energy chart**

---

#  Author

**Bojan Carina**
**Group 30242 – Distributed Systems**

