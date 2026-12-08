# BusinessConnect 🚀

BusinessConnect is a comprehensive Android application built for field sales representatives, business developers, and pipeline managers. It streamlines the process of discovering, capturing, mapping, and managing business opportunities and product catalogues on the go.

---

## ✨ Key Features

- **User Authentication & Management**: Secure local sign-in and user registration powered by Room Database.
- **Field Sales Dashboard**: Real-time pipeline statistics including total businesses captured, new prospects vs. existing stores, and location tracking metrics.
- **Business Capture Workflow**: Step-by-step wizard to record business details, owner contacts, geographic locations (latitude/longitude, address), and associated products.
- **Duplicate Detection**: Intelligent duplicate detection algorithm warning users if a business or location has already been logged.
- **Interactive Map**: Built with **OpenStreetMap (osmdroid)** to visualize all captured businesses across the map with custom markers.
- **Business Directory & Information**: Search, view, edit, and delete captured business profiles and inventories.
- **Product & Catalogue Management**: Manage product inventories, categories, pricing, and default product catalogues.
- **Dark / Light Theme Support**: Fully customisable dark mode and light mode switching persisted across sessions.
- **Profile & Settings**: Manage your user profile and account preferences.

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: Jetpack Compose with Material 3 design principles.
- **Architecture**: MVVM (Model-View-ViewModel) pattern with StateFlow and coroutines.
- **Local Persistence**: Room Database (with KSP annotation processing).
- **Mapping**: OpenStreetMap (`osmdroid-android`) for offline-friendly map rendering without requiring API keys.
- **Language**: Kotlin 2.2+ with modern asynchronous programming primitives (`kotlinx.coroutines`).

---

## 📁 Project Structure

```
app/src/main/java/com/example/businessconnect/
│
├── MainActivity.kt               # Root activity & navigation routing
├── BusinessDatabase.kt           # Room database definition
├── BusinessEntity.kt             # Database entity models (Business, Product, User, etc.)
├── BusinessDao.kt                # Data Access Objects (DAOs)
├── BusinessRepository.kt         # Repository layer for data abstraction
├── BusinessViewModel.kt          # ViewModel managing UI state & business logic
├── DuplicateChecker.kt           # Business duplicate detection logic
└── ui/theme/                     # Material3 color schemes, typography & themes
```

---

## 🚀 Getting Started

1. **Clone the repository**:
   ```bash
   git clone https://github.com/KalebYirdaw/businessconnect.git
   ```
2. **Open in Android Studio**:
   - Open Android Studio and select **Open**.
   - Navigate to the cloned project folder.
3. **Build & Run**:
   - Sync Gradle dependencies.
   - Run the app on an Android emulator or connected physical device (Min SDK 24, Target SDK 37).

---

## 📄 License

This project is licensed under the MIT License.
