# 🧠 Event Bus — Spring Boot Implementation

A lightweight **in-memory Event Bus** implementation in **Spring Boot**, enabling decoupled communication between components using the **Publish–Subscribe** pattern.

---

## 🚀 Overview

In a typical Spring application, services often call each other directly:

```
OrderService -> NotificationService.sendEmail()
```

This creates **tight coupling** and reduces flexibility.

With an **Event Bus**, services communicate **indirectly** by **publishing and subscribing** to events:

```
OrderService -> EventBus.publish(OrderPlacedEvent)
EventBus -> Notifies -> NotificationHandler, AnalyticsHandler, BillingHandler
```

✅ Decoupled Architecture  
✅ Extensible (add new handlers anytime)  
✅ Testable and Modular  
✅ Supports Async Fan-Out  

---

## 🎯 Use Case Example

When a customer places an order:
1. `OrderService` publishes an `OrderPlacedEvent`
2. The `EventBus` delivers that event to all registered handlers:
   - `NotificationEventHandler` → sends confirmation email  
   - `AnalyticsEventHandler` → logs the event  
   - `BillingEventHandler` → generates invoice  

---

## 🏗️ Architecture

```
                      +---------------------------+
                      |        Event Bus          |
                      |---------------------------|
                      | - register(handler)       |
                      | - publish(event)          |
                      | - dispatch(event)         |
                      +-------------+-------------+
                                    |
        +---------------------------+----------------------------+
        |                            |                           |
+----------------+        +-------------------+        +------------------+
| Notification   |        | Analytics Service |        | Billing Service  |
| Event Handler  |        | Event Handler     |        | Event Handler    |
+----------------+        +-------------------+        +------------------+
         ^                         ^                           ^
         |                         |                           |
         +---------- Event: OrderPlacedEvent ------------------+
                                    |
                             +---------------+
                             | Order Service |
                             +---------------+
                             | publish(event)|
                             +---------------+
```

---

## ⚙️ Implementation

### 1️⃣ Define Event Interface

```java
public interface Event { }
```

---

### 2️⃣ Create an Example Event

```java
public class OrderPlacedEvent implements Event {
    private final String orderId;
    private final String customerEmail;

    public OrderPlacedEvent(String orderId, String customerEmail) {
        this.orderId = orderId;
        this.customerEmail = customerEmail;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerEmail() { return customerEmail; }
}
```

---

### 3️⃣ Create Generic Event Handler Interface

```java
public interface EventHandler<E extends Event> {
    void handle(E event);
}
```

---

### 4️⃣ Implement Event Handlers

```java
@Component
public class NotificationEventHandler implements EventHandler<OrderPlacedEvent> {
    @Override
    public void handle(OrderPlacedEvent event) {
        System.out.println("📩 Sending email to: " + event.getCustomerEmail());
    }
}

@Component
public class AnalyticsEventHandler implements EventHandler<OrderPlacedEvent> {
    @Override
    public void handle(OrderPlacedEvent event) {
        System.out.println("📊 Logging order: " + event.getOrderId());
    }
}

@Component
public class BillingEventHandler implements EventHandler<OrderPlacedEvent> {
    @Override
    public void handle(OrderPlacedEvent event) {
        System.out.println("💰 Generating invoice for order: " + event.getOrderId());
    }
}
```

---

### 5️⃣ Build the Event Bus

```java
@Component
public class EventBus {

    private final Map<Class<? extends Event>, List<EventHandler<? extends Event>>> handlers = new HashMap<>();

    public <E extends Event> void register(Class<E> eventType, EventHandler<E> handler) {
        handlers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler);
    }

    @SuppressWarnings("unchecked")
    public <E extends Event> void publish(E event) {
        List<EventHandler<? extends Event>> eventHandlers = handlers.get(event.getClass());
        if (eventHandlers != null) {
            for (EventHandler<? extends Event> handler : eventHandlers) {
                ((EventHandler<E>) handler).handle(event);
            }
        }
    }
}
```

---

### 6️⃣ Automatically Register Handlers (Spring Config)

```java
@Configuration
public class EventBusConfig {

    public EventBusConfig(EventBus bus,
                          NotificationEventHandler notification,
                          AnalyticsEventHandler analytics,
                          BillingEventHandler billing) {
        bus.register(OrderPlacedEvent.class, notification);
        bus.register(OrderPlacedEvent.class, analytics);
        bus.register(OrderPlacedEvent.class, billing);
    }
}
```

---

### 7️⃣ Publisher Service

```java
@Service
public class EventPublisher {

    private final EventBus eventBus;

    public EventPublisher(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void publish(Event event) {
        eventBus.publish(event);
    }
}
```

---

### 8️⃣ Example Usage (Order Service)

```java
@Service
public class OrderService {
    private final EventPublisher publisher;

    public OrderService(EventPublisher publisher) {
        this.publisher = publisher;
    }

    public void placeOrder(String orderId, String email) {
        System.out.println("🛒 Order placed: " + orderId);
        publisher.publish(new OrderPlacedEvent(orderId, email));
    }
}
```

---

### 9️⃣ Controller to Trigger Example

```java
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public String placeOrder(@RequestParam String id, @RequestParam String email) {
        orderService.placeOrder(id, email);
        return "Order placed successfully!";
    }
}
```

---

## 🧩 Sample Console Output

```
🛒 Order placed: ORD-101
📩 Sending email to: john@example.com
📊 Logging order: ORD-101
💰 Generating invoice for order: ORD-101
```

🎉 All three handlers processed the same event independently!

---

## ⚡ Optional — Make It Asynchronous

If you want handlers to run in parallel:

```java
@Component
public class AsyncEventBus extends EventBus {
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    @Override
    public <E extends Event> void publish(E event) {
        List<EventHandler<? extends Event>> eventHandlers = handlers.get(event.getClass());
        if (eventHandlers != null) {
            for (EventHandler<? extends Event> handler : eventHandlers) {
                executor.submit(() -> ((EventHandler<E>) handler).handle(event));
            }
        }
    }
}
```

---

## 🧱 Directory Structure

```
src/main/java/com/example/eventbus/
│
├── event/
│   ├── Event.java
│   └── OrderPlacedEvent.java
│
├── handler/
│   ├── EventHandler.java
│   ├── NotificationEventHandler.java
│   ├── AnalyticsEventHandler.java
│   └── BillingEventHandler.java
│
├── core/
│   ├── EventBus.java
│   ├── AsyncEventBus.java
│   └── EventBusConfig.java
│
├── publisher/
│   └── EventPublisher.java
│
├── service/
│   └── OrderService.java
│
└── controller/
    └── OrderController.java
```

---

## 🧠 Design Patterns Used

| Pattern | Role |
|----------|------|
| **Observer / Publish-Subscribe** | Core event bus mechanism |
| **Dependency Injection (Spring)** | Auto-wiring handlers and publisher |
| **Strategy Pattern** | Each handler implements its own logic |
| **Open/Closed Principle** | Add new handlers without modifying existing code |

---

## 🧭 Future Improvements

| Feature | Description |
|----------|-------------|
| Async event processing | Already shown (via `ExecutorService`) |
| Distributed event bus | Replace in-memory with Kafka, RabbitMQ, or Redis Streams |
| Retry & DLQ | Handle handler failures gracefully |
| Transactional events | Integrate with outbox pattern for reliability |
| Annotation-based registration | Auto-register handlers via `@EventListener` or custom annotation |

---

## 🧪 Testing

You can run the application and hit:

```
POST http://localhost:8080/orders?id=ORD101&email=john@example.com
```

Expected Output (console):

```
🛒 Order placed: ORD101
📩 Sending email to: john@example.com
📊 Logging order: ORD101
💰 Generating invoice for order: ORD101
```

---

## 🏁 Conclusion

The **Event Bus** pattern is one of the simplest yet most powerful design approaches to decouple services within a Spring Boot app.  
It lays the foundation for **reactive**, **event-driven architectures** — and can later evolve into a **distributed event system** (Kafka, RabbitMQ, etc.).
