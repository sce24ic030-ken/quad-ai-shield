# Quad AI Shield

**Fraud Shield: Fighting AI-Powered Scams** — built solo for
**PromptWars × Quad AI Bengaluru** (Hack2Skill × Google for Developers).

**Stage: The Approach. Channel: SMS & WhatsApp.**
Paste the message that reached you. Quad AI Shield names the hook — fear,
fake authority, payment pressure, secrecy — and tells you exactly what to do
next, in seconds, on the device.

> **Spot it. Stop it. Before it costs anything.**

| | |
| --- | --- |
| 🌐 **Live demo** | https://sce24ic030-ken.github.io/quad-ai-shield/ |
| 📱 **Android APK** | https://github.com/sce24ic030-ken/quad-ai-shield/releases/latest |
| 💻 **Source** | https://github.com/sce24ic030-ken/quad-ai-shield |

## Screens

<p align="center">
  <img src="screens/ui-intro2.png" width="230" alt="Quad AI Shield intro" />
  <img src="screens/ui-home.png" width="230" alt="Check a suspicious message" />
  <img src="screens/rel-result.png" width="230" alt="High-risk verdict with one-tap 1930" />
  <img src="screens/rel-script.png" width="230" alt="The scammer's next move" />
</p>

---

## The problem, in one line

Scams in India no longer look like scams. A message from "your bank", a
"parcel held at customs", a relative texting from a new number. The people most
at risk — elderly parents, first-time smartphone users, students and job
seekers — are exactly the people least likely to spot the hook, and they are
scared and rushed when it happens.

Quad AI Shield is the second pair of eyes they can reach in that moment.

## The approach, chosen and deepened

The problem statement offers two stages: **the approach** (how the scam reaches
you) and **the hook** (how it traps you). We picked the approach and went deep
on the channel where nearly every scam begins: **the message**.

Six core scam families are covered by explainable rules:

1. **Digital arrest / fake police / CBI** — arrest, warrant, ED, customs threats.
2. **KYC and bank scams** — "account blocked today", fake KYC links.
3. **Courier and parcel scams** — "held at customs", clearance fees.
4. **UPI, QR, and payment pressure** — collect requests, refund fees.
5. **Job and investment lures** — guaranteed returns, Telegram "trading groups".
6. **Family-emergency impersonation** — "new number, accident, don't tell Dad".

The same engine also recognises loan-app lures, electricity-disconnection
threats, government refund/scheme phishing, SIM-deactivation threats, fake bank
alerts, sensitive-detail requests, and sextortion.

Cross-cutting hooks are scored too: urgency, secrecy, remote-access apps,
OTP/PIN/CVV requests, impersonation, and — importantly — **the link itself**.
`LinkInspector` decodes `hxxp`, `[.]`, and `(dot)` disguises, then separates
official domains from shorteners, raw IPs, throwaway TLDs, and look-alikes such
as `sbi-kyc-verify.xyz`. A genuine link to `hdfcbank.com` is not treated as a
red flag; a look-alike is named in the result.

## The differentiator: the scammer's next move

Most checkers stop at "this looks suspicious". That is where the victim is most
vulnerable, because the next line is the one that takes the money.

Quad AI Shield shows **the three-step script this scam family usually runs next**,
in the words scammers actually use: keep you on the line, move the money, demand
the OTP. It turns the verdict into an intervention — the user sees the trap
before it is sprung.

The result also builds a **complaint-ready evidence pack** in one tap: timestamp,
risk level, the message, the named red flags, and the next step (1930 or
cybercrime.gov.in). That can be shared with family, a bank, or the police without
retyping anything.

## What makes it production-ready

| Real-world flow | How it works |
| --- | --- |
| **Share from WhatsApp or SMS** | Long-press → Share → Quad AI Shield. The app opens straight on the result; the event intro is skipped. |
| **Paste from clipboard** | One tap inside the checker, with a 4,000-character cap. |
| **Text-selection menu** | Android's `PROCESS_TEXT` action adds "Quad AI Shield" beside Copy. |
| **Arbitrary messages** | 20+ weighted rules and domain inspection, not just six canned samples. |
| **No false alarm on genuine OTPs** | Request-verb matching and negation guards keep "Do not share this OTP" safe. |
| **Honest AI labelling** | The on-device result is the default; Gemini is an optional online explanation with a visible source label. |
| **Offline by default** | The core check never needs a network, an account, or a key. |
| **Single exported activity** | The share filters accept `text/plain` only; no other component is exported. |


## Built for the people scammers target

| For elderly and non-technical users | How |
| --- | --- |
| **Unmissable verdict** | A giant `STOP` / `BE CAREFUL` / `NO OBVIOUS SCAM` banner, not a vague score |
| **Read aloud** | One tap turns the verdict into speech (Android TextToSpeech) |
| **One tap to help** | High-risk results surface a **Call 1930** button |
| **Share with family** | "Share warning" sends the verdict and first step to a trusted person |
| **Plain English** | Every red flag has a one-sentence explanation; no jargon |
| **Large type, high contrast** | 17sp body text, 36sp display, Quad AI's black-on-white palette |
| **Three clear tabs** | **Check**, **Scam types**, and **Helplines** — each purpose is one large tap away |
| **Works offline** | The core check never needs a network connection |
| **Honest** | "Guidance only, not legal advice" is always visible |

## Demo script (90 seconds)

1. Launch the app — the **Quad AI** wordmark and title card animate in.
2. Tap **Digital arrest** → giant **STOP**, the tactics, and 1930 guidance.
3. Tap **Read aloud** → the verdict is spoken.
4. Tap **Call 1930** → the dialer opens pre-filled with 1930.
5. Turn on airplane mode, paste the same message → still **STOP** (offline proof).
6. Tap **KYC scam** → the account threat, the look-alike domain, and the
   credential request are named separately.
7. Paste a genuine OTP alert → **NO OBVIOUS SCAM**, proving it does not cry wolf.
8. Share a message from WhatsApp into the app → it opens directly on the result.
9. Tap **Scam types** → six families; tap one to load its example into the checker.
10. Tap **Helplines** → call 1930, report online, and the first-hour checklist.
11. Tap **AI explanation** with the proxy running → Gemini returns the same
    structured verdict, labelled honestly as AI.

## Architecture

```
┌──────────────────────────────────────┐
│ Android app — Kotlin + Compose       │
│                                      │
│ ScamAnalyzer (on-device, pure Kt)    │  instant · private · offline
│   ├─ 20+ weighted, explainable rules │
│   ├─ LinkInspector                   │
│   │    official allowlist · shortener│
│   │    look-alike · throwaway TLD    │
│   ├─ risk score 0–100                │
│   ├─ red flags + next steps          │
│   └─ huge verdict + TTS + 1930       │
│                                      │
│ Share sheet / PROCESS_TEXT intake    │
│ Optional: Gemini deep scan           │
└───────────────┬──────────────────────┘
                │ HTTPS · no key in APK
                ▼
┌──────────────────────────────────────┐
│ Next.js proxy (server/)              │
│ GEMINI_API_KEY stays server-side     │
│ Zod validation · rate limit · CSP    │
└───────────────┬──────────────────────┘
                ▼
         Google Gemini API
```

The on-device engine is the product. Gemini is an optional reasoning layer, so
the app stays useful with no network, no key, and no third party.

## Repository layout

```
android/                       Android app (Kotlin, Jetpack Compose)
  app/src/main/java/com/quadai/shield/
    data/                      models, rule engine, link inspector, playbook, report pack
    ui/analyze/                screen, ViewModel, tabs, test tags
    ui/theme/                  Quad AI palette, Archivo Black, type scale
    ui/IntroScreen.kt          animated product title card
  app/src/test/                35 pure JVM tests (rules, links, playbook, report)
  app/src/androidTest/         4 Compose UI tests
docs/                          deployed web check (GitHub Pages) + evaluation
server/                        Next.js Gemini proxy
.github/workflows/             CI: unit tests + Android lint
```


## Run the Android app

Requirements: Android Studio, or JDK 17+ and the Android SDK. Min SDK 26.

```bash
cd android
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open `android/` in Android Studio and press Run.

### Optional: Gemini deep scan

```bash
cd server
npm install
# add GEMINI_API_KEY to .env.local (never commit it)
npm run dev
```

The debug build points at `http://10.0.2.2:3000/api/analyze`, which is how the
emulator reaches the host. For a deployed proxy:

```bash
./gradlew assembleDebug -PAI_PROXY_URL=https://your-proxy.example.com/api/analyze
```

The published APK is deliberately built without a proxy URL. It is fully
offline, and the AI button is hidden rather than failing when tapped. Build with
`-PAI_PROXY_URL` to enable the optional Gemini explanation.

Release builds only accept HTTPS. Cleartext is allowed only in the debug
manifest, and only for `10.0.2.2` / `localhost`.

## Test

```bash
cd android
./gradlew testDebugUnitTest          # 35 JVM tests
./gradlew connectedDebugAndroidTest  # 4 Compose UI tests
./gradlew lintDebug                  # Android Lint
```

Covers digital arrest, KYC, courier, family-emergency, secrecy, job/investment,
UPI refunds, Hinglish OTP requests, shortened links, blank input, score capping,
and the critical false-positive guard: a genuine "Do not share this OTP" alert
stays safe.

## Security and privacy

- **No API key in the APK.** The Android client only knows a proxy URL.
- **On-device by default.** The message leaves the phone only when the user
  explicitly runs the AI deep scan.
- **Secrets ignored by git.** `Ken.txt`, `.env.local`, `local.properties`,
  keystores, and build artifacts are excluded.
- **Bounded input.** 4,000 characters on both client and proxy (Zod).
- **Rate limiting.** 12 requests per IP per minute; HTTP 429 without internals.
- **Prompt-injection resistance.** User text is wrapped as untrusted evidence.
- **Android hardening.** `allowBackup=false`, cleartext disabled by default,
  debug-only network exception, and one exported activity whose filters accept
  `text/plain` only.
- **Web demo is client-side only.** No message is uploaded.

## The six review criteria

| Criterion | Where to look |
| --- | --- |
| **Code quality** | Clear `data` / `ui` split, immutable models, small composables, explainable rules, KDoc on non-obvious logic |
| **Security** | Server-side key, input caps, rate limit, `allowBackup=false`, cleartext policy, no secret in git |
| **Efficiency** | Offline-first, rules on `Dispatchers.Default`, no network by default, bounded output, ~11 MB APK |
| **Testing** | 35 JVM tests (25 rules + 6 link-inspector + 4 playbook/report) + 4 Compose UI tests, including the legitimate-OTP false-positive guard and CI |
| **Accessibility** | Giant verdict, TTS read-aloud, TalkBack semantics, live region, 48dp targets, text scaling, no color-only meaning |
| **Problem alignment** | Approach stage, SMS/WhatsApp channel, six PS categories, 1930 / cybercrime.gov.in, elderly-first UX |

See [docs/EVALUATION.md](docs/EVALUATION.md) for the detailed checklist.

## License

MIT — built for the PromptWars × Quad AI hackathon.
