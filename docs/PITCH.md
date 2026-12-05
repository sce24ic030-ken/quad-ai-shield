# 90-second pitch script

**0:00 — The hook**
"Scams in India no longer look like scams. A message from your bank. A parcel
held at customs. A relative texting from a new number. The people most at risk —
elderly parents, first-time smartphone users, students — are the least likely to
spot it, and they are scared and rushed when it happens."

**0:15 — The pick**
"The problem statement offered the approach or the hook. We picked the approach:
the message that reaches you. One channel, six scam families deep."

**0:25 — Demo, part 1**
"Here's a digital-arrest message. Watch." *(Tap the sample.)* "STOP. Do not pay,
share, or reply. It names the tactics: digital arrest, secrecy, payment pressure,
urgency, impersonation. And it tells you what to do."

**0:40 — Elderly-first**
"Tap read aloud — the verdict is spoken. Tap call 1930 — the national helpline,
one tap away. Tap share warning — send it to a family member."

**0:55 — The proof**
"Now airplane mode on. Same message. Same STOP. The core check runs on-device —
private, instant, offline."

**1:05 — The false-positive proof**
"Now a genuine OTP alert. NO OBVIOUS SCAM. It doesn't cry wolf."

**1:15 — AI + security**
"The Android app adds an optional Gemini deep scan through a server-side proxy.
The key never ships in the APK. That's the AI, the privacy, and the safety."

**1:25 — Close**
"Spot it. Stop it. Before it costs anything. That's Quad AI Shield."

---

## Judge questions to expect

**Why not scan calls?**
We deliberately picked one stage and one channel — the message — and went deep.
Call monitoring needs permissions and audio access that would hurt privacy and
reliability. The message is where the approach actually happens.

**Is the AI doing the detection?**
The on-device engine is explainable rules, so it works offline and never
hallucinates a verdict. Gemini adds reasoning on demand, and the UI labels which
result you are seeing.

**What about false positives?**
That is our strongest test case: a genuine "Do not share this OTP" alert must
stay safe. It is covered in the unit suite and in the live demo.

**What would you build next?**
On-device OCR for screenshots, Hindi and Kannada read-aloud, and a guardian mode
that lets a family member review warnings remotely — all on the same rule engine.
