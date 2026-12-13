package com.qa.tests;

import com.qa.config.User;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Rainbow Bubbles")
@Feature("Remove Members")
public class RemoveMembersTest extends BubbleBaseTest {

    /** The member search is empty until the contact roster has loaded (see BubblesPage.loadContacts). */
    @BeforeMethod(alwaysRun = true)
    public void loadRoster() {
        if (bubbles == null) {
            return; // the login in setup failed: its own failure is the one to read
        }
        bubbles.loadContacts().open();
    }

    @Test(groups = {"smoke", "regression", "remove"}, testName = "TC_REM_001 Owner removes a member")
    @Story("Remove") @Severity(SeverityLevel.CRITICAL)
    @Description("Create a bubble with User B, remove B from the members list, and verify B is gone")
    public void TC_REM_001_ownerRemovesMember() {
        createBubbleWithMembers(User.B);
        Assert.assertTrue(bubbles.isMember(User.B), "Setup: User B is not listed under Members");

        bubbles.removeMember(User.B);

        Assert.assertTrue(bubbles.isNotMember(User.B), "User B is still listed under Members after Remove");
    }

    @Test(groups = {"regression", "remove", "negative", "permissions"}, testName = "TC_REM_004 Owner cannot remove themselves")
    @Story("Remove") @Severity(SeverityLevel.NORMAL)
    @Description("Verify the organizer row (User A) has no options menu, so there is no Remove option")
    public void TC_REM_004_ownerCannotRemoveThemselves() {
        createFreshBubble();

        Assert.assertTrue(bubbles.isOrganizer(User.A), "Setup: User A is not shown as the organizer");
        Assert.assertFalse(bubbles.hasMemberMenu(User.A), "The organizer row offers a member options menu");
    }

    @Test(groups = {"regression", "remove"}, testName = "TC_REM_005 Re-invite a removed member")
    @Story("Remove") @Severity(SeverityLevel.NORMAL)
    @Description("Remove User B, invite B again from the Add members dialog, and verify B is listed again")
    public void TC_REM_005_reInviteRemovedMember() {
        createBubbleWithMembers(User.B);
        bubbles.removeMember(User.B);
        Assert.assertTrue(bubbles.isNotMember(User.B), "Setup: User B was not removed");

        bubbles.openAddMembers().selectMember(User.B);
        bubbles.applyAddMembers();

        Assert.assertTrue(bubbles.isMember(User.B), "User B could not be invited again after removal");
    }

    @Test(groups = {"regression", "remove"}, testName = "TC_REM_006 Removing one member keeps the others")
    @Story("Remove") @Severity(SeverityLevel.NORMAL)
    @Description("Create a bubble with User B and User C, remove only B, and verify C is still listed")
    public void TC_REM_006_removeOneOfTwoMembers() {
        createBubbleWithMembers(User.B, User.C);
        Assert.assertTrue(bubbles.isMember(User.C), "Setup: User C is not listed under Members");

        bubbles.removeMember(User.B);

        Assert.assertTrue(bubbles.isNotMember(User.B), "User B is still listed after Remove");
        Assert.assertTrue(bubbles.isMember(User.C), "User C disappeared when only User B was removed");
    }
}
