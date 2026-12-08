package com.AutomationExercises.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object class representing the Shopping Cart page
 * ({@code https://www.automationexercise.com/view_cart}).
 */
public class CartPage extends BasePage {

    // --- Landmark & Breadcrumb Locators ---
    private static final By BREADCRUMB_ACTIVE = By.cssSelector("ol.breadcrumb li.active");
    private static final By CART_INFO_CONTAINER = By.id("cart_info");

    // --- Empty Cart Locators ---
    private static final By EMPTY_CART_CONTAINER = By.id("empty_cart");
    private static final By EMPTY_CART_PRODUCTS_LINK = By.cssSelector("#empty_cart a[href='/products']");

    // --- Cart Table Locators ---
    private static final By CART_TABLE = By.id("cart_info_table");
    private static final By CART_ROWS = By.cssSelector("#cart_info_table tbody tr");
    private static final By CART_PRODUCT_NAMES = By.cssSelector("#cart_info_table tbody td.cart_description h4 a");
    private static final By PROCEED_TO_CHECKOUT_BUTTON = By.cssSelector("a.check_out");

    // --- Checkout Modal Locators ---
    private static final By CHECKOUT_MODAL = By.id("checkoutModal");
    private static final By CHECKOUT_MODAL_TITLE = By.cssSelector("#checkoutModal h4.modal-title");
    private static final By CHECKOUT_MODAL_MESSAGE = By.cssSelector("#checkoutModal div.modal-body p:first-child");
    private static final By CHECKOUT_MODAL_LOGIN_LINK = By.cssSelector("#checkoutModal a[href='/login']");
    private static final By CHECKOUT_MODAL_CONTINUE_BUTTON = By.cssSelector("#checkoutModal button.close-checkout-modal");

    /**
     * Constructs a CartPage instance and verifies page synchronization.
     *
     * @param driver The thread-isolated WebDriver instance
     */
    public CartPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Synchronizes and confirms the Shopping Cart breadcrumb and cart container have rendered.
     */
    @Override
    protected void waitForPageLoad() {
        elementActions.getWaitManager().waitForVisibility(BREADCRUMB_ACTIVE);
        elementActions.getWaitManager().waitForVisibility(CART_INFO_CONTAINER);
    }

    private By cartRowByProductId(int productId) {
        return By.id("product-" + productId);
    }

    private By productNameByProductId(int productId) {
        return By.cssSelector("#product-" + productId + " td.cart_description h4 a");
    }

    private By productPriceByProductId(int productId) {
        return By.cssSelector("#product-" + productId + " td.cart_price p");
    }

    private By productQuantityByProductId(int productId) {
        return By.cssSelector("#product-" + productId + " td.cart_quantity button");
    }

    private By productTotalByProductId(int productId) {
        return By.cssSelector("#product-" + productId + " td.cart_total p.cart_total_price");
    }

    private By removeButtonByProductId(int productId) {
        return By.cssSelector("#product-" + productId + " td.cart_delete a.cart_quantity_delete");
    }

    // --- Cart Actions ---

    @Step("Removing product #{productId} from cart")
    public CartPage removeProduct(int productId) {
        elementActions.click(removeButtonByProductId(productId));
        elementActions.getWaitManager().waitForInvisibility(cartRowByProductId(productId));
        return this;
    }

    @Step("Clicking 'here' link in empty cart to browse products")
    public ProductsPage clickEmptyCartProductsLink() {
        elementActions.click(EMPTY_CART_PRODUCTS_LINK);
        return new ProductsPage(driver);
    }

    @Step("Clicking 'Proceed To Checkout' button")
    public CartPage clickProceedToCheckout() {
        elementActions.click(PROCEED_TO_CHECKOUT_BUTTON);
        return this;
    }

    @Step("Clicking 'Register / Login' in the checkout modal")
    public LoginPage clickRegisterLoginInCheckoutModal() {
        elementActions.click(CHECKOUT_MODAL_LOGIN_LINK);
        return new LoginPage(driver);
    }

    @Step("Clicking 'Continue On Cart' in the checkout modal")
    public CartPage clickContinueOnCartInModal() {
        elementActions.click(CHECKOUT_MODAL_CONTINUE_BUTTON);
        elementActions.getWaitManager().waitForInvisibility(CHECKOUT_MODAL);
        return this;
    }

    // --- State Queries ---

    @Step("Getting active breadcrumb text")
    public String getBreadcrumbText() {
        return elementActions.getText(BREADCRUMB_ACTIVE);
    }

    @Step("Checking if cart is empty")
    public boolean isCartEmpty() {
        return elementActions.isDisplayed(EMPTY_CART_CONTAINER);
    }

    @Step("Checking if cart table is displayed")
    public boolean isCartTableDisplayed() {
        return elementActions.isDisplayed(CART_TABLE);
    }

    @Step("Getting number of items in cart")
    public int getCartItemCount() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(CART_ROWS)
                .size();
    }

    @Step("Getting all product names in cart")
    public List<String> getAllCartProductNames() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(CART_PRODUCT_NAMES)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Getting product name for product #{productId} in cart")
    public String getProductName(int productId) {
        return elementActions.getText(productNameByProductId(productId));
    }

    @Step("Getting unit price for product #{productId} in cart")
    public String getProductPrice(int productId) {
        return elementActions.getText(productPriceByProductId(productId));
    }

    @Step("Getting quantity for product #{productId} in cart")
    public String getProductQuantity(int productId) {
        return elementActions.getText(productQuantityByProductId(productId));
    }

    @Step("Getting total price for product #{productId} in cart")
    public String getProductTotalPrice(int productId) {
        return elementActions.getText(productTotalByProductId(productId));
    }

    @Step("Checking if checkout modal is displayed")
    public boolean isCheckoutModalDisplayed() {
        return elementActions.isDisplayed(CHECKOUT_MODAL);
    }

    @Step("Getting checkout modal title text")
    public String getCheckoutModalTitle() {
        return elementActions.getText(CHECKOUT_MODAL_TITLE);
    }

    @Step("Getting checkout modal body message")
    public String getCheckoutModalMessage() {
        return elementActions.getText(CHECKOUT_MODAL_MESSAGE);
    }
}
