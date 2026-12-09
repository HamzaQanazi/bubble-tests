package com.qa.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Rainbow Bubbles")
@Feature("Edit Bubble")
public class EditBubbleTest extends BubbleBaseTest {

    @Test(groups = {"smoke", "regression", "edit"}, testName = "TC_EDT_001 Edit bubble name with a valid value")
    @Story("Edit") @Severity(SeverityLevel.CRITICAL)
    @Description("Rename a fresh bubble to Edited_<timestamp> and verify the new name in the header and the list")
    public void TC_EDT_001_editBubbleNameWithValidValue() {
        createFreshBubble();
        String newName = "Edited_" + System.currentTimeMillis();

        bubbles.openSettings().setName(newName);
        bubbles.apply();
        createdBubble = newName;

        Assert.assertTrue(bubbles.isOpenBubbleNamed(newName), "New name is not shown in the bubble header");
        Assert.assertTrue(bubbles.isBubbleListed(newName), "New name is not shown in the bubbles list");
    }

    @Test(groups = {"regression", "edit", "negative"}, testName = "TC_EDT_002 Edit bubble name to empty")
    @Story("Edit") @Severity(SeverityLevel.NORMAL)
    @Description("Clear the name and verify Apply is disabled and the original name is kept")
    public void TC_EDT_002_editBubbleNameToEmpty() {
        String original = createFreshBubble();

        bubbles.openSettings().setName("");
        Assert.assertFalse(bubbles.isApplyEnabled(), "Apply is enabled for an empty name");
        bubbles.closeSettings();

        Assert.assertTrue(bubbles.isOpenBubbleNamed(original), "Original name was not kept");
    }

    @Test(groups = {"regression", "edit", "negative"}, testName = "TC_EDT_004 Edit bubble name to spaces only")
    @Story("Edit") @Severity(SeverityLevel.NORMAL)
    @Description("Enter only spaces and verify Apply is disabled and the original name is kept")
    public void TC_EDT_004_editBubbleNameToSpacesOnly() {
        String original = createFreshBubble();

        bubbles.openSettings().setName("     ");
        Assert.assertFalse(bubbles.isApplyEnabled(), "Apply is enabled for a spaces-only name");
        bubbles.closeSettings();

        Assert.assertTrue(bubbles.isOpenBubbleNamed(original), "Original name was not kept");
    }
}
