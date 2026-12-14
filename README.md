# ScentGuard Vent: IoT Smart Ventilation & Air Quality Management System

ScentGuard Vent is a comprehensive, multi-tenant IoT and mobile application solution designed for commercial kitchens and restaurants. It continuously monitors indoor air quality (smoke, hazardous gases, and odors via MQ-135), regulates exhaust ventilation automatically, and provides real-time multi-tenant management for restaurant owners (Managers) and kitchen personnel (Staff).

---

## Architecture & Tech Stack

- **Perception & Control Layer (Hardware)**: ESP32 Microcontroller, MQ-135 Gas Sensor, DHT11 Temperature/Humidity Sensor, Ultrasonic Liquid-Level Sensor, and 2-Channel Relay Modules.
- **Cloud & Backend Layer**: Firebase Authentication, Cloud Firestore (Multi-tenant isolated records), and Firebase Cloud Functions v2.
- **Application Layer (Mobile)**: Kotlin, Jetpack Compose, Material 3, MVVM Architecture, and Navigation.

---

## Repository Structure

- `app/` - Android mobile application source code (Jetpack Compose).
- `firmware/` - ESP32 Arduino firmware (`ScentGuard.ino`).
- `functions/` - Firebase Cloud Functions (v2) for automated security notifications.
- `Project_Evaluation/` - Capstone evaluation reports and documentation.

---

## Setup & Getting Started

### 1. Android App Setup
1. Clone the repository.
2. **Firebase Configuration**:
   - Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
   - Enable **Authentication** (Email/Password & Google Sign-In).
   - Create a **Cloud Firestore** database.
   - Register an Android app with package name `com.example.scentguard`.
   - Download your `google-services.json` file and place it in the `app/` directory (`app/google-services.json`). *(You can use `app/google-services.json.example` as a structural reference).*
3. Open the project in Android Studio (Jellyfish or newer).
4. Run `./gradlew app:assembleDebug` to build the app.

### 2. ESP32 Firmware Setup
1. Open `firmware/ScentGuard.ino` in the Arduino IDE or PlatformIO.
2. Ensure required libraries are installed:
   - `Firebase_ESP_Client`
   - `ESP32Servo`
   - `DHT sensor library`
3. Connect your ESP32, select the correct COM port, and upload the firmware.
4. Use the ScentGuard Android app's BLE provisioning feature to pair and bind the hardware to your restaurant workspace.

---

## License & Academic Use
Developed as an undergraduate capstone thesis project. All rights reserved.
