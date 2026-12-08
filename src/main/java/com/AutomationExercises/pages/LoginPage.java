package com.AutomationExercises.pages;

import com.AutomationExercises.validation.VerificationHelper;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object class representing the Signup / Login page
 * ({@code https://www.automationexercise.com/login}).
 */
public class LoginPage extends BasePage {

    // --- Login Form Locators ---
    private static final By LOGIN_FORM_HEADING = By.cssSelector("div.login-form h2");
    private static final By LOGIN_EMAIL_INPUT = By.cssSelector("input[data-qa='login-email']");
    private static final By LOGIN_PASSWORD_INPUT = By.cssSelector("input[data-qa='login-password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[data-qa='login-button']");
    private static final By LOGIN_ERROR_MESSAGE = By.cssSelector("div.login-form form p");

    // --- Signup Form Locators ---
    private static final By SIGNUP_FORM_HEADING = By.cssSelector("div.signup-form h2");
    private static final By SIGNUP_NAME_INPUT = By.cssSelector("input[data-qa='signup-name']");
    private static final By SIGNUP_EMAIL_INPUT = By.cssSelector("input[data-qa='signup-email']");
    private static final By SIGNUP_BUTTON = By.cssSelector("button[data-qa='signup-button']");
    private static final By SIGNUP_ERROR_MESSAGE = By.cssSelector("div.signup-form form p");

    /**
     * Constructs a LoginPage instance and verifies page synchronization.
     *
     * @param driver The thread-isolated WebDriver instance
     */
    public LoginPage(WebDriver driver) {
        super(driver);
    }


    /**
     * Synchronizes and confirms the login form heading and email input have rendered.
     */
    @Override
    protected void waitForPageLoad() {
        elementActions.getWaitManager().waitForVisibility(LOGIN_FORM_HEADING);
        elementActions.getWaitManager().waitForVisibility(LOGIN_EMAIL_INPUT);
    }

    // --- Login Actions ---

    @Step("Entering login email: {email}")
    public LoginPage enterLoginEmail(String email) {
        elementActions.type(LOGIN_EMAIL_INPUT, email);
        return this;
    }

    @Step("Entering login password")
    public LoginPage enterLoginPassword(String password) {
        elementActions.type(LOGIN_PASSWORD_INPUT, password);
        return this;
    }

    @Step("Clicking 'Login' button")
    public LoginPage clickLoginButton() {
        elementActions.click(LOGIN_BUTTON);
        return this;
    }

    @Step("Logging in with email: {email}")
    public LoginPage login(String email, String password) {
        return enterLoginEmail(email)
                .enterLoginPassword(password)
                .clickLoginButton();
    }

    // --- Signup Actions ---

    @Step("Entering signup name: {name}")
    public LoginPage enterSignupName(String name) {
        elementActions.type(SIGNUP_NAME_INPUT, name);
        return this;
    }

    @Step("Entering signup email: {email}")
    public LoginPage enterSignupEmail(String email) {
        elementActions.type(SIGNUP_EMAIL_INPUT, email);
        return this;
    }

    @Step("Clicking 'Signup' button")
    public LoginPage clickSignupButton() {
        elementActions.click(SIGNUP_BUTTON);
        return this;
    }

    @Step("Submitting new user signup for name: {name}, email: {email}")
    public LoginPage signup(String name, String email) {
        return enterSignupName(name)
                .enterSignupEmail(email)
                .clickSignupButton();
    }

    // --- State Queries ---

    @Step("Checking if Login form heading is displayed")
    public boolean isLoginFormDisplayed() {
        return elementActions.isDisplayed(LOGIN_FORM_HEADING);
    }

    @Step("Getting Login form heading text")
    public String getLoginFormHeading() {
        return elementActions.getText(LOGIN_FORM_HEADING);
    }

    @Step("Checking if Login error message is displayed")
    public boolean isLoginErrorDisplayed() {
        return elementActions.isDisplayed(LOGIN_ERROR_MESSAGE);
    }

    @Step("Getting Login error message text")
    public String getLoginErrorMessage() {
        return elementActions.getText(LOGIN_ERROR_MESSAGE);
    }

    @Step("Checking if Signup form heading is displayed")
    public boolean isSignupFormDisplayed() {
        return elementActions.isDisplayed(SIGNUP_FORM_HEADING);
    }

    @Step("Getting Signup form heading text")
    public String getSignupFormHeading() {
        return elementActions.getText(SIGNUP_FORM_HEADING);
    }

    @Step("Checking if Signup error message is displayed")
    public boolean isSignupErrorDisplayed() {
        return elementActions.isDisplayed(SIGNUP_ERROR_MESSAGE);
    }

    @Step("Getting Signup error message text")
    public String getSignupErrorMessage() {
        return elementActions.getText(SIGNUP_ERROR_MESSAGE);
    }

    // --- Validations ---

    @Step("Verifying 'Login to your account' form is displayed")
    public LoginPage verifyLoginFormDisplayed() {
        VerificationHelper.verifyTrue(isLoginFormDisplayed(), "Verify Login form is displayed");
        VerificationHelper.verifyEquals(getLoginFormHeading(), "Login to your account",
                "Verify Login form heading text");
        return this;
    }

    @Step("Verifying 'New User Signup!' form is displayed")
    public LoginPage verifySignupFormDisplayed() {
        VerificationHelper.verifyTrue(isSignupFormDisplayed(), "Verify Signup form is displayed");
        VerificationHelper.verifyEquals(getSignupFormHeading(), "New User Signup!",
                "Verify Signup form heading text");
        return this;
    }

    @Step("Verifying Login error message is: {expectedMessage}")
    public LoginPage verifyLoginErrorMessage(String expectedMessage) {
        VerificationHelper.verifyTrue(isLoginErrorDisplayed(), "Verify Login error message is displayed");
        VerificationHelper.verifyEquals(getLoginErrorMessage(), expectedMessage,
                "Verify Login error message text");
        return this;
    }

    @Step("Verifying Signup error message is: {expectedMessage}")
    public LoginPage verifySignupErrorMessage(String expectedMessage) {
        VerificationHelper.verifyTrue(isSignupErrorDisplayed(), "Verify Signup error message is displayed");
        VerificationHelper.verifyEquals(getSignupErrorMessage(), expectedMessage,
                "Verify Signup error message text");
        return this;
    }
}
