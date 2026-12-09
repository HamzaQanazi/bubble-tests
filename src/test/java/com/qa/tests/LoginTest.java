package com.qa.tests;

import com.qa.config.User;
import com.qa.pages.HomePage;
import com.qa.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Locale;

@Epic("Rainbow Bubbles")
@Feature("Login")
public class LoginTest extends BaseTest {

    private LoginPage login;
    private HomePage home;

    @BeforeMethod(alwaysRun = true)
    public void openLoginPage() {
        login = new LoginPage(driver);
        home = new HomePage(driver);
        login.open();
    }

    @Test(
        groups = {"smoke", "regression", "login"},
        testName = "TC_LOG_001 Login with valid credentials",
        description = "Log in as User A with a valid email and password and land on the home page"
    )
    @Story("Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Enter User A's email, Continue, enter the valid password, Connect, and verify the home page and the user avatar show")
    public void TC_LOG_001_loginWithValidCredentials() {
        login.loginAs(User.A);

        Assert.assertTrue(home.isLoaded(), "Home page with the user avatar did not load after a valid login");
    }

    @Test(
        groups = {"regression", "login", "negative"},
        testName = "TC_LOG_002 Login with wrong password",
        description = "Log in with User A's email and a wrong password and verify the login is refused"
    )
    @Story("Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Enter User A's email and the password 'Wrong@1234' and verify an error shows and the user stays on the login page")
    public void TC_LOG_002_loginWithWrongPassword() {
        login.login(User.A.email(), "Wrong@1234");

        Assert.assertTrue(login.isLoginErrorShown(), "No error shown for a wrong password");
        Assert.assertTrue(login.isOnLoginPage(), "Left the login page with a wrong password");
    }

    @Test(
        groups = {"regression", "login", "negative"},
        testName = "TC_LOG_003 Login with unregistered email",
        description = "Log in with an email that has no account and verify the login is refused"
    )
    @Story("Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Enter an unregistered email; Rainbow still shows the password step (it does not reveal which accounts exist), so enter any password and verify an error shows")
    public void TC_LOG_003_loginWithUnregisteredEmail() {
        login.enterEmail("notregistered_qa123@test.com");
        login.submitEmail();

        if (login.isPasswordStepShown()) {
            login.enterPassword("Any@Password123");
            login.submitPassword();
        }

        Assert.assertTrue(login.isLoginErrorShown(), "No error shown for an unregistered email");
        Assert.assertTrue(login.isOnLoginPage(), "Left the login page with an unregistered email");
    }

    @Test(
        groups = {"regression", "login", "negative"},
        testName = "TC_LOG_004 Login with empty email",
        description = "Submit the email step with an empty email and verify it does not move to the password step"
    )
    @Story("Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Leave the email empty, submit, and verify Continue is disabled or a validation message shows, and the password step does not appear")
    public void TC_LOG_004_loginWithEmptyEmail() {
        login.submitEmail();

        Assert.assertTrue(!login.isContinueEnabled() || login.isValidationMessageShown(),
            "Continue is enabled and no validation message is shown for an empty email");
        Assert.assertFalse(login.isPasswordStepShown(), "Moved to the password step with an empty email");
    }

    @Test(
        groups = {"regression", "login"},
        testName = "TC_LOG_005 Logout ends the session",
        description = "Log out and verify the browser Back button does not restore the session"
    )
    @Story("Logout")
    @Severity(SeverityLevel.NORMAL)
    @Description("Log in as User A, log out from the profile menu, press Back, and verify the login page shows and the session is not restored")
    public void TC_LOG_005_logoutEndsSession() {
        login.loginAs(User.A);
        Assert.assertTrue(home.isLoaded(), "Precondition failed: User A is not logged in");

        home.logout();
        Assert.assertTrue(login.isEmailStepShown(), "Login page not shown after logging out");

        driver.navigate().back();

        Assert.assertTrue(login.isEmailStepShown(), "Back after logout did not stay on the login page");
        Assert.assertTrue(login.isOnLoginPage(), "Back after logout restored a logged-in page");
    }

    @Test(
        groups = {"regression", "login"},
        testName = "TC_LOG_006 Login with spaces around email and different letter case",
        description = "Log in with User A's email upper-cased and padded with spaces"
    )
    @Story("Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Enter '  <USER A EMAIL IN UPPERCASE>  ' and the valid password and verify the email is trimmed, matched case-insensitively and the login succeeds")
    public void TC_LOG_006_loginWithTrimmedUppercaseEmail() {
        String messyEmail = "  " + User.A.email().toUpperCase(Locale.ROOT) + "  ";

        login.login(messyEmail, User.A.password());

        Assert.assertTrue(home.isLoaded(), "Login failed with an upper-case email padded with spaces");
    }
}
