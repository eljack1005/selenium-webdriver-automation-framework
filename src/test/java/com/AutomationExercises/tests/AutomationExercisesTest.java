package com.AutomationExercises.tests;

import org.openqa.selenium.By;
import com.AutomationExercises.validation.VerificationHelper;
import org.testng.annotations.Test;
import java.util.List;

public class AutomationExercisesTest extends BaseTest {

    @Test
    public void testAutomationExercisesNavigationAndSearch() {
        // Use BrowserActions to navigate
        browser.navigateTo("https://blazedemo.com");
        
        // Retrieve page state using BrowserActions
        VerificationHelper.verifyEquals(browser.getPageTitle(), "BlazeDemo", "Verify page title is BlazeDemo");
        VerificationHelper.verifyTrue(browser.getCurrentUrl().contains("blazedemo.com"), "Verify URL contains blazedemo.com");

        By fromPort = By.name("fromPort");
        By toPort = By.name("toPort");
        By submitBtn = By.xpath("//input[@type='submit']");

        // Verify default selected option and all options (read operations)
        String defaultDeparture = actions.getSelectedOptionText(fromPort);
        VerificationHelper.verifyEquals(defaultDeparture, "Paris", "Verify default departure city is Paris");

        List<String> departureCities = actions.getAllOptionTexts(fromPort);
        VerificationHelper.verifyTrue(departureCities.contains("Boston"), "Verify Boston is in departure cities list");
        VerificationHelper.verifyTrue(departureCities.contains("San Diego"), "Verify San Diego is in departure cities list");
        VerificationHelper.verifyFalse(actions.isDropdownMultiple(fromPort), "Verify 'fromPort' dropdown is not multi-select");

        // Exercise fluent Method Chaining / Fluent Design
        actions.selectByVisibleText(fromPort, "Boston")
               .selectByVisibleText(toPort, "London")
               .click(submitBtn);

        // Verify navigation
        VerificationHelper.verifyTrue(actions.getWaitManager().waitForUrlContains("reserve.php"), "Verify redirection to reserve.php page");

        // Check search results
        By heading = By.tagName("h3");
        String headingText = actions.getText(heading);
        VerificationHelper.verifyTrue(headingText.contains("Flights from Boston to London"), "Verify flights search result page heading contains correct cities");
    }
}
