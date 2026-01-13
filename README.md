# 🏢 نظام إدارة المواعيد الذكي
## 📋 مشروع مادة التطبيقات الشبكية

---# Smart Appointment System
## Network Applications Course Project
نظام متكامل لإدارة مواعيد مكاتب المحاماة
 يسمح للمستخدمين بحجز مواعيد مع المحامين، وإدارة المواعيد،
  وتلقي إشعارات فورية. تم تطوير النظام باستخدام 
Spring Boot 3.2.0 و Java 17.
### Team Members:
- Salam Naser - Phase 1: Core Backend
- Tasneem Abdeljalil - Phase 2: Security & Networking
- Mays Taha - Phase 3: Advanced Features
- Iman Asida - Phase 3: Advanced Features

---

## Project Overview

A complete smart appointment management system for law offices, built with Spring Boot and modern web technologies.

### Implemented Features:
- User registration and authentication (JWT)
- Appointment booking with conflict prevention
- Email notifications for all actions
- AI-powered time suggestions (Gemini AI integration)
- Real-time notifications (WebSocket)
- Secure HTTPS communication
- Comprehensive logging (AOP)

### Technologies Used:
- Backend: Java 17, Spring Boot 3.2.0
- Database: H2 Database (File-based)
- Security: Spring Security, JWT, HTTPS/SSL
- Communication: REST APIs, WebSocket, SMTP
- Tools: Maven, Lombok, AOP


---

## How to Run the Project

### Prerequisites:
1. Java 17 or higher
2. Maven 3.8+
3. Postman (for API testing)

### Running the Application:
#### Method 1: Using run.bat (Windows)
`bash
1. Double-click on 'run.bat'
2. Wait for the system to start
3. Open: http://localhost:8081/ping

#### APIS
(Authentication):
POST   /api/auth/login         - تسجيل الدخول
POST   /api/auth/register      - تسجيل مستخدم جديد
GET    /api/auth/verify        - التحقق من صلاحية التوكن

Appointments:
POST   /api/appointments/book                 - حجز موعد جديد
GET    /api/appointments/my-appointments      - جلب مواعيد المستخدم الحالي
GET    /api/appointments/{id}                 - جلب موعد محدد
PUT    /api/appointments/{id}/time            - تعديل وقت الموعد
PUT    /api/appointments/{id}                 - تعديل الموعد بالكامل
POST   /api/appointments/{id}/cancel          - إلغاء موعد

Admin Panel:
GET    /api/admin/appointments                 - جلب جميع المواعيد
GET    /api/admin/appointments/pending         - جلب المواعيد المعلقة
POST   /api/admin/appointments/{id}/approve    - الموافقة على موعد
POST   /api/admin/appointments/{id}/reject     - رفض موعد
GET    /api/admin/stats                        - إحصائيات النظام
GET    /api/admin/appointments/status/{status} - جلب مواعيد بحالة محددة
GET    /api/admin/appointments/search          - بحث في المواعيد

Lawyer Interface:
GET    /api/lawyer/appointments                - جلب جميع مواعيد المحامي
GET    /api/lawyer/appointments/pending        - جلب مواعيد المحامي المعلقة
GET    /api/lawyer/appointments/status/{status}- جلب مواعيد المحامي بحالة محددة
GET    /api/lawyer/appointments/today          - جلب مواعيد المحامي لليوم
GET    /api/lawyer/stats                       - إحصائيات المحامي

Legal Services:
GET    /api/services                           - جلب جميع الخدمات القانونية
Work Schedule:
GET    /api/schedule/check-availability        - التحقق من توفر وقت
GET    /api/schedule/working-hours             - جلب ساعات العمل
GET    /api/schedule                           - جلب جميع جداول العمل
POST   /api/schedule                           - إضافة جدول عمل جديد

AI Integration:
POST   /api/ai/suggest-time                    - اقتراح أفضل وقت
POST   /api/ai/legal-advice                    - الحصول على نصيحة قانونية
POST   /api/ai/available-slots                 - جلب الأوقات المتاحة
GET    /api/ai/test                            - اختبار خدمة الذكاء الاصطناعي

Email Testing:
POST   /email-test/send-test                   - إرسال إيميل اختبار
POST   /email-test/send-confirmation           - إرسال إيميل تأكيد
POST   /email-test/send-approval               - إرسال إيميل موافقة
POST   /email-test/send-rejection              - إرسال إيميل رفض

Notifications:
GET    /api/notifications                      - جلب جميع إشعارات المستخدم
GET    /api/notifications/unread               - جلب الإشعارات غير المقروءة
PUT    /api/notifications/{id}/read            - تعليم إشعار كمقروء
GET    /api/notifications/count                - عدد الإشعارات غير المقروءة
DELETE /api/notifications/{id}                 - حذف إشعار

System Testing:
GET    /api/test                               - اختبار النظام العام
GET    /ping                                   - اختبار الاتصال الأساسي
GET    /                                       - الصفحة الرئيسية
GET    /h2-console                             - واجهة قاعدة البيانات H2
