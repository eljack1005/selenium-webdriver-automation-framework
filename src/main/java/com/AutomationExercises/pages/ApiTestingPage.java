package com.AutomationExercises.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object class representing the APIs List for Practice page
 * ({@code https://www.automationexercise.com/api_list}).
 */
public class ApiTestingPage extends BasePage {

    private static final By PAGE_TITLE = By.xpath("//h2[contains(@class,'title')]//b[text()='APIs List for practice']");
    private static final By SUBTITLE = By.cssSelector("div.panel-group h5 span");
    private static final By API_SCENARIO_LINKS = By.cssSelector("a[data-toggle='collapse'][href^='#collapse']");
    private static final By FEEDBACK_TOGGLE_LINK = By.cssSelector("a[data-toggle='collapse'][href='#feedback']");
    private static final By FEEDBACK_PANEL = By.id("feedback");

    /**
     * Constructs an ApiTestingPage instance and verifies page synchronization.
     *
     * @param driver The thread-isolated WebDriver instance
     */
    public ApiTestingPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Synchronizes and confirms the APIs List page title has rendered.
     */
    @Override
    protected void waitForPageLoad() {
        elementActions.getWaitManager().waitForVisibility(PAGE_TITLE);
    }

    private By apiToggleLink(int apiNumber) {
        return By.cssSelector("a[href='#collapse" + apiNumber + "']");
    }

    private By apiCollapsePanel(int apiNumber) {
        return By.id("collapse" + apiNumber);
    }

    private By apiPanelDetails(int apiNumber) {
        return By.cssSelector("#collapse" + apiNumber + " li.list-group-item");
    }

    @Step("Checking if APIs List page title is displayed")
    public boolean isPageTitleDisplayed() {
        return elementActions.isDisplayed(PAGE_TITLE);
    }

    @Step("Getting APIs List page title text")
    public String getPageTitleText() {
        return elementActions.getText(PAGE_TITLE);
    }

    @Step("Getting APIs List page subtitle text")
    public String getSubtitleText() {
        return elementActions.getText(SUBTITLE);
    }

    @Step("Getting total count of API scenarios listed")
    public int getApiScenariosCount() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(API_SCENARIO_LINKS)
                .size();
    }

    @Step("Getting all API scenario titles")
    public List<String> getAllApiScenarioTitles() {
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(API_SCENARIO_LINKS)
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Getting title for API scenario #{apiNumber}")
    public String getApiScenarioTitle(int apiNumber) {
        return elementActions.getText(apiToggleLink(apiNumber));
    }

    @Step("Checking if API scenario #{apiNumber} panel is expanded")
    public boolean isApiScenarioExpanded(int apiNumber) {
        String classAttr = elementActions.getAttribute(apiCollapsePanel(apiNumber), "class");
        return classAttr != null && classAttr.contains("in");
    }

    @Step("Expanding API scenario #{apiNumber}")
    public ApiTestingPage expandApiScenario(int apiNumber) {
        if (!isApiScenarioExpanded(apiNumber)) {
            elementActions.click(apiToggleLink(apiNumber));
            elementActions.getWaitManager().waitForVisibility(apiCollapsePanel(apiNumber));
        }
        return this;
    }

    @Step("Getting detail lines for API scenario #{apiNumber}")
    public List<String> getApiScenarioDetails(int apiNumber) {
        expandApiScenario(apiNumber);
        return elementActions.getWaitManager()
                .waitForVisibilityOfAll(apiPanelDetails(apiNumber))
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Toggling 'Feedback for Us' section")
    public ApiTestingPage toggleFeedbackSection() {
        elementActions.click(FEEDBACK_TOGGLE_LINK);
        return this;
    }

    @Step("Checking if 'Feedback for Us' section is expanded")
    public boolean isFeedbackSectionExpanded() {
        String classAttr = elementActions.getAttribute(FEEDBACK_PANEL, "class");
        return classAttr != null && classAttr.contains("in");
    }
}
