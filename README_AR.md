# مشروع Spring Boot جاهز للتشغيل - متطلبات البرمجة المتوازية

هذا المشروع يحتوي على المتطلبات التي تم تنفيذها حتى الآن:

1. **حماية البيانات المشتركة من التضارب** باستخدام `@Version` و Optimistic Locking.
2. **إثبات Race Condition قبل الحل** من خلال Endpoint غير آمن.
3. **إثبات الحل بعد Optimistic Locking** من خلال Endpoint آمن.
4. **المعالجة غير المتزامنة Async** باستخدام `@Async`.
5. **إدارة الموارد الحاسوبية** باستخدام `ThreadPoolTaskExecutor`.
6. **معالجة البيانات الضخمة على دفعات Batch Processing** باستخدام Spring Batch و Chunk Size = 5.

---

## تشغيل المشروع

افتح المشروع في VS Code ثم شغّل:

```bash
mvn spring-boot:run
```

إذا كان Maven غير مثبت، ثبّت Maven أو شغّل المشروع من زر Run داخل ملف:

```text
src/main/java/com/example/demo/DemoApplication.java
```

---

## قاعدة البيانات H2

افتح:

```text
http://localhost:8080/h2-console
```

القيم:

```text
JDBC URL: jdbc:h2:mem:testdb
User Name: sa
Password: فارغة
```

---

## خطوات الاختبار السريعة

### 1) إنشاء بيانات تجريبية

```bash
curl -X POST http://localhost:8080/api/products/seed
```

أو من المتصفح/Postman استخدم POST:

```text
http://localhost:8080/api/products/seed
```

ثم اعرض المنتجات:

```text
GET http://localhost:8080/api/products
```

---

### 2) صورة قبل الحل - Race Condition

نفّذ:

```text
POST http://localhost:8080/api/race-test/unsafe/1?stock=1&users=10
```

المتوقع:

- نجاح أكثر من عملية شراء رغم أن المخزون = 1.
- أحياناً يصبح المخزون سالباً.
- هذا دليل وجود Race Condition.

خذ صورة للنتيجة في Postman أو المتصفح/Console.

---

### 3) صورة بعد الحل - Optimistic Locking

نفّذ:

```text
POST http://localhost:8080/api/race-test/safe/1?stock=1&users=10
```

المتوقع:

- عملية شراء واحدة فقط تنجح.
- باقي العمليات تفشل.
- المخزون لا يصبح سالباً.

خذ صورة للنتيجة.

---

### 4) اختبار Async Processing

نفّذ:

```text
POST http://localhost:8080/api/products/1/buy
```

راقب Console:

```text
[ASYNC START] Async-Thread-...
[ASYNC DONE] Async-Thread-...
```

هذا يثبت أن الإشعار يعمل في الخلفية دون انتظار المستخدم.

---

### 5) اختبار Resource Management

عند تنفيذ عدة عمليات شراء أو Race Test آمن، راقب أسماء الـ Threads في Console:

```text
Async-Thread-1
Async-Thread-2
Async-Thread-3
```

الـ Thread Pool محدد في:

```text
src/main/java/com/example/demo/config/AsyncConfig.java
```

القيم المستخدمة:

```text
CorePoolSize = 2
MaxPoolSize = 5
QueueCapacity = 50
```

---

### 6) اختبار Batch Processing

نفّذ:

```text
POST http://localhost:8080/api/batch/products
```

راقب Console:

```text
[BATCH] Processing Chunk Size: 5
[BATCH] Product: Laptop
...
[BATCH] Processing Chunk Size: 5
...
```

هذا يثبت معالجة البيانات على دفعات Chunks.

---

## شرح مختصر للتقرير

### Concurrent Access & Data Integrity

تم استخدام `@Version` داخل `Product` لتفعيل Optimistic Locking. عند وصول عدة مستخدمين لتعديل نفس المنتج، يتم السماح لأول عملية صحيحة فقط، بينما تفشل العمليات المتضاربة، وبذلك يتم منع Race Condition.

### Asynchronous Processing

تم استخدام `@Async` داخل `NotificationService` لتنفيذ الإشعارات بالخلفية دون تأخير استجابة المستخدم.

### Resource Management

تم استخدام `ThreadPoolTaskExecutor` للتحكم بعدد العمليات المتزامنة، ومنع إنشاء عدد غير محدود من Threads.

### Batch Processing

تم استخدام Spring Batch لمعالجة المنتجات على دفعات بحجم 5 سجلات لكل Chunk، مما يقلل استهلاك الذاكرة ويحسن الأداء.
