# Evaluation checklist

PromptWars scores submissions on six parameters: **problem alignment, code
quality, security, efficiency, testing, and accessibility**, plus the README,
demo, and LinkedIn post for presentation. This document maps each one to
concrete code that a reviewer can open, not to claims.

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
  disclaimer, and the one-tap helpline tab.

The PS says "pick one, go deep." We picked one **stage and channel**, then went
deep across the scam families that actually arrive there.

## 1. Code quality

- **Single responsibility.** `ScamAnalyzer` only matches rules; `LinkInspector`
  only inspects URLs; `AnalyzeViewModel` only orchestrates state;
  `AnalyzeScreen` only renders; `SpeechReader` only owns TextToSpeech.
- **Immutable data.** `AnalysisResult` and `RiskSignal` are `data class`es with
  `val` fields; the 0–100 invariant is enforced in `init`.
- **Small composables.** Brand row, trust strip, input card, verdict banner,
  gauge, signal row, action row, read/share buttons, tabs, tips, footer, and the
  intro are separate composables.
- **Explicit state.** `AnalyzeUiState` is a single source of truth collected with
  `collectAsStateWithLifecycle`; there is no online branch and no dead control.
- **Explainable rules.** Every rule has a plain-English title and detail; no
  opaque model call is required for the result.
- **Shared intake.** `IncomingMessage` is one small model for share and
  text-selection intents, consumed once per `requestId`.
- **No dead code.** The unused ticker and navigation dependency are removed;
  release builds enable R8 and resource shrinking.
- **Consistent visual system.** Quad AI's palette, Archivo Black, and the real
  wordmark are centralised in `ui/theme` and `res/drawable-*`.

## 2. Security

- **No secret can ship.** There is no AI provider, no proxy, and no key path in
  the app at all. The source tree contains no `server/` directory and no
  `BuildConfig` network field.
- **Secrets are ignored.** `.gitignore` excludes `Ken.txt`, `.env*`,
  `local.properties`, keystores, and build artifacts. `git grep` for live key
  prefixes is part of the release checklist.
- **Input is bounded.** The Android field caps input at 4,000 characters.
- **No network, no injection surface.** There is no LLM in the verdict path, so
  user text cannot rewrite instructions or the result. There is also no HTTP
  client and no request code to exploit.
- **Android hardening.** `allowBackup=false`, no network permission, and no
  cleartext/network configuration. One exported activity is required for the
  launcher and share targets; its filters accept `text/plain` only. No other
  component is exported.
- **Clipboard is opt-in.** The app reads the clipboard only after the user taps
  **Paste**; it never polls the clipboard in the background.
- **Web demo is client-side only.** No message or result is uploaded.

## 3. Efficiency

- **No network at all.** The analyzer returns a result instantly, on the phone.
  Nothing is sent anywhere, in any build.
- **Off the main thread.** Rule matching runs on `Dispatchers.Default` so a large
  pasted message never janks the UI.
- **Single pass.** Each message is normalised once, links are extracted once, and
  the text is checked against a small fixed rule set; no per-keystroke analysis
  or repeated model calls.
- **Small dependency surface.** Compose + lifecycle only; no navigation, DI, or
  serialization framework for a three-tab app.
- **Bounded output.** At most 6 signals and 7 actions, so result lists never grow
  without limit.
- **Small APK.** One 90 KB display font and a handful of small PNG brand assets;
  no image-heavy screens or WebView.

## 4. Testing

### JVM — 37 tests, all passing

`android/app/src/test/java/com/quadai/shield/data/ScamAnalyzerTest.kt` — **27
tests**:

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
12. Job and investment lure → flagged.
13. Blank input → SAFE, no signals, no actions.
14. Score never exceeds 100.
15. Safe message still gives verification advice.
16. Look-alike bank domain + credential request → HIGH with `suspicious_link`.
17. Official `hdfcbank.com` link → SAFE, no link red flag.
18. Electricity-disconnection scam → HIGH with `utility_threat`.
19. Obfuscated `hxxp://sbi[.]kyc-verify[.]xyz` → decoded and flagged.
20. Benign balance alert → SAFE.
21. Task scam with a joining fee → flagged with job + payment signals.
22. Income-tax refund phishing → flagged with refund + link signals.
23. Hinglish bank threat → flagged with `kyc_bank`.
24. Hinglish family emergency → HIGH with `family_emergency` + `secrecy`.
25. Benign Hinglish family chat → SAFE.
26. AI-written, perfect-English, link-free digital-arrest message → HIGH with
    `digital_arrest`, `payment`, and `secrecy`; proves detection is tactic-based,
    not typo-based.
27. Bare unknown link → CAUTION on its own, so a link-only SMS can never come
    back SAFE.

`android/app/src/test/java/com/quadai/shield/data/LinkInspectorTest.kt` — **6
tests**: official bank host trusted, government host trusted, shortener reported,
brand look-alike with a throwaway TLD flagged, raw IP flagged, and an email
address not mistaken for a link.

`android/app/src/test/java/com/quadai/shield/data/ScamPlaybookTest.kt` — **4
tests**: the digital-arrest script warns about the call and the money, the KYC
script names the OTP step, a safe message has no script, and the complaint pack
contains the timestamp, risk, message, and 1930. This suite guards the product's
differentiator, not just the classifier.

### Compose UI — 4 tests

`android/app/src/androidTest/java/com/quadai/shield/AnalyzeScreenTest.kt`:

- Analyze button disabled until text exists.
- Scam message shows the result card, "High risk", and the 1930 button.
- Legitimate OTP shows "Looks safe".
- Bottom tabs switch between Check, Scam types, and Helplines.

### CI

`.github/workflows/android.yml` runs unit tests and Android lint on every push
and pull request, and uploads both reports as artifacts.

Run locally:

```bash
cd android
./gradlew testDebugUnitTest          # 37 JVM tests
./gradlew connectedDebugAndroidTest  # 4 Compose UI tests
./gradlew lintDebug                  # Android Lint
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
  `liveRegion`; the score ring is one semantic node: "Risk score 82 out of 100.
  High risk."
- **Tabs.** Each bottom tab is a selectable `Role.Tab` target with a visible
  label and icon, so TalkBack announces the section and its selected state.
- **Labels and hints.** The input has a placeholder, a label, a live character
  count, and an accessible description; **Paste** and sample chips each carry a
  visible label.
- **Touch targets.** Buttons, text buttons, chips, and tabs are at least 48dp
  high.
- **Text scaling.** The type scale starts at 17sp body / 36sp display; the trust
  strip and sample chips wrap or scroll instead of clipping when the font grows.
- **Contrast.** Quad's black-on-white and white-on-crimson pairings were chosen
  for strong contrast; risk colours are deepened for text use.
- **Reduced motion on web.** The deployed demo disables the result rise animation
  under `prefers-reduced-motion`.

## 6. Production flows

| Real-world flow | How it works |
| --- | --- |
| **Share from WhatsApp or SMS** | Long-press → Share → Quad AI Shield. The app opens straight on the result; the intro is skipped. |
| **Text-selection menu** | Android's `PROCESS_TEXT` action adds "Quad AI Shield" beside Copy. |
| **Paste from clipboard** | One tap inside the checker, with a 4,000-character cap; the OS clipboard is read only on tap. |
| **Arbitrary messages** | 20+ weighted rules and domain inspection, not six canned samples. |
| **No false alarm on genuine OTPs** | Request-verb matching and negation guards keep "Do not share this OTP" safe. |
| **Obfuscated links** | `hxxp`, `[.]`, and `(dot)` are normalised before inspection; shorteners, raw IPs, throwaway TLDs, punycode, `@` tricks, and look-alike brands are named. |
| **Official links** | A bank/government allowlist prevents a genuine `hdfcbank.com` link from being called dangerous. |
| **The con, not the grammar** | AI-written scams have no typos and often no link. The engine scores the tactic, not the spelling; the **AI-written** sample reaches HIGH with no URL. |
| **100% offline** | The check never needs a network, an account, or a key. The manifest requests **no internet permission** in any build, so a message cannot leave the phone. |
| **WhatsApp stays online, the check stays local** | WhatsApp needs the network to deliver the message. When the user shares it, Android passes the text to the app locally; the analysis itself never opens a socket. |

## H2S self-audit scorecard

Scored against the six dimensions in the brief. "Evidence" points to something
that exists in the repository or the live demo; it is a self-audit, not a
prediction of the jury's score.

| Dimension | Score | Evidence | Residual gap |
| --- | --- | --- | --- |
| **Problem alignment** | 9.5 / 10 | Approach stage and SMS/WhatsApp channel chosen explicitly; six PS families plus 10+ adjacent patterns; **the scammer's-next-move script and complaint evidence pack turn detection into intervention**; 1930 and cybercrime.gov.in one tap away; copy written for elderly users. | A single channel, as the PS asked — calls and screenshots are future work. |
| **Code quality** | 9 / 10 | Clear `data`/`ui` split; immutable models; 37 unit tests; named rules; `LinkInspector` and `ScamPlaybook` isolated; no dead navigation or ticker; KDoc on non-obvious logic; CI. | One large `AnalyzeScreen.kt` (~1,330 lines) could be split further. |
| **Security** | 9.5 / 10 | No key, no server, no SDK; **no `INTERNET` permission in any build**; `allowBackup=false`; one exported `text/plain` activity; secrets ignored; input capped; no LLM in the verdict path. | No certificate pinning is needed because there is no network at all. |
| **Efficiency** | 9 / 10 | Offline-first, instant on-device result; `Dispatchers.Default`/`IO`; one normalisation pass; no per-keystroke work; R8 + resource shrinking; small dependency surface. | Rule regexes are recompiled per analyze call; irrelevant at 4,000 chars. |
| **Testing** | 9 / 10 | 37 JVM tests (rules, links, playbook, report pack), 4 Compose UI tests, a deliberate false-positive suite, AI-written/link-free and bare-link cases, obfuscated-link cases, GitHub Actions. | No screenshots or fuzz corpus; UI tests require a device. |
| **Accessibility** | 9 / 10 | Giant verdict, non-colour cues, TTS, TalkBack headings/live region, 48dp targets, wrapping layouts, 17sp body, web reduced-motion. | No formal TalkBack audit on a physical device; no dynamic-type screenshot matrix. |
| **Presentation** | 9 / 10 | README with problem, features, architecture, security, test counts, demo script; deployed working web demo; 90-second pitch; LinkedIn copy; real Quad brand assets. | Demo video is not recorded; no GIF in the README. |

**Weighted self-assessment:** strong on every published dimension, with the
clearest remaining risks being presentation assets (demo video/GIF) and the
single-file screen. Both are honest next steps, not blockers.

## Demo risk checklist

- [ ] Emulator booted and app installed.
- [ ] Airplane mode on → digital-arrest sample still scores HIGH (offline proof).
- [ ] Genuine OTP sample → SAFE (false-positive proof).
- [ ] Read aloud speaks the verdict.
- [ ] Call 1930 opens the dialer.
- [ ] Share warning opens the share sheet.
- [ ] Share a WhatsApp-style message into the app → opens on the result.
- [ ] Verify the APK permissions: no `android.permission.INTERNET`.
- [ ] TalkBack pass on the result card.
- [ ] No key in `git grep -i "AIza\|AQ\."` or in the APK strings.
- [ ] Live web demo loads and analyzes a sample.
