# Hack2Skill submission copy

Paste-ready answers for the PromptWars × Quad AI Bengaluru submission form.
Replace nothing: the links below are live.

---

## Project title

**Quad AI Shield**

## One-line description

An elderly-first, fully offline scam checker for SMS and WhatsApp that names the
tactic, shows the scammer's next move, and builds a complaint-ready evidence
pack in one tap.

## Short description (if the field is tight)

**25 words:** A fully offline SMS and WhatsApp scam checker that names the
tactic, shows the scammer's next move, and puts 1930 one tap away.

**50 words:** Quad AI Shield checks SMS and WhatsApp messages entirely on the
phone. It names the tactics, inspects the link, shows the scammer's next move,
and builds a complaint-ready evidence pack. No account, no upload, no internet
permission. Perfect-English AI scams with no link still score HIGH.

## Project description

**The problem**

Scams in India no longer look like scams. A message from "your bank", a parcel
"held at customs", a relative texting from a new number. The people most at risk
— elderly parents, first-time smartphone users, students, and job seekers — are
the least likely to spot the hook, and they are scared and rushed when the
message arrives.

**What Quad AI Shield does**

Paste or share the suspicious SMS or WhatsApp message. In under a second, on the
phone, the app:

- gives a giant **STOP / BE CAREFUL / NO OBVIOUS SCAM** verdict;
- names the exact tactics: digital arrest, fake KYC, courier fee, UPI pressure,
  job lure, family emergency, secrecy, urgency, remote access;
- inspects the link: shorteners, raw IPs, throwaway domains, punycode, `@`
  tricks, and look-alikes such as `sbi-kyc-verify.xyz`, while leaving a genuine
  `hdfcbank.com` link alone;
- shows **the scammer's next move** — the three-step script this scam family
  usually runs next, in the words scammers use;
- builds a **complaint-ready evidence pack**: timestamp, risk level, the
  message, the named red flags, and the next step;
- reads the verdict aloud in one tap and puts **1930** one tap away.

**Who it is for**

Elderly and non-technical users first. Big type, plain English, one clear action,
and no account or setup. It is also useful for students, job seekers, and anyone
who receives a message designed to create panic.

**Why it is different**

Most scam checkers stop at "this looks suspicious". The victim is still on the
call, still scared, and about to be asked for the OTP. Quad AI Shield turns the
verdict into an intervention: it tells the user what the scammer is about to do.
Detection is everywhere; the next move is the gap.

The second differentiator is tactic-first detection. AI can remove typos and the
link, but it cannot remove the con. The **AI-written** example is perfect English
with no URL and no typo — and still scores **HIGH RISK, 91/100**.

**Privacy and reliability**

The release APK requests **no internet permission**. There is no server, no API
key, no analytics, no account, and no LLM in the verdict path. The check works in
airplane mode, cannot hallucinate a verdict, and cannot be prompt-injected.

## AI and prompting approach

AI was used as the build tool, with human review:

- **Google Gemini + an AI coding assistant** helped draft the scam-family taxonomy, Hinglish
  variants, adversarial test messages, false-positive cases, and UI copy.
- Prompts paired a realistic transcript with the question "which tactic is this,
  and what is the next move?" The output was turned into named, weighted rules.
- Gemini was also asked to attack the rules: generate fluent AI-written scams,
  link-only messages, genuine OTPs, and Hinglish family messages. Those became
  the 37-test JVM suite and the 4 Compose UI tests.
- The runtime detector is deliberately deterministic. A verdict must be instant,
  explainable, private, and identical offline, so there is no model in the
  decision path — no hallucinated verdict, no prompt injection, no key, no
  network. The AI-written sample proves the rules catch AI-generated scams
  without an AI model at runtime.

## Tech stack

Kotlin, Jetpack Compose, Material 3, Android TextToSpeech, explainable weighted
rules, a link inspector, and a scam-playbook engine. Min SDK 26, target SDK 36.
37 JVM tests + 4 Compose UI tests. GitHub Actions runs unit tests and Android
lint.

## Links

- **Live web demo:** https://sce24ic030-ken.github.io/quad-ai-shield/
- **Source:** https://github.com/sce24ic030-ken/quad-ai-shield
- **Signed APK:** https://github.com/sce24ic030-ken/quad-ai-shield/releases/latest
- **LinkedIn post (live):** https://www.linkedin.com/posts/nishanth-g-a73b7b32a_promptwars-quadai-hack2skill-share-7534893662804213760-lpl3/
- **90-second pitch script:** https://github.com/sce24ic030-ken/quad-ai-shield/blob/main/docs/PITCH.md
- **LinkedIn post copy:** https://github.com/sce24ic030-ken/quad-ai-shield/blob/main/docs/LINKEDIN.md

## 60-second judge test

1. Open the web demo and tap **AI-written** → **STOP, 91/100**, with no URL in
   the message.
2. Tap **Digital arrest** → **STOP, 100/100**, with the three-step playbook.
3. Paste a genuine OTP alert → **NO OBVIOUS SCAM**, showing it does not cry wolf.
4. On Android, turn on airplane mode and check the same message → same verdict.
5. From WhatsApp: long-press a message → Share → Quad AI Shield → result opens
   immediately.

## Supporting materials

- `screens/rel-result.png` — high-risk verdict with the no-link proof badge
- `screens/rel-script.png` — "The scammer's next move"
- `screens/ui-home.png` — the seven-example checker
- `screens/ui-intro2.png` — the PromptWars × Quad AI intro
- `docs/EVALUATION.md` — test inventory, security, accessibility, and self-audit
