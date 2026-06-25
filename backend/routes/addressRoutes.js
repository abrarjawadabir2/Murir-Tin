/**
 * Secure Address Routes
 * Defines express handlers mapping /api/users/addresses endpoints to their controllers
 */

const express = require('express');
const router = express.Router();
const jwt = require('jsonwebtoken');

const {
  createAddress,
  getAddresses,
  getAddressById,
  updateAddress,
  deleteAddress,
  setDefaultAddress
} = require('../controllers/addressController');

const { validateAddressPayload } = require('../middleware/addressValidation');

// Local secret match from server config configuration
const JWT_ACCESS_SECRET = process.env.JWT_ACCESS_SECRET || "bd_super_secured_access_secret_2026";

// Authentication check middleware specifically for address routing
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
    return res.status(401).json({ error: "Unauthorized: Invalid or expired access token." }); // Explicit 401 on expired
  }
};

// Map routes - Ensure authenticated session is active on ALL address endpoints
// Rejects any unauthenticated user immediately (Requirements 1 & 2)

// 1. POST /api/users/addresses
router.post('/', authenticateJWT, validateAddressPayload, createAddress);

// 2. GET /api/users/addresses
router.get('/', authenticateJWT, getAddresses);

// 3. GET /api/users/addresses/:id
router.get('/:id', authenticateJWT, getAddressById);

// 4. PUT /api/users/addresses/:id
router.put('/:id', authenticateJWT, validateAddressPayload, updateAddress);

// 5. DELETE /api/users/addresses/:id
router.delete('/:id', authenticateJWT, deleteAddress);

// 6. PUT /api/users/addresses/:id/default
router.put('/:id/default', authenticateJWT, setDefaultAddress);

module.exports = router;
