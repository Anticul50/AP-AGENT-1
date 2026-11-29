# Access Power Mobile Workspace 0.0.1
Prototip local: introducere text și confirmare locală. Nu include AI, voce sau automatizare. Nu solicită permisiuni sensibile. Access Power Standard nu a fost auditat.

Compilare: JDK 17, Gradle 8.9, Android SDK 35; `gradle :app:assembleDebug`. Alternativ, pune toate fișierele (inclusiv .github) la rădăcina unui repository GitHub și rulează workflow-ul Build Android APK din Actions. Descarcă artifactul APMW-debug și extrage APK-ul. APK debug, numai pentru testare. Compilarea nu a fost verificată în mediul de generare.

## 0.1.1
Dictare Android ro-RO, confirmare manuală, TTS și oprire vocală. Preferința offline nu garantează procesare locală. Necesită serviciile vocale ale dispozitivului. APK necompilat; testare Android necesară.

## 0.1.2
DeviceBridge: list installed launchable apps, launch exact app name or package, open HTTP(S) URL. Original implementation, not upstream Kotlin. Uploaded upstream files retained as reference only; license file not supplied. No autonomous screen control or hands-free wake word. Android build not verified.

## 0.1.3
Original Kotlin ActionPlan, ActionExecutor and opt-in Android accessibility service. Manual commands: acasă, înapoi, citește ecranul. Screen reader skips password and editable nodes, does not persist screen results; other visible labels may still contain private data. Main activity is foreground, so reading another app requires a future overlay or other explicit invocation surface. No autonomous interaction or AI chaining. Android build not verified; Access Power Standard audit pending. Enable accessibility only after reviewing and testing the code.

## 0.1.4
Optional accessibility overlay, enabled manually in AP AGENT. Collapsible menu with read screen, Back, Home and disable overlay. No separate draw-over-apps permission required. Screen reading is limited to accessible non-editable nodes, not OCR. No automatic clicking, AI chaining or hands-free activation yet. Build and device behavior unverified; test overlay focus, screen reading, TalkBack coexistence and disable behavior before use. Access Power Standard audit pending.

## 0.1.5
Local static capability registry, installed app inventory, AI app listing and rule-based recommendations. Commands: aplicații ai; recomandă cercetare; recomandă email. No AI invocation or automatic multi-app execution. Registry is not exhaustive. Android build unverified.

## 0.1.8 (combined 0.1.6–0.1.8)
AI handoff via package-scoped Android ACTION_SEND, only after explicit execution; receiving app may not support it. No automatic submission or response extraction. Local explicit preferences: memorează cheie=valoare, amintește cheie, șterge memoria. Preferences are private app storage, not encrypted. Optional immediate execution after Android dictation for four read-only commands; no wake word or continuous listening. Android build and device testing pending. Access Power Standard audit pending.

## 0.1.9 — APH interface adaptation
Reference: Access Power Hunter HunterShell, HunterChat, HunterHeaderTools, read via Lovable. Native Compose adaptation: branded header, AP settings, navigation dialog, persistent light/dark theme, existing command and voice controls. Purple palette selected locally; exact APH CSS not imported. Attachments, full conversation bubbles, desktop sidebar and notifications not yet implemented. No APH server dependency added. Android build and accessibility audit pending.

## 0.1.10 – sherpa-onnx source integration
Original Kotlin JNI API files vendored in app source; Apache license and provenance in third-party. SherpaVoiceBridge accepts PCM and a caller-provided offline model configuration. Not wired into microphone UI. Native JNI binaries and Romanian model absent; no Android compilation or runtime test. Existing voice path retained.

## 0.1.11 — Personal JARVIS companion
Direct reuse of original isair/jarvis structural redaction module and upstream tests in companion/. Noncommercial only; see companion/LICENSE. Not wired to Android; no APK build performed.

## 0.1.12 — Python Native Bridge (personal, non-commercial)
Chaquopy 16.1.0 / Python 3.11 configuration, ARM64 and x86_64. Original JARVIS redaction module packaged unchanged; license included in APK assets. PrivacyBridge invokes scrub_secrets before saving new routed command history; if Python fails, no new history entry is saved. Existing history, preference memory, early-return commands, external transfers and UI are not covered. Regex redaction is not encryption or a complete privacy guarantee. Android build and runtime remain unverified. Python starts on first history write, currently synchronous. Personal/non-commercial license restrictions apply to derivative work.

## 0.1.15 – Voice processing foundation
Original isair/Jarvis commit 9d902577fd7c8d4fe05df7e19c81aaec36c79902: transcript_buffer.py, echo_detection.py, wake_detection.py and their three original test files, copied unchanged. Mobile debug adapter disables logging. RapidFuzz pinned for Chaquopy; Android wheel availability not verified. Host Python: 124 tests passed. These modules are packaged but not wired to microphone, TTS or Android UI. Wake detection operates on text, not raw audio. No APK built.

## 0.1.16 — Hunter UI
Original Hunter OKLCH palette converted to clipped sRGB; compact header and bottom composer, no shortcut cards. Fonts, icons, drawer fidelity and attachment picker remain pending. Android build not verified.

## 0.1.17
Attachment menu with ten options, Android document picker, camera thumbnail capture, URL insertion and character counter. Selected file is local only; no parsing, upload or AI processing yet. No Android compilation or visual validation performed.

## 0.1.18
Separate dictation and foreground turn-based voice loop. Android speech provider may use network; offline preference is not a guarantee. Live auto-execution restricted to VoiceManager allowlist. Tap wave to stop playback; spoken interruption during playback not implemented. Android build and device testing pending.

## 0.1.19
Hunter palette, fixed-height composer, voice glyphs and attachment menu glyphs. Native popup preserves composer layout; Android may reposition popup to fit available space. Existing local command and picker handlers retained; no remote backend or attachment analysis added. Mockups in design/. Android build not verified.

## 0.1.20
Left overlay drawer, ten text-only entries, no separators. Local tools/history/AI app inventory/memory guidance/device resources/settings wired; projects, AP modules and integrations explicitly unavailable. Local active indicator does not assert internet or backend connectivity. Three design references in design/. Home and attachment controls inspected statically; visual parity and Android compilation not verified. Attachment picker does not analyze files. Existing composer uses fixed 88dp text area; exact screenshot geometry not verified.

## 0.1.21
Dedicated navigation screens and AP profile menu. Local project names persist; history uses existing command records, not full conversation threads. Memory, device info, theme and existing tools are connected locally. External integrations, modules and model providers are explicitly unconfigured. No Android build or runtime test performed. Existing home, attachments and drawer retained. Montage is a reference, not a runtime screenshot.

## 0.1.22
LocalBackend deterministic Romanian intent parsing connected to MainActivity. 14 JVM checks passed. No LLM, external backend or Android build verified. Existing voice and UI retained.

## 0.1.23
Local sequential planner, maximum 8 steps. Stops at external handoffs or exceptions; no automatic Gmail search or external completion verification. JVM planner checks only; Android build unverified.

## 0.1.24
Local conversation threads, project association and lexical context command (`context termen`). Explicit memory is redacted before saving. Android build and persistence runtime not verified. No LLM integration.

## 0.1.25 Prompt Engine
Original prompts.chat CSV (CC0), local SQLite via Chaquopy. Commands: `prompturi [termen]`, `prompt [id]`, `salvează prompt Titlu|Text`. Search ranks title/type tokens. No automatic execution. Android build not verified; initial import is synchronous.

## 0.1.26 Context Engine
Local explicit `context <query>` combines ranked memory, active project conversations (or active thread when no project), and prompt title suggestions. Bounded output; no prompt execution or external transmission. Lexical retrieval, not semantic. Android integration not compiled or device tested. No automatic model handoff yet.

## 0.1.27 – consolidation prototype
Concurrent Android speech recognition during TTS, transcript echo heuristic, partial-result interruption, confirmation for non-read-only voice commands, automatic local lexical context preparation and explicit contextual question. Android build/device tests pending. No acoustic echo cancellation or guaranteed full-duplex recognition; provider may not support simultaneous TTS and recognition. No LLM connected. Original Jarvis echo module remains unconnected.

## 0.1.28 – Jarvis approximate memory retrieval
Original `jarvis/utils/fuzzy_search.py` reused unchanged under existing Jarvis license. Android bridge invokes local Python ranking with RapidFuzz; bounded candidates, Romanian diacritic normalization and lexical fallback. No semantic embeddings, graph, or LLM integration yet. Android compilation/runtime unverified. Python tests: `PYTHONPATH=app/src/main/python python -m unittest discover -s tests/memory`.

## 0.1.29 — Jarvis vector and graph retrieval
Original recall_gate, graph, vector_store, fast_vector_store, vector_persistence and embedding_vector copied unchanged. Original is_tool_message extracted as a minimal dependency. graph_ops is reference only (requires LLM backend). Android bridge combines fuzzy and local hashed word/trigram vector retrieval with a derived in-memory graph; no neural embeddings, no FAISS runtime, no durable graph or vector index yet. Rebuild from existing scoped memories avoids stale copies after deletion. NumPy Android dependency and APK not verified. Five Python tests passed on host. Original license retained.

### 0.1.30 Web Search
Original Jarvis web_search, public_http, page_content and http_response copied unchanged; all six upstream files retained in reference. Android requests transport replaces curl_cffi, no CAPTCHA bypass. Explicit typed command `caută pe internet [termen]` runs in a background thread. No live provider or Android build test. FetchWebPage standalone, cache and voice integration pending. External results are untrusted data.

### 0.1.31 Voice
Original SpeechContext connected to Python bridge; original EchoDetector and TranscriptBuffer wired to Android callbacks. Seven desktop modules retained as reference only. Four Python smoke checks passed; Android build and acoustic echo cancellation unverified.

## 0.1.32
ConversationStore now uses Android SQLite with transactional legacy JSON migration, ordered turns, foreign keys and an active-thread metadata record. Legacy preferences are retained for recovery. Original Jarvis db.py and conversation.py are preserved under upstream-reference; their LLM/FTS/VSS-dependent runtime is not activated. No Android build or migration-on-device test performed.

## 0.1.33
Original Jarvis LLM package and compound_query connected through explicit text command `AI local [model] [question]`. Requires an independently installed and trusted Ollama server on device loopback port 11434. No model bundled. No automatic external transfer or tool execution. Remaining reply modules are reference only. Three mocked Python checks passed; Android build and real inference untested. Existing voice path unchanged. Local endpoint may require Android network configuration depending on runtime.

## 0.1.34 – Tools discovery
Original Jarvis tool files (2482 lines) retained under upstream-reference. AP-specific local command discovery uses the existing adapted Tool and ToolExecutionResult contracts. Command: `instrumente [termen]`. Discovery does not execute tools. MCP stdio client/runtime remain reference only; no external server or Android build tested. Five Python checks passed.

## 0.1.35
Explicitly selected UTF-8 TXT/MD/CSV search, bounded 256 KiB, local lexical ranking, background Android bridge. Original Jarvis document modules retained as reference; no persistent index, embeddings, PDF or DOCX extraction yet. Android build unverified.

## 0.1.36
Serial bounded executor for document, web and local AI requests; queue rejection feedback and shutdown on Activity destruction. Original Jarvis time_context.py used in local AI payload. Other five desktop modules retained as reference only. Android build not verified.

### 0.1.37 OpenPhoneUse
Four original MIT screen files (395 lines) copied unchanged. Android readScreen now maps the active accessibility tree to UiNode and uses TreeCompressor. Password and editable text excluded; no automatic actions added. ScreenBusy and Occlusion available but not wired. Pure Kotlin sources compiled; Android build not verified.

### 0.1.38
OpenPhoneUse AndroidControls.kt original and ControlsSource declarations extracted from ControlsTool.kt; explicit Romanian commands for battery/network/storage and torch via existing router. No parallel agent or accessibility service. Other native controls not exposed. Android build and hardware behavior unverified.

## 0.1.39
Original OpenPhoneUse EdgeGuard and TwoFingerGesture (100 physical lines). EdgeGuard used for explicit four-direction scroll via existing accessibility service. Two-finger dispatch and text click not implemented. Gesture acceptance is not completion. Android build unverified.

## 0.1.40
Original OpenPhoneUse NodeMatch.kt, exact-label click in existing service, ambiguous matches rejected. Android build not verified. Foreground AP AGENT cannot click external apps; external command delivery still needed.

### 0.1.41
Existing accessibility overlay gains explicit scroll controls and a label-entry dialog. Click is deferred until the dialog closes and target package/window is rechecked. No new service, microphone or autonomous execution. Original OpenPhoneUse OverlayHooks retained as reference only. Android compilation and runtime not verified.

## 0.1.42
Manual Android sequence in existing TaskSequence and overlay; 2–8 semicolon-separated steps, target window guard, stops after any unverified action. No additional upstream code copied; Android build not tested. Six JVM checks passed.

## 0.1.43
Original OpenPhoneUse NextRun with minimal time model adapter; RoutineSchedule previews existing TaskSequence plans. Original Routine.kt reference only. Five JVM scheduling checks passed. No alarms, persistence, UI wiring or Android build verified.

### 0.1.44
Persistent single daily routine via SharedPreferences, inexact AlarmManager alarm, reschedule on boot/time changes, notification and explicit cancellation in settings. No unattended action execution; notification opens the app, user must enter/confirm the command. Notification permission required on Android 13+. Android build and device delivery not verified. No new upstream lines.

### 0.1.45
Notification access: explicit Android settings grant; on-demand public active notification counts by app, no bodies or history. Original OpenPhoneUse listener (140 lines) reference only; native adapter avoids its separate database and proactive dependencies. Android build not verified.
