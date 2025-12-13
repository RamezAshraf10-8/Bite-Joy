# Bite-Joy
# 🍔 Bite Joy - Food Delivery Android App

**Bite Joy** is a full-featured native Android food delivery application built using **Java** and **Firebase**. It provides a seamless experience for users to browse food, manage carts, track orders via Google Maps, and allows administrators to manage the menu dynamically.

## 📱 Features

### 👤 User Features
* **Authentication:** Secure Login and Signup using Firebase Auth.
* **Biometric Security:** Fingerprint authentication support using `BiometricAuth` helper.
* **Smart Search:** Search for foods by text or **Voice Command**.
* **Filtering & Sorting:** Sort foods by Price (High/Low) or Rating.
* **Home Dashboard:** View "Best Foods", "Categories", and location-based offers.
* **Food Details:** View food descriptions, prices, and dynamic star ratings.
* **Favorites & Cart:** Add items to a wishlist or cart with quantity management (`ManagmentCart`, `ManagmentFavorite`).
* **Order History:** View past orders.
* **Live Tracking:** Real-time order tracking using **Google Maps SDK**.

### 🛠️ Admin Features
* **Secure Admin Panel:** Accessible only via specific admin credentials.
* **CRUD Operations:** Add, Edit, and Delete food items directly from the app.
* **Real-time Updates:** Changes reflect immediately for all users via Firebase Realtime Database.

---

## 🛠 Tech Stack

* **Language:** Java
* **UI:** XML (ConstraintLayout, RecyclerView, CardView)
* **Backend:** Firebase Realtime Database
* **Authentication:** Firebase Authentication
* **Storage:** Firebase Storage (for food images)
* **Image Loading:** Glide Library
* **Maps:** Google Maps SDK
* **Local Data:** TinyDB (Shared Preferences wrapper)

---

## 📂 Project Structure

The project is organized into the following packages:

### `com.example.project162`

#### 🟢 **Activity** (Screens)
* `IntroActivity` / `LoginActivity` / `SignupActivity`: Onboarding flows.
* `MainActivity`: The central hub/dashboard.
* `DetailActivity`: Product specific details, rating, and "Add to Cart".
* `CartActivity`: Manages checkout and item quantities.
* `ListFoodsActivity`: Displays filtered/searched lists of food.
* `TrackingOrderActivity`: Google Maps integration for delivery tracking.
* `AdminActivity`: The backend interface for adding/editing products.
* `OrderHistoryActivity`: User's past purchases.

#### 🔵 **Adapter** (RecyclerViews)
* `BestFoodAdapter`: Displays "Best Foods" on the home screen.
* `CategoryAdapter`: Renders the horizontal category list.
* `FoodListAdapter`: Used for the search results and "View All" lists.
* `CartAdapter`: Manages items inside the cart.
* `OrderAdapter`: Displays the list of past orders.

#### 🟠 **Domain** (Data Models)
* `Foods`: The main model containing Title, Price, Rating, ImagePath, etc.
* `Category`: Model for food categories (Pizza, Burger, etc.).
* `Order`: Stores order details for history.
* `Location`, `Price`, `Time`: Helper models for spinners/filters.

#### 🟣 **Helper** (Utilities)
* `ManagmentCart`: Logic for adding/removing items and calculating total tax/delivery.
* `ManagmentFavorite`: Logic for handling the favorites list.
* `BiometricAuth`: Handles fingerprint security.
* `NotificationHelper`: Manages local push notifications.
* `TinyDB`: Helper for saving simple data locally.

---

## 🚀 Installation & Setup

1.  **Clone the Repository**
    ```bash
    git clone [https://github.com/YourUsername/BiteJoy.git](https://github.com/YourUsername/BiteJoy.git)
    ```

2.  **Open in Android Studio**
    * Open Android Studio -> File -> Open -> Select the cloned folder.

3.  **Firebase Setup (Crucial)**
    * Create a project on [Firebase Console](https://console.firebase.google.com/).
    * Add an Android App using the package name: `com.example.project162`.
    * Download the `google-services.json` file.
    * Paste it into the `app/` folder of your project.
    * Enable **Realtime Database**, **Authentication** (Email/Password), and **Storage**.

4.  **Google Maps Setup**
    * Get a Google Maps API Key from the Google Cloud Console.
    * Add it to your `AndroidManifest.xml` or `local.properties`.

5.  **Run the App**
    * Sync Gradle and hit **Run**.

---

## 📸 Screenshots

| Home Screen | Detail View | Admin Panel |
|:-----------:|:-----------:|:-----------:|
| <img src="screenshots/home.png" width="200"> | <img src="screenshots/detail.png" width="200"> | <img src="screenshots/admin.png" width="200"> |

*(Note: Add your screenshots to a folder named `screenshots` in your repo to make them visible here)*

---

## 🔮 Future Improvements

* Integration with a Payment Gateway (Stripe/PayPal).
* Dark Mode support.
* Driver side app for real-time location updates.

---




## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
