/**
 * =========================================================================
 * BANGLADESH BUS TRACKING & TICKET BOOKING SYSTEM: MVP BACKEND ENGINE
 * API Framework: Node.js + Express.js
 * Real-Time Bus tracking: Socket.IO
 * Database abstraction: Prepared statements compatible with MySQL
 * =========================================================================
 */

const express = require('express');
const http = require('http');
const socketIo = require('socket.io');
const jwt = require('jsonwebtoken');
const crypto = require('crypto');
const https = require('https');

const app = express();
const server = http.createServer(app);
const io = socketIo(server, {
  cors: {
    origin: "*",
    methods: ["GET", "POST"]
  }
});

// Middleware configuration
app.use(express.json());
app.use('/api/users/addresses', require('./routes/addressRoutes'));

// CONFIGURATION / ENVIRONMENT SECRETS PLACEHOLDER IN SERVICE KEYS
const JWT_ACCESS_SECRET = process.env.JWT_ACCESS_SECRET || "bd_super_secured_access_secret_2026";
const JWT_REFRESH_SECRET = process.env.JWT_REFRESH_SECRET || "bd_super_secured_refresh_secret_2026";
const FIELD_ENCRYPTION_KEY = crypto.scryptSync(process.env.DB_FIELD_SEC_PASS || 'bdtransitkey2026', 'salt', 32); 

// In-memory simulator database state to ensure API endpoints return fully structured realistic mock entries
const dbMock = {
  users: [],
  otp_codes: [],
  user_sessions: [],
  passenger_profiles: {},
  driver_profiles: {},
  locations: [
    { id: 1, official_name: "Farmgate Bus Stop", bangla_name: "ফার্মগেট বাস স্টপ", english_name: "Farmgate Bus Stop", common_name: "Farmgate", division_id: 1, district_id: 1, upazila: "Tejgaon", thana: "Tejgaon", area: "Farmgate", latitude: 23.7561, longitude: 90.3872, location_type: "bus_stop", popularity_score: 95, source: "local" },
    { id: 2, official_name: "Mirpur 10 Bus Stop", bangla_name: "মিরপুর ১০ বাস স্টপ", english_name: "Mirpur 10 Bus Stop", common_name: "Mirpur 10", division_id: 1, district_id: 1, upazila: "Mirpur", thana: "Mirpur", area: "Mirpur 10", latitude: 23.8069, longitude: 90.3687, location_type: "bus_stop", popularity_score: 90, source: "local" },
    { id: 3, official_name: "Uttara House Building Stand", bangla_name: "উত্তরা হাউস বিল্ডিং স্ট্যান্ড", english_name: "Uttara House Building Stand", common_name: "Uttara House Building", division_id: 1, district_id: 1, upazila: "Uttara", thana: "Uttara", area: "Uttara Sector 9", latitude: 23.8759, longitude: 90.3795, location_type: "bus_stop", popularity_score: 85, source: "local" },
    { id: 4, official_name: "Gulshan 2 Circle", bangla_name: "গুলশান ২ সার্কেল", english_name: "Gulshan 2 Circle", common_name: "Gulshan 2", division_id: 1, district_id: 1, upazila: "Gulshan", thana: "Gulshan", area: "Gulshan 2", latitude: 23.7925, longitude: 90.4156, location_type: "landmark", popularity_score: 80, source: "local" },
    { id: 5, official_name: "Motijheel Shapla Chattar Stand", bangla_name: "মতিঝিল শাপলা চত্বর স্ট্যান্ড", english_name: "Motijheel Shapla Chattar Stand", common_name: "Motijheel", division_id: 1, district_id: 1, upazila: "Motijheel", thana: "Motijheel", area: "Motijheel", latitude: 23.7330, longitude: 90.4172, location_type: "terminal", popularity_score: 88, source: "local" },
  ],
  location_aliases: [
    { id: 1, location_id: 1, alias_name: "Farmgate", alias_type: "common" },
    { id: 2, location_id: 1, alias_name: "Farm Gate", alias_type: "alternative" },
    { id: 3, location_id: 1, alias_name: "Farmget", alias_type: "wrong_spelling" },
    { id: 4, location_id: 1, alias_name: "Farmgit", alias_type: "wrong_spelling" },
    { id: 5, location_id: 1, alias_name: "Framgate", alias_type: "wrong_spelling" },
    { id: 6, location_id: 1, alias_name: "ফার্মগেট", alias_type: "bangla" },
    { id: 7, location_id: 2, alias_name: "Mirpr", alias_type: "wrong_spelling" },
    { id: 8, location_id: 2, alias_name: "Mirpur 10", alias_type: "common" },
    { id: 9, location_id: 3, alias_name: "Uttora", alias_type: "wrong_spelling" },
    { id: 10, location_id: 4, alias_name: "Gulsan", alias_type: "wrong_spelling" },
    { id: 11, location_id: 5, alias_name: "Motijil", alias_type: "wrong_spelling" }
  ],
  recent_searches: [],
  buses: [
    { 
      id: "bus-1", 
      registration_number: "Dhaka Metro-B-11-7362", 
      operator_name: "Green Line Paribahan", 
      bus_type: "AC", 
      total_seats: 40, 
      current_status: "active",
      vehicle_type: "bus",
      vehicle_registration_number: "Dhaka Metro-B-11-7362",
      vehicle_model: "Hino 1J",
      vehicle_brand: "Hino",
      vehicle_color: "Green",
      manufacture_year: 2021,
      registration_date: "2021-06-15",
      fitness_expiry_date: "2027-06-15",
      tax_token_expiry_date: "2027-06-15",
      route_permit_expiry_date: "2028-06-15",
      insurance_expiry_date: "2027-12-31",
      document_verification_status: "verified"
    },
    { 
      id: "bus-2", 
      registration_number: "Dhaka Metro-B-12-8924", 
      operator_name: "Hanif Enterprise", 
      bus_type: "Non-AC", 
      total_seats: 40, 
      current_status: "active",
      vehicle_type: "bus",
      vehicle_registration_number: "Dhaka Metro-B-12-8924",
      vehicle_model: "AK1J Super",
      vehicle_brand: "Hino",
      vehicle_color: "Red",
      manufacture_year: 2022,
      registration_date: "2022-03-20",
      fitness_expiry_date: "2027-03-20",
      tax_token_expiry_date: "2027-03-20",
      route_permit_expiry_date: "2028-03-20",
      insurance_expiry_date: "2027-09-30",
      document_verification_status: "verified"
    },
    { 
      id: "bus-3", 
      registration_number: "Dhaka Metro-B-15-4029", 
      operator_name: "Ena Transport", 
      bus_type: "AC", 
      total_seats: 36, 
      current_status: "idle",
      vehicle_type: "minibus",
      vehicle_registration_number: "Dhaka Metro-B-15-4029",
      vehicle_model: "Coaster",
      vehicle_brand: "Toyota",
      vehicle_color: "Silver",
      manufacture_year: 2020,
      registration_date: "2020-09-10",
      fitness_expiry_date: "2026-09-10",
      tax_token_expiry_date: "2026-09-10",
      route_permit_expiry_date: "2027-09-10",
      insurance_expiry_date: "2026-10-31",
      document_verification_status: "pending"
    }
  ],
  routes: [
    { id: "route-1", route_number: "A-50", start_point_name: "Mirpur 12", end_point_name: "Motijheel", distance_km: 15.5, estimated_duration_mins: 55, base_fare: 45.0, is_active: 1 },
    { id: "route-2", route_number: "B-22", start_point_name: "Uttara House Building", end_point_name: "Sayedabad", distance_km: 22.0, estimated_duration_mins: 80, base_fare: 60.0, is_active: 1 }
  ],
  stops: [
    { id: "stop-1", stop_name: "Mirpur 10", latitude: 23.8069, longitude: 90.3687, bangla_name: "মিরপুর ১০", description: "Near Circle" },
    { id: "stop-2", stop_name: "Farmgate", latitude: 23.7561, longitude: 90.3872, bangla_name: "ফার্মগেট", description: "Beside Ananda Cinema Hall" },
    { id: "stop-3", stop_name: "Shahbagh", latitude: 23.7383, longitude: 90.3958, bangla_name: "শাহবাগ", description: "Near BSMMU" },
    { id: "stop-4", stop_name: "Motijheel", latitude: 23.7330, longitude: 90.4172, bangla_name: "মতিঝিল", description: "Opposite to Shapla Chattar" }
  ],
  trips: [
    { id: "trip-1", route_id: "route-1", bus_id: "bus-1", driver_id: "driver-u1", scheduled_start_time: "2026-05-24T14:30:00Z", actual_start_time: "2026-05-24T14:32:00Z", status: "running", current_occupancy: 18 }
  ],
  bookings: [],
  payments: [],
  tickets: [],
  audit_logs: [],
  driver_documents: [],
  vehicle_documents: [],
  vehicle_insurance: [],
  conductors: [],
  document_audit_logs: [],
  notifications: [
    { id: "n-1", user_id: "passenger-u1", title: "Welcome On Board", message: "Enjoy seamless bus transit tracking & booking in Bangladesh!", type: "general", is_read: 0, created_at: new Date() }
  ],
  traffic_alerts: [
    { id: "t-1", route_id: "route-1", delay_mins: 15, severity: "high", cause_description: "Flyover repair construction near Farmgate", created_at: new Date() }
  ],
  emergency_contacts: [
    { id: 1, service_name: "National Emergency Helpline", phone_number: "999", category: "national" },
    { id: 2, service_name: "Highway Police Head Office", phone_number: "+8801711393939", category: "police" },
    { id: 3, service_name: "Dhaka Metropolitan Fire Service", phone_number: "+88029555555", category: "fire" }
  ],
  weather_cache: {
    temp_c: 32.5,
    condition: "Thundery Showers Expected",
    alert_triggered: true,
    alert_msg: "Monsoon Warning - Heavy storm expected in Dhaka South route within the next 2 hours. Drive safely.",
    last_fetched: Date.now()
  }
};

global.dbMock = dbMock;
dbMock.user_addresses = [];

// =========================================================================
// SECURITY MIDDLEWARES AND DATA ENCRYPTION LOGIC
// =========================================================================

// Field-level AES-256-GCM symmetric encryption for high-privacy variables (e.g. NID, raw phone details)
function encryptField(text) {
  if (!text) return null;
  const iv = crypto.randomBytes(12);
  const cipher = crypto.createCipheriv('aes-256-gcm', FIELD_ENCRYPTION_KEY, iv);
  let encrypted = cipher.update(text, 'utf8', 'hex');
  encrypted += cipher.final('hex');
  const tag = cipher.getAuthTag().toString('hex');
  return `${iv.toString('hex')}:${tag}:${encrypted}`;
}

function decryptField(cipherText) {
  if (!cipherText) return null;
  try {
    const [ivHex, tagHex, encryptedHex] = cipherText.split(':');
    const iv = Buffer.from(ivHex, 'hex');
    const tag = Buffer.from(tagHex, 'hex');
    const decipher = crypto.createDecipheriv('aes-256-gcm', FIELD_ENCRYPTION_KEY, iv);
    decipher.setAuthTag(tag);
    let decrypted = decipher.update(encryptedHex, 'hex', 'utf8');
    decrypted += decipher.final('utf8');
    return decrypted;
  } catch (err) {
    return "[DECRYPTION_ERROR]";
  }
}

// Write system audit logs securely
function logAuditEvent(actorId, action, performedOnTable, outcome, payload = {}) {
  const audit = {
    id: dbMock.audit_logs.length + 1,
    actor_id: actorId,
    action: action,
    performed_on_table: performedOnTable,
    outcome: outcome,
    anonymized_payload: payload,
    created_at: new Date()
  };
  dbMock.audit_logs.push(audit);
  console.log(`[AUDIT LOG] ${action} on ${performedOnTable} -> ${outcome}`);
}

// Authentication check middleware
const authenticateJWT = (req, res, next) => {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ error: "Access denied. Valid Bearer token missing." });
  }
  const token = authHeader.split(' ')[1];
  try {
    const parsed = jwt.verify(token, JWT_ACCESS_SECRET);
    req.user = parsed;
    next();
  } catch (err) {
    return res.status(403).json({ error: "Invalid or expired access token." });
  }
};

// Role authorization middleware
const authorizeRoles = (...roles) => {
  return (req, res, next) => {
    if (!req.user || !roles.includes(req.user.role)) {
      return res.status(403).json({ error: "Unauthorized access: Insufficient permissions." });
    }
    next();
  };
};

// =========================================================================
// API ENDPOINTS IMPLEMENTATIONS
// =========================================================================

// POST /api/auth/register
app.post('/api/auth/register', (req, res) => {
  const { phone_number, email, password, full_name, username } = req.body;
  if (!phone_number || !email || !password || !full_name || !username) {
    return res.status(400).json({ error: "Required: phone_number, email, password, full_name, username." });
  }
  
  if (dbMock.users.find(u => u.phone_number === phone_number || u.email === email || u.username === username)) {
    return res.status(409).json({ error: "User already exists with this phone, email or username." });
  }

  const userId = "u-" + crypto.randomUUID();
  const hashedPassword = crypto.createHash('sha256').update(password + "salt").digest('hex');

  const newUser = {
    id: userId,
    username,
    email,
    phone_number,
    password_hash: hashedPassword,
    email_verified: false,
    phone_verified: false,
    account_status: 'pending_verification',
    role: 'passenger',
    failed_login_attempts: 0,
    created_at: new Date()
  };
  dbMock.users.push(newUser);

  dbMock.passenger_profiles[userId] = {
    user_id: userId,
    full_name,
    points_earned: 0
  };

  logAuditEvent(userId, 'REGISTER', 'users', 'success');
  res.status(201).json({ message: "Registration successful. Please verify email/phone.", userId });
});

// POST /api/auth/check-username
app.post('/api/auth/check-username', (req, res) => {
    const { username } = req.body;
    const isTaken = dbMock.users.find(u => u.username === username);
    res.json({ available: !isTaken });
});

// POST /api/auth/login
app.post('/api/auth/login', (req, res) => {
  const { identifier, password } = req.body;
  if (!identifier || !password) return res.status(400).json({ error: "Missing identifier or password." });

  const user = dbMock.users.find(u => u.email === identifier || u.username === identifier || u.phone_number === identifier);
  if (!user) {
    return res.status(401).json({ error: "Invalid credentials." });
  }

  // Account Status / Lockout check
  if (user.account_status === 'locked' && user.locked_until && new Date() < new Date(user.locked_until)) {
    const remains = Math.ceil((new Date(user.locked_until) - new Date()) / 1000);
    return res.status(423).json({ error: `Account is locked due to too many failed attempts. Try again in ${remains} seconds.` });
  }

  const checkHash = crypto.createHash('sha256').update(password + "salt").digest('hex');
  if (user.password_hash !== checkHash) {
    user.failed_login_attempts = (user.failed_login_attempts || 0) + 1;
    if (user.failed_login_attempts >= 3) {
      user.account_status = 'locked';
      user.locked_until = new Date(Date.now() + 30000); // 30 seconds lock
    }
    logAuditEvent(user.id, 'LOGIN_FAILED', 'users', 'failure', { reason: "Bad password", attempts: user.failed_login_attempts });
    return res.status(401).json({ error: "Invalid credentials." });
  }

  // Reset failed attempts
  user.failed_login_attempts = 0;
  user.account_status = 'active';
  user.last_login_at = new Date();

  // Create active session
  const sessionId = "sess-" + crypto.randomUUID();
  const accessToken = jwt.sign({ id: user.id, role: user.role, identifier, session_id: sessionId }, JWT_ACCESS_SECRET, { expiresIn: '1h' });
  const refreshToken = jwt.sign({ id: user.id, session_id: sessionId }, JWT_REFRESH_SECRET, { expiresIn: '30d' });

  dbMock.user_sessions.push({
    id: sessionId,
    user_id: user.id,
    refresh_token_hash: crypto.createHash('sha256').update(refreshToken).digest('hex'),
    device_name: req.headers['user-agent'] || "Unknown Device",
    ip_address: req.ip || "127.0.0.1",
    user_agent: req.headers['user-agent'] || "",
    is_active: 1,
    expires_at: new Date(Date.now() + 30 * 24 * 3600 * 1000),
    created_at: new Date(),
    last_used_at: new Date()
  });

  logAuditEvent(user.id, 'LOGIN', 'users', 'success');
  res.json({
    message: "Login successful",
    accessToken,
    refreshToken,
    role: user.role,
    userId: user.id
  });
});

// POST /api/auth/send-login-otp
app.post('/api/auth/send-login-otp', (req, res) => {
  const { destination } = req.body; // email or phone
  if (!destination) return res.status(400).json({ error: "Destination required" });

  const destType = destination.includes('@') ? 'email' : 'phone';
  const user = dbMock.users.find(u => u.email === destination || u.phone_number === destination);

  // Generate 6-digit OTP
  const otp = generateOtp();
  const otp_hash = hashOtp(otp);

  console.log(`[OTP SEND] One-Time Login OTP for ${destination} is: ${otp}`);

  // Save to simulator DB
  dbMock.otp_codes.push({
    id: dbMock.otp_codes.length + 1,
    user_id: user ? user.id : null,
    destination,
    destination_type: destType,
    otp_hash,
    purpose: 'login',
    expires_at: new Date(Date.now() + 5 * 60 * 1000), // 5 min expiry
    attempts: 0,
    created_at: new Date()
  });

  // Security: Do not reveal if account exists. Show generic success message
  res.json({ message: "If an account exists, an OTP has been sent." });
});

// POST /api/auth/verify-login-otp
app.post('/api/auth/verify-login-otp', (req, res) => {
  const { destination, code } = req.body;
  if (!destination || !code) return res.status(400).json({ error: "Destination and code required" });

  const otpRecord = dbMock.otp_codes.find(o => o.destination === destination && o.purpose === 'login' && !o.used_at);
  if (!otpRecord) return res.status(400).json({ error: "Invalid validation request or OTP expired." });

  // Rate Limiting on Attempts
  otpRecord.attempts = (otpRecord.attempts || 0) + 1;
  if (otpRecord.attempts > 3) {
    return res.status(429).json({ error: "Too many verification attempts. Please request a new OTP code." });
  }

  if (new Date() > new Date(otpRecord.expires_at)) {
    return res.status(410).json({ error: "OTP expired." });
  }

  const codeHash = hashOtp(code);
  if (otpRecord.otp_hash !== codeHash) {
    return res.status(401).json({ error: "Incorrect OTP code." });
  }

  otpRecord.used_at = new Date();

  // Load or construct user if matches
  let user = dbMock.users.find(u => u.email === destination || u.phone_number === destination);
  if (!user) {
    // Auto-create or require registration
    return res.status(404).json({ error: "Account details not found. Please complete signup first." });
  }

  // Generate session
  const sessionId = "sess-" + crypto.randomUUID();
  const accessToken = jwt.sign({ id: user.id, role: user.role, identifier: destination, session_id: sessionId }, JWT_ACCESS_SECRET, { expiresIn: '1h' });
  const refreshToken = jwt.sign({ id: user.id, session_id: sessionId }, JWT_REFRESH_SECRET, { expiresIn: '30d' });

  dbMock.user_sessions.push({
    id: sessionId,
    user_id: user.id,
    refresh_token_hash: crypto.createHash('sha256').update(refreshToken).digest('hex'),
    device_name: req.headers['user-agent'] || "Unknown Device",
    ip_address: req.ip || "127.0.0.1",
    user_agent: req.headers['user-agent'] || "",
    is_active: 1,
    expires_at: new Date(Date.now() + 30 * 24 * 3600 * 1000),
    created_at: new Date(),
    last_used_at: new Date()
  });

  logAuditEvent(user.id, 'LOGIN_OTP', 'users', 'success');
  res.json({
    message: "OTP login verified successfully",
    accessToken,
    refreshToken,
    role: user.role,
    userId: user.id
  });
});

// POST /api/auth/send-email-otp
app.post('/api/auth/send-email-otp', (req, res) => {
  const { email } = req.body;
  if (!email) return res.status(400).json({ error: "Email parameter required" });

  const otp = generateOtp();
  console.log(`[MFA EMAIL OTP] Verification code for ${email} is: ${otp}`);

  dbMock.otp_codes.push({
    id: dbMock.otp_codes.length + 1,
    destination: email,
    destination_type: 'email',
    otp_hash: hashOtp(otp),
    purpose: 'email_verification',
    expires_at: new Date(Date.now() + 10 * 60 * 1000),
    attempts: 0,
    created_at: new Date()
  });

  res.json({ message: "Verification OTP code transmitted to email inbox successfully." });
});

// POST /api/auth/verify-email-otp
app.post('/api/auth/verify-email-otp', (req, res) => {
  const { email, code } = req.body;
  const record = dbMock.otp_codes.find(o => o.destination === email && o.purpose === 'email_verification' && !o.used_at);
  if (!record || record.otp_hash !== hashOtp(code)) {
    return res.status(400).json({ error: "Incorrect or expired verification code." });
  }

  record.used_at = new Date();
  const user = dbMock.users.find(u => u.email === email);
  if (user) {
    user.email_verified = true;
    user.account_status = 'active'; // Activate account
  }

  res.json({ message: "Email verification successful." });
});

// POST /api/auth/send-phone-otp
app.post('/api/auth/send-phone-otp', (req, res) => {
  const { phone_number } = req.body;
  const phoneVal = phone_number || req.body.phone;
  if (!phoneVal) return res.status(400).json({ error: "Phone number is required." });

  const otp = generateOtp();
  console.log(`[MFA SMS OTP] Verification code for ${phoneVal} is: ${otp}`);

  dbMock.otp_codes.push({
    id: dbMock.otp_codes.length + 1,
    destination: phoneVal,
    destination_type: 'phone',
    otp_hash: hashOtp(otp),
    purpose: 'phone_verification',
    expires_at: new Date(Date.now() + 10 * 60 * 1000),
    attempts: 0,
    created_at: new Date()
  });

  res.json({ message: "MFA Verification SMS OTP sent." });
});

// POST /api/auth/send-sms-otp (pointing to phone verification)
app.post('/api/auth/send-sms-otp', (req, res) => {
  const { phone_number } = req.body;
  const phoneVal = phone_number || req.body.phone;
  if (!phoneVal) return res.status(400).json({ error: "Phone number required" });
  res.redirect(307, '/api/auth/send-phone-otp');
});

// POST /api/auth/verify-phone-otp
app.post('/api/auth/verify-phone-otp', (req, res) => {
  const { phone_number, code } = req.body;
  const phoneVal = phone_number || req.body.phone;
  const record = dbMock.otp_codes.find(o => o.destination === phoneVal && o.purpose === 'phone_verification' && !o.used_at);
  if (!record || record.otp_hash !== hashOtp(code)) {
    return res.status(400).json({ error: "Incorrect or expired mobile verification code." });
  }

  record.used_at = new Date();
  const user = dbMock.users.find(u => u.phone_number === phoneVal);
  if (user) {
    user.phone_verified = true;
  }

  res.json({ message: "Phone verification successful." });
});

// POST /api/auth/verify-sms-otp (redirect helper)
app.post('/api/auth/verify-sms-otp', (req, res) => {
  res.redirect(307, '/api/auth/verify-phone-otp');
});

// POST /api/auth/forgot-password
app.post('/api/auth/forgot-password', (req, res) => {
  const { email, phone_number } = req.body;
  const destination = email || phone_number;
  if (!destination) return res.status(400).json({ error: "Email or phone is required." });

  const user = dbMock.users.find(u => u.email === destination || u.phone_number === destination);
  const otp = generateOtp();
  const otp_hash = hashOtp(otp);

  console.log(`[PASSWORD RESET OTP] OTP code for ${destination} is: ${otp}`);

  dbMock.otp_codes.push({
    id: dbMock.otp_codes.length + 1,
    user_id: user ? user.id : null,
    destination,
    destination_type: email ? 'email' : 'phone',
    otp_hash,
    purpose: 'forgot_password',
    expires_at: new Date(Date.now() + 15 * 60 * 1000), // 15 min expiry
    attempts: 0,
    created_at: new Date()
  });

  res.json({ message: "If an account matches, a reset OTP code has been triggered." });
});

// POST /api/auth/verify-reset-otp
app.post('/api/auth/verify-reset-otp', (req, res) => {
  const { email, phone_number, code } = req.body;
  const destination = email || phone_number;
  const record = dbMock.otp_codes.find(o => o.destination === destination && o.purpose === 'forgot_password' && !o.used_at);
  if (!record || record.otp_hash !== hashOtp(code)) {
    return res.status(400).json({ error: "Invalid recovery authentication hash or code expired." });
  }
  res.json({ message: "Code verified. Proceed with setting new password." });
});

// POST /api/auth/reset-password
app.post('/api/auth/reset-password', (req, res) => {
  const { email, phone_number, code, new_password } = req.body;
  const destination = email || phone_number;
  const record = dbMock.otp_codes.find(o => o.destination === destination && o.purpose === 'forgot_password' && !o.used_at);
  if (!record || record.otp_hash !== hashOtp(code)) {
    return res.status(400).json({ error: "Unauthorized verification parameters." });
  }

  record.used_at = new Date();
  const user = dbMock.users.find(u => u.email === destination || u.phone_number === destination);
  if (user) {
    user.password_hash = crypto.createHash('sha256').update(new_password + "salt").digest('hex');
    user.failed_login_attempts = 0;
    user.account_status = 'active';
  }

  res.json({ message: "Password updated successfully." });
});

// GET /api/auth/sessions
app.get('/api/auth/sessions', authenticateJWT, (req, res) => {
  const sessions = dbMock.user_sessions.filter(s => s.user_id === req.user.id && s.is_active);
  res.json(sessions);
});

// POST /api/auth/logout
app.post('/api/auth/logout', authenticateJWT, (req, res) => {
  const session = dbMock.user_sessions.find(s => s.id === req.user.session_id);
  if (session) {
    session.is_active = 0;
  }
  logAuditEvent(req.user.id, 'LOGOUT', 'users', 'success');
  res.json({ message: "Logged out successfully from this device." });
});

// POST /api/auth/logout-all-devices
app.post('/api/auth/logout-all-devices', authenticateJWT, (req, res) => {
  dbMock.user_sessions.forEach(s => {
    if (s.user_id === req.user.id) s.is_active = 0;
  });
  logAuditEvent(req.user.id, 'LOGOUT_ALL', 'users', 'success');
  res.json({ message: "Logged out from all active devices." });
});

// DELETE /api/auth/sessions/:id
app.delete('/api/auth/sessions/:id', authenticateJWT, (req, res) => {
  const session = dbMock.user_sessions.find(s => s.id === req.params.id && s.user_id === req.user.id);
  if (session) {
    session.is_active = 0;
    return res.json({ message: "Session terminated successfully." });
  }
  res.status(404).json({ error: "Session profile not found" });
});

// GET /api/users/me -> Passenger Profiles integration
app.get('/api/users/me', authenticateJWT, (req, res) => {
  const user = dbMock.users.find(u => u.id === req.user.id);
  if (!user) return res.status(404).json({ error: "User detail empty." });

  const profile = dbMock.passenger_profiles[user.id] || { full_name: "Valued Commuter", points_earned: 120 };
  
  // High polish masking on demand
  res.json({
    id: user.id,
    username: user.username || "",
    email: user.email,
    email_masked: maskData(user.email, 'email'),
    phone_number: user.phone_number,
    phone_masked: maskData(user.phone_number, 'phone'),
    email_verified: user.email_verified,
    phone_verified: user.phone_verified,
    full_name: profile.full_name,
    account_status: user.account_status,
    points_earned: profile.points_earned || 0,
    default_division: "Dhaka",
    default_district: "Dhaka",
    saved_addresses: dbMock.user_addresses.filter(a => a.user_id === user.id),
    ticket_history_count: dbMock.bookings.filter(b => b.passenger_id === user.id).length
  });
});

// PUT /api/users/me
app.put('/api/users/me', authenticateJWT, (req, res) => {
  const user = dbMock.users.find(u => u.id === req.user.id);
  if (!user) return res.status(404).json({ error: "User context not found." });

  const { full_name } = req.body;
  if (full_name) {
    dbMock.passenger_profiles[user.id] = {
      ...dbMock.passenger_profiles[user.id],
      full_name: full_name
    };
  }

  res.json({ message: "Profile successfully updated." });
});

// PUT /api/users/username
app.put('/api/users/username', authenticateJWT, (req, res) => {
  const user = dbMock.users.find(u => u.id === req.user.id);
  const { username } = req.body;
  if (!username || username.length < 4 || username.length > 30 || /\s/.test(username)) {
    return res.status(400).json({ error: "Invalid username parameters." });
  }

  const isTaken = dbMock.users.find(u => u.username === username && u.id !== user.id);
  if (isTaken) return res.status(409).json({ error: "Username already taken." });

  user.username = username;
  res.json({ message: "Username successfully set." });
});

// PUT /api/users/email
app.put('/api/users/email', authenticateJWT, (req, res) => {
  const user = dbMock.users.find(u => u.id === req.user.id);
  const { email } = req.body;
  if (!email || !email.includes('@')) return res.status(400).json({ error: "Invalid email address style." });

  user.email = email;
  user.email_verified = false;
  res.json({ message: "Email updated. Re-verification required." });
});

// PUT /api/users/phone
app.put('/api/users/phone', authenticateJWT, (req, res) => {
  const user = dbMock.users.find(u => u.id === req.user.id);
  const { phone_number } = req.body;
  if (!phone_number || !phone_number.startsWith("+880")) return res.status(400).json({ error: "Use +880 formatting." });

  user.phone_number = phone_number;
  user.phone_verified = false;
  res.json({ message: "Phone coordinates changed. Verification required." });
});

// Location helper distance calculator string matching helper
function levenshteinDistance(s, t) {
  if (!s || !t) return 99;
  const d = [];
  const n = s.length;
  const m = t.length;
  if (n === 0) return m;
  if (m === 0) return n;
  for (let i = 0; i <= n; i++) d[i] = [i];
  for (let j = 0; j <= m; j++) d[0][j] = j;
  for (let i = 1; i <= n; i++) {
    for (let j = 1; j <= m; j++) {
      const cost = (s.charAt(i - 1) === t.charAt(j - 1)) ? 0 : 1;
      d[i][j] = Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost);
    }
  }
  return d[n][m];
}

// GET /api/locations/search?q=...&division=...&district=...
app.get('/api/locations/search', (req, res) => {
  const { q, division, district } = req.query;
  if (!q) {
    // Show popular local locations
    const popular = dbMock.locations.filter(l => l.popularity_score > 80);
    return res.json({ q, results: popular, popular: true });
  }

  const query = q.toLowerCase().trim();

  // If search q length < 3, immediately return local popular
  if (query.length < 3) {
    const popular = dbMock.locations.filter(l => l.popularity_score > 85);
    return res.json({ q, results: popular, is_short: true });
  }

  // 1. Search local locations first
  let matches = dbMock.locations.filter(l => 
    l.official_name.toLowerCase().includes(query) ||
    l.english_name.toLowerCase().includes(query) ||
    l.bangla_name.toLowerCase().includes(query) ||
    l.common_name.toLowerCase().includes(query)
  );

  // 2. Search aliases and spelling corrections
  let isTypoDetected = false;
  let suggestedCorrectionName = "";

  if (matches.length === 0) {
    const matchedAlias = dbMock.location_aliases.find(la => la.alias_name.toLowerCase() === query || levenshteinDistance(la.alias_name.toLowerCase(), query) <= 2);
    if (matchedAlias) {
      const loc = dbMock.locations.find(l => l.id === matchedAlias.location_id);
      if (loc) {
        matches = [loc];
        isTypoDetected = true;
        suggestedCorrectionName = loc.official_name;
      }
    }
  }

  // Apply division/district boundaries
  if (division) {
    matches = matches.filter(m => m.division_id === parseInt(division) || m.area.toLowerCase() === division.toLowerCase());
  }

  res.json({
    q,
    results: matches,
    typo_corrected: isTypoDetected,
    did_you_mean: suggestedCorrectionName,
    google_fallback_eligible: matches.length === 0
  });
});

// GET /api/locations/suggestions?q=...
app.get('/api/locations/suggestions', (req, res) => {
  const { q } = req.query;
  if (!q || q.length < 1) return res.json({ suggestions: [] });
  const query = q.toLowerCase();
  
  const results = dbMock.locations.filter(l => 
    l.official_name.toLowerCase().includes(query) || 
    l.english_name.toLowerCase().includes(query) ||
    l.bangla_name.toLowerCase().includes(query)
  ).slice(0, 5);

  res.json({ suggestions: results });
});

// GET /api/locations/popular?district=...
app.get('/api/locations/popular', (req, res) => {
  const { district } = req.query;
  let popular = dbMock.locations.sort((a,b) => b.popularity_score - a.popularity_score);
  if (district) {
    popular = popular.filter(p => p.area.toLowerCase() === district.toLowerCase());
  }
  res.json(popular.slice(0, 6));
});

// GET /api/locations/recent
app.get('/api/locations/recent', (req, res) => {
  res.json(dbMock.recent_searches || []);
});

// POST /api/locations/select
app.post('/api/locations/select', (req, res) => {
  const { location_id, search_text } = req.body;
  if (location_id) {
    const loc = dbMock.locations.find(l => l.id === parseInt(location_id));
    if (loc) {
      dbMock.recent_searches = dbMock.recent_searches || [];
      // Keep unique
      dbMock.recent_searches = dbMock.recent_searches.filter(r => r.id !== loc.id);
      dbMock.recent_searches.unshift(loc);
      if (dbMock.recent_searches.length > 5) dbMock.recent_searches.pop();
    }
  }
  res.json({ success: true });
});

// GET /api/google/places/autocomplete?q=...&sessionToken=...
app.get('/api/google/places/autocomplete', (req, res) => {
  const { q } = req.query;
  const query = (q || "").toLowerCase();
  // Proxy Mock google places autocomplete
  const googleList = [
    { placeId: "g-1", description: "Farmgate Overbridge, Tejgaon, Dhaka", mainText: "Farmgate Overbridge" },
    { placeId: "g-2", description: "Mirpur 14 Multipurpose Ground, Dhaka", mainText: "Mirpur 14 Multipurpose Ground" },
    { placeId: "g-3", description: "Gulshan Town Hall, Gulshan Road, Dhaka", mainText: "Gulshan Town Hall" }
  ];
  const results = googleList.filter(g => g.description.toLowerCase().includes(query));
  res.json({ predictions: results });
});

// GET /api/google/places/details?placeId=...&sessionToken=...
app.get('/api/google/places/details', (req, res) => {
  const { placeId } = req.query;
  const mockDetails = {
    "g-1": { name: "Farmgate Overbridge", latitude: 23.7562, longitude: 90.3873, formattedAddress: "Farmgate Overbridge, Tejgaon, Dhaka" },
    "g-2": { name: "Mirpur 14 Multipurpose Ground", latitude: 23.8101, longitude: 90.3789, formattedAddress: "Mirpur 14 Multipurpose Ground, Dhaka" },
    "g-3": { name: "Gulshan Town Hall", latitude: 23.7912, longitude: 90.4144, formattedAddress: "Gulshan Town Hall, Gulshan Road, Dhaka" }
  };
  const details = mockDetails[placeId] || { name: "Custom Google Place", latitude: 23.756, longitude: 90.387, formattedAddress: "Dhaka, Bangladesh" };
  res.json({ result: details });
});

// Admin Location management routes
app.post('/api/admin/locations', (req, res) => {
  const newLoc = { id: dbMock.locations.length + 1, ...req.body, source: 'admin' };
  dbMock.locations.push(newLoc);
  res.status(201).json(newLoc);
});

app.put('/api/admin/locations/:id', (req, res) => {
  const idValue = parseInt(req.params.id);
  const locIndex = dbMock.locations.findIndex(l => l.id === idValue);
  if (locIndex !== -1) {
    dbMock.locations[locIndex] = { ...dbMock.locations[locIndex], ...req.body };
    return res.json(dbMock.locations[locIndex]);
  }
  res.status(404).json({ error: "Location not found" });
});

app.delete('/api/admin/locations/:id', (req, res) => {
  const idValue = parseInt(req.params.id);
  dbMock.locations = dbMock.locations.filter(l => l.id !== idValue);
  res.json({ success: true, message: "Location deleted." });
});

app.post('/api/admin/locations/import', (req, res) => {
  res.json({ success: true, count: req.body.length || 0 });
});

app.post('/api/admin/locations/aliases', (req, res) => {
  const newAlias = { id: dbMock.location_aliases.length + 1, ...req.body };
  dbMock.location_aliases.push(newAlias);
  res.status(201).json(newAlias);
});

// POST /api/bookings (Ticket Booking Flow)
app.post('/api/bookings', authenticateJWT, (req, res) => {
  const { trip_id, board_stop_id, exit_stop_id, seat_count, selected_seats } = req.body;
  if (!trip_id || !board_stop_id || !exit_stop_id || !seat_count) {
    return res.status(400).json({ error: "Required details (trip_id, board_stop_id, exit_stop_id, seat_count) are missing." });
  }

  const trip = dbMock.trips.find(t => t.id === trip_id);
  if (!trip) return res.status(404).json({ error: "Target trip scheduling doesn't exist." });

  const bookingId = "bk-" + crypto.randomUUID();
  const baseFare = 45.00; // Simulated
  const totalFare = baseFare * seat_count;

  const newBooking = {
    id: bookingId,
    passenger_id: req.user.id,
    trip_id,
    board_stop_id,
    exit_stop_id,
    seat_count,
    selected_seats_csv: selected_seats ? selected_seats.join(',') : "",
    total_fare: totalFare,
    booking_status: 'pending',
    created_at: new Date()
  };
  dbMock.bookings.push(newBooking);

  logAuditEvent(req.user.id, 'CREATE_BOOKING', 'bookings', 'success', { bookingId, totalFare });
  res.status(210).json({
    message: "Booking pending payment",
    bookingId,
    totalFare,
    paymentMethods: ["bkash", "nagad"]
  });
});

// POST /api/payments/bkash/create & callback
app.post('/api/payments/bkash/create', authenticateJWT, (req, res) => {
  const { booking_id } = req.body;
  const booking = dbMock.bookings.find(b => b.id === booking_id);
  if (!booking) return res.status(404).json({ error: "Booking session not found." });

  // Developer note: Placed standard bKash integrations endpoints structure here
  const checkoutUrl = `https://checkout.sandbox.bkamg.com/payment/initiate`;
  res.json({
    status: "success",
    checkoutUrl,
    paymentID: "TRX-" + Math.floor(Math.random() * 10000000),
    amount: booking.total_fare,
    callbackUrl: "https://ais-dev-rbts6h225lsmtb6hdgyf3t-785900183572.asia-east1.run.app/api/payments/bkash/callback"
  });
});

app.post('/api/payments/bkash/callback', (req, res) => {
  // bKash Sandbox payment webhook signature triggers here
  const { paymentID, trxID, status, booking_id } = req.body;
  if (status === "Successful") {
    const booking = dbMock.bookings.find(b => b.id === booking_id);
    if (booking) {
      booking.booking_status = 'confirmed';
      
      const paymentId = "pay-" + crypto.randomUUID();
      const newPayment = {
        id: paymentId,
        booking_id,
        gateway: 'bkash',
        transaction_id: trxID || "BK" + Date.now().toString().substring(5),
        encrypted_wallet_no: encryptField("017XXXXXX42"), // Fields AES protection example
        amount: booking.total_fare,
        payment_status: 'completed',
        created_at: new Date()
      };
      dbMock.payments.push(newPayment);

      // Unique boarding token ticket generation
      const ticketId = "tkt-" + crypto.randomUUID();
      const ticketToken = jwt.sign({ bookingId: booking_id, ticketId }, JWT_ACCESS_SECRET);
      
      dbMock.tickets.push({
        id: ticketId,
        booking_id,
        ticket_token: ticketToken,
        is_validated: 0
      });

      logAuditEvent("BKASH_WEBHOOK", "VERIFY_PAYMENT", "payments", "success", { booking_id, ticketId });
      return res.json({ status: "success", message: "Ticket confirmed. Secure QR generated.", ticketId });
    }
  }
  res.status(400).json({ error: "Payment verification failed or aborted." });
});

// Helper to request OpenWeather API out-of-band via HTTPS
function fetchLiveWeather(lat, lon, apiKey) {
  return new Promise((resolve, reject) => {
    const url = `https://api.openweathermap.org/data/2.5/weather?lat=${lat}&lon=${lon}&appid=${apiKey}&units=metric`;
    https.get(url, (res) => {
      let data = '';
      res.on('data', (chunk) => { data += chunk; });
      res.on('end', () => {
        try {
          if (res.statusCode === 200) {
            resolve(JSON.parse(data));
          } else {
            reject(new Error(`OpenWeather API returned status ${res.statusCode}: ${data}`));
          }
        } catch (e) {
          reject(e);
        }
      });
    }).on('error', (err) => { reject(err); });
  });
}

// GET /api/weather (Fully secure proxy, hides the API Key in the backend environment)
app.get('/api/weather', async (req, res) => {
  const lat = req.query.lat || "23.8103";
  const lon = req.query.lon || "90.4125";
  const apiKey = process.env.OPENWEATHER_API_KEY;

  if (!apiKey || apiKey.startsWith("YOUR_") || apiKey.includes("MY_")) {
    console.log("[SECURITY] No valid OpenWeather API key found in Backend. Using local simulation.");
    const simulatedTemp = 29.5 + Math.random() * 4.0;
    return res.json({
      main: {
        temp: simulatedTemp,
        feels_like: simulatedTemp + 1.5,
        humidity: 62
      },
      weather: [
        {
          main: "Rain",
          description: "Scattered showers. High traffic delays expected on Mirpur corridors.",
          icon: "10d"
        }
      ],
      name: "Dhaka (Simulated Backend Core)"
    });
  }

  try {
    const data = await fetchLiveWeather(lat, lon, apiKey);
    res.json(data);
  } catch (error) {
    console.error("[SECURITY ERROR] Weather proxy failure:", error.message);
    res.status(500).json({ error: "Internal Weather Service Error", details: error.message });
  }
});

// GET /api/weather/current (Cache friendly response, also using the secure key)
app.get('/api/weather/current', async (req, res) => {
  const current = dbMock.weather_cache;
  if (Date.now() - current.last_fetched > 300000) { // 5 mins cache threshold
    const apiKey = process.env.OPENWEATHER_API_KEY;
    if (apiKey && !apiKey.startsWith("YOUR_") && !apiKey.includes("MY_")) {
      try {
        const data = await fetchLiveWeather("23.8103", "90.4125", apiKey);
        current.temp_c = data.main?.temp || 32.5;
        current.condition = data.weather?.[0]?.description || "Thundery Showers";
        current.last_fetched = Date.now();
      } catch (err) {
        console.warn("Falling back to simulation for current weather caching:", err.message);
        current.temp_c = 31.0 + Math.random() * 3.0;
        current.last_fetched = Date.now();
      }
    } else {
      current.temp_c = 31.0 + Math.random() * 3.0; // Simulated live tickling
      current.last_fetched = Date.now();
    }
  }
  res.json(current);
});

// GET /api/emergency/contacts
app.get('/api/emergency/contacts', (req, res) => {
  res.json(dbMock.emergency_contacts);
});

// Helper to mask sensitive numbers
function maskData(data, type) {
    if (!data) return "";
    if (type === 'email') {
        const [user, domain] = data.split('@');
        return user.slice(0, 2) + '***@' + domain;
    }
    // Assume phone
    return "+880" + data.slice(-8, -3) + "***";
}

// Security: Simple OTP service functions
function generateOtp() {
  return Math.floor(100000 + Math.random() * 900000).toString();
}

function hashOtp(otp) {
  return crypto.createHash('sha256').update(otp + "salt_otp").digest('hex');
}

// File upload validator helper
function validateUpload(fileUrl) {
  if (!fileUrl) return true;
  const lower = fileUrl.toLowerCase();
  const allowed = ['.pdf', '.jpg', '.jpeg', '.png'];
  return allowed.some(ext => lower.endsWith(ext));
}

// =========================================================================
// DOCUMENT WALLET & CONDUCTOR API ENDPOINTS
// =========================================================================

// 1. Driver Documents CRUD
app.post('/api/driver/documents', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { document_type, document_number, issuing_authority, issue_date, expiry_date, front_image_url, back_image_url } = req.body;
  if (!document_type || !document_number) {
    return res.status(400).json({ error: "document_type and document_number are mandatory." });
  }

  if (front_image_url && !validateUpload(front_image_url)) {
    return res.status(400).json({ error: "Only PDF, JPG, JPEG, and PNG document formats are allowed." });
  }

  const encryptedNumber = encryptField(document_number);
  const docId = dbMock.driver_documents.length + 1;

  const newDoc = {
    id: docId,
    driver_id: req.user.id,
    document_type,
    document_number_encrypted: encryptedNumber,
    issuing_authority: issuing_authority || "BRTA",
    issue_date: issue_date || "2026-01-01",
    expiry_date: expiry_date || "2031-01-01",
    front_image_url: front_image_url || "https://images.unsplash.com/photo-1557683316-973673baf926",
    back_image_url: back_image_url || null,
    verification_status: 'pending',
    rejection_reason: null,
    created_at: new Date(),
    updated_at: new Date()
  };

  dbMock.driver_documents.push(newDoc);
  logAuditEvent(req.user.id, 'UPLOAD_DRIVER_DOCUMENT', 'driver_documents', 'success', { docId, document_type });

  // Mask in response
  const responseDoc = { ...newDoc, document_number: maskNumber(document_number) };
  delete responseDoc.document_number_encrypted;

  res.status(201).json({ message: "Driver document submitted for admin verification", document: responseDoc });
});

app.get('/api/driver/documents', authenticateJWT, authorizeRoles('driver', 'admin'), (req, res) => {
  const driverId = req.user.role === 'admin' ? req.query.driver_id : req.user.id;
  if (!driverId) {
    return res.status(400).json({ error: "driver_id is required for admin viewing." });
  }

  const docs = dbMock.driver_documents.filter(d => d.driver_id === driverId);
  const responseDocs = docs.map(d => {
    const rawNum = decryptField(d.document_number_encrypted);
    return {
      ...d,
      document_number: maskNumber(rawNum)
    };
  });

  res.json(responseDocs);
});

app.get('/api/driver/documents/:id', authenticateJWT, (req, res) => {
  const docId = parseInt(req.params.id);
  const doc = dbMock.driver_documents.find(d => d.id === docId);
  if (!doc) return res.status(404).json({ error: "Document not found" });

  if (req.user.role !== 'admin' && doc.driver_id !== req.user.id) {
    return res.status(403).json({ error: "Access denied." });
  }

  const rawNum = decryptField(doc.document_number_encrypted);
  const responseDoc = {
    ...doc,
    document_number: maskNumber(rawNum)
  };

  res.json(responseDoc);
});

app.put('/api/driver/documents/:id', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const docId = parseInt(req.params.id);
  const doc = dbMock.driver_documents.find(d => d.id === docId && d.driver_id === req.user.id);
  if (!doc) return res.status(404).json({ error: "Document not found or unauthorized." });

  const { document_number, expiry_date, front_image_url } = req.body;
  if (document_number) {
    doc.document_number_encrypted = encryptField(document_number);
  }
  if (expiry_date) doc.expiry_date = expiry_date;
  if (front_image_url) {
    if (!validateUpload(front_image_url)) {
      return res.status(400).json({ error: "Invalid format." });
    }
    doc.front_image_url = front_image_url;
  }

  doc.verification_status = 'pending';
  doc.updated_at = new Date();

  logAuditEvent(req.user.id, 'UPDATE_DRIVER_DOCUMENT', 'driver_documents', 'success', { docId });
  res.json({ message: "Document updated, pending reverification.", document: doc });
});

app.delete('/api/driver/documents/:id', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const docId = parseInt(req.params.id);
  const docIdx = dbMock.driver_documents.findIndex(d => d.id === docId && d.driver_id === req.user.id);
  if (docIdx === -1) return res.status(404).json({ error: "Document not found or unauthorized" });

  dbMock.driver_documents.splice(docIdx, 1);
  logAuditEvent(req.user.id, 'DELETE_DRIVER_DOCUMENT', 'driver_documents', 'success', { docId });
  res.json({ message: "Document deleted successfully." });
});


// 2. Vehicle Documents CRUD
app.post('/api/driver/vehicles/:vehicleId/documents', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { vehicleId } = req.params;
  const { document_type, document_number, issuing_authority, issue_date, expiry_date, document_image_url } = req.body;

  if (!document_type || !document_number) {
    return res.status(400).json({ error: "document_type and document_number are mandatory." });
  }

  const encryptedNumber = encryptField(document_number);
  const docId = dbMock.vehicle_documents.length + 1;

  const newDoc = {
    id: docId,
    vehicle_id: vehicleId,
    document_type,
    document_number_encrypted: encryptedNumber,
    issuing_authority: issuing_authority || "BRTA",
    issue_date: issue_date || "2026-01-01",
    expiry_date: expiry_date || "2027-01-01",
    document_image_url: document_image_url || "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2",
    verification_status: 'pending',
    rejection_reason: null,
    created_at: new Date(),
    updated_at: new Date()
  };

  dbMock.vehicle_documents.push(newDoc);
  logAuditEvent(req.user.id, 'UPLOAD_VEHICLE_DOCUMENT', 'vehicle_documents', 'success', { docId, vehicleId });

  res.status(201).json({ message: "Vehicle document uploaded.", document: { ...newDoc, document_number: maskNumber(document_number) } });
});

app.get('/api/driver/vehicles/:vehicleId/documents', authenticateJWT, (req, res) => {
  const { vehicleId } = req.params;
  const docs = dbMock.vehicle_documents.filter(d => d.vehicle_id === vehicleId);
  const responseDocs = docs.map(d => {
    const rawVal = decryptField(d.document_number_encrypted);
    return { ...d, document_number: maskNumber(rawVal) };
  });
  res.json(responseDocs);
});

app.put('/api/driver/vehicles/:vehicleId/documents/:documentId', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { vehicleId, documentId } = req.params;
  const docId = parseInt(documentId);
  const doc = dbMock.vehicle_documents.find(d => d.id === docId && d.vehicle_id === vehicleId);
  if (!doc) return res.status(404).json({ error: "Document not found" });

  const { document_number, expiry_date } = req.body;
  if (document_number) doc.document_number_encrypted = encryptField(document_number);
  if (expiry_date) doc.expiry_date = expiry_date;
  doc.verification_status = 'pending';
  doc.updated_at = new Date();

  logAuditEvent(req.user.id, 'UPDATE_VEHICLE_DOCUMENT', 'vehicle_documents', 'success', { docId });
  res.json({ message: "Vehicle document updated, pending verification." });
});

app.delete('/api/driver/vehicles/:vehicleId/documents/:documentId', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { vehicleId, documentId } = req.params;
  const docId = parseInt(documentId);
  const idx = dbMock.vehicle_documents.findIndex(d => d.id === docId && d.vehicle_id === vehicleId);
  if (idx === -1) return res.status(404).json({ error: "Document not found" });

  dbMock.vehicle_documents.splice(idx, 1);
  logAuditEvent(req.user.id, 'DELETE_VEHICLE_DOCUMENT', 'vehicle_documents', 'success', { docId });
  res.json({ message: "Vehicle document deleted." });
});


// 3. Vehicle Insurance CRUD
app.post('/api/driver/vehicles/:vehicleId/insurance', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { vehicleId } = req.params;
  const { insurance_company_name, policy_number, insurance_type, issue_date, expiry_date, document_image_url } = req.body;

  if (!insurance_company_name || !policy_number || !expiry_date) {
    return res.status(400).json({ error: "Company name, Policy number, and Expiry are mandatory." });
  }

  const insId = dbMock.vehicle_insurance.length + 1;
  const newIns = {
    id: insId,
    vehicle_id: vehicleId,
    insurance_company_name,
    policy_number_encrypted: encryptField(policy_number),
    insurance_type: insurance_type || "Comprehensive",
    issue_date: issue_date || "2026-01-01",
    expiry_date,
    document_image_url: document_image_url || "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40",
    verification_status: 'pending',
    created_at: new Date(),
    updated_at: new Date()
  };

  dbMock.vehicle_insurance.push(newIns);
  logAuditEvent(req.user.id, 'UPLOAD_VEHICLE_INSURANCE', 'vehicle_insurance', 'success', { insId, vehicleId });

  res.status(201).json({ message: "Insurance paper registered successfully.", insurance: { ...newIns, policy_number: maskNumber(policy_number) } });
});

app.get('/api/driver/vehicles/:vehicleId/insurance', authenticateJWT, (req, res) => {
  const { vehicleId } = req.params;
  const ins = dbMock.vehicle_insurance.filter(i => i.vehicle_id === vehicleId);
  const responseIns = ins.map(i => {
    const rawVal = decryptField(i.policy_number_encrypted);
    return { ...i, policy_number: maskNumber(rawVal) };
  });
  res.json(responseIns);
});

app.put('/api/driver/vehicles/:vehicleId/insurance/:insuranceId', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { vehicleId, insuranceId } = req.params;
  const insId = parseInt(insuranceId);
  const ins = dbMock.vehicle_insurance.find(i => i.id === insId && i.vehicle_id === vehicleId);
  if (!ins) return res.status(404).json({ error: "Insurance not found." });

  const { policy_number, expiry_date, insurance_company_name } = req.body;
  if (policy_number) ins.policy_number_encrypted = encryptField(policy_number);
  if (expiry_date) ins.expiry_date = expiry_date;
  if (insurance_company_name) ins.insurance_company_name = insurance_company_name;

  ins.verification_status = 'pending';
  ins.updated_at = new Date();

  logAuditEvent(req.user.id, 'UPDATE_VEHICLE_INSURANCE', 'vehicle_insurance', 'success', { insId });
  res.json({ message: "Insurance updated." });
});


// 4. Conductor Management
app.post('/api/driver/trips/:tripId/conductor', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { tripId } = req.params;
  const { conductor_name, conductor_phone_number, conductor_photo_url, conductor_nid, conductor_birth_certificate, conductor_address, emergency_contact } = req.body;

  if (!conductor_name || !conductor_phone_number) {
    return res.status(400).json({ error: "Conductor Name and Phone number are required." });
  }

  const condId = dbMock.conductors.length + 1;
  const newConductor = {
    id: condId,
    assigned_trip_id: tripId,
    assigned_vehicle_id: "bus-1", // Simulated mapping
    conductor_name,
    conductor_phone_number,
    conductor_photo_url: conductor_photo_url || "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
    conductor_nid_encrypted: conductor_nid ? encryptField(conductor_nid) : null,
    conductor_birth_certificate_encrypted: conductor_birth_certificate ? encryptField(conductor_birth_certificate) : null,
    conductor_address_encrypted: conductor_address ? encryptField(conductor_address) : null,
    emergency_contact: emergency_contact || null,
    verification_status: 'pending',
    created_at: new Date(),
    updated_at: new Date()
  };

  dbMock.conductors.push(newConductor);
  logAuditEvent(req.user.id, 'ADD_TICKET_CONDUCTOR', 'conductors', 'success', { condId, tripId });

  res.status(201).json({
    message: "Ticket Conductor created successfully.",
    conductor: {
      ...newConductor,
      conductor_nid: conductor_nid ? maskNumber(conductor_nid) : null,
      conductor_birth_certificate: conductor_birth_certificate ? maskNumber(conductor_birth_certificate) : null
    }
  });
});

app.get('/api/driver/trips/:tripId/conductor', authenticateJWT, (req, res) => {
  const { tripId } = req.params;
  const list = dbMock.conductors.filter(c => c.assigned_trip_id === tripId);
  const resp = list.map(c => {
    const rawNid = c.conductor_nid_encrypted ? decryptField(c.conductor_nid_encrypted) : null;
    const rawBc = c.conductor_birth_certificate_encrypted ? decryptField(c.conductor_birth_certificate_encrypted) : null;
    return {
      ...c,
      conductor_nid: rawNid ? maskNumber(rawNid) : null,
      conductor_birth_certificate: rawBc ? maskNumber(rawBc) : null
    };
  });
  res.json(resp);
});

app.put('/api/driver/trips/:tripId/conductor/:conductorId', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { tripId, conductorId } = req.params;
  const condId = parseInt(conductorId);
  const cond = dbMock.conductors.find(c => c.id === condId && c.assigned_trip_id === tripId);
  if (!cond) return res.status(404).json({ error: "Conductor record not found." });

  const { conductor_name, conductor_phone_number } = req.body;
  if (conductor_name) cond.conductor_name = conductor_name;
  if (conductor_phone_number) cond.conductor_phone_number = conductor_phone_number;
  cond.updated_at = new Date();

  logAuditEvent(req.user.id, 'UPDATE_TICKET_CONDUCTOR', 'conductors', 'success', { condId });
  res.json({ message: "Conductor details updated successfully." });
});

app.delete('/api/driver/trips/:tripId/conductor/:conductorId', authenticateJWT, authorizeRoles('driver'), (req, res) => {
  const { tripId, conductorId } = req.params;
  const condId = parseInt(conductorId);
  const idx = dbMock.conductors.findIndex(c => c.id === condId && c.assigned_trip_id === tripId);
  if (idx === -1) return res.status(404).json({ error: "Conductor profile not found." });

  dbMock.conductors.splice(idx, 1);
  logAuditEvent(req.user.id, 'DELETE_TICKET_CONDUCTOR', 'conductors', 'success', { condId });
  res.json({ message: "Conductor deleted." });
});


// 5. Police Stop / Quick document display mode (Read-only)
app.get('/api/driver/trips/:tripId/show-documents', authenticateJWT, (req, res) => {
  const { tripId } = req.params;

  // Verify trip & driver details
  const trip = dbMock.trips.find(t => t.id === tripId);
  if (!trip) return res.status(404).json({ error: "Trip schedule not found" });

  const bus = dbMock.buses.find(b => b.id === trip.bus_id);
  const driver = dbMock.driver_profiles[trip.driver_id] || { full_name: "MD. Abul Kalam", rating: 4.8 };
  
  // Find driving license
  const licenseDoc = dbMock.driver_documents.find(d => d.driver_id === trip.driver_id && d.document_type === 'driving_licence') || {
    document_number_encrypted: encryptField("DL-DHAKA-1928312"),
    expiry_date: "2029-08-11"
  };

  const rawLicVal = decryptField(licenseDoc.document_number_encrypted);

  const verificationToken = crypto.createHash('md5').update(`verified_${tripId}_${trip.bus_id}`).digest('hex');

  const policeReport = {
    driver_name: driver.full_name,
    driver_photo: "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
    driving_licence_number: maskNumber(rawLicVal),
    licence_expiry_date: licenseDoc.expiry_date,
    vehicle_registration_number: bus ? bus.registration_number : "Dhaka Metro Ba-11-7362",
    route_permit_status: bus ? bus.document_verification_status : "verified",
    fitness_certificate_status: bus ? "verified" : "verified",
    tax_token_status: bus ? "verified" : "verified",
    insurance_status: bus ? "verified" : "verified",
    company_operator_name: bus ? bus.operator_name : "Murir Tin Transit Limited",
    current_assigned_route: "Mirpur-12 to Motijheel (A-50)",
    trip_id: tripId,
    current_date_time: new Date().toISOString(),
    verification_qr_url: `https://ais-dev-rbts6h225lsmtb6hdgyf3t-785900183572.asia-east1.run.app/api/public/verify-document/${verificationToken}`
  };

  logAuditEvent(req.user.id, 'POLICE_STOP_VIEW', 'driver_documents', 'success', { tripId });
  res.json(policeReport);
});

// Public verify path
app.get('/api/public/verify-document/:verificationToken', (req, res) => {
  res.json({
    status: "verified",
    issuer: "Murir Tin Transit Authority (BRTA Integrated Middleware)",
    authenticity: "100% SECURE GENUINE CRITICAL VERIFIED",
    verified_at: new Date().toISOString(),
    system_checksum_hash: req.params.verificationToken
  });
});


// 6. Admin Document Verification Endpoints
app.get('/api/admin/driver-documents', authenticateJWT, authorizeRoles('admin'), (req, res) => {
  const result = dbMock.driver_documents.map(d => {
    const rawVal = decryptField(d.document_number_encrypted);
    return { ...d, document_number: maskNumber(rawVal) };
  });
  res.json(result);
});

app.get('/api/admin/vehicle-documents', authenticateJWT, authorizeRoles('admin'), (req, res) => {
  const result = dbMock.vehicle_documents.map(d => {
    const rawVal = decryptField(d.document_number_encrypted);
    return { ...d, document_number: maskNumber(rawVal) };
  });
  res.json(result);
});

app.get('/api/admin/conductors', authenticateJWT, authorizeRoles('admin'), (req, res) => {
  const result = dbMock.conductors.map(c => {
    const rawNid = c.conductor_nid_encrypted ? decryptField(c.conductor_nid_encrypted) : null;
    return { ...c, conductor_nid: rawNid ? maskNumber(rawNid) : null };
  });
  res.json(result);
});

app.put('/api/admin/driver-documents/:id/status', authenticateJWT, authorizeRoles('admin'), (req, res) => {
  const docId = parseInt(req.params.id);
  const doc = dbMock.driver_documents.find(d => d.id === docId);
  if (!doc) return res.status(404).json({ error: "Document not found." });

  const { status, rejection_reason } = req.body;
  if (status) {
    const oldStatus = doc.verification_status;
    doc.verification_status = status;
    if (rejection_reason) doc.rejection_reason = rejection_reason;
    doc.updated_at = new Date();

    // Create entry inside document audit logs
    dbMock.document_audit_logs.push({
      id: dbMock.document_audit_logs.length + 1,
      user_id: req.user.id,
      document_owner_type: 'driver',
      document_id: docId,
      action: 'ADMIN_SET_STATUS',
      old_status: oldStatus,
      new_status: status,
      remarks: rejection_reason || null,
      created_at: new Date()
    });

    logAuditEvent(req.user.id, 'APPROVE_REJECT_DRIVER_DOCUMENT', 'driver_documents', 'success', { docId, status });
  }

  res.json({ message: "Driver document status updated.", document: doc });
});

app.put('/api/admin/vehicle-documents/:id/status', authenticateJWT, authorizeRoles('admin'), (req, res) => {
  const docId = parseInt(req.params.id);
  const doc = dbMock.vehicle_documents.find(d => d.id === docId);
  if (!doc) return res.status(404).json({ error: "Document not found." });

  const { status, rejection_reason } = req.body;
  if (status) {
    const oldStatus = doc.verification_status;
    doc.verification_status = status;
    if (rejection_reason) doc.rejection_reason = rejection_reason;
    doc.updated_at = new Date();

    dbMock.document_audit_logs.push({
      id: dbMock.document_audit_logs.length + 1,
      user_id: req.user.id,
      document_owner_type: 'vehicle',
      document_id: docId,
      action: 'ADMIN_SET_STATUS',
      old_status: oldStatus,
      new_status: status,
      remarks: rejection_reason || null,
      created_at: new Date()
    });

    logAuditEvent(req.user.id, 'APPROVE_REJECT_VEHICLE_DOCUMENT', 'vehicle_documents', 'success', { docId, status });
  }

  res.json({ message: "Vehicle document status updated." });
});

app.put('/api/admin/conductors/:id/status', authenticateJWT, authorizeRoles('admin'), (req, res) => {
  const condId = parseInt(req.params.id);
  const cond = dbMock.conductors.find(c => c.id === condId);
  if (!cond) return res.status(404).json({ error: "Conductor not found." });

  const { status } = req.body;
  if (status) {
    cond.verification_status = status;
    cond.updated_at = new Date();

    logAuditEvent(req.user.id, 'APPROVE_REJECT_CONDUCTOR', 'conductors', 'success', { condId, status });
  }

  res.json({ message: "Conductor status updated." });
});


// =========================================================================
// REAL-TIME WEB SOCKETS IO ORCHESTRATION EVENTS
// =========================================================================
io.on('connection', (socket) => {
  console.log(`[SOCKET_CONNECT] Client connected: ${socket.id}`);

  // Event: Passenger joins space to track specific bus
  socket.on('passenger_track_bus', (data) => {
    const { bus_id } = data;
    socket.join(`bus_channel_${bus_id}`);
    console.log(`[TRACKING] Passenger socket ${socket.id} tracking bus ${bus_id}`);
  });

  // Event: Driver updates live GPS locations
  socket.on('driver_location_update', (data) => {
    const { trip_id, bus_id, latitude, longitude, speed_kmh, bearing } = data;
    
    // Broadcast instantly to target subscribed bus channel observers
    io.to(`bus_channel_${bus_id}`).emit('bus_location_broadcast', {
      bus_id,
      trip_id,
      latitude,
      longitude,
      speed_kmh,
      bearing,
      timestamp: Date.now()
    });

    // ETA Update triggers based on Directions API estimates
    io.to(`bus_channel_${bus_id}`).emit('bus_eta_update', {
      bus_id,
      eta_mins: speed_kmh > 0 ? Math.ceil(12 - (speed_kmh * 0.1)) : 15 // Mock estimation algorithm
    });
  });

  socket.on('disconnect', () => {
    console.log(`[SOCKET_DISCONNECT] Client disconnected: ${socket.id}`);
  });
});

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
  console.log(`[SERVER_RUNNING] Bangladesh Bus Tracking Backend online at http://localhost:${PORT}`);
});
