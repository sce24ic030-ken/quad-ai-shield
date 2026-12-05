# LinkedIn post (copy, paste, publish)

> Replace nothing except adding your own photo/screenshot if you like. The links
> are already live.

---

**Scams in India no longer look like scams.**

A message from "your bank". A parcel "held at customs". A relative texting from
a new number, asking for money before an "accident".

At **PromptWars × Quad AI Bengaluru**, I built **Quad AI Shield** for the people
most likely to believe it — elderly parents, first-time smartphone users,
students and job seekers who are scared and rushed when the message arrives.

**What it does**

Paste the SMS or WhatsApp message. In seconds, on the device, it names the hook:
digital arrest, fake KYC, courier fee, UPI pressure, job scams, family emergency,
secrecy, urgency. Then it tells you exactly what to do.

**The part that is actually new**

Most scam checkers stop at "suspicious". Quad AI Shield shows **the scammer's next
move** — the three-step script this scam family usually runs next, in the words
they use: keep you on the line, move your money, demand the OTP. It also builds a
**complaint-ready evidence pack** in one tap: timestamp, risk level, the message,
the red flags, and the next step.

**Why AI-written scams don't slip through**

The newer scam has no typos and often no link. So the engine scores the con —
authority, secrecy, payment pressure — not the spelling. Tap **AI-written** in the
app: perfect English, no link, still **HIGH RISK**. AI can fix the grammar; it
can't hide what the scam is doing.

**Built for real people, not demos**

- A giant **STOP / BE CAREFUL / NO OBVIOUS SCAM** verdict
- **Three big tabs** — Check, Scam types, and Helplines
- **Share straight from WhatsApp or SMS** — long-press → Share → the result opens
- **Paste from clipboard**, or select text and choose Quad AI Shield
- **Read aloud** for anyone who finds small text hard to read
- **One tap to 1930**, India's cyber-fraud helpline
- **Share warning** to send the verdict to a family member
- **Complaint summary** with the message and named red flags
- **Works offline** — the core check never needs a network, and the APK requests
  **no internet permission** in any build

**It checks the link, not just the words**

Shorteners, raw IPs, throwaway domains, `@` tricks, and look-alikes such as
`sbi-kyc-verify.xyz` are named. A genuine `hdfcbank.com` link is not flagged.

**How it's built**

Kotlin + Jetpack Compose, an explainable on-device rule engine with 37 JVM tests
and 4 Compose UI tests. No server, no API key, no network permission, no account.
AI was the build tool — Gemini and an AI coding assistant helped draft the taxonomy and the
adversarial tests — but the verdict is deterministic and works in airplane mode.

The web demo runs entirely in your browser:
https://sce24ic030-ken.github.io/quad-ai-shield/

Source and APK: https://github.com/sce24ic030-ken/quad-ai-shield

Built solo in a three-hour build window. The best part of the problem statement
was one line: **"Spot it. Stop it. Before it costs anything."**

#PromptWars #QuadAI #Hack2Skill #GoogleForDevelopers #FraudShield #Android
#Kotlin #JetpackCompose #BuildWithAI
