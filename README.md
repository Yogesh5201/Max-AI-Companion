# Max AI Companion — Multimodal Android, 3D & Voice Assistant

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android%20SDK%2034-7F52FF?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![FastAPI](https://img.shields.io/badge/FastAPI-Python-009688?style=for-the-badge&logo=fastapi)](https://fastapi.tiangolo.com/)

**Max AI Companion** is a multi-surface embodied AI companion combining native **Android (Kotlin + Filament 3D rendering + Room SQLite)**, a **FastAPI local voice/chat server (Whisper STT + Coqui TTS + SQLAlchemy)**, and **Unity / Blender 3D character animation controllers**.

---

## Architecture Overview

| Module | Directory | Responsibility |
| :--- | :--- | :--- |
| **Primary Android App** | `max_android/` | Native Android client (`com.max.companion`, `minSdk 26`, `targetSdk 34`), 3D `.glb` character rendering (`FilamentEngine.kt`), procedural lip-sync (`LipSyncEngine.kt`), local Room persistence (`MaxDatabase.kt`, `ConversationDao.kt`), voice I/O (`VoiceManager.kt`), and `DeviceManager.kt`. |
| **Voice & Chat API** | `backend/` | FastAPI service (`app/api/chat.py`, `app/api/audio.py`) integrating SQLAlchemy persistence, speech-to-text (`openai-whisper`), neural text-to-speech (`TTS`), and LLM response services (`app/services/`). |
| **Companion Harness** | `android_app/` | Lightweight companion Android baseline (`com.aurora.companion`). |
| **Unity / Blender Rig** | `unity_project_scripts/` | `blender_setup.py`, `AnimationController.cs`, and `LipSyncController.cs` for character rigging and viseme synchronization. |

---

## Local Setup

### Backend (`FastAPI`)
```bash
cd backend
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --reload --port 8000
```

### Android Client (`max_android`)
Open `max_android/` in Android Studio (JDK 17+, Android SDK 34), allow Gradle sync to fetch dependencies, and run on an Android 8.0+ (`minSdk 26`) device or emulator.

---

## License

MIT License — Copyright (c) 2026 Yogesh Kumar. See [LICENSE](LICENSE). Notice: any bundled third-party 3D character assets remain subject to their respective third-party creators' rights.
