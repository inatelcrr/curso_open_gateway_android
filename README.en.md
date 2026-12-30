# Application for Android, developed during the Open Gateway training course

🇧🇷 [Leia em português](README.md)

This project was created during the Open Gateway training course, which can be found in the following links. The project itself is an Android application that uses the **Open Gateway** (CAMARA) APIs. It authenticates the user by phone number with AWS Cognito and the Open Gateway authorization code flow, validates identity data with KYC Match, and runs a simulated ride sharing flow. For it to work, you need the [backend](https://github.com/inatelcrr/curso_open_gateway_backend) project, which must be hosted on AWS.

· Developed by xGMobile - EMBRAPII Inatel Competence Center in 5G and 6G Networks.

📖 Do you want to know more about Open Gateway? Discover our **online training courses**:
- [Training in Open Gateway - Android](https://online.inatel.br/curso/capacitacao-em-open-gateway-android/)
- [Training in Open Gateway - iOS](https://online.inatel.br/curso/capacitacao-em-open-gateway-ios/)

Also discover the project for iOS, which can be found in the following repository:
- [iOS App](https://github.com/inatelcrr/curso_open_gateway_ios)

· Tags: Open Gateway, Kotlin, Jetpack Compose, Hilt, Room + SQLCipher, Retrofit/OkHttp, AWS Cognito

## Requirements

| Item | Version |
|---|---|
| Android Studio | Recent release that supports AGP 9.2 |
| JDK | 17 |
| Android SDK | Platform 36 (`minSdk` 26) |
| Device | Physical Android 8.0+ phone with a SIM card from a supported carrier and mobile data on |
| Backend | Access to the course backend (Cognito app client and API Gateway endpoints) |

Emulators and Wi-Fi do not work for the Open Gateway flows: they need the cellular network.

## Installation

1. Clone the repository and open it in Android Studio.

   ```bash
   git clone <repository-url>
   cd curso_open_gateway_android
   ```

2. Set the backend values in `app/src/main/java/br/inatel/ogwcursoandroid/utils/AppConfiguration.kt`. Use the values provided for your environment and do not commit them to a public repository.

   ```kotlin
   object AppConfiguration {
       val awsRegion = "<aws-region>"
       val cognitoClientId = "<cognito-app-client-id>"
       val mobileBaseUrl = "https://<mobile-api-host>/<stage>/"
       val authorizationCodeBaseUrl = "https://<authorization-code-api-host>/<stage>/"
   }
   ```

3. Make sure `local.properties` in the project root points to your Android SDK. Android Studio creates it for you:

   ```properties
   sdk.dir=/path/to/Android/sdk
   ```

4. Enable USB debugging on the phone and connect it. Turn off Wi-Fi and keep mobile data on.

5. Build and install:

   ```bash
   ./gradlew installDebug        # debug build on the connected device
   ./gradlew assembleRelease     # release build
   ./gradlew test                # unit tests
   ```

   Or select the `app` configuration in Android Studio and press Run.

## Project structure

```
app/src/main/java/br/inatel/ogwcursoandroid/
├── AppInit.kt        Application class (Hilt)
├── MainActivity.kt
├── services/         Managers (authentication, KYC, ride sharing, user, preferences) and network layer
├── ui/               Compose screens and ViewModels (home, sign in, profile, ride)
└── utils/            AppConfiguration (backend settings)
```

## Security notes

- Do not commit real endpoints, client IDs, keystores or `local.properties`.
- Tokens are stored encrypted with a key held in the Android Keystore.
