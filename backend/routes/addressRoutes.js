'use strict';
const { Router } = require('express');
const { validateAddressPayload } = require('../middleware/addressValidation');
module.exports = (store) => {
  const controller = require('../controllers/addressController')(store);
  const router = Router();
  router.post('/', validateAddressPayload, controller.save);
  router.get('/', controller.list);
  router.get('/:id', controller.one);
  router.put('/:id', validateAddressPayload, controller.save);
  router.delete('/:id', controller.remove);
  router.put('/:id/default', controller.setDefault);
  return router;
};
