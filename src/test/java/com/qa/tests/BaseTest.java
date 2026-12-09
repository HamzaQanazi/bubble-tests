package com.qa.tests;

import com.qa.factory.DriverFactory;
import com.qa.listeners.AllureListener;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One main browser per test (User A in the bubble tests). Multi-user tests open extra browsers
 * with {@link #openExtraBrowser(String)}; every browser is quit after the test, pass or fail.
 *
 * alwaysRun = true on the configuration methods: without it TestNG skips them when a run is
 * filtered by groups (-Dgroups=... or a suite with &lt;groups&gt;).
 */
@Listeners(AllureListener.class)
public abstract class BaseTest {

    protected WebDriver driver;
    private final Map<String, WebDriver> extraBrowsers = new LinkedHashMap<>();
    private String browser;

    public WebDriver getDriver() {
        return driver;
    }

    /** Every open browser by label ("main" first): the failure listener screenshots all of them. */
    public Map<String, WebDriver> getOpenDrivers() {
        Map<String, WebDriver> all = new LinkedHashMap<>();
        if (driver != null) {
            all.put("main", driver);
        }
        all.putAll(extraBrowsers);
        return all;
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void startBrowser(@Optional("firefox") String browser) {
        // -Dbrowser=chrome on the command line wins over the testng.xml parameter
        this.browser = System.getProperty("browser", browser);
        driver = newBrowser();
    }

    /** A second (third...) browser for another user, quit automatically after the test. */
    protected WebDriver openExtraBrowser(String label) {
        WebDriver extra = newBrowser();
        extraBrowsers.put(label, extra);
        return extra;
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowsers() {
        extraBrowsers.values().forEach(BaseTest::quitQuietly);
        extraBrowsers.clear();
        quitQuietly(driver);
        driver = null;
    }

    private WebDriver newBrowser() {
        boolean headless = Boolean.getBoolean("headless");
        WebDriver created = DriverFactory.create(browser, headless);
        if (!headless) {
            created.manage().window().maximize();
        }
        return created;
    }

    private static void quitQuietly(WebDriver d) {
        if (d == null) {
            return;
        }
        try {
            d.quit();
        } catch (RuntimeException e) {
            // one browser failing to close must not stop the others from closing
            System.err.println("Could not quit browser: " + e.getMessage());
        }
    }
}
