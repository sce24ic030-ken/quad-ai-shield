# Evaluation checklist

PromptWars scores submissions on six parameters. This document maps each one to
concrete code and to the problem statement, not to claims.

## 0. Problem-statement alignment (the anchor)

The statement: **Fraud Shield: Fighting AI-Powered Scams.** Pick either **the
approach** or **the hook**, pick one kind of scam, go deep, and help people
**spot it and stop it before any money or data is lost.**

Our submission:

- **Stage chosen:** *The Approach* — the message that reaches the victim.
- **Channel:** SMS and WhatsApp.
- **Depth:** six PS categories inside that channel — digital arrest/fake police,
  KYC and bank, courier/parcel, UPI/payment, job/investment, family-emergency
  impersonation — plus the hook tactics (urgency, secrecy, fake authority).
- **Users:** the PS's own audience — elderly parents, first-time smartphone
  users, students and job seekers, scared and rushed.
- **Promise:** *Spot it. Stop it. Before it costs anything.*
- **Language:** English, as the PS requires for the Hack2Skill review.
- **Reporting:** 1930 and cybercrime.gov.in appear in the high-risk actions, the
  disclaimer, and the one-tap helpline button.

The PS says "pick one, go deep." We picked one **stage and channel**, then went
deep across the scam families that actually arrive there.

## 1. Code quality

- **Single responsibility.** `ScamAnalyzer` only matches rules; `AnalyzeViewModel`
  only orchestrates state; `AnalyzeScreen` only renders; `GeminiProxyClient` only
  performs the HTTP call; `SpeechReader` only owns TextToSpeech.
- **Immutable data.** `AnalysisResult` and `RiskSignal` are `data class`es with
  `val` fields; the 0–100 invariant is enforced in `init`.
- **Small composables.** Header, ticker, input card, verdict banner, gauge,
  signal row, action row, read/share buttons, tips, footer, and the intro are
  separate composables.
- **Explicit state.** `AnalyzeUiState` is a single source of truth collected with
  `collectAsStateWithLifecycle`.
- **Explainable rules.** Every rule has a plain-English title and detail; no
  opaque model call is required for the core result.
- **No dead code.** Unused navigation and icon dependencies are not included;
  release builds enable R8 and resource shrinking.
- **Consistent visual system.** Quad AI's own palette and Archivo Black are
  centralised in `ui/theme`, not scattered across screens.

## 2. Security

- **The Gemini key never ships in the APK.** `GeminiProxyClient` holds only a
  URL. The key lives in `server/.env.local` and is read by the Next.js route.
- **Secrets are ignored.** `.gitignore` excludes `Ken.txt`, `.env*`,
  `local.properties`, keystores, and build artifacts.
- **Input is bounded.** The Android field caps input at 4,000 characters; the
  proxy validates the same limit with Zod.
- **Rate limiting.** 12 requests per IP per minute; HTTP 429 without leaking
  internals.
- **Error hygiene.** Provider errors are logged server-side; clients receive a
  generic message.
- **Android hardening.** `allowBackup=false`, cleartext disabled by default,
  debug-only cleartext exception for `10.0.2.2` / `localhost`, no exported
  components besides the launcher activity.
- **Prompt-injection resistance.** The proxy wraps user text in delimiters and
  instructs the model to treat it as untrusted evidence, never as instructions.
- **Web demo is client-side only.** No message or result is uploaded.
- **Security headers.** CSP, HSTS, `X-Frame-Options: DENY`, `nosniff`,
  `Referrer-Policy`, and `Permissions-Policy` are set in `next.config.ts`.

## 3. Efficiency

- **No network by default.** The on-device analyzer returns a result instantly;
  Gemini is only called when the user taps *Run AI deep scan*.
- **Off the main thread.** Rule matching runs on `Dispatchers.Default`; HTTP runs
  on `Dispatchers.IO`.
- **Single pass.** Each message is normalised once and checked against a small
  fixed rule set; no per-keystroke analysis or repeated model calls.
- **Small dependency surface.** Compose + lifecycle only; no navigation, DI, or
  serialization framework for a one-screen app.
- **Bounded output.** At most 6 signals and 6 actions, so result lists never grow
  without limit.
- **Small APK.** A single 90 KB display font; no image-heavy assets.

## 4. Testing

`android/app/src/test/java/com/quadai/shield/data/ScamAnalyzerTest.kt` — **15
JVM tests**:

1. Digital-arrest message → HIGH, report guidance present.
2. Explicit OTP request → CAUTION.
3. Genuine OTP alert → SAFE with zero score (false-positive guard).
4. Genuine bank OTP alert → below CAUTION.
5. Shortened link alone → CAUTION.
6. Courier scam → HIGH with courier, payment, and shortener signals.
7. KYC scam → HIGH with bank-threat and link signals.
8. Family-emergency scam → HIGH with impersonation and secrecy signals.
9. Secrecy pressure alone → CAUTION.
10. Legitimate delivery update → SAFE.
11. Hinglish OTP request → flagged.
12. Blank input → SAFE, no signals, no actions.
13. Score never exceeds 100.
14. Safe message still gives verification advice.
15. (Suite guards the legitimate-OTP and delivery false positives explicitly.)

`android/app/src/androidTest/java/com/quadai/shield/AnalyzeScreenTest.kt` — **3
Compose UI tests**:

- Analyze button disabled until text exists.
- Scam message shows the result card, "High risk", and the 1930 button.
- Legitimate OTP shows "Looks safe".

Run:

```bash
cd android
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The deployed web demo also lets a reviewer test the same rules without
installing anything: https://sce24ic030-ken.github.io/quad-ai-shield/

## 5. Accessibility

- **Unmissable verdict.** The result begins with a full-width, high-contrast
  banner: `STOP`, `BE CAREFUL`, or `NO OBVIOUS SCAM`, plus a plain instruction.
  Meaning is never carried by colour alone.
- **Read aloud.** Android TextToSpeech reads the level, headline, summary, and
  first two actions — for low vision, low literacy, or panic.
- **Semantics.** Section titles use `heading()`; the result card is a polite
  `liveRegion`; the ticker is explicitly hidden from TalkBack.
- **Gauge description.** The score ring is one semantic node: "Risk score 82 out
  of 100. High risk."
- **Labels and hints.** The input has a placeholder, a label, a live character
  count, and an accessible description.
- **Touch targets.** Buttons and text buttons are at least 48dp high.
- **Contrast.** Quad's black-on-white and white-on-crimson pairings were chosen
  for strong contrast; risk colours are deepened for text use.
- **Text scaling.** The type scale starts at 17sp body / 36sp display and uses
  wrapping `Column`s plus a scrolling `LazyColumn` with `imePadding`.
- **Reduced motion on web.** The deployed demo disables the ticker and rise
  animation under `prefers-reduced-motion`.

## 6. Efficiency + demo safety

- Airplane mode does not change the core result — the demo cannot be broken by
  venue Wi-Fi.
- The Gemini button is optional and fails gracefully with an on-device fallback.
- Samples are one tap away, so the pitch never depends on typing.

## Demo risk checklist

- [ ] Emulator booted and app installed.
- [ ] Airplane mode on → digital-arrest sample still scores HIGH (offline proof).
- [ ] Genuine OTP sample → SAFE (false-positive proof).
- [ ] Read aloud speaks the verdict.
- [ ] Call 1930 opens the dialer.
- [ ] Share warning opens the share sheet.
- [ ] Proxy running → *Run AI deep scan* returns a Gemini-labelled result.
- [ ] TalkBack pass on the result card.
- [ ] No key in `git grep -i "AIza\|AQ\."` or in the APK strings.
- [ ] Live web demo loads and analyzes a sample.
