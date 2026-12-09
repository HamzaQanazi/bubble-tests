package com.qa.tests;

import com.qa.config.User;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Rainbow Bubbles")
@Feature("Create Bubble")
public class CreateBubbleTest extends BubbleBaseTest {

    @Test(groups = {"smoke", "regression", "create"}, testName = "TC_CRB_001 Create bubble with a valid name")
    @Story("Create") @Severity(SeverityLevel.CRITICAL)
    @Description("Create a bubble with a timestamped name and verify it is listed")
    public void TC_CRB_001_createBubbleWithValidName() {
        createdBubble = uniqueName();
        bubbles.create(createdBubble);

        Assert.assertTrue(bubbles.isBubbleListed(createdBubble), "Bubble not listed after creation");
        Assert.assertTrue(bubbles.isOrganizer(User.A), "User A is not shown as the organizer");
    }

    @Test(groups = {"smoke", "regression", "create"}, testName = "TC_CRB_002 Create bubble and add members during creation")
    @Story("Create") @Severity(SeverityLevel.CRITICAL)
    @Description("Create a bubble adding User B and User C in the dialog and verify the bubble is listed")
    public void TC_CRB_002_createBubbleWithMembers() {
        bubbles.loadContacts().open();
        String name = uniqueName();
        bubbles.startCreate().enterName(name).toMembersStep().addMember(User.B).addMember(User.C).toIllustrationStep();
        bubbles.confirmCreate();
        createdBubble = name;

        Assert.assertTrue(bubbles.isBubbleListed(createdBubble), "Bubble not listed after creation");
        Assert.assertTrue(bubbles.isMember(User.B), "User B not listed as a member");
        Assert.assertTrue(bubbles.isMember(User.C), "User C not listed as a member");
    }

    @Test(groups = {"regression", "create", "negative"}, testName = "TC_CRB_003 Create bubble with empty name")
    @Story("Create") @Severity(SeverityLevel.CRITICAL)
    @Description("Open the dialog, leave the name empty and verify Create is disabled or a validation message shows")
    public void TC_CRB_003_createBubbleWithEmptyName() {
        bubbles.startCreate();

        Assert.assertTrue(!bubbles.isNextEnabled() || bubbles.isNameErrorShown(),
            "Next is enabled and no validation message is shown for an empty name");
    }

    @Test(groups = {"regression", "create", "negative"}, testName = "TC_CRB_004 Create bubble with name of spaces only")
    @Story("Create") @Severity(SeverityLevel.NORMAL)
    @Description("Enter only spaces and verify Create is disabled or a validation message shows")
    public void TC_CRB_004_createBubbleWithSpacesOnlyName() {
        bubbles.startCreate().enterName("     ");

        Assert.assertTrue(!bubbles.isNextEnabled() || bubbles.isNameErrorShown(),
            "Next is enabled and no validation message is shown for a spaces-only name");
    }

    @Test(groups = {"regression", "create"}, testName = "TC_CRB_005 Create bubble with special characters, Arabic text and emoji")
    @Story("Create") @Severity(SeverityLevel.MINOR)
    @Description("Create a bubble named QA_#@!_فقاعة_🎉 and verify it is listed exactly as entered")
    public void TC_CRB_005_createBubbleWithSpecialCharacters() {
        createdBubble = "QA_#@!_فقاعة_🎉";
        bubbles.create(createdBubble);

        Assert.assertTrue(bubbles.isBubbleListed(createdBubble), "Bubble with special characters not listed as entered");
    }

    @Test(groups = {"regression", "create"}, testName = "TC_CRB_007 Cancel bubble creation")
    @Story("Create") @Severity(SeverityLevel.MINOR)
    @Description("Enter a name, cancel, and verify the dialog closes and no bubble is added")
    public void TC_CRB_007_cancelBubbleCreation() {
        bubbles.startCreate().enterName("Cancel_Test");
        bubbles.cancel();

        Assert.assertTrue(bubbles.isDialogClosed(), "Create dialog is still open after Cancel");
        Assert.assertTrue(bubbles.isBubbleAbsent("Cancel_Test"), "A bubble was created despite Cancel");
    }
}
