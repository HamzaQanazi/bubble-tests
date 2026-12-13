package com.qa.pages;

import com.qa.config.User;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Bubbles list, the 3-step "Create a bubble" wizard (name -> members -> illustration) and the open bubble.
 * Locators checked against the live app (rb 2.183.1) on 2026-12-08, except those marked TODO.
 */
public class BubblesPage extends BasePage {

    private static final By CONTACTS_NAV = By.cssSelector("button[data-tour-id='contacts']");
    private static final By BUBBLES_NAV = By.cssSelector("button[data-tour-id='bubbles']");

    // wizard
    private static final By CREATE_BUBBLE = By.xpath("(//button[normalize-space()='Create a bubble'])[1]");
    private static final By NAME_INPUT = By.cssSelector("textfield[label='workgroupName'] input");
    private static final By NAME_ERROR = By.cssSelector("textfield[label='workgroupName'] .textFieldErrorDetails");
    private static final By NEXT = By.xpath("//button[normalize-space()='Next']");
    private static final By CREATE = By.xpath("//button[normalize-space()='Create']");
    private static final By CANCEL = By.xpath("//button[normalize-space()='Cancel']");
    private static final By MEMBER_SEARCH = By.cssSelector("input[id^='tagsInput_input']");

    // "Add members" dialog of an existing bubble (<roomaddparticipants>), opened from the details panel
    private static final By ADD_MEMBERS = By.cssSelector("conv-room-details-user-list button.room-user-list_button");
    private static final By ADD_DIALOG = By.cssSelector("roomaddparticipants");
    private static final By ADD_APPLY = By.xpath("//roomaddparticipants//button[normalize-space()='Apply']");
    private static final By ADD_CANCEL = By.xpath("//roomaddparticipants//button[normalize-space()='Cancel']");
    private static final By NO_RESULTS = By.xpath("//*[normalize-space(text())='No results match your search.']");

    // open bubble: header kebab -> "Delete bubble" -> confirmation dialog
    private static final By MORE_ACTIONS = By.cssSelector("[id$='conv-more-button--button']");
    private static final By DELETE_ITEM = By.cssSelector("rb-dropdown-item[icon='delete'] [role='menuitem']");
    private static final By DELETE_CONFIRM = By.xpath("//button[normalize-space()='Delete']");
    private static final By DELETE_CANCEL = By.xpath("//button[normalize-space()='Cancel']");

    // "Bubble parameters" window (opened from the same menu): #roomEdit-name + Apply (disabled until the name is valid)
    private static final By SETTINGS_ITEM = By.xpath("//rb-dropdown-item[.//*[normalize-space()='Bubble parameters']]//*[@role='menuitem']");
    private static final By RENAME_INPUT = By.id("roomEdit-name");
    private static final By APPLY = By.xpath("//roomedit//button[normalize-space()='Apply']");
    private static final By SETTINGS_CLOSE = By.xpath("//roomedit//button[contains(@class,'rb-button')][normalize-space()='Close']");
    private static final By GLOBAL_SEARCH = By.cssSelector("input[placeholder*='People']");

    private String enteredName;

    public BubblesPage(WebDriver driver) {
        super(driver);
    }

    /** A bubble in the "Recent conversations" side list (it appears there as soon as it is created). */
    private static By bubbleInList(String name) {
        return By.xpath("//button[contains(@class,'conversation-cell__name')][contains(normalize-space(),\"" + name + "\")]");
    }

    private static By openBubbleHeader(String name) {
        return By.xpath("//conv-bubble-header[contains(normalize-space(),\"" + name + "\")]");
    }

    private static By memberResult(String displayName) {
        return By.xpath("//button[contains(@class,'room-add-contact-cell')][.//p[normalize-space()=\"" + displayName + "\"]]");
    }

    /** User row in the details panel, below the "Organizer" or "Member" heading. */
    private static By userUnder(String heading, String displayName) {
        String lower = "translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')";
        // the heading carries a count ("MEMBERS (2)"), so match its start; any row below it counts, not only the first
        return By.xpath("//*[starts-with(" + lower + ",'" + heading + "')]/following::conv-room-details-user-list-cell"
            + "[.//button[normalize-space()=\"" + displayName + "\"]]");
    }

    /**
     * The member search returns nothing until the contact roster has loaded, which only happens once the
     * Contacts section is opened. Call this before a test that adds members.
     */
    @Step("Open Contacts so the roster loads")
    public BubblesPage loadContacts() {
        click(CONTACTS_NAV, "'Contacts' navigation button");
        visible(By.xpath("//*[normalize-space()=\"" + User.B.displayName() + "\"]"), "Contact " + User.B.displayName());
        return this;
    }

    @Step("Open the Bubbles section")
    public BubblesPage open() {
        click(BUBBLES_NAV, "'Bubbles' navigation button");
        visible(CREATE_BUBBLE, "'Create a bubble' button");
        return this;
    }

    @Step("Click 'Create a bubble'")
    public BubblesPage startCreate() {
        // On a slow (headless / CI) run the first click can be lost while the list is still rendering, or a late
        // startup popup covers the page: if the wizard did not open, clear popups and click again.
        for (int attempt = 1; attempt <= 3; attempt++) {
            click(CREATE_BUBBLE, "'Create a bubble' button");
            if (isVisibleWithin(NAME_INPUT, 8)) {
                return this;
            }
            new HomePage(driver).dismissStartupPopups();
        }
        visible(NAME_INPUT, "Bubble name field");
        return this;
    }

    @Step("Enter bubble name '{0}'")
    public BubblesPage enterName(String name) {
        this.enteredName = name;
        type(NAME_INPUT, name, "Bubble name field");
        return this;
    }

    /** Step 1 -> 2. Waits for the member search so the next click cannot land on the old step. */
    @Step("Go to the 'Add members' step")
    public BubblesPage toMembersStep() {
        click(NEXT, "'Next' button");
        visible(MEMBER_SEARCH, "Member search field");
        return this;
    }

    /** Step 2 -> 3. Waits for the Create button of the illustration step. */
    @Step("Go to the 'Illustrate your bubble' step")
    public BubblesPage toIllustrationStep() {
        click(NEXT, "'Next' button");
        visible(CREATE, "'Create' button");
        return this;
    }

    /**
     * Right after login the contact roster may not be loaded yet and the search sits on "Search in progress"
     * with no result, so the search is retyped a few times before giving up.
     */
    @Step("Add {0} as a member")
    public BubblesPage addMember(User user) {
        By result = memberResult(user.displayName());
        for (int attempt = 1; attempt <= 6; attempt++) {
            typeInMemberSearch(user.displayName());
            if (isVisibleWithin(result, 20)) {
                break;
            }
        }
        if (!isDisplayedNow(result)) {
            throw new org.openqa.selenium.TimeoutException("Rainbow member search returned no result for '"
                + user.displayName() + "' (still on 'Search in progress'): Rainbow's directory search is not answering, not a locator problem");
        }
        click(result, "Search result for " + user.displayName());
        return this;
    }

    /**
     * Typed with the W3C Actions API (real pointer click + keyboard). WebElement.sendKeys/clear never make
     * Rainbow send its search request (/api/rainbow/search/v1.0/users), so the search spins forever.
     */
    private void typeInMemberSearch(String text) {
        WebElement field = visible(MEMBER_SEARCH, "Member search field");
        new Actions(driver).moveToElement(field).click().pause(Duration.ofMillis(500))
            .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE)
            .sendKeys(text)
            .perform();
    }

    // ---- "Add members" dialog of an existing bubble (details panel) and the member rows ----

    @Step("Open the 'Add members' dialog of the open bubble")
    public BubblesPage openAddMembers() {
        click(ADD_MEMBERS, "'Add members' button of the details panel");
        visible(MEMBER_SEARCH, "Member search field of the Add members dialog");
        return this;
    }

    /** Search only (no selection): types the text and leaves the dialog open. */
    @Step("Search the Add members dialog for '{0}'")
    public BubblesPage searchMembers(String text) {
        typeInMemberSearch(text);
        return this;
    }

    @Step("Select {0} in the Add members dialog")
    public BubblesPage selectMember(User user) {
        By result = memberResult(user.displayName());
        // same retry as in the wizard: the first search right after login can stay empty
        for (int attempt = 1; attempt <= 3 && !isVisibleWithin(result, 20); attempt++) {
            typeInMemberSearch(user.displayName());
        }
        click(result, "Search result for " + user.displayName());
        return this;
    }

    @Step("Click 'Apply' in the Add members dialog")
    public void applyAddMembers() {
        click(ADD_APPLY, "'Apply' button of the Add members dialog");
        isGone(ADD_DIALOG);
    }

    @Step("Click 'Cancel' in the Add members dialog")
    public void cancelAddMembers() {
        click(ADD_CANCEL, "'Cancel' button of the Add members dialog");
        isGone(ADD_DIALOG);
    }

    @Step("Check the search shows 'No results'")
    public boolean isNoSearchResultShown() {
        return isVisibleWithin(NO_RESULTS, 30);
    }

    @Step("Check {0} is offered in the search results")
    public boolean isOfferedInSearch(User user) {
        return isVisibleWithin(memberResult(user.displayName()), 5);
    }

    /** Rainbow removes the member at once: there is no confirmation dialog. The menu is hover-only, hence JS clicks. */
    @Step("Remove {0} from the bubble")
    public void removeMember(User user) {
        String row = "conv-room-details-user-list-cell[aria-label=\"" + user.displayName() + "\"]";
        visible(By.cssSelector(row), "Member row of " + user.displayName());
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.querySelector(arguments[0] + \" [id$='dropdown-details-userlist--button']\").click()", row);
        js.executeScript("document.querySelector(arguments[0] + \" rb-dropdown-item[icon='delete'] [role='menuitem']\").click()", row);
    }

    @Step("Check {0} has no member options menu")
    public boolean hasMemberMenu(User user) {
        visible(By.cssSelector("conv-room-details-user-list-cell[aria-label=\"" + user.displayName() + "\"]"),
            "Row of " + user.displayName());
        return !driver.findElements(By.cssSelector("conv-room-details-user-list-cell[aria-label=\"" + user.displayName()
            + "\"] [id$='dropdown-details-userlist--button']")).isEmpty();
    }

    @Step("Check {0} is no longer listed under Members")
    public boolean isNotMember(User user) {
        return isGone(userUnder("member", user.displayName()));
    }

    @Step("Click 'Create'")
    public void confirmCreate() {
        click(CREATE, "'Create' button");
        // the new bubble opens after a few seconds; until then the wizard still covers the page
        new WebDriverWait(driver, Duration.ofSeconds(60)).until(d -> isDisplayedNow(openBubbleHeader(enteredName)));
    }

    @Step("Click 'Cancel'")
    public void cancel() {
        click(CANCEL, "'Cancel' button");
    }

    /** Whole wizard with just a name: name -> Next -> (no members) Next -> Create. */
    @Step("Create bubble '{0}'")
    public void create(String name) {
        startCreate().enterName(name).toMembersStep().toIllustrationStep();
        confirmCreate();
    }

    @Step("Check the Next button is enabled")
    public boolean isNextEnabled() {
        return isEnabled(NEXT, "'Next' button");
    }

    @Step("Check a name validation message is shown")
    public boolean isNameErrorShown() {
        List<WebElement> found = driver.findElements(NAME_ERROR);
        return !found.isEmpty() && !found.get(0).getText().isBlank();
    }

    @Step("Check the create dialog is closed")
    public boolean isDialogClosed() {
        return isGone(NAME_INPUT);
    }

    @Step("Check bubble '{0}' is listed")
    public boolean isBubbleListed(String name) {
        return isVisibleWithin(bubbleInList(name), 30);
    }

    @Step("Check bubble '{0}' is not listed")
    public boolean isBubbleAbsent(String name) {
        return isGone(bubbleInList(name));
    }

    @Step("Check {0} is shown as the organizer")
    public boolean isOrganizer(User user) {
        return isVisibleWithin(userUnder("organizer", user.displayName()), 20);
    }

    @Step("Check {0} is listed under Members")
    public boolean isMember(User user) {
        return isVisibleWithin(userUnder("member", user.displayName()), 20);
    }

    @Step("Open the delete confirmation of the open bubble")
    public void startDelete() {
        click(MORE_ACTIONS, "Bubble 'Other actions' menu");
        click(DELETE_ITEM, "'Delete bubble' menu item");
        visible(DELETE_CONFIRM, "'Delete' confirmation button");
    }

    @Step("Confirm the deletion")
    public void confirmDelete() {
        click(DELETE_CONFIRM, "'Delete' confirmation button");
    }

    @Step("Cancel the deletion")
    public void cancelDelete() {
        click(DELETE_CANCEL, "'Cancel' button of the delete dialog");
        isGone(DELETE_CONFIRM);
    }

    @Step("Delete the open bubble")
    public void deleteOpenBubble() {
        startDelete();
        confirmDelete();
    }

    @Step("Open the bubble parameters")
    public BubblesPage openSettings() {
        click(MORE_ACTIONS, "Bubble 'Other actions' menu");
        click(SETTINGS_ITEM, "'Bubble parameters' menu item");
        visible(RENAME_INPUT, "Bubble name field in the parameters");
        return this;
    }

    /** Replaces the name the way a user does (select all + type); WebElement.clear() does not update Rainbow's form. */
    @Step("Set the bubble name to '{0}'")
    public BubblesPage setName(String name) {
        WebElement field = visible(RENAME_INPUT, "Bubble name field in the parameters");
        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (!name.isEmpty()) {
            field.sendKeys(name);
        }
        return this;
    }

    @Step("Check Apply is enabled")
    public boolean isApplyEnabled() {
        return isEnabled(APPLY, "'Apply' button");
    }

    @Step("Click Apply")
    public void apply() {
        click(APPLY, "'Apply' button");
        isGone(RENAME_INPUT);
    }

    @Step("Close the bubble parameters")
    public void closeSettings() {
        click(SETTINGS_CLOSE, "'Close' button of the parameters");
        isGone(RENAME_INPUT);
    }

    @Step("Check the open bubble is named '{0}'")
    public boolean isOpenBubbleNamed(String name) {
        return isVisibleWithin(openBubbleHeader(name), 15);
    }

    @Step("Search Rainbow for '{0}' and check it is found")
    public boolean isFoundBySearch(String name) {
        WebElement box = visible(GLOBAL_SEARCH, "Global 'People, bubbles...' search");
        box.click();
        box.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        box.sendKeys(name);
        // results are plain text rows; the input's own value is not a text node, so it cannot match
        return isVisibleWithin(By.xpath("//*[not(self::input)][normalize-space(text())=\"" + name + "\"]"), 10);
    }

    /** Best-effort cleanup used by test teardown: never throws, so it cannot mask the test result. */
    public void deleteQuietly(String name) {
        try {
            // right after creation the bubble is already open; otherwise open it from the list first
            if (!isVisibleWithin(openBubbleHeader(name), 3)) {
                click(bubbleInList(name), "Bubble '" + name + "'");
            }
            deleteOpenBubble();
            isBubbleAbsent(name);
        } catch (RuntimeException e) {
            System.err.println("Cleanup: could not delete bubble '" + name + "': " + e.getMessage());
        }
    }
}
