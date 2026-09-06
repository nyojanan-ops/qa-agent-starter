/**
 * Centralized test data for the SauceDemo suite.
 * SauceDemo (https://www.saucedemo.com) ships with a fixed set of demo users,
 * all sharing the password "secret_sauce", each exercising a different app behavior.
 */
module.exports = {
  users: {
    standard: { username: 'standard_user', password: 'secret_sauce' },
    lockedOut: { username: 'locked_out_user', password: 'secret_sauce' },
    problem: { username: 'problem_user', password: 'secret_sauce' },
    performanceGlitch: { username: 'performance_glitch_user', password: 'secret_sauce' },
    error: { username: 'error_user', password: 'secret_sauce' },
    visual: { username: 'visual_user', password: 'secret_sauce' },
  },

  checkoutInfo: {
    firstName: 'John',
    lastName: 'Doe',
    postalCode: '60601',
  },

  products: {
    backpack: 'Sauce Labs Backpack',
    bikeLight: 'Sauce Labs Bike Light',
    boltTShirt: 'Sauce Labs Bolt T-Shirt',
    fleeceJacket: 'Sauce Labs Fleece Jacket',
    onesie: 'Sauce Labs Onesie',
    redTShirt: 'Test.allTheThings() T-Shirt (Red)',
  },
};
