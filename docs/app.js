/* Quad AI Shield — web demo.
 *
 * The same explainable rule set as the Android app, ported to plain JS so the
 * deployed link is a real working check, not a mock-up. Every message is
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
    label: 'AI-written',
    text: 'Good afternoon. This is Inspector R. Menon from the Cyber Crime Division, Bengaluru. A parcel booked in your name was intercepted this morning with three passports and a debit card. A money laundering case has been registered. To complete verification, please transfer ₹95,000 to the government escrow account. The amount is refundable after clearance. This is a sealed investigation, so kindly do not tell your family or bank staff.',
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
  {
    label: 'Job lure',
    text: 'Congratulations! You are selected for a work-from-home data entry job. Earn ₹3,000 daily. Pay the ₹499 registration fee at http://bit.ly/job-fee and join our Telegram group for guaranteed returns. Limited slots today!',
  },
];

const RULES = [
  {
    id: 'digital_arrest',
    title: 'Digital arrest tactic',
    detail: 'The message uses arrest, police, CBI, customs, or legal threats to pressure you.',
    weight: 35,
    re: /\b(digital arrest|arrest warrant|money laundering|enforcement directorate|cbi|narcotics|narcotics control|customs officer|non-bailable|supreme court|police case|fir|crime branch|cyber cell)\b/i,
  },
  {
    id: 'payment',
    title: 'Payment or UPI pressure',
    detail: 'The message asks for a payment, transfer, QR scan, gift card, or a fee to release something.',
    weight: 22,
    re: /(\b(?:pay|transfer|send|deposit)\s+(?:₹|rs\.?|inr|\d|money|the\s+fee|amount|now)\b|\b(?:scan|share)\s+(?:this\s+|the\s+)?qr(?:\s+code)?\b|\b(?:collect request|money request|approve the request|upi request|request money)\b|\b(?:processing fee|clearance fee|customs duty|security deposit|refund fee|registration fee|gift card|google play code|voucher code|western union|moneygram)\b|\b(?:upi|gpay|google pay|phonepe|paytm)\b.{0,30}\b(?:transfer|pay|send|request|collect)\b|\b(?:refund|cashback)\b.{0,30}\b(?:link|claim|fee|details|account|qr)\b|\b(?:usdt|bitcoin|crypto)\b.{0,30}\b(?:pay|transfer|send|wallet)\b|\b(?:\d[\d,]*|paisa|paise|rupaye)\b.{0,12}\b(?:bhej\w*|transfer|jama)\b)/i,
  },
  {
    id: 'remote_access',
    title: 'Remote-access trap',
    detail: 'The message asks you to install a remote-access app, share your screen, or open an APK.',
    weight: 30,
    re: /\b(anydesk|team ?viewer|quick support|rustdesk|ultraviewer|airdroid|screen shar(?:e|ing)|share your screen|mirror your screen|remote access|install (?:this|the) app|download (?:this|the) app|download (?:this|the) apk|\.apk)\b/i,
  },
  {
    id: 'urgency',
    title: 'Urgency and threats',
    detail: 'The message creates urgency or threatens your account, SIM, or service.',
    weight: 15,
    re: /\b(urgent|urgently|immediately|right now|within 24 hours|within 48 hours|within 2 hours|last warning|final notice|final reminder|last chance|account will be blocked|sim will be blocked|service will be disconnected|legal action|case filed|pay now|act now|today itself|last date|turant|jaldi|aaj hi|abhi|foran)\b/i,
  },
  {
    id: 'lottery',
    title: 'Prize or lottery lure',
    detail: 'A prize, lottery, or reward is being used to lure you into acting.',
    weight: 20,
    re: /\b(lottery|lucky draw|lucky winner|prize money|you have won|jackpot|free gift|gift voucher|claim your prize|crore|inaam|jeeta)\b/i,
  },
  {
    id: 'job_investment',
    title: 'Job or task lure',
    detail: 'A job, task, or investment offer promises easy or guaranteed money.',
    weight: 25,
    re: /\b(work from home|part[- ]time job|earn daily|earn ₹?\s?\d[\d,]*\s?(?:daily|per day)|guaranteed returns|double your money|investment plan|trading group|telegram group|naukri|ghar se kaam|daily income|simple tasks?|task[- ]based|like and subscribe|commission per task|join (?:our|the) telegram|join telegram)\b/i,
  },
  {
    id: 'investment',
    title: 'Investment or trading lure',
    detail: 'The message pushes an investment, trading, crypto, or IPO opportunity with unrealistic returns.',
    weight: 22,
    re: /\b(?:(?:guaranteed|assured|fixed)\s+(?:returns?|profit)|(?:double|triple)\s+your\s+(?:money|investment)|(?:stock|trading|forex|crypto|bitcoin|usdt)\s+(?:tips|group|signals?|investment|platform)|(?:ipo|mutual fund|portfolio)\b.{0,30}\b(?:guaranteed|profit|returns?|invest)|(?:invest|deposit)\s+(?:₹|rs\.?|inr|\d).{0,30}\b(?:profit|return|double))\b/i,
  },
  {
    id: 'kyc_bank',
    title: 'KYC or bank-account threat',
    detail: 'The message claims your KYC, PAN, card, or account will be blocked unless you act through it.',
    weight: 25,
    re: /\b(?:kyc|e-?kyc)\b.{0,50}\b(?:expired|expiring|suspend(?:ed)?|block(?:ed)?|frozen|update (?:now|immediately|today)|re-?activate|verify)\b|\b(?:account|card)\s+(?:will be\s+|is\s+)?(?:blocked|suspended|frozen)\b.{0,40}\b(?:kyc|pan|aadhaar|update|verify)\b|\b(?:account|khata)\b.{0,20}\b(?:band|block) ho(?: jayega| jayegi| gaya| gayi)?\b/i,
  },
  {
    id: 'courier_parcel',
    title: 'Courier or parcel trap',
    detail: 'A parcel is said to be held, rejected, or linked to illegal items, with a fee or link to resolve it.',
    weight: 25,
    re: /\b(?:parcel|package|courier|consignment|shipment|delivery)\b.{0,80}\b(?:held|detained|customs|illegal|contraband|rejected|undelivered|delivery failed|address incomplete|clearance|clearance fee|customs duty|redelivery|reschedule)\b|\b(?:customs|delivery)\b.{0,50}\b(?:parcel|package|fee|duty|clearance|failed)\b/i,
  },
  {
    id: 'family_emergency',
    title: 'Family-emergency impersonation',
    detail: 'Someone claims to be a relative in trouble, often from a new number, and asks for money.',
    weight: 28,
    re: /\b(?:this is|it'?s|i am|i'm)\s+(?:your\s+)?(?:mom|mum|dad|father|mother|son|daughter|brother|sister|uncle|aunty)\b.{0,100}\b(?:new number|accident|hospital|emergency|arrest|need money|transfer|otp|lost my phone|don'?t tell)\b|\b(?:mom|mum|dad|father|mother)\b.{0,50}\b(?:new number|accident|hospital|need money|transfer)\b|\b(?:mummy|papa|bhai|behen|beta|beti)\b.{0,100}\b(?:naya number|accident|hospital|paisa|paise|bhejo|mat batao)\b/i,
  },
  {
    id: 'secrecy',
    title: 'Secrecy and stay-on-the-line pressure',
    detail: 'You are told to keep the conversation secret, not hang up, or not tell family or bank staff.',
    weight: 26,
    re: /\b(?:do not|don'?t|never)\s+tell\s+(?:anyone|anybody|your family|your bank|the bank|police|others|dad|mom|mum|father|mother|husband|wife)\b|\b(?:stay|remain)\s+on\s+(?:the|this)\s+(?:line|call|video call)\b|\b(?:do not|don'?t)\s+(?:hang up|disconnect|end the call)\b|\bkeep (?:this|it)\s+(?:secret|confidential|between us)\b|\bmat batao\b|\b(?:kisi|papa|mummy|mumma|dad|mom)\s+ko\s+(?:mat|na)\s+batao\b/i,
  },
  {
    id: 'impersonation',
    title: 'Possible impersonation',
    detail: 'A bank, delivery company, government body, or well-known brand is mentioned.',
    weight: 8,
    re: /\b(bank|rbi|sbi|hdfc|icici|axis bank|kotak|paytm|amazon|flipkart|india post|dtdc|bluedart|uidai|aadhaar|pan card|income tax|epfo|electricity board|government|trai|lic)\b/i,
  },
  {
    id: 'loan_offer',
    title: 'Unsolicited loan offer',
    detail: 'The message advertises an instant or pre-approved loan with little or no verification.',
    weight: 18,
    re: /\b(?:(?:instant|pre[- ]?approved|guaranteed|easy)\s+loan|loan\s+(?:approved|without documents|without cibil|in 5 minutes)|(?:personal|home|business)\s+loan\b.{0,30}\b(?:approved|offer|apply now)|loan app)\b/i,
  },
  {
    id: 'utility_threat',
    title: 'Utility or power disconnection threat',
    detail: 'The message claims your electricity or power supply will be cut unless you pay through its link.',
    weight: 24,
    re: /\b(?:electricity|power|bijli)\b.{0,60}\b(?:disconnect(?:ed|ion)?|cut off|will be cut|shut down)\b|\b(?:electricity bill|power bill|bijli bill)\b.{0,40}\b(?:overdue|last date|pay today|avoid disconnection)\b/i,
  },
  {
    id: 'refund_scheme',
    title: 'Government refund or scheme lure',
    detail: 'A tax refund, subsidy, pension, or scheme payment is used to collect your details.',
    weight: 22,
    re: /\b(?:income tax|tds|gst|pm[- ]?kisan|subsidy|pension|scholarship)\b.{0,50}\b(?:refund|claim|approved|credit|release)\b|\b(?:refund|claim)\b.{0,40}\b(?:link|verify|bank details|account details|otp)\b/i,
  },
  {
    id: 'sim_threat',
    title: 'SIM or number disconnection threat',
    detail: 'The message says your SIM or mobile number will be deactivated unless you act.',
    weight: 22,
    re: /\b(?:sim|number|mobile connection)\b.{0,40}\b(?:deactivated|disconnected|blocked|suspended)\b|\btrai\b.{0,60}\b(?:disconnect|block|action|notice)\b|\b(?:port|mnp)\s+request\b/i,
  },
  {
    id: 'bank_alert',
    title: 'Fake bank-alert follow-up',
    detail: 'A transaction or login alert pushes you to call, click, or verify through the sender.',
    weight: 20,
    re: /\b(?:transaction|debit|withdrawal|transfer)\b.{0,50}\b(?:not you|not done by you|unauthori[sz]ed|unknown)\b|\b(?:account|card)\b.{0,40}\b(?:blocked|frozen|suspended)\b.{0,40}\b(?:call|click|verify|update|link)\b|\bunusual (?:login|activity)\b.{0,40}\b(?:verify|secure|click|call)\b/i,
  },
  {
    id: 'blackmail',
    title: 'Blackmail or sextortion threat',
    detail: 'The message threatens to share private photos or videos unless you pay.',
    weight: 30,
    re: /\b(?:your|this)\s+(?:video|photo|recording|webcam)\b.{0,60}\b(?:share|send|leak|post|friends|family)\b|\b(?:private|intimate|morphed)\s+(?:photos?|videos?|pictures?)\b.{0,60}\b(?:pay|money|share|leak)\b|\bsextortion\b/i,
  },
  {
    id: 'personal_info',
    title: 'Sensitive-detail request',
    detail: 'The message asks you to share Aadhaar, PAN, card, account, or identity details.',
    weight: 20,
    re: /\b(?:share|send|provide|enter|confirm|tell)\b.{0,24}\b(?:your\s+|the\s+)?(?:aadhaar|aadhar|pan|card number|debit card|credit card|date of birth|dob|account number|ifsc|net ?banking|internet banking|mother'?s maiden name)\b/i,
  },
  {
    id: 'callback',
    title: 'Callback request',
    detail: 'The message asks you to call a number. Verify it independently.',
    weight: 8,
    re: /\b(call (?:this|us at|me at|on)|contact (?:us|me) (?:at|on)|call back|call on this number|helpline number given below)\b/i,
  },
];

const CREDENTIAL_PATTERNS = [
  /(?:share|send|tell|provide|forward|read out|enter|type)\s+(?:me\s+)?(?:the\s+|your\s+|this\s+)?(?:otp|one[- ]time password|verification code|pin|cvv|password)\b/gi,
  /\b(?:otp|one[- ]time password|verification code|pin|cvv|password)\b\s+(?:to|with|at)\s+(?:me|us|this number|this account)\b/i,
  /\b(?:otp|pin|cvv|password)\b.{0,24}\b(?:batao|bataye|bhejo|share karo|de do)\b/i,
  /(?:enter|share|send|provide|confirm|forward|tell|type)\b.{0,40}\b(?:otp|one[- ]time password|verification code|pin|cvv)\b/i,
];

const HEADLINES = {
  digital_arrest: 'Likely digital-arrest scam',
  credentials: 'Likely OTP or credential theft',
  payment: 'Suspicious payment request',
  remote_access: 'Remote-access trap',
  lottery: 'Prize or lottery lure',
  job_investment: 'Job or investment lure',
  investment: 'Investment or trading lure',
  kyc_bank: 'Likely KYC or bank scam',
  courier_parcel: 'Likely courier or parcel scam',
  family_emergency: 'Possible family-emergency scam',
  secrecy: 'Pressure to keep it secret',
  utility_threat: 'Power-disconnection scam',
  refund_scheme: 'Fake refund or scheme message',
  sim_threat: 'SIM-deactivation scam',
  bank_alert: 'Fake bank-alert message',
  blackmail: 'Blackmail or sextortion threat',
  suspicious_link: 'Dangerous link in this message',
  shortener: 'Hidden link destination',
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

const SCRIPTS = {
  digital_arrest: [
    { title: 'Keep you on the line', line: 'Do not disconnect. This is a confidential CBI investigation — tell no one.' },
    { title: 'Move your money', line: 'Transfer the funds to this RBI verification account. It will be returned after the audit.' },
    { title: 'Demand a second payment', line: 'The audit found more violations. Pay the penalty now or a warrant will be issued.' },
  ],
  family_emergency: [
    { title: 'Raise the stakes', line: 'I am in hospital. Please send more — I will explain everything later.' },
    { title: 'Block verification', line: 'Do not call my old number, it is switched off. And do not tell Dad.' },
    { title: 'Keep asking', line: 'Every time you pay, a new emergency appears.' },
  ],
  kyc_bank: [
    { title: 'Send a look-alike link', line: 'Update your KYC here before your account is blocked today.' },
    { title: 'Ask for the card and OTP', line: 'Enter your card number, CVV, and the OTP you just received.' },
    { title: 'Empty the account', line: 'The verification is really a payment. The OTP authorises it and the money leaves.' },
  ],
  courier_parcel: [
    { title: 'Invent a seizure', line: 'Your parcel contains illegal items. A case has been filed against you.' },
    { title: 'Charge a small fee', line: 'Pay just ₹25 for clearance and the parcel will be released.' },
    { title: 'Escalate the demand', line: 'The customs officer now wants your ID, bank details, and a bigger deposit.' },
  ],
  utility_threat: [
    { title: 'Threaten disconnection', line: 'Your power will be cut tonight unless the bill is paid now.' },
    { title: 'Send a payment link', line: 'Pay through this link and send me the screenshot.' },
    { title: 'Take the card details', line: 'The bill-payment page asks for your card number and OTP.' },
  ],
  refund_scheme: [
    { title: 'Announce a refund', line: 'Your tax refund of ₹15,000 is approved. Claim it today.' },
    { title: 'Send a fake form', line: 'Enter your bank account, IFSC, and card details to receive the refund.' },
    { title: 'Take the OTP', line: 'The refund is a collect request. The OTP approves a debit, not a credit.' },
  ],
  job_investment: [
    { title: 'Pay a small commission', line: 'Complete these tasks and we will credit ₹3,000 today.' },
    { title: 'Ask for a deposit', line: 'Invest ₹5,000 to unlock a bigger task and guaranteed returns.' },
    { title: 'Close the group', line: 'The Telegram group disappears once the deposits stop.' },
  ],
  blackmail: [
    { title: 'Demand payment', line: 'Pay ₹20,000 or your private video goes to your contacts.' },
    { title: 'Escalate the threat', line: 'The amount doubles. They send a screenshot as proof.' },
    { title: 'Keep the cycle going', line: 'Paying proves you will pay. They come back for more.' },
  ],
  payment: [
    { title: 'Send a collect request', line: 'Approve this request to receive your refund.' },
    { title: 'Turn the refund into a debit', line: 'The request you approve takes money out, not in.' },
    { title: 'Disappear with the transfer', line: 'The account is a mule. The money is gone in seconds.' },
  ],
  credentials: [
    { title: 'Create urgency', line: 'Act now or your account will be blocked.' },
    { title: 'Ask for the code', line: 'Read out the OTP you just received — it is only for verification.' },
    { title: 'Use it against you', line: 'The code authorises a transfer or login. It is never a refund.' },
  ],
  default: [
    { title: 'Create urgency', line: 'You must act now or lose access, money, or the offer.' },
    { title: 'Move you to a private channel', line: 'Continue on WhatsApp or Telegram, not through the official app.' },
    { title: 'Ask for money or a code', line: 'Pay a fee or share the OTP. Both are the trap.' },
  ],
};

function scriptFor(result) {
  if (result.level === 'SAFE') return [];
  const ids = new Set(result.signals.map((signal) => signal.id));
  const has = (...keys) => keys.some((key) => ids.has(key));

  if (has('digital_arrest')) return SCRIPTS.digital_arrest;
  if (has('family_emergency')) return SCRIPTS.family_emergency;
  if (has('kyc_bank', 'bank_alert')) return SCRIPTS.kyc_bank;
  if (has('courier_parcel')) return SCRIPTS.courier_parcel;
  if (has('utility_threat')) return SCRIPTS.utility_threat;
  if (has('refund_scheme')) return SCRIPTS.refund_scheme;
  if (has('job_investment', 'investment', 'loan_offer')) return SCRIPTS.job_investment;
  if (has('blackmail')) return SCRIPTS.blackmail;
  if (has('payment')) return SCRIPTS.payment;
  if (has('credentials', 'personal_info')) return SCRIPTS.credentials;
  return SCRIPTS.default;
}

/* ------------------------------------------------------------------ */
/* Link inspection                                                     */
/* ------------------------------------------------------------------ */

const URL_WITH_SCHEME = /\b(?:https?:\/\/|www\.)[^\s<>"']+/gi;
const BARE_DOMAIN = /\b(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+(?:com|in|net|org|co|xyz|top|site|online|shop|store|app|info|biz|live|link|club|icu|vip|pro|fun|life|world|today|support|help|service|center|digital|finance|bank|loan|win|bid|trade|click|work|rest|buzz|fit|cam|cfd|tk|ml|ga|cf|gq)\b/gi;

const THROWAWAY_TLDS = new Set([
  'xyz', 'top', 'tk', 'ml', 'ga', 'cf', 'gq', 'icu', 'click', 'work', 'rest',
  'buzz', 'fit', 'cam', 'cfd', 'loan', 'men', 'date', 'review', 'country',
  'stream', 'download', 'racing', 'win', 'bid', 'trade', 'party', 'gdn',
  'mom', 'lol', 'autos', 'skin', 'beauty', 'quest', 'sbs', 'cyou', 'vip',
]);

const SHORTENERS = new Set([
  'bit.ly', 'tinyurl.com', 't.co', 'rb.gy', 'is.gd', 'shorturl.at',
  'cutt.ly', 'rebrand.ly', 'ow.ly', 'buff.ly', 's.id', 'tiny.cc',
  'bit.do', 'soo.gd', 'shorte.st', 'adf.ly', 'goo.gl',
]);

const BRAND_TOKENS = [
  'sbi', 'hdfc', 'icici', 'axis', 'kotak', 'paytm', 'phonepe', 'googlepay',
  'amazon', 'flipkart', 'indiapost', 'uidai', 'aadhaar', 'irctc', 'epfo',
  'incometax', 'rbi', 'npci', 'netflix', 'microsoft', 'apple', 'whatsapp',
  'facebook', 'instagram', 'dmart', 'myntra', 'swiggy', 'zomato',
];

const OFFICIAL_HOSTS = [
  'sbi.co.in', 'onlinesbi.sbi', 'hdfcbank.com', 'icicibank.com',
  'axisbank.com', 'kotak.com', 'yesbank.in', 'indusind.com',
  'bankofbaroda.in', 'pnb.co.in', 'canarabank.com', 'unionbankofindia.co.in',
  'idfcfirstbank.com', 'federalbank.co.in', 'rblbank.com', 'aubank.in',
  'paytm.com', 'phonepe.com', 'googlepay.com', 'npci.org.in', 'bhimupi.org.in',
  'amazon.in', 'amazon.com', 'flipkart.com', 'myntra.com', 'swiggy.in',
  'zomato.com', 'dmart.in', 'jiomart.com', 'indiapost.gov.in',
  'bluedart.com', 'dtdc.in', 'delhivery.com', 'ekartlogistics.com',
  'uidai.gov.in', 'incometax.gov.in', 'epfindia.gov.in', 'rbi.org.in',
  'cybercrime.gov.in', 'irctc.co.in', 'indianrail.gov.in',
  'google.com', 'accounts.google.com', 'microsoft.com', 'apple.com',
  'whatsapp.com', 'facebook.com', 'instagram.com', 'netflix.com',
  'bescom.co.in', 'tnebnet.org', 'mahadiscom.in', 'torrentpower.com',
  'adanielectricity.com', 'tatapower.com', 'licindia.in',
];

function trimUrl(value) {
  return value.replace(/[.,;)\]}\'\"!?]+$/g, '');
}

function extractUrls(message) {
  const found = new Set();
  for (const match of message.matchAll(URL_WITH_SCHEME)) {
    found.add(trimUrl(match[0]));
  }
  for (const match of message.matchAll(BARE_DOMAIN)) {
    const index = match.index || 0;
    if (index > 0 && message[index - 1] === '@') continue;
    found.add(trimUrl(match[0]));
  }
  return [...found];
}

function hostOf(url) {
  let value = url.trim();
  value = value.includes('://') ? value.split('://')[1] : value;
  value = value.split('/')[0].split('?')[0].split('#')[0];
  if (value.includes('@')) value = value.split('@').pop();
  value = value.split(':')[0].trim().toLowerCase();
  if (!value || !value.includes('.')) return null;
  return value.replace(/^www\./, '');
}

function tldOf(host) {
  const parts = host.split('.');
  if (parts.length >= 2 && parts[parts.length - 1].length === 2 && parts[parts.length - 2].length <= 3) {
    return parts.slice(-2).join('.');
  }
  return parts[parts.length - 1] || '';
}

function isOfficial(host) {
  return OFFICIAL_HOSTS.some((official) => host === official || host.endsWith(`.${official}`)) ||
    host.endsWith('.gov.in') || host.endsWith('.nic.in') || host === 'gov.in' || host === 'nic.in';
}

function isShortener(host) {
  return [...SHORTENERS].some((short) => host === short || host.endsWith(`.${short}`));
}

function inspectLinks(message) {
  const urls = extractUrls(message);
  const unknown = new Set();
  const shortened = new Set();
  const suspicious = new Set();
  const reasons = new Set();

  for (const url of urls) {
    const host = hostOf(url);
    if (!host || isOfficial(host)) continue;

    unknown.add(host);
    if (isShortener(host)) {
      shortened.add(host);
      reasons.add('The link uses a shortener, so its real destination is hidden.');
      continue;
    }

    const flags = [];
    const tld = tldOf(host);
    if (THROWAWAY_TLDS.has(tld)) {
      flags.push(`The domain ends in .${tld}, which is cheap to create and common in phishing.`);
    }
    if ((host.match(/-/g) || []).length >= 2) {
      flags.push('The domain stacks extra words and hyphens to look official.');
    }
    if (/^http:\/\//i.test(url)) {
      flags.push('The link is not encrypted with HTTPS.');
    }
    if (/^\d{1,3}(?:\.\d{1,3}){3}$/.test(host)) {
      flags.push('The link points to a raw IP address instead of a real domain.');
    }
    if (host.includes('xn--')) {
      flags.push('The domain uses encoded characters that can imitate a familiar name.');
    }
    if (url.split(host)[0].includes('@')) {
      flags.push('The link hides its real destination before an @ sign.');
    }
    const compact = host.replace(/-/g, '').replace(/\./g, '');
    const brand = BRAND_TOKENS.find((token) => compact.includes(token));
    if (brand && !isOfficial(host)) {
      flags.push(`The domain borrows the name "${brand}" but is not its official website.`);
    }
    if (/\b(?:kyc|otp|verify|login|update|secure|account|refund|claim)\b/i.test(url)) {
      flags.push('The link asks you to verify account details on a page that is not the official app.');
    }

    if (flags.length) {
      suspicious.add(host);
      flags.forEach((flag) => reasons.add(flag));
    } else {
      reasons.add('The link is not a recognised official domain. Check the address before you tap.');
    }
  }

  return {
    unknown: [...unknown],
    shortened: [...shortened],
    suspicious: [...suspicious],
    reasons: [...reasons],
    hasLinks: unknown.size > 0 || shortened.size > 0 || suspicious.size > 0,
  };
}

function normalize(raw) {
  let value = String(raw || '')
    .replace(/[\u200B-\u200D\uFEFF]/g, '');
  value = value.replace(/hxxps/gi, 'https').replace(/hxxp/gi, 'http');
  value = value
    .replace(/\[\.\]/g, '.')
    .replace(/\(\.\)/g, '.')
    .replace(/\[dot\]/gi, '.')
    .replace(/\(dot\)/gi, '.')
    .replace(/\s+dot\s+/gi, '.');
  return value.replace(/\s+/g, ' ').trim();
}

/** Returns true when a credential request verb is not negated. */
function hasCredentialRequest(text) {
  for (const index of [0, 3]) {
    const pattern = CREDENTIAL_PATTERNS[index];
    const global = new RegExp(pattern.source, pattern.flags.includes('g') ? pattern.flags : `${pattern.flags}g`);
    let match;
    while ((match = global.exec(text)) !== null) {
      const before = text.slice(Math.max(0, match.index - 18), match.index).toLowerCase();
      if (/\b(?:not|never|don'?t|do not)\s+$/.test(before)) continue;
      return true;
    }
  }
  return CREDENTIAL_PATTERNS.slice(1, 3).some((pattern) => pattern.test(text));
}

function analyze(raw) {
  const normalized = normalize(raw);
  const text = normalized.toLowerCase();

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

  const links = inspectLinks(normalized);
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
  if (links.shortened.length) {
    signals.push({
      id: 'shortener',
      title: 'Hidden link destination',
      detail: `The link uses ${links.shortened.join(', ')}. A shortener hides the real website until you tap it.`,
      weight: 20,
    });
  }
  if (links.suspicious.length) {
    signals.push({
      id: 'suspicious_link',
      title: 'Look-alike or unsafe link',
      detail: `${links.suspicious.join(', ')} — ${links.reasons[0] || ''}`,
      weight: 20,
    });
  }
  if (links.hasLinks) {
    signals.push({
      id: 'link',
      title: 'Link in the message',
      detail: `The message points to ${links.unknown.slice(0, 3).join(', ')}. Verify the domain before tapping.`,
      weight: 20,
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
  if (ids.has('link') || ids.has('suspicious_link') || ids.has('shortener')) {
    actions.push('Do not tap the link. Open the official app or website yourself.');
  }
  if (ids.has('remote_access')) actions.push('Do not install remote-access apps or share your screen.');
  if (ids.has('digital_arrest') || ids.has('impersonation') || ids.has('sim_threat')) {
    actions.push("Hang up and verify using the organisation's official number.");
  }
  if (ids.has('kyc_bank') || ids.has('bank_alert')) {
    actions.push("Do not use the link. Open your bank's official app to check your account.");
  }
  if (ids.has('courier_parcel')) actions.push('Track the parcel only in the official courier app or website.');
  if (ids.has('family_emergency')) actions.push('Call your relative on their known number before sending anything.');
  if (ids.has('secrecy')) actions.push('Hang up. Real organisations never ask you to keep a call secret.');
  if (ids.has('blackmail')) actions.push('Do not pay. Save the evidence and report it at cybercrime.gov.in.');
  if (ids.has('job_investment') || ids.has('investment') || ids.has('loan_offer')) {
    actions.push('Do not pay a fee for a job, loan, or investment. Check the company independently.');
  }
  if (ids.has('utility_threat') || ids.has('refund_scheme')) {
    actions.push('Open the official utility, tax, or scheme website yourself — never through this link.');
  }

  if (level === 'HIGH') actions.push('Report now: call 1930 or file a complaint at cybercrime.gov.in.');
  else if (level === 'CAUTION') actions.push('Verify the sender through an official app or a number you find yourself.');
  else actions.push('If the request is unexpected, verify it through a known channel before acting.');

  return [...new Set(actions)].slice(0, 7);
}

/* ------------------------------------------------------------------ */
/* UI wiring                                                          */
/* ------------------------------------------------------------------ */

const textarea = document.getElementById('message');
const count = document.getElementById('char-count');
const clearButton = document.getElementById('clear');
const pasteButton = document.getElementById('paste');
const checkButton = document.getElementById('check');
const samplesBox = document.getElementById('samples');
const resultBox = document.getElementById('result');

let current = null;
let currentMessage = '';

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
  const script = scriptFor(result);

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

  const scriptHtml = script.length
    ? `
      <h3>THE SCAMMER'S NEXT MOVE</h3>
      <p class="fine">This is the script this scam usually follows. Stop before step one.</p>
      <ol class="script">
        ${script
          .map(
            (move, index) => `
          <li>
            <span class="script__num" aria-hidden="true">${index + 1}</span>
            <div>
              <p class="script__title">${escapeHtml(move.title)}</p>
              <p class="script__line">“${escapeHtml(move.line)}”</p>
            </div>
          </li>`,
          )
          .join('')}
      </ol>`
    : '';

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

      ${scriptHtml}

      <h3>WHAT WE SPOTTED</h3>
      ${signals}

      <h3>WHAT TO DO NOW</h3>
      <ol class="actions">${actions}</ol>

      <div class="result__buttons">
        ${result.level === 'HIGH' ? '<a class="btn btn--crimson" href="tel:1930">CALL 1930 NOW</a>' : ''}
        <button class="btn btn--ghost" id="read-aloud" type="button">READ ALOUD</button>
        <button class="btn btn--ghost" id="share-warning" type="button">SHARE WARNING</button>
        <button class="btn btn--ghost" id="report-pack" type="button">COMPLAINT SUMMARY</button>
      </div>

      <p class="fine">Checked in your browser · Guidance only, not legal advice.</p>
    </div>
  `;

  resultBox.hidden = false;
  document.getElementById('read-aloud')?.addEventListener('click', readAloud);
  document.getElementById('share-warning')?.addEventListener('click', shareWarning);
  document.getElementById('report-pack')?.addEventListener('click', reportPack);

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

async function reportPack() {
  if (!current) return;
  const stamp = new Date().toLocaleString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  });
  const flags = current.signals.length
    ? current.signals.map((signal) => `• ${signal.title}`).join('\n')
    : '• No common scam patterns found';
  const text = [
    'Quad AI Shield — scam evidence pack',
    `Checked: ${stamp}`,
    `Risk: ${LEVELS[current.level].label} (${current.score}/100)`,
    `Verdict: ${current.headline}`,
    '',
    'Message:',
    currentMessage.slice(0, 1500),
    '',
    'Red flags:',
    flags,
    '',
    'Next step: call 1930 or report at cybercrime.gov.in.',
  ].join('\n');

  const button = document.getElementById('report-pack');
  try {
    if (navigator.share) {
      await navigator.share({ title: 'Quad AI Shield evidence pack', text });
      return;
    }
    await navigator.clipboard.writeText(text);
    if (button) {
      button.textContent = 'COPIED';
      setTimeout(() => {
        button.textContent = 'COMPLAINT SUMMARY';
      }, 1800);
    }
  } catch {
    /* User cancelled the share sheet; no action needed. */
  }
}

function runCheck() {
  const value = textarea.value.slice(0, MAX_INPUT).trim();
  if (!value) return;
  currentMessage = value;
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

pasteButton.addEventListener('click', async () => {
  try {
    const text = await navigator.clipboard.readText();
    if (text) {
      textarea.value = text.slice(0, MAX_INPUT);
      updateCount();
      textarea.focus();
    }
  } catch {
    textarea.focus();
  }
});

textarea.addEventListener('input', () => {
  if (textarea.value.length > MAX_INPUT) textarea.value = textarea.value.slice(0, MAX_INPUT);
  updateCount();
  resultBox.hidden = true;
  current = null;
  currentMessage = '';
});

textarea.addEventListener('keydown', (event) => {
  if ((event.ctrlKey || event.metaKey) && event.key === 'Enter') {
    event.preventDefault();
    runCheck();
  }
});

clearButton.addEventListener('click', () => {
  textarea.value = '';
  currentMessage = '';
  updateCount();
  textarea.focus();
  resultBox.hidden = true;
  current = null;
});

checkButton.addEventListener('click', runCheck);
updateCount();
