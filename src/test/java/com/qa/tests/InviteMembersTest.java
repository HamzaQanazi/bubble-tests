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
@Feature("Invite Members")
public class InviteMembersTest extends BubbleBaseTest {

    /** The member search is empty until the contact roster has loaded (see BubblesPage.loadContacts). */
    @BeforeMethod(alwaysRun = true)
    public void loadRoster() {
        if (bubbles == null) {
            return; // the login in setup failed: its own failure is the one to read
        }
        bubbles.loadContacts().open();
    }

    @Test(groups = {"smoke", "regression", "invite"}, testName = "TC_INV_001 Invite one contact to an existing bubble")
    @Story("Invite") @Severity(SeverityLevel.CRITICAL)
    @Description("Open Add members on a fresh bubble, select User B, apply, and verify B is listed under Members")
    public void TC_INV_001_inviteOneContact() {
        createFreshBubble();

        bubbles.openAddMembers().selectMember(User.B);
        bubbles.applyAddMembers();

        Assert.assertTrue(bubbles.isMember(User.B), "User B not listed under Members after the invitation");
    }

    @Test(groups = {"regression", "invite"}, testName = "TC_INV_002 Invite multiple contacts at once")
    @Story("Invite") @Severity(SeverityLevel.NORMAL)
    @Description("Select User B and User C in one Add members dialog and verify both are listed")
    public void TC_INV_002_inviteMultipleContacts() {
        createFreshBubble();

        bubbles.openAddMembers().selectMember(User.B).selectMember(User.C);
        bubbles.applyAddMembers();

        Assert.assertTrue(bubbles.isMember(User.B), "User B not listed under Members");
        Assert.assertTrue(bubbles.isMember(User.C), "User C not listed under Members");
    }

    @Test(groups = {"regression", "invite", "negative"}, testName = "TC_INV_005 Search for a non-existent user")
    @Story("Invite") @Severity(SeverityLevel.NORMAL)
    @Description("Search the Add members dialog for a name that does not exist and verify 'No results' is shown")
    public void TC_INV_005_searchNonExistentUser() {
        createFreshBubble();

        bubbles.openAddMembers().searchMembers("zzz_nouser_987");

        Assert.assertTrue(bubbles.isNoSearchResultShown(), "No 'No results' message for a non-existent user");
        bubbles.cancelAddMembers();
    }

    @Test(groups = {"regression", "invite", "negative"}, testName = "TC_INV_006 Invite a user who is already a member")
    @Story("Invite") @Severity(SeverityLevel.NORMAL)
    @Description("Search for a user who is already in the bubble and verify they cannot be selected again")
    public void TC_INV_006_inviteExistingMember() {
        createBubbleWithMembers(User.B);

        bubbles.openAddMembers().searchMembers(User.B.displayName());

        Assert.assertTrue(bubbles.isNoSearchResultShown(), "Search does not report 'No results' for an existing member");
        Assert.assertFalse(bubbles.isOfferedInSearch(User.B), "An existing member is offered for selection again");
        bubbles.cancelAddMembers();
    }

    @Test(groups = {"regression", "invite"}, testName = "TC_INV_009 Cancel a pending invitation")
    @Story("Invite") @Severity(SeverityLevel.NORMAL)
    @Description("Invite User B from the dialog, then remove the pending invitation and verify B is gone from the list")
    public void TC_INV_009_cancelPendingInvitation() {
        createFreshBubble();
        bubbles.openAddMembers().selectMember(User.B);
        bubbles.applyAddMembers();
        Assert.assertTrue(bubbles.isMember(User.B), "Setup: User B was not invited");

        bubbles.removeMember(User.B);

        Assert.assertTrue(bubbles.isNotMember(User.B), "The pending invitation of User B is still listed");
    }

    @Test(groups = {"regression", "invite"}, testName = "TC_INV_011 Cancel the Add members dialog")
    @Story("Invite") @Severity(SeverityLevel.MINOR)
    @Description("Select User B in the Add members dialog, click Cancel, and verify B was not added")
    public void TC_INV_011_cancelAddMembersDialog() {
        createFreshBubble();

        bubbles.openAddMembers().selectMember(User.B);
        bubbles.cancelAddMembers();

        Assert.assertTrue(bubbles.isNotMember(User.B), "User B was added although the dialog was cancelled");
    }
}
