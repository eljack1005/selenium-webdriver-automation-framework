package com.AutomationExercises.pages.components;

import com.AutomationExercises.pages.ApiTestingPage;
import com.AutomationExercises.pages.BasePage;
import com.AutomationExercises.pages.CartPage;
import com.AutomationExercises.pages.HomePage;
import com.AutomationExercises.pages.LoginPage;
import com.AutomationExercises.pages.ProductsPage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object class representing the global top navigation menu.
 */
public class NavigationBar extends BasePage {

    private static final By HOME_LINK = By.xpath("//a[contains(text(), 'Home')]");
    private static final By PRODUCTS_LINK = By.xpath("//a[contains(text(), 'Products')]");
    private static final By CART_LINK = By.xpath("//a[contains(text(), 'Cart')]");
    private static final By SIGNUP_LOGIN_LINK = By.xpath("//a[contains(text(), 'Signup / Login')]");
    private static final By TEST_CASES_LINK = By.xpath("//a[contains(text(), 'Test Cases')]");
    private static final By API_TESTING_LINK = By.xpath("//a[contains(text(), 'API Testing')]");
    private static final By VIDEO_TUTORIALS_LINK = By.xpath("//a[contains(text(), 'Video Tutorials')]");
    private static final By CONTACT_US_LINK = By.xpath("//a[contains(text(), 'Contact us')]");

    /**
     * Constructs a NavigationBar instance and verifies page synchronization.
     *
     * @param driver The thread-isolated WebDriver instance
     */
    public NavigationBar(WebDriver driver) {
        super(driver);
    }

    /**
     * Synchronizes and confirms the navigation bar header elements have rendered.
     */
    @Override
    protected void waitForPageLoad() {
        elementActions.getWaitManager().waitForVisibility(HOME_LINK);
    }

    /**
     * Clicks the 'Home' link in the navigation menu.
     *
     * @return NavigationBar (temporary self-reference until HomePage is defined)
     */
    @Step("Clicking global 'Home' link in the top navigation bar")
    public NavigationBar clickHomeLink() {
        elementActions.click(HOME_LINK);
        // TODO:return new HomePage(driver) once HomePage class is implemented
        return this;
    }

    /**
     * Clicks the 'Products' link in the navigation menu.
     *
     * @return ProductsPage instance for fluent chaining
     */
    @Step("Clicking global 'Products' link in the top navigation bar")
    public ProductsPage clickProductsLink() {
        elementActions.click(PRODUCTS_LINK);
        return new ProductsPage(driver);
    }

    /**
     * Clicks the 'Cart' link in the navigation menu.
     *
     * @return CartPage instance for fluent chaining
     */
    @Step("Clicking global 'Cart' link in the top navigation bar")
    public CartPage clickCartLink() {
        elementActions.click(CART_LINK);
        return new CartPage(driver);
    }

    /**
     * Clicks the 'Signup / Login' link in the navigation menu.
     *
     * @return LoginPage instance for fluent chaining
     */
    @Step("Clicking global 'Signup / Login' link in the top navigation bar")
    public LoginPage clickSignupLoginLink() {
        elementActions.click(SIGNUP_LOGIN_LINK);
        return new LoginPage(driver);
    }

    /**
     * Clicks the 'Test Cases' link in the navigation menu.
     *
     * @return NavigationBar (temporary self-reference until TestCasesPage is
     *         defined)
     */
    @Step("Clicking global 'Test Cases' link in the top navigation bar")
    public NavigationBar clickTestCasesLink() {
        elementActions.click(TEST_CASES_LINK);
        // TODO: Return new TestCasesPage(driver) once TestCasesPage class is
        // implemented
        return this;
    }

    /**
     * Clicks the 'API Testing' link in the navigation menu.
     *
     * @return NavigationBar (temporary self-reference until ApiTestingPage is
     *         defined)
     */
    @Step("Clicking global 'API Testing' link in the top navigation bar")
    public ApiTestingPage clickApiTestingLink() {
        elementActions.click(API_TESTING_LINK);
        return new ApiTestingPage(driver);
    }

    /**
     * Clicks the 'Video Tutorials' link in the navigation menu.
     *
     * @return NavigationBar (temporary self-reference until VideoTutorialsPage is
     *         defined)
     */
    @Step("Clicking global 'Video Tutorials' link in the top navigation bar")
    public NavigationBar clickVideoTutorialsLink() {
        elementActions.click(VIDEO_TUTORIALS_LINK);
        // TODO: Return new VideoTutorialsPage(driver) once VideoTutorialsPage class is
        // implemented
        return this;
    }

    /**
     * Clicks the 'Contact us' link in the navigation menu.
     *
     * @return NavigationBar (temporary self-reference until ContactUsPage is
     *         defined)
     */
    @Step("Clicking global 'Contact us' link in the top navigation bar")
    public NavigationBar clickContactUsLink() {
        elementActions.click(CONTACT_US_LINK);
        // TODO: Return new ContactUsPage(driver) once ContactUsPage class is
        // implemented
        return this;
    }
}
