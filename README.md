# Quad AI Shield

**An on-device fraud shield for India, built for PromptWars × Quad AI.**
Theme: *Fraud Shield — fighting AI-powered scams.*

Paste a suspicious SMS, WhatsApp message, or call transcript. Quad AI Shield
scores the risk in seconds, explains every red flag, and tells the user what to
do next — without sending the message anywhere by default.

> Built solo for the PromptWars × Quad AI Bengaluru hackathon. Android + Kotlin +
> Jetpack Compose, with an optional Gemini explanation through a server-side
> proxy.

---

## Why this app

Scams in India no longer look like scams. Fraudsters impersonate police, banks,
couriers, and family members using AI-generated voices and faces. The people most
at risk are often the least likely to spot the warning signs.

Quad AI Shield gives them a second pair of eyes:

- **Digital arrest / police impersonation** — flags legal threats and video-call
  pressure.
- **OTP, PIN, and credential theft** — distinguishes a real "do not share this
  OTP" alert from a request to hand it over.
- **UPI, refund, and courier scams** — catches payment pressure, QR requests,
  clearance fees, and shortened links.
- **AI explanations on demand** — Gemini rewrites the findings in plain English,
  through a server-side proxy that keeps the key out of the APK.

## How it works

```
┌──────────────────────────────┐
│  Android app (Kotlin/Compose)│
│                              │
│  ScamAnalyzer (on-device)    │  instant, private, offline
│      │                       │
│      ├── risk score 0-100    │
│      ├── red flags           │
│      └── safe next steps     │
│                              │
│  Optional: "Explain with AI" │
└──────────────┬───────────────┘
               │ HTTPS, no key in APK
               ▼
┌──────────────────────────────┐
│  Next.js proxy (server/)     │
│  GEMINI_API_KEY stays here   │
│  rate limit + validation     │
└──────────────┬───────────────┘
               ▼
        Google Gemini API
```

The app is useful **without** a network connection. Gemini is an enhancement,
not a dependency.

## Repository layout

```
android/                 Android app (Kotlin, Jetpack Compose)
  app/src/main/java/com/quadai/shield/
    data/                models, rule engine, Gemini proxy client
    ui/analyze/          screen, ViewModel, test tags
    ui/theme/            brand colors, type scale, shapes
  app/src/test/          pure JVM tests for the rule engine
  app/src/androidTest/   Compose UI tests
server/                  Next.js Gemini proxy + landing page
docs/EVALUATION.md       how the build maps to the six review criteria
```

## Run the Android app

Requirements: Android Studio (or JDK 17+ and the Android SDK), Android 8.0+
(minSdk 26).

```bash
cd android
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Open `android/` in Android Studio and press Run, or install the APK:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Optional: enable Gemini explanations

1. Add your key to `server/.env.local` (never commit it):

```bash
GEMINI_API_KEY=your-key
GEMINI_MODEL=gemini-3.5-flash
```

2. Start the proxy:

```bash
cd server
npm install
npm run dev
```

3. The debug build points at `http://10.0.2.2:3000/api/analyze`, which is how the
   Android emulator reaches the host machine. For a physical device or deployed
   proxy, build with:

```bash
./gradlew assembleDebug -PAI_PROXY_URL=https://your-proxy.example.com/api/analyze
```

The release build only accepts an HTTPS URL. Cleartext is allowed **only** in
the debug manifest, and only for `10.0.2.2` / `localhost`.

## Test

```bash
cd android
./gradlew testDebugUnitTest        # rule-engine unit tests
./gradlew connectedDebugAndroidTest # Compose UI tests (requires a device)
./gradlew lintDebug                 # Android Lint
```

The unit suite covers high-risk scams, legitimate OTP alerts (no false
positive), Hinglish requests, blank input, and score capping.

## API contract

`POST /api/analyze`

```json
{ "text": "Paste a suspicious message..." }
```

Response:

```json
{
  "score": 82,
  "level": "HIGH",
  "headline": "Likely digital-arrest scam",
  "summary": "Strong signs of fraud were found...",
  "signals": [
    { "title": "Digital arrest tactic", "detail": "...", "weight": 35 }
  ],
  "actions": ["Report now: call 1930 or file a complaint at cybercrime.gov.in."],
  "source": "gemini"
}
```

The proxy validates input (1–4000 chars), rate-limits each IP (12 requests per
minute), and never returns provider errors or secrets to the client.

## Security and privacy

- **No API key in the APK.** The Android client only knows the proxy URL.
- **On-device by default.** The message leaves the phone only when the user taps
  *Explain with Gemini*.
- **Secrets ignored by git.** `Ken.txt`, `.env.local`, `local.properties`,
  keystores, and build artifacts are excluded.
- **Defensive Android config.** `allowBackup=false`, cleartext disabled by
  default, debug-only network exception, input length caps.
- **Defensive server.** Zod validation, per-IP rate limiting, security headers,
  generic client-facing errors.

## The six review criteria

| Criterion | Where to look |
| --- | --- |
| Code quality | Clear `data` / `ui` split, immutable models, private composables, KDoc on non-obvious logic, no dead code |
| Security | Server-side key, input caps, rate limit, `allowBackup=false`, cleartext policy, no secret in git |
| Efficiency | Pure-Kotlin analysis off the main thread, no network by default, single-pass regex rules, no unnecessary recomposition |
| Testing | 10 JVM tests for the rule engine + 3 Compose UI tests |
| Accessibility | Semantic headings, live-region result, gauge content description, 48dp touch targets, contrast-checked palette, text scaling |
| Problem alignment | India-specific fraud patterns, 1930 / cybercrime.gov.in guidance, honest "not legal advice" framing |

See [docs/EVALUATION.md](docs/EVALUATION.md) for the detailed checklist.

## Demo script (90 seconds)

1. Tap **Digital arrest** → score jumps to high risk, three red flags, report
   guidance.
2. Tap **UPI refund** → payment/QR pressure is called out.
3. Clear, paste a genuine OTP alert → **Looks safe**, proving the app avoids the
   obvious false positive.
4. Tap **Explain with Gemini** → the same findings return in plain English from
   the proxy.

## License

MIT — built for the PromptWars × Quad AI hackathon.
