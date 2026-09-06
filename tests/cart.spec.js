// @ts-check
const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');
const { InventoryPage } = require('../pages/InventoryPage');
const { CartPage } = require('../pages/CartPage');
const { users, products } = require('../utils/test-data');

test.describe('Cart', () => {
  let inventoryPage;
  let cartPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto(); 
    await loginPage.login(users.standard.username, users.standard.password);
    inventoryPage = new InventoryPage(page);
    cartPage = new CartPage(page);
  });

  test('products added on the inventory page appear in the cart', async ({ page }) => {
    await inventoryPage.addProductToCart(products.backpack);
    await inventoryPage.addProductToCart(products.fleeceJacket);

    await inventoryPage.goToCart();
    await expect(page).toHaveURL(/cart\.html/);

    const names = await cartPage.getItemNames();
    expect(names).toEqual(expect.arrayContaining([products.backpack, products.fleeceJacket]));
    await expect(cartPage.cartItems).toHaveCount(2);
  });

  test('items can be removed directly from the cart page', async ({ page }) => {
    await inventoryPage.addProductToCart(products.backpack);
    await inventoryPage.addProductToCart(products.onesie);
    await inventoryPage.goToCart();

    await cartPage.removeItem(products.backpack);

    await expect(cartPage.cartItems).toHaveCount(1);
    const names = await cartPage.getItemNames();
    expect(names).toEqual([products.onesie]);
  });

  test('Sorting products by price actually reorders them correctly', async ({ page }) => {
    const names = await inventoryPage.getItemNames(); 
    await inventoryPage.sortBy('lohi'); 
    const sortedNames = await inventoryPage.getItemNames();

    expect(sortedNames).not.toEqual(names);
    const prices = await inventoryPage.getItemPrices();
    const sortedPrices = [...prices].sort((a, b) => a - b);
    expect(prices).toEqual(sortedPrices);
  });

  test('cart is empty by default for a fresh session', async ({ page }) => {
    await inventoryPage.goToCart();
    await expect(cartPage.cartItems).toHaveCount(0);
  });
});
