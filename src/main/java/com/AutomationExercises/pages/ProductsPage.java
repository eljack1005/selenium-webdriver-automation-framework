package com.AutomationExercises.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object class representing the All Products / Searched Products page
 * ({@code https://www.automationexercise.com/products}).
 */
public class ProductsPage extends BasePage {

    // --- Landmark & Heading Locators ---
    private static final By PAGE_TITLE = By.cssSelector("div.features_items h2.title.text-center");

    // --- Search Bar Locators ---
    private static final By SEARCH_INPUT = By.id("search_product");
    private static final By SEARCH_SUBMIT_BUTTON = By.id("submit_search");

    // --- Left Sidebar (Categories & Brands) Locators ---
    private static final By CATEGORY_ACCORDION = By.id("accordian");
    private static final By BRAND_LINKS = By.cssSelector("div.brands-name ul.nav-stacked li a");

    // --- Product Grid Locators ---
    private static final By PRODUCT_CARDS = By.cssSelector("div.features_items div.product-image-wrapper");
    private static final By PRODUCT_NAMES = By.cssSelector("div.features_items div.productinfo p");
    private static final By PRODUCT_PRICES = By.cssSelector("div.features_items div.productinfo h2");

    // --- Added to Cart Modal Locators ---
    private static final By CART_MODAL = By.id("cartModal");
    private static final By CART_MODAL_TITLE = By.cssSelector("#cartModal h4.modal-title");
    private static final By CART_MODAL_MESSAGE = By.cssSelector("#cartModal div.modal-body p:first-child");
    private static final By CART_MODAL_VIEW_CART_LINK = By.cssSelector("#cartModal a[href='/view_cart']");
    private static final By CART_MODAL_CONTINUE_SHOPPING_BUTTON = By.cssSelector("#cartModal button.close-modal");

    /**
     * Constructs a ProductsPage instance and verifies page synchronization.
     *
     * @param driver The thread-isolated WebDriver instance
     */
    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Synchronizes and confirms the products page heading and search input have rendered.
     */
    @Override
    protected void waitForPageLoad() {
        elementActions.getWaitManager().waitForVisibility(PAGE_TITLE);
        elementActions.getWaitManager().waitForVisibility(SEARCH_INPUT);
    }

    private By addToCartButtonByProductId(int productId) {
        return By.cssSelector("div.productinfo a.add-to-cart[data-product-id='" + productId + "']");
    }

    private By viewProductLinkByProductId(int productId) {
        return By.cssSelector("a[href='/product_details/" + productId + "']");
    }

    private By categoryToggleLink(String categoryName) {
        return By.cssSelector("#accordian a[href='#" + categoryName + "']");
    }

    private By brandLink(String brandName) {
        return By.xpath("//div[contains(@class,'brands-name')]//a[contains(.,'" + brandName + "')]");
    }

    // --- Search Actions ---

    @Step("Entering product search query: {productName}")
    public ProductsPage enterSearchQuery(String productName) {
        elementActions.type(SEARCH_INPUT, productName);
        return this;
    }

    @Step("Clicking search submit button")
    public ProductsPage clickSearchButton() {
        elementActions.click(SEARCH_SUBMIT_BUTTON);
        return this;
    }

    @Step("Searching for product: {productName}")
    public ProductsPage searchProduct(String productName) {
        return enterSearchQuery(productName)
                .clickSearchButton();
    }

    // --- Category & Brand Filter Actions ---

    @Step("Expanding category: {categoryName}")
    public ProductsPage expandCategory(String categoryName) {
        elementActions.click(categoryToggleLink(categoryName));
        return this;
    }

    @Step("Selecting brand filter: {brandName}")
    public ProductsPage selectBrand(String brandName) {
        elementActions.click(brandLink(brandName));
        return this;
    }

    // --- Product Card & Cart Modal Actions ---

    @Step("Adding product #{productId} to cart")
    public ProductsPage addProductToCart(int productId) {
        elementActions.click(addToCartButtonByProductId(productId));
        elementActions.getWaitManager().waitForVisibility(CART_MODAL);
        return this;
    }

    @Step("Opening product details for product #{productId}")
    public ProductsPage clickViewProduct(int productId) {
        elementActions.click(viewProductLinkByProductId(productId));
        return this;
    }

    @Step("Clicking 'Continue Shopping' in the cart modal")
    public ProductsPage clickContinueShopping() {
        elementActions.click(CART_MODAL_CONTINUE_SHOPPING_BUTTON);
        elementActions.getWaitManager().waitForInvisibility(CART_MODAL);
        return this;
    }

    @Step("Clicking 'View Cart' in the cart modal")
    public CartPage clickViewCartInModal() {
        elementActions.click(CART_MODAL_VIEW_CART_LINK);
        return new CartPage(driver);
    }

    // --- State Queries ---

    @Step("Checking if Products page title is displayed")
    public boolean isPageTitleDisplayed() {
        return elementActions.isDisplayed(PAGE_TITLE);
    }

    @Step("Getting Products page title text")
    public String getPageTitleText() {
        return elementActions.getText(PAGE_TITLE);
    }

    @Step("Checking if Category accordion is displayed")
    public boolean isCategorySidebarDisplayed() {
        return elementActions.isDisplayed(CATEGORY_ACCORDION);
    }

    @Step("Getting total count of displayed product cards")
    public int getProductCount() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(PRODUCT_CARDS)
                .size();
    }

    @Step("Getting all displayed product names")
    public List<String> getAllProductNames() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(PRODUCT_NAMES)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Getting all displayed product prices")
    public List<String> getAllProductPrices() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(PRODUCT_PRICES)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Getting all available brand names")
    public List<String> getAllBrandNames() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(BRAND_LINKS)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Checking if 'Added!' cart modal is displayed")
    public boolean isCartModalDisplayed() {
        return elementActions.isDisplayed(CART_MODAL);
    }

    @Step("Getting cart modal title text")
    public String getCartModalTitle() {
        return elementActions.getText(CART_MODAL_TITLE);
    }

    @Step("Getting cart modal body message")
    public String getCartModalMessage() {
        return elementActions.getText(CART_MODAL_MESSAGE);
    }
}
