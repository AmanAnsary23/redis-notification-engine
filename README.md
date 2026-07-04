# Redis Notification Engine

Event-driven notification system built with **Spring Boot** and **Redis Streams** — decouples user signup from email delivery using a producer-consumer architecture with consumer groups and acknowledgments.

---

<img width="864" height="1821" alt="ChatGPT Image Jul 5, 2026, 02_31_51 AM" src="https://github.com/user-attachments/assets/86057b01-f591-439f-b963-6a8804de2353" />


## 🏗️ Architecture / Data Flow

```
User Signup (fname, lname, email)
        ↓
REST Controller receives request
        ↓
Service layer saves user to MySQL (via JPA/Hibernate)
        ↓
Producer publishes message to Redis Stream (XADD)
        ↓
Redis Stream "notifications" (persistent, ordered log)
        ↓
Consumer Group reads message (XREADGROUP)
        ↓
Consumer extracts data → sends email (JavaMailSender / SMTP)
        ↓
Consumer acknowledges message (XACK)
```

**Why decoupled?** Sending an email is slow (SMTP round-trip). Instead of making the user wait, the signup request returns immediately after the DB save, and the email is sent asynchronously by a background consumer.

---

## 🛠️ Tech Stack

- **Java 21** + **Spring Boot 3.5**
- **Spring Data JPA** — ORM for MySQL
- **MySQL** — primary database
- **Spring Data Redis** — Redis Streams integration
- **Redis Streams** — message queue (producer-consumer with consumer groups)
- **Spring Mail (JavaMailSender)** — SMTP email delivery
- **HikariCP** — DB connection pooling

---

## 📁 Project Structure

```
src/main/java/notification/system/
├── SystemApplication.java
├── Entity/
│   └── User.java
├── Repository/
│   └── UserRepository.java
├── Service/
│   └── UserService.java          # DB save + XADD producer
├── Controller/
│   ├── SignupController.java     # /api/auth/signup
│   └── ConsumerTestController.java # /api/test/consume
└── Consumer/
    └── EmailConsumer.java        # XREADGROUP + email send
```

---

## ⚙️ Setup

### 1. Clone the repo
```bash
git clone https://github.com/AmanAnsary23/redis-notification-engine.git
cd redis-notification-engine
```

### 2. Configure `application.properties`
Copy the example file and fill in your own credentials:
```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Required values:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/your_db_name
spring.datasource.username=root
spring.datasource.password=your_mysql_password

spring.data.redis.host=localhost
spring.data.redis.port=6379

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_16_digit_app_password
```

> ⚠️ Gmail requires an **App Password** (not your regular password) — enable 2-Step Verification first, then generate one under Google Account → Security → App Passwords.

### 3. Start MySQL and Redis
```bash
sudo systemctl start mysql
redis-server
```

### 4. Create the Redis consumer group (one-time)
```bash
redis-cli
XGROUP CREATE notifications email-group $
```

### 5. Run the app
```bash
mvn spring-boot:run
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Registers a user, saves to DB, publishes event to Redis stream |
| GET | `/api/test/consume` | Manually triggers the consumer to read + process pending messages |

**Sample signup request:**
```json
POST /api/auth/signup
{
  "firstName": "Aman",
  "lastName": "Kumar",
  "email": "aman@gmail.com"
}
```

---

## 🔍 Useful Redis CLI commands (for debugging)

```bash
XRANGE notifications - +          # view all messages in the stream
XINFO GROUPS notifications        # view consumer group status
XPENDING notifications email-group # view unacknowledged messages
```

---

## 📚 What I Learned Building This

- **Redis Streams fundamentals** — how `XADD` appends ordered, persistent messages, and how message IDs work
- **Producer-consumer architecture** — decoupling a slow operation (email) from the main request-response cycle for faster API responses
- **Consumer groups** (`XGROUP`, `XREADGROUP`) — how Redis tracks which consumer has read which message, enabling load balancing across multiple consumers
- **At-least-once delivery & acknowledgments** (`XACK`) — why unacknowledged messages stay in the Pending Entries List (PEL) and can be reclaimed after a crash, preventing data loss
- **Spring Data Redis integration** — using `StringRedisTemplate.opsForStream()` as the Java equivalent of raw Redis CLI stream commands
- **JavaMailSender + SMTP integration** — sending real emails from a Spring Boot app, and troubleshooting Gmail's App Password / 2FA authentication requirements
- **Debugging real errors end-to-end** — DB connection refusals (wrong DB driver/URL), SMTP authentication failures, and empty stream reads caused by consumer offset (`$`) behavior
- **Why queues matter at scale** — how this same pattern (producer → queue → consumer) generalizes to any async background job, not just emails

---

## 🚧 Next Steps / Improvements

- [ ] Add `XACK` after successful email send (currently missing — messages stay pending)
- [ ] Add retry logic + dead-letter handling for failed emails
- [ ] Replace manual `/api/test/consume` trigger with a scheduled background consumer (`@Scheduled`)
- [ ] Add multiple consumers to test load balancing within the consumer group
- [ ] Externalize email templates instead of hardcoded text
