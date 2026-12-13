package com.qa.tests;

import com.qa.config.User;
import com.qa.pages.BubblesPage;
import com.qa.pages.HomePage;
import com.qa.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Bubble tests: log in as User A, open Bubbles, and delete whatever bubble the test left behind.
 * A test sets {@link #createdBubble} to the bubble's current name as soon as it exists (and to null once it
 * is deleted), so teardown cleans up even when an assertion fails.
 */
public abstract class BubbleBaseTest extends BaseTest {

    protected BubblesPage bubbles;
    protected String createdBubble;

    @BeforeMethod(alwaysRun = true)
    public void loginAsUserA() {
        createdBubble = null;
        new LoginPage(driver).open().loginAs(User.A);
        Assert.assertTrue(new HomePage(driver).isLoaded(), "Setup: User A could not log in");
        bubbles = new BubblesPage(driver).open();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedBubble() {
        if (createdBubble != null && bubbles != null) {
            bubbles.deleteQuietly(createdBubble);
        }
    }

    protected static String uniqueName() {
        return "Auto_Bubble_" + System.currentTimeMillis();
    }

    /** Setup helper: a bubble created through the wizard with the given members (pending), registered for cleanup. */
    protected String createBubbleWithMembers(User... members) {
        String name = uniqueName();
        bubbles.startCreate().enterName(name).toMembersStep();
        for (User member : members) {
            bubbles.addMember(member);
        }
        bubbles.toIllustrationStep().confirmCreate();
        createdBubble = name;
        return name;
    }

    /** Setup helper: a fresh bubble owned by User A, open and ready, registered for cleanup. */
    protected String createFreshBubble() {
        String name = uniqueName();
        bubbles.create(name);
        createdBubble = name;
        return name;
    }
}
