# QuickMart Customer App

An Android customer application for **QuickMart** (by SparkFlow Pvt Ltd), built with Java and MVVM architecture. Customers can browse groceries and daily essentials, scan barcodes, place orders with PayHere or Cash on Delivery, track deliveries in real time on Google Maps, and download PDF invoices.

---

## Features

* **Authentication & Onboarding:** Splash screen, multi-step onboarding, and phone/OTP-based login & registration.
* **Product Discovery:** Home feed with banners and featured products, category browsing, search with local search history, and ML Kit barcode scanning.
* **Cart & Checkout:** Persistent cart, promo code support, address management with Google Places, and Cash on Delivery or online payment via **PayHere**.
* **Live Order Tracking:** Real-time rider location updates via Firebase Realtime Database with route rendering on Google Maps.
* **Orders & Invoices:** Order history, detailed order status, PDF invoice generation (iText 7), and order ratings/reviews.
* **Account & Notifications:** Wishlist, push notifications via Firebase Cloud Messaging (FCM), profile editing, spending analytics, and light/dark theme support.

---

## Screenshots

| Home | Product Detail | Cart | Checkout |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/home.jpg" width="200" alt="Home Screen" /> | <img src="screenshots/product_detail.jpg" width="200" alt="Product Detail" /> | <img src="screenshots/cart.png" width="200" alt="Shopping Cart" /> | <img src="screenshots/checkout.png" width="200" alt="Checkout" /> |

| Live Tracking | My Orders | Rate Experience | Spending Analytics |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/order_tracking.jpg" width="200" alt="Live Order Tracking" /> | <img src="screenshots/orders.png" width="200" alt="My Orders" /> | <img src="screenshots/rating.png" width="200" alt="Rate Experience" /> | <img src="screenshots/analytics.png" width="200" alt="Spending Analytics" /> |

---

## Tech Stack

* **Language & Build:** Java 17, Android Gradle Plugin 8.4.0 (`minSdk 28`, `targetSdk 35`, `compileSdk 35`)
* **Architecture:** MVVM (`ViewModel`, `LiveData`, `ViewBinding`)
* **Networking:** Retrofit 2, OkHttp 4, Gson
* **Firebase:** Authentication, Realtime Database, Cloud Messaging (FCM), Analytics
* **Maps & Location:** Google Maps SDK, Google Places SDK, Fused Location Provider, Directions API
* **Payments:** PayHere Android SDK
* **Camera & ML:** CameraX, ML Kit Barcode Scanning
* **Local Storage & Background:** SQLite, WorkManager
* **UI & Media:** Material Components, Glide, Lottie, Media3 ExoPlayer, MPAndroidChart, Shimmer, iText 7

---

## Setup Instructions

Sensitive configuration files are excluded from version control. Before building the project, set up the following local files:

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Amiru-dev/quickmart-customer-app.git
   cd quickmart-customer-app
   ```

2. **Configure `secrets.properties`:**
   Copy `secrets.properties.example` to `secrets.properties` in the project root and fill in your values:
   ```properties
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   PAYHERE_MERCHANT_SECRET=YOUR_PAYHERE_MERCHANT_SECRET
   BASE_URL=http://10.0.2.2:8080/api/
   ```
   > Use `http://10.0.2.2:8080/api/` for the Android Emulator or your machine's local IP address when testing on a physical device.

3. **Configure Firebase (`google-services.json`):**
   Copy `app/google-services.json.example` to `app/google-services.json` and replace it with the `google-services.json` downloaded from your Firebase Console for package `com.sparkflow.quickmart.customer`.

4. **Build & Run:**
   Open the project in Android Studio, let Gradle sync, and run on an emulator or physical device—or build via CLI:
   ```bash
   ./gradlew assembleDebug
   ```
