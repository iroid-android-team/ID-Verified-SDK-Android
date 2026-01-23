# 🆔 ID Verified Android SDK

![Version](https://img.shields.io/badge/Version-1.0.0--alpha01-orange.svg?style=flat-square)
![Android](https://img.shields.io/badge/Android-26%2B-green.svg?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-blue.svg?style=flat-square)
![Maven Central](https://img.shields.io/maven-central/v/com.id-verified.idscan/idscan?style=flat-square)
![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg?style=flat-square)

**A powerful Android SDK for identity document scanning and face verification**

[Features](#-features) • [Installation](#-installation) • [Quick Start](#-quick-start) • [Documentation](#-documentation) • [Examples](#-examples)
---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Installation](#-installation)
- [Quick Start](#-quick-start)
- [Configuration](#-configuration)
- [Usage Examples](#-usage-examples)
- [Callbacks & Results](#-callbacks--results)
- [Requirements](#-requirements)
- [License](#-license)

---

## 🎯 Overview

**ID Verified Android SDK** is a comprehensive solution for identity verification in Android applications. It provides seamless document scanning, OCR extraction, and face matching capabilities with a simple, easy-to-integrate API.

### Key Capabilities

- 📄 **Document Scanning**: Scan and verify identity documents (Driver's License, Passport, Green Card, etc.)
- 📸 **Face Verification**: Match selfies with document photos using advanced face recognition
- 🔍 **OCR Extraction**: Extract text data from identity documents
- 🛡️ **Anti-Spoofing**: Detect tampering and ensure document authenticity

---

## ✨ Features

### Document Verification
- ✅ Multiple document types support (Driver's License, Passport, Passport Card, Green Card, International ID)
- ✅ Front and back document capture
- ✅ Camera-based and manual upload options
- ✅ OCR data extraction
- ✅ Identity fraud detection

### Face Verification
- ✅ Selfie capture with live face detection
- ✅ Face matching between selfie and document photo
- ✅ Confidence scoring (0-100)
- ✅ Age and gender verification
- ✅ Anti-spoofing detection
- ✅ Real face check validation

### Developer Experience
- ✅ Simple integration with minimal code
- ✅ Customizable UI flows
- ✅ Comprehensive callback system
- ✅ Detailed error handling

---

## 📦 Installation

### Step 1: Configure Repositories

First, add the required repositories to your `settings.gradle.kts` file (or `settings.gradle` for Groovy):

**settings.gradle.kts** (Kotlin DSL):

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://www.myget.org/F/idscan-public/maven/") }
    }
}
```

**settings.gradle** (Groovy):

```groovy
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://www.myget.org/F/idscan-public/maven/' }
    }
}
```

### Step 2: Add Dependency

Add the dependency to your `build.gradle.kts` (or `build.gradle`) file:

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("com.id-verified.idscan:idscan:1.0.0-alpha01")
}
```

### Gradle (Groovy)

```groovy
dependencies {
    implementation 'com.id-verified.idscan:idscan:1.0.0-alpha01'
}
```



---

## 🚀 Quick Start

### 1. Initialize Configuration

Create an `IDVerifiedConfig` with your license key and email:

```kotlin
val config = IDVerifiedConfig.Builder(
    licenseKey = "YOUR_LICENSE_KEY",
    email = "your-email@example.com"
).build()
```

### 3. Start Document Verification

```kotlin
IDVerifiedActivity.start(this, config = config)
```

### 4. Start Face Verification

```kotlin
SelfieVerifiedActivity.start(this, config = config)
```

### 5. Handle Results

Implement `IDVerifiedListener` to receive verification results:

```kotlin
class MainActivity : AppCompatActivity(), IDVerifiedListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        IDVerifiedCallback.setListener(this)
        // ... rest of your code
    }

    override fun onDocVarified(verificationResponseWrapper: VerificationResponseWrapper) {
        val confidence = verificationResponseWrapper.data.diveResponse
            .faceMatchVerificationResult.faceMatchConfidence
        // Handle successful document verification
    }

    override fun onDocVarificationFailed(error: Error?) {
        // Handle document verification failure
    }

    override fun onFaceVarified(verificationResponseWrapper: VerificationResponseWrapper) {
        val confidence = verificationResponseWrapper.data.diveResponse
            .faceMatchVerificationResult.faceMatchConfidence
        // Handle successful face verification
    }

    override fun onFaceVarificationFailed(error: Error?) {
        // Handle face verification failure
    }

    override fun onDestroy() {
        super.onDestroy()
        IDVerifiedCallback.unregisterListener()
    }
}
```

---

## ⚙️ Configuration

### Basic Configuration

```kotlin
val config = IDVerifiedConfig.Builder(
    licenseKey = "YOUR_LICENSE_KEY",
    email = "your-email@example.com"
).build()
```

### Advanced Configuration

```kotlin
val documentFlowConfig = IDVerifiedConfig.DocumentFlowConfig.Builder()
    .withFront(isManualEnable = true, isCameraEnable = true)
    .withBack(isManualEnable = true, isCameraEnable = true)
    .withFace(isManualEnable = true, isCameraEnable = true)
    .build()

val captureConfig = IDVerifiedConfig.CaptureConfig.Builder()
    .addDocumentType(DocumentType.DriverLicense)
    .addDocumentType(DocumentType.Passport)
    .build()

val config = IDVerifiedConfig.Builder(
    licenseKey = "YOUR_LICENSE_KEY",
    email = "your-email@example.com"
)
    .setDocumentFlowConfig(documentFlowConfig)
    .setCaptureConfig(captureConfig)
    .build()
```

### Configuration Options

#### Document Flow Configuration
- **Front Document**: Enable/disable manual upload and camera capture
- **Back Document**: Enable/disable manual upload and camera capture
- **Face Capture**: Enable/disable manual upload and camera capture

#### Capture Configuration
- **Document Selector**: Enable document type selection
- **Document Types**: Specify allowed document types


---


## 📊 Callbacks & Results

### Verification Response Structure

The SDK returns a `VerificationResponseWrapper` containing:

```kotlin
data class VerificationResponseWrapper(
    val success: Boolean,
    val message: String,
    val data: Data,
    val error: Error?,
    val requestId: Int
)
```

### Key Response Data

#### Document Information
- Personal details (name, DOB, address, etc.)
- Document type and ID number
- Expiration and issue dates
- Issuing authority

#### Face Match Results
- `faceMatchConfidence`: Confidence score (0-100)
- `isAgeCheckSuccess`: Age verification result
- `isGenderCheckSuccess`: Gender verification result
- `assessedAgeFromSelfie`: Detected age from selfie
- `assessedAgeFromDocument`: Detected age from document

#### Document Verification Results
- `isDocumentExpired`: Expiration status
- `isOcrSuccess`: OCR extraction success
- `isPdf417Success`: Barcode reading success
- `isMrzSuccess`: MRZ reading success
- `documentConfidence`: Overall document confidence score

#### Anti-Spoofing Results
- `antiSpoofingFaceImageConfidence`: Anti-spoofing confidence
- `isDataFieldsTampered`: Data tampering detection
- `isPhotoFromDocumentTampered`: Photo tampering detection

### Error Handling

Errors are returned with detailed information:

```kotlin
data class Error(
    val code: String,
    val message: String,
    val multipleErrors: List<MultipleError>,
    val traceId: String
)
```

---

## 📱 Requirements

- **Minimum SDK**: 26 (Android 8.0)
- **Target SDK**: 36 (Android 14+)
- **Kotlin**: 1.9+
- **Java**: 11+
- **Camera**: Required for document and face capture
- **Internet**: Required for server-side verification

---

## 🔧 Supported Document Types

- ✅ Driver's License
- ✅ Passport
- ✅ Passport Card
- ✅ Green Card
- ✅ International ID

---

## 🎨 UI Customization

The SDK provides a complete UI flow out of the box, including:

- Document type selection screen
- Camera capture interface with real-time guidance
- Manual upload option
- Document confirmation screen
- Face capture screen with live detection

All screens follow Material Design guidelines and are fully customizable through the configuration options.

---

## 🔐 Security

- All data is securely transmitted over HTTPS
- License key authentication
- Automatic cache cleanup
- No sensitive data stored locally
- Anti-spoofing protection

---

## 📚 Additional Resources

- Check out the demo app in the `app` module for complete implementation examples
- Review the source code for advanced customization options
- Contact support for license keys and integration assistance

---

## 📄 License

```
Copyright 2026 Deepak Tiwari

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

---

## 👨‍💻 Author

**ID Verified**

- GitHub: [@iroid-android-team](https://github.com/iroid-android-team/ID-Verified-SDK-Android)
- Email: Idverified.com@gmail.com
- Repository: [ID-Verified-SDK-Android](https://github.com/iroid-android-team/ID-Verified-SDK-Android.git)

---

### Developer

**Deepak Tiwari**

- GitHub: [@DeepakTiwari-iRoid](https://github.com/DeepakTiwari-iRoid)
# ID-Verified-SDK-Android
