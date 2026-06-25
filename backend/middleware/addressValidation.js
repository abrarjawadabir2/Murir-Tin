/**
 * Address Validation Middleware
 * Validates raw request body elements before they reach the database controller
 */

const sanitizeString = (str) => {
  if (typeof str !== 'string') return '';
  // Strip simple HTML tags and escape quotes/backslashes to thwart script injection & sanitize inputs
  return str
    .replace(/<[^>]*>/g, '')
    .replace(/['"\\;]/g, (match) => {
      switch (match) {
        case "'": return "''"; // Escape single quote for standard SQL
        case '"': return '\\"';
        case '\\': return '\\\\';
        case ';': return '';
        default: return '';
      }
    })
    .trim();
};

const validateAddressPayload = (req, res, next) => {
  const {
    full_name,
    phone_number,
    division_id,
    district_id,
    area,
    road_or_village,
    house_or_holding,
    landmark,
    postal_code,
    address_type,
    is_default
  } = req.body;

  // 1. Check for required parameters
  if (!full_name || !phone_number || !division_id || !district_id || !area || !road_or_village) {
    return res.status(400).json({
      error: "Bad Request: Missing required address fields. Required fields are full_name, phone_number, division_id, district_id, area, and road_or_village."
    });
  }

  // 2. Sanitize and validate Name length
  const cleanName = sanitizeString(full_name);
  if (cleanName.length < 2 || cleanName.length > 150) {
    return res.status(400).json({ error: "Validation Failed: full_name length must be between 2 and 150 characters." });
  }

  // 3. SECURE BANGLADESH PHONE VALIDATION
  // Must use Bangladesh format: Starts with +8801 followed by 9 digits (total 14 characters) and reject others
  const bdPhoneRegex = /^\+8801[3-9]\d{8}$/;
  if (!bdPhoneRegex.test(phone_number)) {
    return res.status(400).json({
      error: "Validation Failed: Invalid Bangladesh phone number. Format must be +8801XXXXXXXXX (e.g., +8801712345678)."
    });
  }

  // 4. Validate division_id and district_id as integers
  const divId = parseInt(division_id, 10);
  const distId = parseInt(district_id, 10);
  if (isNaN(divId) || divId <= 0 || isNaN(distId) || distId <= 0) {
    return res.status(400).json({ error: "Validation Failed: division_id and district_id must be positive integers." });
  }

  // 5. Sanitize text fields
  const cleanArea = sanitizeString(area);
  const cleanRoad = sanitizeString(road_or_village);
  const cleanHouse = house_or_holding ? sanitizeString(house_or_holding) : "";
  const cleanLandmark = landmark ? sanitizeString(landmark) : "";
  const cleanPostal = postal_code ? sanitizeString(postal_code) : "";

  if (cleanArea.length === 0 || cleanArea.length > 150) {
    return res.status(400).json({ error: "Validation Failed: area is required and must be under 150 characters." });
  }
  if (cleanRoad.length === 0 || cleanRoad.length > 255) {
    return res.status(400).json({ error: "Validation Failed: road_or_village is required and must be under 255 characters." });
  }

  // 6. Validate Enum address_type
  const validTypes = ['home', 'office', 'bus_stop', 'other'];
  const typeStr = (address_type || 'home').toLowerCase();
  if (!validTypes.includes(typeStr)) {
    return res.status(400).json({ error: "Validation Failed: address_type must be one of 'home', 'office', 'bus_stop', 'other'." });
  }

  // 7. Sanitize optional postal code
  if (cleanPostal && cleanPostal.length > 20) {
    return res.status(400).json({ error: "Validation Failed: postal_code cannot exceed 20 characters." });
  }

  // Store sanitized values back on request body for processing safely in the controller
  req.sanitizedBody = {
    full_name: cleanName,
    phone_number,
    division_id: divId,
    district_id: distId,
    area: cleanArea,
    road_or_village: cleanRoad,
    house_or_holding: cleanHouse,
    landmark: cleanLandmark,
    postal_code: cleanPostal,
    address_type: typeStr,
    is_default: !!is_default
  };

  next();
};

module.exports = {
  validateAddressPayload
};
