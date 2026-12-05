/* Quad AI Shield — web demo.
 *
 * The same explainable rule engine as the Android app, ported to plain JS so
 * the deployed link is a real working demo, not a mock-up. Every message is
 * analysed in the browser; nothing is sent anywhere.
 */
'use strict';

const MAX_INPUT = 4000;
const HIGH_RISK_THRESHOLD = 55;
const CAUTION_THRESHOLD = 20;

const SAMPLES = [
  {
    label: 'Digital arrest',
    text: 'This is Inspector Sharma from the CBI digital arrest unit. A money-laundering case has been filed against your Aadhaar. Stay on this video call and transfer ₹1,50,000 to the government verification account immediately, or a warrant will be issued. Do not tell anyone.',
  },
  {
    label: 'UPI refund',
    text: 'Dear customer, your ₹2,499 UPI payment failed. To get a refund, approve the collect request from 98765 43210 or scan this QR code within 10 minutes. — Paytm Support',
  },
  {
    label: 'Courier scam',
    text: 'India Post: Your parcel is held at customs because it contains illegal items. Pay ₹25 clearance fee at http://bit.ly/parcel-clear or your parcel will be destroyed and a case filed.',
  },
  {
    label: 'KYC scam',
    text: 'Dear SBI customer, your KYC has expired and your account will be blocked today. Update immediately at http://sbi-kyc-verify.xyz and enter your debit card number, CVV and OTP to reactivate. — SBI KYC Team',
  },
  {
    label: 'Family emergency',
    text: "Mom, this is my new number. I had an accident and I'm in hospital. Please transfer ₹18,000 to this account and don't tell Dad, I'll explain later.",
  },
];

const RULES = [
  {
    id: 'digital_arrest',
    title: 'Digital arrest tactic',
    detail: 'The message uses arrest, police, CBI, customs, or legal threats to pressure you.',
    weight: 35,
    re: /\b(digital arrest|arrest warrant|money laundering|enforcement directorate|cbi|narcotics|narcotics control|customs officer|trai|non-bailable|supreme court|police case|fir)\b/i,
  },
  {
    id: 'payment',
    title: 'Payment or UPI pressure',
    detail: 'The message asks for a payment, transfer, QR scan, or a fee to release something.',
    weight: 22,
    re: /(\b(?:pay|transfer|send)\s+(?:₹|rs\.?|inr|\d|money|the\s+fee|amount|now)\b|\b(?:scan|share)\s+(?:this\s+|the\s+)?qr(?:\s+code)?\b|\b(?:collect request|money request|approve the request|upi request)\b|\b(?:processing fee|clearance fee|customs duty|security deposit|refund fee|gift card)\b|\b(?:upi|gpay|google pay|phonepe|paytm)\b.{0,30}\b(?:transfer|pay|send|request|collect)\b|\b(?:refund|cashback)\b.{0,30}\b(?:link|claim|fee|details|account|qr)\b)/i,
  },
  {
    id: 'remote_access',
    title: 'Remote-access trap',
    detail: 'The message asks you to install a remote-access app, share your screen, or open an APK.',
    weight: 30,
    re: /\b(anydesk|teamviewer|quick support|screen share|share your screen|remote access|install (?:this|the) app|download (?:this|the) apk|\.apk)\b/i,
  },
  {
    id: 'urgency',
    title: 'Urgency and threats',
    detail: 'The message creates urgency or threatens your account, SIM, or service.',
    weight: 15,
    re: /\b(urgent|urgently|immediately|right now|within 24 hours|within 2 hours|last warning|final notice|last chance|account will be blocked|sim will be blocked|service will be disconnected|legal action|case filed|pay now|act now|turant|jaldi)\b/i,
  },
  {
    id: 'lottery',
    title: 'Prize or lottery lure',
    detail: 'A prize, lottery, or reward is being used to lure you into acting.',
    weight: 20,
    re: /\b(lottery|prize|winner|you have won|jackpot|lucky draw|crore|free gift|claim your|inaam|jeeta)\b/i,
  },
  {
    id: 'job_investment',
    title: 'Job or investment lure',
    detail: 'A job or investment offer promises easy or guaranteed money.',
    weight: 15,
    re: /\b(work from home|part[- ]time job|earn daily|guaranteed returns|double your money|investment plan|trading group|telegram group|naukri|ghar se kaam)\b/i,
  },
  {
    id: 'kyc_bank',
    title: 'KYC or bank-account threat',
    detail: 'The message claims your KYC, PAN, card, or account will be blocked unless you act through it.',
    weight: 25,
    re: /\b(?:kyc|e-?kyc)\b.{0,50}\b(?:expired|expiring|suspend(?:ed)?|block(?:ed)?|frozen|update (?:now|immediately|today)|re-?activate|verify)\b|\b(?:account|card)\s+(?:will be\s+|is\s+)?(?:blocked|suspended|frozen)\b.{0,40}\b(?:kyc|pan|aadhaar|update|verify)\b/i,
  },
  {
    id: 'courier_parcel',
    title: 'Courier or parcel trap',
    detail: 'A parcel is said to be held, rejected, or linked to illegal items, with a fee or link to resolve it.',
    weight: 25,
    re: /\b(?:parcel|package|courier|consignment|shipment)\b.{0,80}\b(?:held|detained|customs|illegal|contraband|rejected|undelivered|clearance|clearance fee|customs duty|address incomplete|delivery failed)\b|\b(?:customs|delivery)\b.{0,50}\b(?:parcel|package|fee|duty|clearance)\b/i,
  },
  {
    id: 'family_emergency',
    title: 'Family-emergency impersonation',
    detail: 'Someone claims to be a relative in trouble, often from a new number, and asks for money.',
    weight: 28,
    re: /\b(?:this is|it'?s|i am|i'm)\s+(?:your\s+)?(?:mom|mum|dad|father|mother|son|daughter|brother|sister|uncle|aunty)\b.{0,100}\b(?:new number|accident|hospital|emergency|arrest|need money|transfer|otp|lost my phone|don'?t tell)\b|\b(?:mom|mum|dad|father|mother)\b.{0,50}\b(?:new number|accident|hospital|need money|transfer)\b/i,
  },
  {
    id: 'secrecy',
    title: 'Secrecy and stay-on-the-line pressure',
    detail: 'You are told to keep the conversation secret, not hang up, or not tell family or bank staff.',
    weight: 26,
    re: /\b(?:do not|don'?t|never)\s+tell\s+(?:anyone|anybody|your family|your bank|the bank|police|others|dad|mom|mum|father|mother|husband|wife)\b|\b(?:stay|remain)\s+on\s+(?:the|this)\s+(?:line|call|video call)\b|\b(?:do not|don'?t)\s+(?:hang up|disconnect|end the call)\b|\bkeep (?:this|it)\s+(?:secret|confidential|between us)\b/i,
  },
  {
    id: 'impersonation',
    title: 'Possible impersonation',
    detail: 'A bank, delivery company, government body, or well-known brand is mentioned.',
    weight: 8,
    re: /\b(bank|rbi|sbi|hdfc|icici|axis bank|kotak|paytm|amazon|flipkart|india post|dtdc|bluedart|uidai|aadhaar|pan card|income tax|epfo|electricity board|government)\b/i,
  },
  {
    id: 'link',
    title: 'Link in the message',
    detail: 'The message contains a link. Verify the domain before tapping it.',
    weight: 10,
    re: /https?:\/\/[^\s]+/i,
  },
  {
    id: 'shortener',
    title: 'Hidden link destination',
    detail: 'The link uses a shortener, so its real destination is hidden.',
    weight: 20,
    re: /\b(bit\.ly|tinyurl\.com|t\.co|rb\.gy|is\.gd|shorturl\.at|wa\.me|t\.me)\b/i,
  },
  {
    id: 'callback',
    title: 'Callback request',
    detail: 'The message asks you to call a number. Verify it independently.',
    weight: 8,
    re: /\b(call (?:this|us at|me at|on)|contact (?:us|me) (?:at|on)|call back)\b/i,
  },
];

const CREDENTIAL_PATTERNS = [
  /(?:share|send|tell|provide|forward|read out|enter|type)\s+(?:me\s+)?(?:the\s+|your\s+|this\s+)?(?:otp|one[- ]time password|verification code|pin|cvv|password)\b/gi,
  /\b(?:otp|one[- ]time password|verification code|pin|cvv|password)\b\s+(?:to|with|at)\s+(?:me|us|this number|this account)\b/i,
  /\b(?:otp|pin|cvv|password)\b.{0,24}\b(?:batao|bataye|bhejo|share karo|de do)\b/i,
];

const HEADLINES = {
  digital_arrest: 'Likely digital-arrest scam',
  credentials: 'Likely OTP or credential theft',
  payment: 'Suspicious payment request',
  remote_access: 'Remote-access trap',
  lottery: 'Prize or lottery lure',
  job_investment: 'Job or investment lure',
  kyc_bank: 'Likely KYC or bank scam',
  courier_parcel: 'Likely courier or parcel scam',
  family_emergency: 'Possible family-emergency scam',
  secrecy: 'Pressure to keep it secret',
};

const LEVELS = {
  HIGH: {
    label: 'High risk',
    word: 'STOP',
    sub: 'Do not pay, share, or reply.',
    icon: '!',
    className: 'high',
    accent: '#a41034',
  },
  CAUTION: {
    label: 'Suspicious',
    word: 'BE CAREFUL',
    sub: 'Verify before you act.',
    icon: '!',
    className: 'caution',
    accent: '#b45309',
  },
  SAFE: {
    label: 'Looks safe',
    word: 'NO OBVIOUS SCAM',
    sub: 'Still verify unexpected requests.',
    icon: '✓',
    className: 'safe',
    accent: '#026833',
  },
};

/** Returns true when a credential request verb is not negated. */
function hasCredentialRequest(text) {
  const verbPattern = CREDENTIAL_PATTERNS[0];
  verbPattern.lastIndex = 0;
  let match;
  while ((match = verbPattern.exec(text)) !== null) {
    const before = text.slice(Math.max(0, match.index - 18), match.index).toLowerCase();
    if (/\b(?:not|never|don'?t|do not)\s+$/.test(before)) continue;
    return true;
  }
  return CREDENTIAL_PATTERNS.slice(1).some((pattern) => pattern.test(text));
}

function analyze(raw) {
  const text = String(raw || '')
    .toLowerCase()
    .replace(/\s+/g, ' ')
    .trim();

  if (!text) {
    return {
      score: 0,
      level: 'SAFE',
      headline: 'Nothing to check yet',
      summary: 'Paste a message to check it for common scam patterns.',
      signals: [],
      actions: [],
    };
  }

  const signals = [];
  for (const rule of RULES) {
    if (rule.re.test(text)) {
      signals.push({
        id: rule.id,
        title: rule.title,
        detail: rule.detail,
        weight: rule.weight,
      });
    }
  }
  if (hasCredentialRequest(text)) {
    signals.push({
      id: 'credentials',
      title: 'OTP or credential request',
      detail: 'Someone is asking you to share an OTP, PIN, CVV, password, or verification code.',
      weight: 30,
    });
  }

  const unique = [...new Map(signals.map((signal) => [signal.id, signal])).values()]
    .sort((a, b) => b.weight - a.weight);

  const score = Math.min(100, unique.reduce((sum, signal) => sum + signal.weight, 0));
  const level = score >= HIGH_RISK_THRESHOLD ? 'HIGH' : score >= CAUTION_THRESHOLD ? 'CAUTION' : 'SAFE';

  return {
    score,
    level,
    headline: headlineFor(level, unique),
    summary: summaryFor(level),
    signals: unique,
    actions: actionsFor(level, unique),
  };
}

function headlineFor(level, signals) {
  if (level === 'SAFE') return 'No obvious scam signals';
  const top = signals[0];
  if (top && HEADLINES[top.id]) return HEADLINES[top.id];
  return level === 'HIGH' ? 'High-risk scam indicators' : 'This message looks suspicious';
}

function summaryFor(level) {
  if (level === 'HIGH') {
    return 'Strong signs of fraud were found. Stop, verify through an official channel, and do not pay or share anything.';
  }
  if (level === 'CAUTION') {
    return 'Some patterns commonly used by scammers were found. Verify the sender independently before you act.';
  }
  return 'No common scam patterns were detected. Unexpected requests can still be fraudulent — verify before you act.';
}

function actionsFor(level, signals) {
  const ids = new Set(signals.map((signal) => signal.id));
  const actions = ['Do not share OTPs, PINs, CVVs, passwords, or verification codes.'];

  if (ids.has('payment')) actions.push('Do not transfer money, scan QR codes, or approve collect requests.');
  if (ids.has('link') || ids.has('shortener')) actions.push('Do not tap the link. Open the official app or website yourself.');
  if (ids.has('remote_access')) actions.push('Do not install remote-access apps or share your screen.');
  if (ids.has('digital_arrest') || ids.has('impersonation')) actions.push("Hang up and verify using the organisation's official number.");
  if (ids.has('kyc_bank')) actions.push("Do not use the link. Open your bank's official app to check your KYC status.");
  if (ids.has('courier_parcel')) actions.push('Track the parcel only in the official courier app or website.');
  if (ids.has('family_emergency')) actions.push('Call your relative on their known number before sending anything.');
  if (ids.has('secrecy')) actions.push('Hang up. Real organisations never ask you to keep a call secret.');

  if (level === 'HIGH') actions.push('Report now: call 1930 or file a complaint at cybercrime.gov.in.');
  else if (level === 'CAUTION') actions.push('Verify the sender through an official app or a number you find yourself.');
  else actions.push('If the request is unexpected, verify it through a known channel before acting.');

  return [...new Set(actions)].slice(0, 6);
}

/* ------------------------------------------------------------------ */
/* UI wiring                                                          */
/* ------------------------------------------------------------------ */

const textarea = document.getElementById('message');
const count = document.getElementById('char-count');
const clearButton = document.getElementById('clear');
const checkButton = document.getElementById('check');
const samplesBox = document.getElementById('samples');
const resultBox = document.getElementById('result');

let current = null;

function escapeHtml(value) {
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function updateCount() {
  count.textContent = `${textarea.value.length} / ${MAX_INPUT} characters`;
  clearButton.hidden = textarea.value.length === 0;
  checkButton.disabled = textarea.value.trim().length === 0;
}

function render(result) {
  current = result;
  const level = LEVELS[result.level];

  const signals = result.signals.length
    ? result.signals
        .map(
          (signal) => `
            <div class="signal">
              <span class="signal__dot" aria-hidden="true"></span>
              <div>
                <p class="signal__title">${escapeHtml(signal.title)}</p>
                <p class="signal__detail">${escapeHtml(signal.detail)}</p>
              </div>
            </div>`,
        )
        .join('')
    : '<p class="fine">No common scam patterns found.</p>';

  const actions = result.actions
    .map((action) => `<li>${escapeHtml(action)}</li>`)
    .join('');

  resultBox.innerHTML = `
    <div class="card">
      <div class="verdict verdict--${level.className}">
        <div class="verdict__icon" aria-hidden="true">${level.icon}</div>
        <div>
          <p class="verdict__word">${level.word}</p>
          <p class="verdict__sub">${level.sub}</p>
        </div>
      </div>

      <div class="score-row">
        <div class="score" style="--pct:${result.score};--accent:${level.accent}" role="img"
             aria-label="Risk score ${result.score} out of 100">
          <span>${result.score}<small>OUT OF 100</small></span>
        </div>
        <div>
          <p class="eyebrow">RISK ASSESSMENT</p>
          <h2>${level.label}</h2>
          <p class="result-headline">${escapeHtml(result.headline)}</p>
        </div>
      </div>

      <p>${escapeHtml(result.summary)}</p>

      <h3>WHAT WE SPOTTED</h3>
      ${signals}

      <h3>WHAT TO DO NOW</h3>
      <ol class="actions">${actions}</ol>

      <div class="result__buttons">
        ${result.level === 'HIGH' ? '<a class="btn btn--crimson" href="tel:1930">CALL 1930 NOW</a>' : ''}
        <button class="btn btn--ghost" id="read-aloud" type="button">READ ALOUD</button>
        <button class="btn btn--ghost" id="share-warning" type="button">SHARE WARNING</button>
      </div>

      <p class="fine">Checked on your device · Guidance only, not legal advice.</p>
    </div>
  `;

  resultBox.hidden = false;
  document.getElementById('read-aloud')?.addEventListener('click', readAloud);
  document.getElementById('share-warning')?.addEventListener('click', shareWarning);

  resultBox.setAttribute('tabindex', '-1');
  resultBox.focus({ preventScroll: true });
  resultBox.scrollIntoView({
    block: 'start',
    behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth',
  });
}

function spokenText() {
  if (!current) return '';
  return [
    'Quad AI Shield.',
    `${LEVELS[current.level].label}.`,
    `${current.headline}.`,
    current.summary,
    ...current.actions.slice(0, 2),
  ].join(' ');
}

function readAloud() {
  if (!('speechSynthesis' in window) || !current) return;
  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(spokenText());
  utterance.lang = 'en-IN';
  utterance.rate = 0.95;
  window.speechSynthesis.speak(utterance);
}

async function shareWarning() {
  if (!current) return;
  const text = `Quad AI Shield warning: ${current.headline} (risk score ${current.score}/100). First step: ${
    current.actions[0] || 'Verify the sender through an official channel.'
  } Check suspicious messages before you pay: https://sce24ic030-ken.github.io/quad-ai-shield/`;

  const button = document.getElementById('share-warning');
  try {
    if (navigator.share) {
      await navigator.share({ title: 'Quad AI Shield warning', text });
      return;
    }
    await navigator.clipboard.writeText(text);
    if (button) {
      button.textContent = 'COPIED';
      setTimeout(() => {
        button.textContent = 'SHARE WARNING';
      }, 1800);
    }
  } catch {
    /* User cancelled the share sheet; no action needed. */
  }
}

function runCheck() {
  const value = textarea.value.slice(0, MAX_INPUT).trim();
  if (!value) return;
  render(analyze(value));
}

SAMPLES.forEach((sample) => {
  const chip = document.createElement('button');
  chip.type = 'button';
  chip.className = 'chip';
  chip.textContent = sample.label;
  chip.addEventListener('click', () => {
    textarea.value = sample.text.slice(0, MAX_INPUT);
    updateCount();
    runCheck();
  });
  samplesBox.append(chip);
});

textarea.addEventListener('input', () => {
  if (textarea.value.length > MAX_INPUT) textarea.value = textarea.value.slice(0, MAX_INPUT);
  updateCount();
  resultBox.hidden = true;
  current = null;
});

textarea.addEventListener('keydown', (event) => {
  if ((event.ctrlKey || event.metaKey) && event.key === 'Enter') {
    event.preventDefault();
    runCheck();
  }
});

clearButton.addEventListener('click', () => {
  textarea.value = '';
  updateCount();
  resultBox.hidden = true;
  current = null;
  textarea.focus();
});

checkButton.addEventListener('click', runCheck);

updateCount();
