# 🍛💊 Aahar-Rx: The Cultural-Context Drug Interaction Checker

[![Java 17](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot 3.4](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Android SDK](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Google GenAI Gemini 2.0](https://img.shields.io/badge/Gemini-2.0_Flash_Multimodal-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://ai.google.dev/)
[![Material Design 3](https://img.shields.io/badge/Material_Design-3-795548?style=for-the-badge&logo=material-design&logoColor=white)](https://m3.material.io/)
[![Gradle 8.9](https://img.shields.io/badge/Gradle-8.9-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org/)

> **Aahar-Rx** is an AI-powered clinical pharmacology platform designed to bridge the Western dataset bias in standard drug interaction databases by cross-referencing regional Indian diets (e.g., *Karela, Turmeric/Curcumin, Amla, Methi, High-Tannin Chai*) with prescribed allopathic medications (e.g., *Metformin, Warfarin, Statins, ACE Inhibitors*) in real-time.

---

## 🌟 Key Highlights & Innovations

1. **Dual-Lens Visual Capture (CameraX)**:
   - **Step 1 ("Capture Food")**: Snaps cooked Indian/regional meal plates.
   - **Step 2 ("Capture Medicine")**: OCR-focused capture of prescription strips, boxes, or bottles.
2. **Gemini 2.0 Multimodal Grounding Engine**:
   - Evaluates both images concurrently using clinical pharmacology & ethnobotanical grounding rules.
   - Strictly enforced JSON Schema output with zero Markdown hallucination (`temperature = 0.0`).
3. **Dynamic Clinical Severity Triaging**:
   - 🔴 **CRITICAL (`#D32F2F`)**: High-priority alert (e.g., *Metformin + Karela* hypoglycemic shock; *Warfarin + Turmeric* hemorrhage risk).
   - 🟡 **MODERATE (`#FFA000`)**: Caution & spacing recommendation (e.g., *Iron + Chai* tannin chelation; *Ciprofloxacin + Dahi/Paneer*).
   - 🟢 **SAFE (`#388E3C`)**: Verified safe combination.
4. **Bilingual Localization (English & हिन्दी)**:
   - Complete bilingual UI and localized clinical headline, mechanisms, and dietary advisories.

---

## 🔬 Clinical Grounding Rules Database

| Medication / Active Salt | Regional Food / Bioactive Herb | Severity | Biochemical Mechanism & Risk |
| :--- | :--- | :--- | :--- |
| **Metformin / Sulfonylureas** | **Karela (Bitter Gourd)** (*Charantin & Polypeptide-p*) | 🔴 **CRITICAL** | Synergistic glucose-lowering effect leading to acute, severe hypoglycemic shock. |
| **Warfarin / Aspirin** | **Turmeric / Haldi** (*Curcumin high-dose*) | 🔴 **CRITICAL** | Curcumin inhibits platelet aggregation and potentiates anticoagulants, causing hemorrhage risk. |
| **MAO Inhibitors** | **Fermented Foods (Idli/Dosa batter, aged achar)** | 🔴 **CRITICAL** | High Tyramine in fermented foods triggers hypertensive crisis. |
| **Statins (Atorvastatin)** | **Amla / Citrus (Grapefruit)** | 🟡 **MODERATE** | CYP3A4 inhibition increases systemic statin bioavailability, elevating myopathy/rhabdomyolysis risk. |
| **Oral Iron Supplements** | **Chai (Tea) / Coffee** | 🟡 **MODERATE** | Polyphenols & tannins chelate elemental iron, reducing absorption by 60%–70%. |
| **Ciprofloxacin / Tetracycline** | **Dairy (Dahi, Paneer, Milk)** | 🟡 **MODERATE** | Divalent calcium cations chelate fluoroquinolones, significantly lowering bioavailability. |
| **ACE Inhibitors / ARBs** | **High-Potassium Foods & High-Salt Pickles** | 🟡 **MODERATE** | Risk of hyperkalemia and blunted antihypertensive response. |
| **Digoxin** | **High-Fiber Grains (Ragi, Jowar, Bajra)** | 🟡 **MODERATE** | Soluble fibers bind digoxin in the GI tract, reducing therapeutic efficacy. |

---

## 🏗️ Architecture & Technology Stack

```mermaid
graph TD
    A[Android Client - CameraX] -->|1. Capture Meal Plate| B(temp_food.jpg)
    A -->|2. Capture Pill Strip| C(temp_medicine.jpg)
    A -->|3. Multipart POST /api/v1/analyze| D[Spring Boot 3.4 Gateway]
    D -->|Part.fromBytes + Schema| E[Google GenAI SDK - Gemini 2.0 Flash]
    E -->|Structured JSON Output| D
    D -->|InteractionResponse DTO| A
    A -->|Dynamic UI Rendering| F[ResultBottomSheetDialog / ResultActivity]
```

### 📱 Android Client (`/android`)
- **Language & Runtime**: Native Java 17, minSdk 26 (Android 8.0+), targetSdk 34.
- **Camera Subsystem**: AndroidX CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view` `v1.4.1`).
- **Networking**: Retrofit 2.11.0, OkHttp 4.12.0 with HTTP logging interceptor and 30-second timeouts.
- **UI/UX Framework**: Material Design 3 Components (Material Cards, Floating Action Buttons, Bottom Sheet Dialogs, ViewBinding).

### ⚙️ Backend Gateway (`/backend`)
- **Framework**: Spring Boot 3.4.3 (`spring-boot-starter-web`, `spring-boot-starter-validation`, `lombok`).
- **AI Integration**: Official `com.google.genai:google-genai` (v1.1.0) SDK communicating with Gemini 2.0 Flash.
- **Serialization**: Jackson ObjectMapper with strict JSON Schema binding.

---

## 📂 Repository Structure

```
Aahar-Rx/
├── .gitignore
├── README.md
│
├── backend/                                   # Spring Boot 3.4 Gateway & AI Pipeline
│   ├── pom.xml
│   └── src/main/
│       ├── resources/
│       │   └── application.yml
│       └── java/com/aaharrx/backend/
│           ├── AaharRxApplication.java        # Main Bootstrap
│           ├── config/
│           │   ├── GeminiConfig.java          # Google GenAI Client Bean
│           │   └── WebConfig.java             # CORS Configuration
│           ├── controller/
│           │   └── AnalyzeController.java     # POST /api/v1/analyze & GET /health
│           ├── dto/
│           │   └── InteractionResponse.java   # Record DTO
│           ├── exception/
│           │   └── GlobalExceptionHandler.java# REST Exception Advice
│           └── service/
│               └── GeminiAnalysisService.java # AI Multimodal Clinical Engine
│
└── android/                                   # Native Android Java Application
    ├── build.gradle                           # AGP 8.5.0
    ├── settings.gradle
    ├── gradle.properties
    ├── local.properties                       # Android SDK location
    └── app/
        ├── build.gradle                       # Dependencies & ViewBinding
        ├── proguard-rules.pro
        └── src/main/
            ├── AndroidManifest.xml            # Camera & Network Permissions
            ├── java/com/aaharrx/app/
            │   ├── CameraCaptureActivity.java # Stateful Dual Capture Controller
            │   ├── MainActivity.java          # Launcher
            │   ├── ResultActivity.java        # Standalone Result View
            │   ├── ResultBottomSheetDialog.java# Dynamic BottomSheet Dialog
            │   ├── model/
            │   │   └── InteractionResponse.java# POJO Model (Gson annotations)
            │   └── network/
            │       ├── ApiClient.java         # Singleton Retrofit & OkHttp client
            │       ├── ApiService.java        # Multipart API Interface
            │       └── RetrofitClient.java    # Compatibility wrapper
            └── res/
                ├── drawable/                  # Vector drawables & dynamic badges
                ├── layout/                    # XML ViewBinding Layouts
                ├── values/                    # English Strings, Colors, Themes
                └── values-hi/                 # हिन्दी Strings dictionary
```

---

## 🚀 Getting Started

### Prerequisites
- **JDK**: Java 17+ (e.g., Eclipse Temurin 17).
- **Maven**: 3.9+ (Installed at `C:\tools\maven\apache-maven-3.9.16` or standard PATH).
- **Android SDK**: API Level 26+ installed.
- **Google Gemini API Key**: Obtain a free API key from [Google AI Studio](https://aistudio.google.com/).

---

### 1. Running the Spring Boot Backend

```bash
# 1. Clone the repository
git clone https://github.com/your-username/Aahar-Rx.git
cd Aahar-Rx/backend

# 2. Set your Google Gemini API Key
# On Windows (PowerShell):
$env:GEMINI_API_KEY = "your_gemini_api_key_here"

# On Linux / macOS (Bash):
export GEMINI_API_KEY="your_gemini_api_key_here"

# 3. Build & Run
mvn clean spring-boot:run
```

The backend starts at `http://localhost:8080`.

#### Health Verification:
```bash
curl http://localhost:8080/api/v1/health
```
```json
{
  "service": "aahar-rx-backend",
  "status": "UP",
  "timestamp": "2026-08-23T10:40:26.712Z"
}
```

---

### 2. Building & Running the Android App

#### Option A: Using Gradle CLI
```bash
cd Aahar-Rx/android

# Build Debug APK
./gradlew assembleDebug

# Output binary located at:
# android/app/build/outputs/apk/debug/app-debug.apk

# Install to connected device or emulator:
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

#### Option B: Using Android Studio
1. Launch **Android Studio**.
2. Select **Open** and choose the `Aahar-Rx/android` folder.
3. Allow Gradle to sync.
4. Press **Run** (Shift + F10) on an emulator or connected physical Android device.

> **💡 Physical Device Tip**: When testing on a physical phone, update the `BASE_URL` in [`ApiClient.java`](android/app/src/main/java/com/aaharrx/app/network/ApiClient.java) from `http://10.0.2.2:8080/` to your computer's local Wi-Fi IP address (e.g. `http://192.168.1.X:8080/`).

---

## 📡 API Specification

### `POST /api/v1/analyze`
Accepts multipart form data containing food and drug images.

#### Request Parameters
| Parameter | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `meal_image` (or `mealImage`) | File (image/jpeg, png) | Yes | Image of the cooked meal plate |
| `medicine_image` (or `medicineImage`) | File (image/jpeg, png) | Yes | Image of medicine strip, box, or prescription |
| `language` | String ("en" \| "hi") | No | Target response language (Default: `en`) |

#### Sample cURL Request
```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -F "meal_image=@sample_karela_curry.jpg" \
  -F "medicine_image=@sample_metformin_strip.jpg" \
  -F "language=en"
```

#### Sample Response Payload (`InteractionResponse.java`)
```json
{
  "riskLevel": "CRITICAL",
  "detectedFood": "Bitter Gourd / Karela (Momordica charantia)",
  "detectedDrug": "Metformin Hydrochloride 500mg",
  "localizedHeadline": "Critical Hypoglycemia Risk: Combined blood sugar lowering effect",
  "clinicalExplanation": "Karela contains charantin and polypeptide-p which possess insulin-mimetic properties. When taken with Metformin, they exert a potent additive hypoglycemic effect that can lead to acute dizziness, fainting, and severe low blood sugar.",
  "dietaryAction": "Avoid consuming concentrated bitter gourd juice or dishes within 4 hours of your Metformin dose. Monitor blood glucose closely.",
  "scientificReferences": [
    "Journal of Ethnopharmacology: Antidiabetic properties of Momordica charantia",
    "AYUSH Integrated Diabetes Management Clinical Protocol"
  ]
}
```

---

## 🔒 Security & Privacy
- Zero persistent storage of personal meal or prescription images.
- All temporary cache files in Android are deleted upon session reset or garbage collection.
- Enforced strict model constraints with zero-temperature generation for deterministic clinical facts.

---

## 📜 Medical Disclaimer
*Aahar-Rx is an AI research and informational prototype. It is designed to assist dietary awareness and is not a substitute for professional clinical advice, medical diagnosis, or prescription modifications from a licensed physician or registered dietitian.*

---

## 📄 License
Distributed under the MIT License. See `LICENSE` for more information.
