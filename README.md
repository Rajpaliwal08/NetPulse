# NetPulse

A lightweight Android network inspector that captures OkHttp calls
and surfaces them as notifications with full request and response details.

[![JitPack](https://jitpack.io/v/Rajpaliwal08/netpulse.svg)](https://jitpack.io/#Rajpaliwal08/netpulse)
![MinSDK](https://img.shields.io/badge/minSdk-21-brightgreen)
![License](https://img.shields.io/badge/license-MIT-blue)

## Features

- Captures every OkHttp network call automatically
- Shows a live notification with request count and latest call summary
- Tap the notification to browse all captured calls
- Full request and response details — headers, body, status code, duration
- Color-coded HTTP methods and status codes for quick scanning
- Clear all calls with a single tap
- Thread-safe — safe to use with concurrent requests

## Installation

**Step 1 — Add JitPack to `settings.gradle.kts`:**

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

**Step 2 — Add the dependency:**

```kotlin
dependencies {
    implementation("com.github.rajpaliwal08:netpulse:1.0.0")
}
```

## Setup

```kotlin
val client = OkHttpClient.Builder()
    .addInterceptor(NetPulse.interceptor(context))
    .build()
```

That is all. NetPulse will capture every call made through this client.

## Usage

Every network call made through the configured `OkHttpClient` is captured automatically.
A notification appears after each call showing the total count and the latest result.
Tapping the notification opens the inspector UI.

**Optional API:**

```kotlin
// Get all captured calls programmatically
val calls = NetPulse.getCalls()

// Clear all captured calls
NetPulse.clearCalls()
```

## Requirements

- Android minSdk 21+
- OkHttp 4.x
- Kotlin

## License

MIT License — Copyright (c) 2026 Rajpaliwal08