// @ts-check
const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');
const { InventoryPage } = require('../pages/InventoryPage');
const { users, products } = require('../utils/test-data');

test.describe('Inventory / Product listing', () => {
  let inventoryPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.login(users.standard.username, users.standard.password);
    inventoryPage = new InventoryPage(page);
    await expect(page).toHaveURL(/inventory\.html/);
  });

  test('can sort products by price, low to high', async () => {
    await inventoryPage.sortBy('lohi');
    const prices = await inventoryPage.getItemPrices();
    const sorted = [...prices].sort((a, b) => a - b);
    expect(prices).toEqual(sorted);
  });

  test('can sort products by price, high to low', async () => {
    await inventoryPage.sortBy('hilo');
    const prices = await inventoryPage.getItemPrices();
    const sorted = [...prices].sort((a, b) => b - a);
    expect(prices).toEqual(sorted);
  });

  test('can sort products by name, A to Z', async () => {
    await inventoryPage.sortBy('az');
    const names = await inventoryPage.getItemNames();
    const sorted = [...names].sort((a, b) => a.localeCompare(b));
    expect(names).toEqual(sorted);
  });

  test('adding a product updates the cart badge', async () => {
    await expect(inventoryPage.cartBadge).toHaveCount(0);

    await inventoryPage.addProductToCart(products.backpack);
    expect(await inventoryPage.getCartBadgeCount()).toBe(1);

    await inventoryPage.addProductToCart(products.bikeLight);
    expect(await inventoryPage.getCartBadgeCount()).toBe(2);
  });

  test('removing a product from the inventory page updates the cart badge', async () => {
    await inventoryPage.addProductToCart(products.backpack);
    await inventoryPage.addProductToCart(products.bikeLight);
    expect(await inventoryPage.getCartBadgeCount()).toBe(2);

    await inventoryPage.removeProductFromCart(products.backpack);
    expect(await inventoryPage.getCartBadgeCount()).toBe(1);
  });

  test('user can log out via the burger menu', async ({ page }) => {
    await inventoryPage.logout();
    await expect(page).toHaveURL('https://www.saucedemo.com/');
    await expect(page.locator('#login-button')).toBeVisible();
  });
});
