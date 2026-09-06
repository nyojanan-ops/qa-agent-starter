// @ts-check
const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');
const { InventoryPage } = require('../pages/InventoryPage');
const { CartPage } = require('../pages/CartPage');
const { CheckoutPage } = require('../pages/CheckoutPage');
const { users, products, checkoutInfo } = require('../utils/test-data');

test.describe('Checkout flow', () => {
  let inventoryPage;
  let cartPage;
  let checkoutPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.login(users.standard.username, users.standard.password);

    inventoryPage = new InventoryPage(page);
    cartPage = new CartPage(page);
    checkoutPage = new CheckoutPage(page);

    await inventoryPage.addProductToCart(products.backpack);
    await inventoryPage.addProductToCart(products.boltTShirt);
    await inventoryPage.goToCart();
    await cartPage.checkout();
  });

  test('completes an end-to-end purchase with a correct order total', async ({ page }) => {
    await expect(page).toHaveURL(/checkout-step-one\.html/);

    await checkoutPage.fillInformation(
      checkoutInfo.firstName,
      checkoutInfo.lastName,
      checkoutInfo.postalCode
    );
    await expect(page).toHaveURL(/checkout-step-two\.html/);

    const { subtotal, tax, total } = await checkoutPage.getTotals();
    expect(Math.round((subtotal + tax) * 100) / 100).toBeCloseTo(total, 2);

    await checkoutPage.finish();
    await expect(page).toHaveURL(/checkout-complete\.html/);
    await expect(checkoutPage.completeHeader).toHaveText(/Thank you for your order/i);
  });

  test('checkout information step requires first name, last name, and postal code', async () => {
    await checkoutPage.continueButton.click();
    await expect(checkoutPage.errorMessage).toContainText('First Name is required');

    await checkoutPage.firstNameInput.fill(checkoutInfo.firstName);
    await checkoutPage.continueButton.click();
    await expect(checkoutPage.errorMessage).toContainText('Last Name is required');

    await checkoutPage.lastNameInput.fill(checkoutInfo.lastName);
    await checkoutPage.continueButton.click();
    await expect(checkoutPage.errorMessage).toContainText('Postal Code is required');
  });

  test('returning home after a completed order clears the cart', async ({ page }) => {
    await checkoutPage.fillInformation(
      checkoutInfo.firstName,
      checkoutInfo.lastName,
      checkoutInfo.postalCode
    );
    await checkoutPage.finish();
    await checkoutPage.backHomeButton.click();

    await expect(page).toHaveURL(/inventory\.html/);
    expect(await inventoryPage.getCartBadgeCount()).toBe(0);
  });
});
