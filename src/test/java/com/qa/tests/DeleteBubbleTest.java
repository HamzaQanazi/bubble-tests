package com.qa.tests;

import com.qa.pages.HomePage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Rainbow Bubbles")
@Feature("Delete Bubble")
public class DeleteBubbleTest extends BubbleBaseTest {

    @Test(groups = {"smoke", "regression", "delete"}, testName = "TC_DEL_001 Owner deletes a bubble")
    @Story("Delete") @Severity(SeverityLevel.CRITICAL)
    @Description("Delete a fresh bubble from its menu, confirm, and verify it is gone from the list")
    public void TC_DEL_001_ownerDeletesBubble() {
        String name = createFreshBubble();

        bubbles.deleteOpenBubble();
        createdBubble = null;

        Assert.assertTrue(bubbles.isBubbleAbsent(name), "Deleted bubble is still in the list");
    }

    @Test(groups = {"regression", "delete"}, testName = "TC_DEL_002 Cancel bubble deletion")
    @Story("Delete") @Severity(SeverityLevel.NORMAL)
    @Description("Start deleting, click Cancel, and verify the bubble is still there")
    public void TC_DEL_002_cancelBubbleDeletion() {
        String name = createFreshBubble();

        bubbles.startDelete();
        bubbles.cancelDelete();

        Assert.assertTrue(bubbles.isBubbleListed(name), "Bubble disappeared from the list after Cancel");
        Assert.assertTrue(bubbles.isOpenBubbleNamed(name), "Bubble is no longer open after Cancel");
    }

    @Test(groups = {"regression", "delete", "negative"}, testName = "TC_DEL_005 Deleted bubble cannot be reached via old URL or search")
    @Story("Delete") @Severity(SeverityLevel.NORMAL)
    @Description("Delete a bubble, open its old URL and search for its name: neither should reach an active bubble")
    public void TC_DEL_005_deletedBubbleNotReachable() {
        String name = createFreshBubble();
        String oldUrl = driver.getCurrentUrl();

        bubbles.deleteOpenBubble();
        createdBubble = null;
        Assert.assertTrue(bubbles.isBubbleAbsent(name), "Setup: bubble was not deleted");

        driver.get(oldUrl);
        // a reload shows the same startup popups as a login; they would block the search box
        Assert.assertTrue(new HomePage(driver).isLoaded(), "Rainbow did not load after opening the old bubble URL");
        Assert.assertFalse(bubbles.isOpenBubbleNamed(name), "Deleted bubble opened through its old URL");
        Assert.assertFalse(bubbles.isFoundBySearch(name), "Deleted bubble is returned by Rainbow search");
    }
}
