# ScentGuard: Smart Air Quality & Ventilation System
## Work Breakdown Structure (WBS)

This document provides a hierarchical Work Breakdown Structure (WBS) tailored specifically for the ScentGuard capstone thesis paper and system development methodology.

---

## 1.0 Project Planning & Requirements Engineering
* **1.1 Literature Review & Background Research**
  * 1.1.1 Study commercial kitchen ventilation and indoor air quality standards (OSHA/ASHRAE)
  * 1.1.2 Review existing IoT gas sensors (MQ-135) and microcontroller architectures (ESP32)
  * 1.1.3 Analyze multi-tenant cloud database architectures and mobile app frameworks
* **1.2 Requirements Analysis**
  * 1.2.1 Gather stakeholder and end-user requirements (Restaurant Managers vs. Kitchen Staff)
  * 1.2.2 Define functional requirements (BLE provisioning, auto-ventilation, sanitation pulsing, analytics)
  * 1.2.3 Define non-functional requirements (latency, security, offline resilience, responsiveness)
* **1.3 Project Management & Scheduling**
  * 1.3.1 Define project scope and deliverables
  * 1.3.2 Establish milestone timeline (Gantt chart) and task assignments

---

## 2.0 System Architecture & Detailed Design
* **2.1 Architectural Design**
  * 2.1.1 Design three-tier IoT architecture (Perception Layer $\rightarrow$ Network/Cloud Layer $\rightarrow$ Application Layer)
  * 2.1.2 Define multi-tenant data isolation strategy ("Shared Database, Isolated Records")
* **2.2 Hardware Circuit & Schematic Design**
  * 2.2.1 Design pinout mapping for ESP32 microcontroller
  * 2.2.2 Integrate MQ-135 gas sensor, DHT11 temperature/humidity sensor, ultrasonic liquid-level sensor, and 2-channel relay modules
* **2.3 Database & API Schema Design**
  * 2.3.1 Design Cloud Firestore collections (`restaurants`, `users`, `sensor_history`, `logs`)
  * 2.3.2 Design Cloud Functions v2 endpoints and security rules
* **2.4 UI/UX Wireframing & Prototyping**
  * 2.4.1 Design Material 3 design system tokens (Emerald Green, Deep Navy, Soft Mint)
  * 2.4.2 Create low and high-fidelity mockups for Login, Dashboard, Analytics, History, and Profile screens

---

## 3.0 Hardware Prototyping & ESP32 Firmware Development
* **3.1 Hardware Assembly & Breadboard/PCB Prototyping**
  * 3.1.1 Wire ESP32 to MQ-135, DHT11, ultrasonic sensor, relays, and status LEDs
  * 3.1.2 Test power stability and integrate brownout detection workarounds
* **3.2 Core Sensor & Actuator Firmware (`ScentGuard.ino`)**
  * 3.2.1 Implement non-blocking digital filtering (EWMA) for MQ-135 gas readings
  * 3.2.2 Implement DHT11 temperature and humidity data acquisition
  * 3.2.3 Implement ultrasonic distance measurement for sanitizer level monitoring
* **3.3 Connectivity & Provisioning Firmware**
  * 3.3.1 Implement BLE server and advertising for "Zero-Code" provisioning
  * 3.3.2 Implement Non-Volatile Storage (NVS) credential persistence and BOOT button factory reset
  * 3.3.3 Implement 60-second Wi-Fi recovery watchdog timer
* **3.4 Cloud Sync & Automation Firmware**
  * 3.4.1 Implement NTP time synchronization (`pool.ntp.org`)
  * 3.4.2 Implement Cloud Firestore REST API integration (`patchDocument`, `getDocument`)
  * 3.4.3 Implement automatic relay switching (Fan control on CH1, pulsed sanitation spray on CH2)

---

## 4.0 Cloud Backend & Database Implementation
* **4.1 Firebase Project Setup & Authentication**
  * 4.1.1 Configure Firebase Auth (Email/Password and Google Sign-In)
  * 4.1.2 Set up Cloud Firestore collections and multi-tenant indexes
* **4.2 Server-Side Cloud Functions Development**
  * 4.2.1 Develop Node.js v2 callable function (`sendGoogleSignInNotification`)
  * 4.2.2 Integrate Resend API for transactional security alert emails
  * 4.2.3 Secure API keys using Firebase Secrets Manager (`RESEND_API_KEY`)

---

## 5.0 Android Mobile Application Development (`ScentGuard Vent`)
* **5.1 Project Foundation & Setup**
  * 5.1.1 Configure Android project structure (Kotlin, Jetpack Compose, Material 3)
  * 5.1.2 Set up dependency injection, Navigation 3 / NavGraph, and ViewModels
* **5.2 Authentication & Onboarding UI**
  * 5.2.1 Implement minimalist canvas-first Login and Create Account screens
  * 5.2.2 Implement Google Sign-In (Credential Manager API) and error handling notices
  * 5.2.3 Implement Email Verification and Change Email Address workflows
* **5.3 Core Dashboard & Monitoring UI**
  * 5.3.1 Build real-time Air Quality Hero gauge and Hardware Status cards
  * 5.3.2 Implement fan and sanitation pump status indicators and manual override controls
* **5.4 Analytics, History, & Management UI**
  * 5.4.1 Build interactive charts for gas concentration and temperature trends
  * 5.4.2 Implement filtered system logs and staff response feeds
  * 5.4.3 Implement multi-tenant workspace management and staff invitation code generation
* **5.5 Background Watcher Service & Notifications**
  * 5.5.1 Implement `ScentGuardWatcherService` foreground service for continuous hazard monitoring
  * 5.5.2 Integrate custom audio alarm playback (`AlertAudioManager`) and high-priority push notifications

---

## 6.0 System Integration & Testing
* **6.1 Component & Unit Testing**
  * 6.1.1 Test sensor readings against calibrated gas sources (smoke/alcohol tests)
  * 6.1.2 Test BLE provisioning handshake between Android app and ESP32
* **6.2 Integration Testing**
  * 6.2.1 Verify end-to-end data pipeline: ESP32 $\rightarrow$ Cloud Firestore $\rightarrow$ Android App Real-time Sync
  * 6.2.2 Test multi-tenant isolation (ensuring Restaurant A cannot access Restaurant B data)
* **6.3 Security & Edge Case Testing**
  * 6.3.1 Test Wi-Fi dropouts and 60-second recovery watchdog behavior
  * 6.3.2 Verify email verification, password reset, and Google auth flows

---

## 7.0 Deployment, Evaluation & Documentation
* **7.1 Pilot Deployment**
  * 7.1.1 Deploy physical ESP32 hardware unit to test kitchen environment
  * 7.1.2 Install Android application on test devices for managers and staff
* **7.2 System Evaluation & Performance Metrics**
  * 7.2.1 Measure response latency (gas detection to fan activation)
  * 7.2.2 Evaluate cloud synchronization stability and battery/power usage
* **7.3 Thesis Manuscript Documentation**
  * 7.3.1 Write Chapter 1 (Introduction), Chapter 2 (Review of Related Literature), and Chapter 3 (Methodology)
  * 7.3.2 Write Chapter 4 (Results and Discussion) and Chapter 5 (Conclusion and Recommendations)
  * 7.3.3 Format appendices (source code listings, hardware schematics, user manuals)
