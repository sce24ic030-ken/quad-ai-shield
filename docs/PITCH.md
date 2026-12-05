# 90-second pitch script

**0:00 — The hook**
"Scams in India no longer look like scams. A message from your bank. A parcel
held at customs. A relative texting from a new number. The people most at risk —
elderly parents, first-time smartphone users, students — are the least likely to
spot it, and they are scared and rushed when it happens."

**0:15 — The pick**
"The problem statement offered the approach or the hook. We picked the approach:
the message that reaches you. One channel — SMS and WhatsApp — six scam families
deep, plus the link inside the message."

**0:25 — Demo, part 1**
"Here's a digital-arrest message. Watch." *(Tap the sample.)* "STOP. Do not pay,
share, or reply. It names the tactics: digital arrest, secrecy, payment pressure,
urgency, impersonation. And it tells you what to do."

**0:38 — The differentiator**
"Every scam checker tells you it looks suspicious. That's where people still
lose money. So we show **the scammer's next move** — the three lines this scam
family is about to run: keep you on the line, move your money, demand the OTP.
The victim sees the trap before it is sprung. And one tap builds a
complaint-ready summary — timestamp, message, red flags — for 1930, the bank, or
the family."

**0:52 — Elderly-first**
"Three big tabs: Check, Scam types, and Helplines. Tap read aloud — the verdict
is spoken. Tap call 1930 — the national helpline, one tap away. Tap share
warning — send it to a family member."

**1:04 — Real-world flow**
"This is the part a demo usually skips. In WhatsApp, long-press the message,
Share, Quad AI Shield. It opens straight on the result — no intro, no typing."
*(Repeat the share intent.)* "One tap, and the check is done."

**1:16 — The proof**
"Here's the newer scam: perfect English, no link, no typos. Still STOP. Now
airplane mode on. Same message. Same STOP. The core check runs on-device —
private, instant, offline, with no internet permission in any build."

**1:26 — The false-positive proof**
"Now a genuine OTP alert. NO OBVIOUS SCAM. It doesn't cry wolf. And a real
hdfcbank.com link is not called dangerous — only the look-alike domain is."

**1:36 — The security proof**
"The APK requests no internet permission in any build. No key, no server, no SDK,
no account. The verdict, the link check, the playbook, and the complaint pack all
run on the phone."

**1:46 — Close**
"Spot it. Stop it. Before it costs anything. That's Quad AI Shield."

---

## Judge questions to expect

**Why not scan calls?**
We deliberately picked one stage and one channel — the message — and went deep.
Call monitoring needs permissions and audio access that would hurt privacy and
reliability. The message is where the approach actually happens.

**Is the AI doing the detection?**
No. AI was the build tool: Gemini and an AI coding assistant helped draft the scam taxonomy,
the Hinglish variants, and the adversarial tests. The verdict itself is
deliberately deterministic — explainable rules, with no LLM in the decision path.
That is why it works in airplane mode, cannot hallucinate a verdict, and cannot
be prompt-injected. The AI-written sample shows the rules catch the con without a
model at runtime.

**What makes this different from every scam checker?**
The script. We don't stop at "suspicious" — we show the three-step play this scam
family runs next, in the words scammers use, and build a complaint-ready evidence
pack in one tap. Detection is everywhere; intervention is the gap. And because
AI can now write a flawless, link-free message, we score the con — authority,
secrecy, payment — not the typos. The AI-written sample proves it.

**What about false positives?**
That is our strongest test case: a genuine "Do not share this OTP" alert must
stay safe, and a real bank domain must not be flagged. Both are in the 37-test
suite and in the live demo.

**What makes this production-ready rather than a demo?**
Real intake (share sheet, text selection, clipboard), arbitrary messages rather
than canned samples, obfuscated-link decoding, an official-domain allowlist, no
network permission, CI, and tests for both scams and false positives. Six scam
families, three tabs: check, learn, act.

**What would you build next?**
On-device OCR for screenshots, Hindi and Kannada read-aloud, and a guardian mode
that lets a family member review warnings remotely — all on the same rule engine.
