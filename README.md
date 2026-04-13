# LLM Android Demo

An Android teaching app that demonstrates **three ways to integrate large language models into an Android application**:

1. **Cloud LLM** using **Gemini**
2. **On-device LLM** using **Gemma** running locally on the phone
3. **Local server LLM** using **Ollama** running on a laptop/workstation

This project is designed as a **comparison platform** rather than a production chatbot. The goal is to help students understand how the same Android UI can talk to three different inference backends with very different setup requirements, tradeoffs, and privacy characteristics.

---

## What this project demonstrates

This app helps you compare three deployment patterns:

- **Cloud inference**: the phone sends the prompt to a remote API
- **On-device inference**: the model runs directly on the Android device
- **Local network inference**: the phone sends the prompt to a model running on a nearby machine through Ollama

All three screens follow the same interaction pattern:

- enter a prompt
- optionally use a preset prompt
- submit the request
- display the generated answer

That makes it easy to compare architecture, latency, privacy, and connectivity.

---

## App architecture

This is intentionally a small and teachable Android app.

### Design choices

- **Single activity**
- **Multiple fragments**
- **Java + XML layouts**
- **Retrofit + Gson** for networking
- **OkHttp logging interceptor** for debugging
- **Helper class** for on-device model setup and inference

### Main screens

- `HomeFragment`
- `CloudLLMFragment`
- `OnDeviceLLMFragment`
- `OllamaLLMFragment`

### Main supporting files

#### UI and navigation

- `MainActivity.java`
- `activity_main.xml`
- `fragment_home.xml`
- `fragment_cloud_llm.xml`
- `fragment_on_device_llm.xml`
- `fragment_ollama_llm.xml`

#### Gemini cloud integration

- `GeminiRequest.java`
- `GeminiResponse.java`
- `GeminiApiService.java`

#### Ollama integration

- `OllamaRequest.java`
- `OllamaResponse.java`
- `OllamaApiService.java`

#### On-device integration

- `OnDeviceLLMHelper.java`

---

## Tech stack

- **Android Studio**
- **Java**
- **Android Views + XML**
- **Retrofit**
- **Gson Converter**
- **OkHttp Logging Interceptor**
- **MediaPipe / AI Edge LLM runtime** for on-device inference
- **Ollama** for local model serving
- **Gemini API** for cloud inference

---

## Minimum requirements

- Android Studio installed
- Android SDK installed
- **Minimum SDK 27**
- Internet connection for Gemini and Ollama testing
- A **physical Android phone** is recommended for the on-device model setup
- A laptop/workstation for running Ollama

---

## How to run this project

## 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd <YOUR_PROJECT_FOLDER>
```

Open the project in **Android Studio**.

---

## 2. Let Gradle sync

When Android Studio opens the project:

- wait for Gradle sync to finish
- install any missing SDK components if Android Studio prompts you
- let the project index completely before running it

---

## 3. Check `app/build.gradle`

Make sure your project includes:

- Retrofit
- Gson converter
- OkHttp logging interceptor
- the on-device LLM dependency used by your Gemma helper class

Also make sure `buildConfigField` is used for the Gemini API key.

Example:

```gradle
def geminiApiKey = project.findProperty("GEMINI_API_KEY") ?: ""
buildConfigField "String", "GEMINI_API_KEY", "\"${geminiApiKey}\""
```

---

## 4. Check `AndroidManifest.xml`

This app needs internet access for:

- Gemini cloud requests
- Ollama local-network requests

Make sure the manifest contains:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Because Ollama is often used over plain HTTP during classroom demos, this project also needs cleartext networking enabled.

If your manifest references `@xml/network_security_config`, create:

`res/xml/network_security_config.xml`

with:

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true" />
</network-security-config>
```

---

## 5. Configure Gemini API key

The Gemini API requires an API key.

### Step 1: Create a Gemini API key

1. Go to **Google AI Studio**
2. Sign in with your Google account
3. Create or import a Google Cloud project if needed
4. Open the **API Keys** page
5. Create a Gemini API key

### Step 2: Add the key to `local.properties`

Open the root-level `local.properties` file and add:

```properties
GEMINI_API_KEY=your_actual_key_here
```

### Step 3: Read the key from `BuildConfig`

Your Android code should use:

```java
BuildConfig.GEMINI_API_KEY
```

Do **not** hardcode the key in your Java source files if you plan to push the project to GitHub.

---

## 6. Configure the on-device Gemma model

The on-device part of this project expects a **`.task` model file** on the Android device.

### Important

Your helper class expects this exact path:

```text
/data/local/tmp/llm/gemma-3-270m-it-int8.task
```

If the filename or path does not match exactly, the app will fail to load the on-device model.

### Option A: You already have the `.task` model file

If your lecturer, lab material, or repository already gives you the correct `.task` file, use that file directly and skip to the ADB push step below.

### Option B: You need to create the `.task` model file

A common workflow is:

1. Download the official Gemma model weights from Hugging Face
2. Convert them to a LiteRT / TFLite-compatible model
3. Bundle them into a MediaPipe `.task` file

### Download official Gemma weights

```bash
python -m venv hf
source hf/bin/activate
pip install huggingface_hub[cli]
hf download google/gemma-3-270m-it --local-dir ./gemma-3-270m-it
```

### Convert to LiteRT

Create a Python environment and install LiteRT Torch:

```bash
python -m venv litert-torch
source litert-torch/bin/activate
pip install "litert-torch>=0.8.0"
```

Then follow Google’s Gemma conversion guide to export the downloaded Gemma model into a LiteRT `.tflite` model.

### Bundle the model into a `.task` file

```bash
python -m venv mediapipe
source mediapipe/bin/activate
pip install mediapipe
```

Then use the MediaPipe bundler to package:

- the LiteRT `.tflite` model
- the tokenizer
- prompt configuration

into a final `.task` bundle.

After that, rename or copy the final file so your project uses:

```text
gemma-3-270m-it-int8.task
```

### Push the model to the Android phone

Connect your Android phone with **USB debugging enabled**.

Run:

```bash
adb devices
adb shell mkdir -p /data/local/tmp/llm/
adb push gemma-3-270m-it-int8.task /data/local/tmp/llm/gemma-3-270m-it-int8.task
```

If the file is pushed successfully, your app should be able to initialize the on-device model.

### Notes

- Use a **real Android device** for best results
- The first model load can take time
- Keep prompts short during initial testing
- On-device inference performance depends heavily on the phone’s hardware

---

## 7. Install Ollama

Ollama is available on **macOS**, **Windows**, and **Linux**.

### macOS

Install the app by downloading the official `.dmg`, moving it to `Applications`, and letting it add the `ollama` CLI to your PATH.

### Windows

Install using the official `OllamaSetup.exe` installer.

### Linux

A common install command is:

```bash
curl -fsSL https://ollama.com/install.sh | sh
```

On Linux, you can also run Ollama as a startup service if needed.

---

## 8. Start Ollama and download the model

Your Android project expects an Ollama model such as:

```text
llama3.1:8b
```

Run:

```bash
ollama run llama3.1:8b
```

That command downloads the model if it is not already present and starts a local interactive session.

You can stop the interactive prompt after confirming the model works.

---

## 9. Expose Ollama to your Android app

By default, Ollama listens on:

```text
127.0.0.1:11434
```

That is enough for local desktop use, but it is **not enough for a physical Android phone** on your Wi-Fi network.

### For Android emulator

Keep the base URL in the app as:

```text
http://10.0.2.2:11434/
```

`10.0.2.2` is the special Android emulator alias for the host machine.

### For a real Android phone

1. Make sure the phone and laptop are on the same Wi-Fi network
2. Find your laptop’s local IP address, for example `192.168.1.50`
3. Update the Android base URL to:

```text
http://192.168.1.50:11434/
```

### Make Ollama listen on the network

If your phone must connect over Wi-Fi, start Ollama with a network bind address:

```bash
OLLAMA_HOST=0.0.0.0:11434 ollama serve
```

This allows devices on the local network to reach the Ollama server.

---

## 10. Run the Android app

Now you can run the project.

### In Android Studio

1. Select your emulator or connected device
2. Click **Run**
3. Wait for the app to install
4. Open the app

You should see the **home screen** with three buttons:

- Cloud LLM
- On-Device LLM
- Ollama LLM

---

## 11. Test each mode

## A. Test navigation

- open Cloud screen
- go back
- open On-Device screen
- go back
- open Ollama screen

If all three screens load, your fragment navigation is working.

## B. Test Gemini cloud mode

Try a short prompt such as:

```text
Explain machine learning in 3 simple sentences.
```

Expected behavior:

- progress bar appears
- send button is disabled
- response is displayed
- button is re-enabled

## C. Test Ollama mode

Before testing from the phone, confirm Ollama is already running on your laptop.

Try:

```text
Explain machine learning in 3 simple sentences.
```

Expected behavior:

- request reaches the local Ollama server
- response appears in the Android app

## D. Test on-device mode

When opening the On-Device screen:

- the model may take time to load
- status text should show loading first
- the ask button should remain disabled until initialization finishes

Try a short prompt such as:

```text
What is photosynthesis? Explain simply.
```

Expected behavior:

- the model initializes
- partial text may stream in gradually
- the final response appears in the response box

---

## Suggested demo prompts

Use the same prompt across all three modes to compare them fairly.

Examples:

```text
Explain photosynthesis in 3 simple sentences.
```

```text
Explain machine learning to a beginner.
```

```text
Create 5 flashcards about the water cycle.
```

---

## Common issues and fixes

## Gemini issues

### 1. API key error or unauthorized response

Check:

- `local.properties` contains `GEMINI_API_KEY`
- `build.gradle` reads that property correctly
- the app uses `BuildConfig.GEMINI_API_KEY`

### 2. HTTP 429 or quota error

This usually means rate limiting or quota exhaustion.

Fix:

- use your own key
- wait and retry later
- check usage in Google AI Studio / Google Cloud

---

## On-device issues

### 1. Model does not load

Check:

- file path is exactly `/data/local/tmp/llm/gemma-3-270m-it-int8.task`
- filename is exactly correct
- `adb push` completed successfully
- your device is capable of running the selected model

### 2. Model loads slowly

This can be normal.

Factors include:

- device RAM
- CPU/GPU/NPU capability
- model size
- first-time initialization overhead

---

## Ollama issues

### 1. Failed to connect / connection refused

Check:

- Ollama is running
- port `11434` is available
- the app base URL is correct
- emulator uses `10.0.2.2`
- real phone uses the laptop’s LAN IP address
- phone and laptop are on the same network
- Ollama is listening on a reachable address

### 2. Model not found

Check:

- the model name in Android code matches the model you ran in Ollama
- you already executed `ollama run llama3.1:8b`

### 3. Timeout

Possible causes:

- first model startup is still warming up
- the laptop is underpowered
- the model is too large
- the base URL is wrong

---

## Architectural comparison

| Mode | Where model runs | Internet needed | Privacy | Setup difficulty | Best use case |
|---|---|---:|---|---|---|
| Gemini | Remote cloud | Yes | Lower | Easier | Fast cloud demos |
| On-device Gemma | Android phone | No for inference | Higher | Harder | Offline / privacy-first demos |
| Ollama | Nearby laptop/workstation | Local network | Medium to high | Medium | Labs, classrooms, local prototyping |

---

## Why this project is useful for teaching

This project is useful in workshops because it keeps the **UI stable** while changing the **inference architecture** underneath.

Students can clearly see that one Android app can:

- call a remote cloud model
- run a local model on the device
- call a model running on a nearby machine

That makes it a strong teaching example for:

- mobile AI integration
- deployment tradeoffs
- privacy and connectivity decisions
- debugging model setup versus app logic

---

## Production improvements

If you want to evolve this beyond a classroom project, consider:

- moving secrets off the client and behind a backend
- using MVVM or another cleaner architecture
- making model names configurable
- improving error handling and retry logic
- improving lifecycle management for on-device resources
- adding conversation history or persistence
- tightening network security for local-server mode
- testing on more physical devices

---

## Official references

### Gemini API

- Google AI Studio: https://ai.google.dev/aistudio
- Gemini API keys: https://ai.google.dev/gemini-api/docs/api-key
- Gemini API quickstart: https://ai.google.dev/gemini-api/docs/quickstart

### Gemma on mobile

- Deploy Gemma on mobile devices: https://ai.google.dev/gemma/docs/integrations/mobile
- Convert Hugging Face Safetensors to MediaPipe Task: https://ai.google.dev/gemma/docs/conversions/hf-to-mediapipe-task

### Ollama

- Ollama quickstart: https://docs.ollama.com/quickstart
- Ollama FAQ: https://docs.ollama.com/faq
- Ollama macOS install: https://docs.ollama.com/macos
- Ollama Windows install: https://docs.ollama.com/windows
- Ollama Linux install: https://docs.ollama.com/linux

---

## License

Add your project license here.

Example:

```text
MIT License
```

---


Example:

```text
Created for Android LLM Integration Workshop
```
