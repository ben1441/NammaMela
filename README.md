# Namma-Mela — Digital Box Office for Rural Drama

## Problem Statement
Village Mela drama performances have no digital infrastructure. Theater managers communicate show details entirely by word of mouth. Patrons travelling distances of 50 km or more have no way to verify seat availability or cast information before departure. The absence of a reservation system results in patron disappointment, revenue inefficiency for troupes, and erosion of audience trust in rural cultural events. Namma-Mela provides a digital ticketing workflow to solve this.

## Features
- **Tonight's Play:** Display show poster, title, venue, and duration.
- **Cast List:** Display Lead Actor, Comedian, and Singer with name and photo.
- **Seat Map:** Interactive grid showing real-time availability of seats.
- **Seat Reservation:** Real-time synchronized seat booking system (using Firestore transactions to prevent duplicate booking).
- **Manager Dashboard:** PIN-protected dashboard for theater managers to update show details and cast information.
- **Cross-Platform Themes:** Beautiful and cohesive Theatrical Dark Theme designed with `Playfair Display` and `Roboto` fonts.

## Tech Stack
### Android App
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM (Model-View-ViewModel) + Single-Activity Architecture
- **State Management:** StateFlow & Kotlin Coroutines
- **Navigation:** Jetpack Compose Navigation
- **Backend / DB:** Firebase Cloud Firestore (Real-time updates & atomic transactions)

### Web Interface
- **Framework:** React + Vite
- **Language:** TypeScript
- **Styling:** Tailwind CSS (Theatrical Theme)
- **Backend / DB:** Firebase Cloud Firestore

## Installation & Setup

### Android App
1. Open Android Studio and select **Open an Existing Project**.
2. Navigate to the root directory `NammaMela` and select it.
3. Wait for Gradle to finish syncing the dependencies.
4. Run the app on an Android Emulator or a physical device:
   ```bash
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

### Web App
1. Navigate to the web application directory:
   ```bash
   cd namma-mela-web
   ```
2. Install the necessary dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run dev
   ```
4. Access the web interface at `http://localhost:5173`.

## Folder Structure
```
NammaMela/
├── app/                  # Android Native App (Kotlin, Compose)
│   ├── src/main/java/... # UI, ViewModels, Data layer
│   └── build.gradle.kts  # App level gradle configuration
├── namma-mela-web/       # React Web App (TypeScript, Tailwind)
│   ├── src/              # React components, screens, styling
│   └── package.json      # Node dependencies and scripts
└── build.gradle.kts      # Project level gradle configuration
```

## Future Improvements
- **Fan Wall:** A space for audience members to leave post-show applause and comments.
- **Payment Processing:** Full digital payments integration instead of simulated reservations.
- **Push Notifications:** Alerting patrons of new shows and available tickets.
