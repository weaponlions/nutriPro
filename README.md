# NutriPro - Premium Nutrition Tracking

NutriPro is a high-performance Android application built with **Jetpack Compose** and **Clean Architecture** principles. It empowers users to track their nutritional intake, analyze performance trends, and achieve their health goals with a premium, user-friendly interface.

---

## ✨ Features

- **📊 Advanced Analytics**: Visualize your progress with interactive Bar, Line, and Pie charts.
- **🍗 Meal Management**: Log meals and track macros (Protein, Fat, Fiber) with precision.
- **🥗 Food Database**: Manage a personalized database of food items and their nutritional values.
- **🎯 Goal Setting**: Set and monitor daily targets for calories and macronutrients.
- **🎨 Premium UI/UX**: Stunning dark-themed interface with neon accents and smooth animations.
- **📂 Local Persistence**: Secure and fast data storage using Room DB.

---

## 🛠️ Tech Stack

- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: Clean Architecture + MVVM
- **Language**: Kotlin & Coroutines
- **Database**: Room Persistence Library
- **Dependency Injection**: Manual injection via ViewModels
- **Analytics**: Custom Canvas-based Charts (Bar, Line, Pie)

---

## 🚀 Setup & Installation

1. **Clone the project**:
   ```bash
   git clone <repository-url>
   ```
2. **Open in Android Studio**:
   Use **Android Studio Hedgehog (2023.1.1)** or newer.
3. **Sync Gradle**:
   Wait for the project to sync and download dependencies.
4. **Run**:
   Select an emulator (API 31+) or a physical device and hit **Run**.

---

## 📂 Project Structure

```
NutriPro/
├── app/
│   ├── src/main/java/com/health/nutripro/
│   │   ├── application/      # Use Cases (Business Rule Orchestration)
│   │   │   └── usecase/
│   │   ├── data/             # Infrastructure & Implementation
│   │   │   ├── local/        # Room DB, DAOs, Entities
│   │   │   └── repository/   # Repository Implementations
│   │   ├── domain/           # Pure Business Logic
│   │   │   ├── logic/        # Nutrition calculation logic
│   │   │   ├── mapper/       # Entity <-> Domain mappers
│   │   │   ├── model/        # Data models (DailyHistory, Goal, etc.)
│   │   │   └── repository/   # Domain interfaces
│   │   ├── presentation/     # UI Layer
│   │   │   ├── components/   # Reusable UI (Charts, Cards)
│   │   │   ├── navigation/   # Compose Navigation
│   │   │   ├── screen/       # Root Screen Composables
│   │   │   └── viewmodel/    # State management
│   │   └── ui/               # Design System
│   │       └── theme/        # Colors, Typography, Shapes
│   ├── build.gradle.kts      # App-level build config
├── gradle/                   # Gradle wrapper
├── build_output.txt          # Recent build logs
└── README.md                 # Project documentation
```

---

## 📈 Performance Tracking

NutriPro uses custom-built graphics for performance monitoring:
- **Calorie Flow**: Bar chart showing daily distribution.
- **Trend Analysis**: Line chart visualize long-term consistency.
- **Macro Breakdown**: Pie charts for Protein/Fat/Fiber ratio.

---

## 📜 License

This project is for educational and health management purposes. 
*Designed with 💚 and precision.*