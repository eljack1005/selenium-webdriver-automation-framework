package com.BlazeDemo.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.List;

public class BlazeDemoTest extends BaseTest {

    @Test
    public void testBlazeDemoNavigationAndSearch() {
        // Use BrowserActions to navigate
        browser.navigateTo("https://blazedemo.com");
        
        // Retrieve page state using BrowserActions
        Assert.assertEquals(browser.getPageTitle(), "BlazeDemo");
        Assert.assertTrue(browser.getCurrentUrl().contains("blazedemo.com"));

        By fromPort = By.name("fromPort");
        By toPort = By.name("toPort");
        By submitBtn = By.xpath("//input[@type='submit']");

        // Verify default selected option and all options (read operations)
        String defaultDeparture = actions.getSelectedOptionText(fromPort);
        Assert.assertEquals(defaultDeparture, "Paris");

        List<String> departureCities = actions.getAllOptionTexts(fromPort);
        Assert.assertTrue(departureCities.contains("Boston"));
        Assert.assertTrue(departureCities.contains("San Diego"));
        Assert.assertFalse(actions.isDropdownMultiple(fromPort));

        // Exercise fluent Method Chaining / Fluent Design
        actions.selectByVisibleText(fromPort, "Boston")
               .selectByVisibleText(toPort, "London")
               .click(submitBtn);

        // Verify navigation
        Assert.assertTrue(actions.getWaitManager().waitForUrlContains("reserve.php"));

        // Check search results
        By heading = By.tagName("h3");
        String headingText = actions.getText(heading);
        Assert.assertTrue(headingText.contains("Flights from Boston to London"));
    }
}
