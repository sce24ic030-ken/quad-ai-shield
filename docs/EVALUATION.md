# Evaluation checklist

PromptWars scores submissions on six parameters. This document maps each one to
concrete code, not claims.

## 1. Code quality

- **Single responsibility.** `ScamAnalyzer` only matches rules; `AnalyzeViewModel`
  only orchestrates state; `AnalyzeScreen` only renders; `GeminiProxyClient` only
  performs the HTTP call.
- **Immutable data.** `AnalysisResult` and `RiskSignal` are `data class`es with
  `val` fields; the score invariant is enforced in `init`.
- **Small composables.** Header, input card, result card, gauge, signal row,
  action row, tips, and footer are separate private composables.
- **Explicit state.** `AnalyzeUiState` is a single source of truth collected with
  `collectAsStateWithLifecycle`.
- **Explainable rules.** Each regex has a human-readable title and detail; no
  opaque model call is required for the core result.
- **No dead code.** Unused Material icons and navigation dependencies are not
  included. The release build enables R8 and resource shrinking.

## 2. Security

- **The Gemini key never ships in the APK.** `GeminiProxyClient` only holds a
  URL. The key lives in `server/.env.local` and is read by the Next.js route.
- **Secrets are ignored.** `.gitignore` excludes `Ken.txt`, `.env*`,
  `local.properties`, keystores, and build artifacts.
- **Input is bounded.** The Android field caps input at 4,000 characters; the
  proxy validates the same limit with Zod.
- **Rate limiting.** The proxy allows 12 requests per IP per minute and returns
  HTTP 429 without leaking internals.
- **Error hygiene.** Provider errors are logged server-side; clients receive a
  generic message.
- **Android hardening.** `allowBackup=false`, cleartext disabled by default,
  debug-only cleartext exception for `10.0.2.2` / `localhost`, no exported
  components besides the launcher activity.
- **Prompt-injection resistance.** The proxy wraps user text in delimiters and
  instructs the model to treat it as untrusted evidence, never as instructions.

## 3. Efficiency

- **No network by default.** The on-device analyzer returns a result instantly;
  Gemini is only called when the user taps *Explain with Gemini*.
- **Off the main thread.** Rule matching runs on `Dispatchers.Default`; HTTP runs
  on `Dispatchers.IO`.
- **Single pass.** Each message is normalized once and checked against a small
  fixed rule set; no per-keystroke analysis or repeated model calls.
- **Small dependency surface.** Compose + lifecycle only; no navigation, DI, or
  serialization framework for a one-screen app.
- **Bounded output.** At most 6 signals and 5 actions, so the result list never
  grows without limit.

## 4. Testing

`android/app/src/test/java/com/quadai/shield/data/ScamAnalyzerTest.kt` covers:

- Digital-arrest scam → HIGH, report guidance present.
- Explicit OTP request → CAUTION.
- Genuine OTP alert → SAFE with zero score (false-positive guard).
- Genuine bank OTP alert → below CAUTION.
- Shortened link → CAUTION.
- Courier/customs scam → HIGH with payment and shortener signals.
- Hinglish OTP request → flagged.
- Blank input → SAFE, no signals, no actions.
- Score never exceeds 100.
- Safe message still gives verification advice.

`android/app/src/androidTest/java/com/quadai/shield/AnalyzeScreenTest.kt` covers:

- Analyze button disabled until text exists.
- Scam message shows the result card and "High risk".
- Legitimate OTP shows "Looks safe".

Run:

```bash
cd android
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

## 5. Accessibility

- **Semantics.** Section titles use `heading()`; the result card is a polite
  `liveRegion` so TalkBack announces a new verdict.
- **Gauge description.** The score ring is a single semantic node with
  "Risk score 82 out of 100. High risk." so the number is not read twice.
- **Labels and hints.** The input has a placeholder and supporting character
  count; every action is text, not an unlabeled icon.
- **Touch targets.** Buttons and text buttons use at least 48dp height.
- **Contrast.** Custom light/dark schemes use deep teal on white, mint on near
  black, and dedicated red/amber risk colors; the palette is not dynamic.
- **No color-only meaning.** The verdict is always written ("High risk",
  "Suspicious", "Looks safe") next to the colored gauge.
- **Text scaling.** Layout uses `sp` typography and wrapping `Column`s; long
  messages scroll in a `LazyColumn` with `imePadding`.

## 6. Problem-statement alignment

Theme: **Fraud Shield — fighting AI-powered scams.**

- India-specific patterns: digital arrest, CBI/police impersonation, UPI collect
  requests, QR refunds, courier/customs fees, TRAI/SIM threats, Aadhaar/KYC.
- Local reporting guidance: **1930** and **cybercrime.gov.in** appear in the
  high-risk actions and the disclaimer.
- Hinglish coverage: `turant`, `jaldi`, `OTP batao`, `account band`.
- The AI feature is not decorative: Gemini returns the same structured risk
  model, so the UI does not change shape between on-device and AI results.
- Honest framing: "Guidance only, not legal advice" prevents overclaiming.

## Demo risk checklist

- [ ] Emulator booted and app installed.
- [ ] Airplane mode on → digital-arrest sample still scores HIGH (offline proof).
- [ ] Genuine OTP sample → SAFE (false-positive proof).
- [ ] Proxy running → *Explain with Gemini* returns a Gemini-labelled result.
- [ ] TalkBack pass on the result card.
- [ ] No key in `git grep -i "AIza\|AQ\."` or in the APK strings.
