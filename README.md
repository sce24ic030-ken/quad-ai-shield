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
red flag; a look-alike is named in the result. A bare unknown link now scores
CAUTION on its own, so a link-only SMS can never come back SAFE.

### Why perfect English doesn't help the scammer

AI has removed the old tells: typos, ALL CAPS, and often the link itself. So the
engine does not score the spelling. It scores the con — fake authority, secrecy,
payment pressure, urgency, remote access — which is the part an AI still has to
use to move money. The **AI-written** example in the app is fluent, has no link,
and still reaches **HIGH RISK**. That is the second differentiator: not just
"the scammer's next move", but **the con, not the grammar**.

### How AI was used

AI was the build tool, not the verdict. Gemini and an AI coding assistant helped
generate the first draft of the rule taxonomy, Hinglish variants, adversarial
test messages, false-positive cases, and the UI copy. Every rule was then
reviewed and tested by hand.

The shipped detector is deliberately deterministic. A scam verdict has to be
instant, explainable, private, and identical in airplane mode, so there is no
LLM in the decision path: no hallucinated verdict, no prompt injection, no key,
no server. The **AI-written** sample is the proof that the rules catch an
AI-generated scam without needing an AI model at runtime.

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
| **AI-written scams** | Perfect English, no typos, no link — the tactics still score HIGH. Tap **AI-written** to see it. |
| **100% offline** | No account, no upload, no analytics, and **no internet permission** in the APK. |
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
3. Tap **AI-written** → perfect English, no link, no typos, still **STOP**.
4. Tap **Read aloud** → the verdict is spoken.
5. Tap **Call 1930** → the dialer opens pre-filled with 1930.
6. Turn on airplane mode, paste the same message → still **STOP** (offline proof).
7. Tap **KYC scam** → the account threat, the look-alike domain, and the
   credential request are named separately.
8. Paste a genuine OTP alert → **NO OBVIOUS SCAM**, proving it does not cry wolf.
9. Share a message from WhatsApp into the app → it opens directly on the result.
10. Tap **Scam types** → six families; tap one to load its example into the checker.
11. Tap **Helplines** → call 1930, report online, and the first-hour checklist.

## Architecture

```
┌──────────────────────────────────────┐
│ Android app — Kotlin + Compose       │
│                                      │
│ ScamAnalyzer (pure Kotlin)           │  instant · private · offline
│   ├─ 20+ weighted, explainable rules │
│   ├─ LinkInspector                   │
│   │    official allowlist · shortener│
│   │    look-alike · throwaway TLD    │
│   ├─ risk score 0–100                │
│   ├─ red flags + next steps          │
│   └─ huge verdict + TTS + 1930       │
│                                      │
│ Share sheet / PROCESS_TEXT intake    │
│ No network permission · no SDK key   │
└──────────────────────────────────────┘
```

Everything is on the device: the verdict, the link inspection, the playbook, the
complaint pack, and read-aloud. There is no server, no AI service, no account,
and no network code to fail.

## Repository layout

```
android/                       Android app (Kotlin, Jetpack Compose)
  app/src/main/java/com/quadai/shield/
    data/                      models, rule engine, link inspector, playbook, report pack
    ui/analyze/                screen, ViewModel, tabs, test tags
    ui/theme/                  Quad AI palette, Archivo Black, type scale
    ui/IntroScreen.kt          animated product title card
  app/src/test/                37 pure JVM tests (rules, links, playbook, report)
  app/src/androidTest/         4 Compose UI tests
docs/                          deployed web check (GitHub Pages) + evaluation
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

## Test

```bash
cd android
./gradlew testDebugUnitTest          # 37 JVM tests
./gradlew connectedDebugAndroidTest  # 4 Compose UI tests
./gradlew lintDebug                  # Android Lint
```

Covers digital arrest, KYC, courier, family-emergency, secrecy, job/investment,
UPI refunds, Hinglish OTP requests, shortened links, blank input, score capping,
and the critical false-positive guard: a genuine "Do not share this OTP" alert
stays safe.

## Security and privacy

- **No network permission.** The manifest does not request `INTERNET` in any
  build, so a message cannot leave the phone even if a code path tried. Verify
  with `aapt2 dump permissions quad-ai-shield.apk`.
- **No key, no server, no SDK.** There is no AI proxy, no API key, no analytics,
  no ads, and no third-party network SDK in the app.
- **On-device by design.** Rules, link inspection, playbook, complaint pack, and
  read-aloud all run locally.
- **Secrets ignored by git.** `Ken.txt`, `.env.local`, `local.properties`,
  keystores, and build artifacts are excluded.
- **Bounded input.** The checker accepts at most 4,000 characters.
- **No prompt-injection surface.** There is no LLM in the verdict path, so user
  text cannot rewrite the instructions or the result.
- **Android hardening.** `allowBackup=false`, one exported activity whose
  filters accept `text/plain` only, and no cleartext/network configuration.
- **Web demo is client-side only.** No message is uploaded.

## The six review criteria

| Criterion | Where to look |
| --- | --- |
| **Code quality** | Clear `data` / `ui` split, immutable models, small composables, explainable rules, KDoc on non-obvious logic |
| **Security** | No network permission, no key or server, input cap, `allowBackup=false`, one exported `text/plain` activity, no secret in git |
| **Efficiency** | Fully offline, rules on `Dispatchers.Default`, bounded output, ~1.4 MB APK, R8 + resource shrinking |
| **Testing** | 37 JVM tests (27 rules + 6 link-inspector + 4 playbook/report) + 4 Compose UI tests, including the legitimate-OTP false-positive guard and CI |
| **Accessibility** | Giant verdict, TTS read-aloud, TalkBack semantics, live region, 48dp targets, text scaling, no color-only meaning |
| **Problem alignment** | Approach stage, SMS/WhatsApp channel, six PS categories, 1930 / cybercrime.gov.in, elderly-first UX |

See [docs/EVALUATION.md](docs/EVALUATION.md) for the detailed checklist.

## License

MIT — built for the PromptWars × Quad AI hackathon.
