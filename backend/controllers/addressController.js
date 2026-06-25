/**
 * Address Controller
 * Handles CRUD operations for User Addresses securely with Ownership checking
 */

// In-memory or MySQL Database abstract layer
const getDb = () => {
  // If we have a global simulated database, use it. Otherwise, initialize a mock fallback.
  if (!global.dbMock) {
    global.dbMock = {
      users: [],
      user_addresses: []
    };
  }
  if (!global.dbMock.user_addresses) {
    global.dbMock.user_addresses = [];
  }
  return global.dbMock;
};

// 1. Create a User Address
const createAddress = (req, res) => {
  try {
    const db = getDb();
    const userId = req.user.id; // Extract user_id securely from JWT token middleware, NOT payload

    if (!userId) {
      return res.status(401).json({ error: "Unauthorized: User session is missing or invalid." });
    }

    const payload = req.sanitizedBody;

    // Logic: If setting as default, set all existing addresses of this user to is_default = false first.
    if (payload.is_default) {
      db.user_addresses.forEach(addr => {
        if (addr.user_id === userId) {
          addr.is_default = false;
        }
      });
    }

    const newAddress = {
      id: "addr-" + Math.floor(1000 + Math.random() * 9000),
      user_id: userId, // Securely connected
      full_name: payload.full_name,
      phone_number: payload.phone_number,
      division_id: payload.division_id,
      district_id: payload.district_id,
      area: payload.area,
      road_or_village: payload.road_or_village,
      house_or_holding: payload.house_or_holding || null,
      landmark: payload.landmark || null,
      postal_code: payload.postal_code || null,
      address_type: payload.address_type,
      is_default: payload.is_default,
      created_at: new Date().toISOString(),
      updated_at: new Date().toISOString()
    };

    db.user_addresses.push(newAddress);

    console.log(`[ADDRESS SUCCESS] Saved address for user ${userId}. ID: ${newAddress.id}`);
    
    return res.status(201).json({
      message: "Address saved successfully.",
      address: newAddress
    });

  } catch (err) {
    console.error(`[ADDRESS ERROR] Failed to create address: ${err.message}`);
    return res.status(500).json({ error: "Internal Server Error: Failed to save the user address securely." });
  }
};

// 2. Get All Addresses of Authenticated User
const getAddresses = (req, res) => {
  try {
    const db = getDb();
    const userId = req.user.id;

    if (!userId) {
      return res.status(401).json({ error: "Unauthorized: Access denied." });
    }

    // IDOR Protection: ONLY search for current logged-in user's addresses
    const userAddresses = db.user_addresses.filter(addr => addr.user_id === userId);

    return res.status(200).json(userAddresses);

  } catch (err) {
    console.error(`[ADDRESS ERROR] Failed to fetch addresses: ${err.message}`);
    return res.status(500).json({ error: "Internal Server Error: Failed to list addresses." });
  }
};

// 3. Get Specific Address by ID
const getAddressById = (req, res) => {
  try {
    const db = getDb();
    const addressId = req.params.id;
    const userId = req.user.id;

    if (!userId) {
      return res.status(401).json({ error: "Unauthorized." });
    }

    const address = db.user_addresses.find(addr => addr.id === addressId);

    if (!address) {
      return res.status(404).json({ error: "Not Found: Address not found on this system." });
    }

    // IDOR Protection: Do not allow one user to view another user's address!
    if (address.user_id !== userId) {
      return res.status(403).json({ error: "Access Denied: You are not authorized to view another user's address." });
    }

    return res.status(200).json(address);

  } catch (err) {
    console.error(`[ADDRESS ERROR] Failed to get address by ID: ${err.message}`);
    return res.status(500).json({ error: "Internal Server Error." });
  }
};

// 4. Update a User Address
const updateAddress = (req, res) => {
  try {
    const db = getDb();
    const addressId = req.params.id;
    const userId = req.user.id;

    if (!userId) {
      return res.status(401).json({ error: "Unauthorized." });
    }

    const addressIndex = db.user_addresses.findIndex(addr => addr.id === addressId);

    if (addressIndex === -1) {
      return res.status(404).json({ error: "Not Found: No such address exists to update." });
    }

    // IDOR Protection: Do not allow updating another user's address
    if (db.user_addresses[addressIndex].user_id !== userId) {
      return res.status(403).json({ error: "Access Denied: You do not have permissions to modify this secure resource." });
    }

    const payload = req.sanitizedBody;

    // If setting as default, clear existing is_default values for this user
    if (payload.is_default) {
      db.user_addresses.forEach(addr => {
        if (addr.user_id === userId) {
          addr.is_default = false;
        }
      });
    }

    // Perform updates
    db.user_addresses[addressIndex] = {
      ...db.user_addresses[addressIndex],
      full_name: payload.full_name,
      phone_number: payload.phone_number,
      division_id: payload.division_id,
      district_id: payload.district_id,
      area: payload.area,
      road_or_village: payload.road_or_village,
      house_or_holding: payload.house_or_holding || null,
      landmark: payload.landmark || null,
      postal_code: payload.postal_code || null,
      address_type: payload.address_type,
      is_default: payload.is_default,
      updated_at: new Date().toISOString()
    };

    return res.status(200).json({
      message: "Address updated successfully.",
      address: db.user_addresses[addressIndex]
    });

  } catch (err) {
    console.error(`[ADDRESS ERROR] Failed to update address: ${err.message}`);
    return res.status(500).json({ error: "Internal Server Error." });
  }
};

// 5. Delete a User Address
const deleteAddress = (req, res) => {
  try {
    const db = getDb();
    const addressId = req.params.id;
    const userId = req.user.id;

    if (!userId) {
      return res.status(401).json({ error: "Unauthorized." });
    }

    const addressIndex = db.user_addresses.findIndex(addr => addr.id === addressId);

    if (addressIndex === -1) {
      return res.status(404).json({ error: "Not Found: Address does not exist." });
    }

    // IDOR Protection: Do not allow deleting other users' addresses
    if (db.user_addresses[addressIndex].user_id !== userId) {
      return res.status(403).json({ error: "Access Denied: You are not authorized to delete this address." });
    }

    db.user_addresses.splice(addressIndex, 1);

    return res.status(200).json({ message: "Address deleted successfully." });

  } catch (err) {
    console.error(`[ADDRESS ERROR] Failed to delete address: ${err.message}`);
    return res.status(500).json({ error: "Internal Server Error." });
  }
};

// 6. Set Selected Address as Default (PUT /addresses/:id/default)
const setDefaultAddress = (req, res) => {
  try {
    const db = getDb();
    const addressId = req.params.id;
    const userId = req.user.id;

    if (!userId) {
      return res.status(401).json({ error: "Unauthorized." });
    }

    const addressIndex = db.user_addresses.findIndex(addr => addr.id === addressId);

    if (addressIndex === -1) {
      return res.status(404).json({ error: "Not Found: Address not found." });
    }

    // IDOR Protection: Ensure ownership
    if (db.user_addresses[addressIndex].user_id !== userId) {
      return res.status(403).json({ error: "Access Denied: Ownership verification failed." });
    }

    // First reset all other user addresses to is_default = false
    db.user_addresses.forEach(addr => {
      if (addr.user_id === userId) {
        addr.is_default = false;
      }
    });

    // Mark current target address as default
    db.user_addresses[addressIndex].is_default = true;
    db.user_addresses[addressIndex].updated_at = new Date().toISOString();

    return res.status(200).json({
      message: "Set default address successfully.",
      address: db.user_addresses[addressIndex]
    });

  } catch (err) {
    console.error(`[ADDRESS ERROR] Failed to set default: ${err.message}`);
    return res.status(500).json({ error: "Internal Server Error." });
  }
};

module.exports = {
  createAddress,
  getAddresses,
  getAddressById,
  updateAddress,
  deleteAddress,
  setDefaultAddress
};
