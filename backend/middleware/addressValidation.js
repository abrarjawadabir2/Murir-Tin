'use strict';
const { z } = require('zod');
const { phone, name } = require('../lib/auth');
const line = (n) =>
  z
    .string()
    .trim()
    .max(n)
    .regex(/^[^<>\p{Cc}]*$/u);
const schema = z.object({
  full_name: name,
  phone_number: phone,
  division_id: z.int().positive(),
  district_id: z.int().positive(),
  area: line(150).min(1),
  road_or_village: line(255).min(1),
  house_or_holding: line(120).nullish(),
  landmark: line(150).nullish(),
  postal_code: line(20).nullish(),
  address_type: z.enum(['home', 'office', 'bus_stop', 'other']).default('home'),
  is_default: z.boolean().default(false),
});
function validateAddressPayload(req, res, next) {
  req.sanitizedBody = schema.parse(req.body);
  next();
}
module.exports = { validateAddressPayload };
