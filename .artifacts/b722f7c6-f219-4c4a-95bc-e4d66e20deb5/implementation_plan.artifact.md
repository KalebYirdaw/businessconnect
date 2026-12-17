# Implementation Plan: Dark/Light Theme Toggle & User Authentication with Data Isolation

This plan outlines the steps to add user authentication (Sign-In/Sign-Up) with data isolation (per-user business logs) and a user-controlled Dark/Light theme toggle to BusinessConnect.

## User Review Required

> [!IMPORTANT]
> **Database Migration**: Adding user isolation requires associating businesses with a `userId`. Existing local business records will be assigned to a default user (e.g., ID 1) during database migration.

## Proposed Changes

### Database & Models
#### [NEW] [UserEntity.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/UserEntity.kt)
- Defines the user model (`id`, `username`, `passwordHash` or `password`).

#### [NEW] [UserDao.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/UserDao.kt)
- Provides queries for user login, registration, and lookup by username.

#### [MODIFY] [BusinessEntity.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/BusinessEntity.kt)
- Add `userId: Int = 1` field to tie businesses to specific users.

#### [MODIFY] [BusinessDao.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/BusinessDao.kt)
- Update `getAllBusinesses()` and other queries to accept or filter by `:userId`.

#### [MODIFY] [BusinessDatabase.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/BusinessDatabase.kt)
- Add `UserEntity` to database entities, increment version, and add migration handling `userId` column addition and `users` table creation.

### Authentication & Theme UI
#### [NEW] [SignInScreen.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/SignInScreen.kt)
- Clean Material 3 login and sign-up screen.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Proline/Downloads/businessconnect-main%20(1)/businessconnect-main/app/src/main/java/com/example/businessconnect/MainActivity.kt)
- Manage current user session (`userId`, username) in SharedPreferences/State.
- Manage dark/light theme preference state with toggle in UI.
- Gate navigation between `SignInScreen` and main app (`BusinessConnectApp`).

## Verification Plan

### Automated Tests
- Run Gradle build to ensure compilation: `gradle_build("app:assembleDebug")`.

### Manual Verification
- Test creating a new user account, adding businesses, logging out, and logging into another account to verify data isolation.
- Test toggling between dark and light themes in the app.
