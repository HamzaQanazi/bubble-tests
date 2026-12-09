# Rainbow Bubble Tests

Selenium 4 + TestNG UI tests for the Rainbow web app (Alcatel-Lucent Enterprise), feature
"Create Bubble and Invite/Remove Members". They use the Page Object pattern and report to Allure. The
structure follows the earlier `Signup Tests` project.

The manual test cases are in [docs/test-cases.csv](docs/test-cases.csv) (36 cases). Each case is one
test method named after its ID (for example `TC_LOG_001_loginWithValidCredentials`), and its TestNG
groups are copied exactly from the CSV "Automation Groups" column.

## Status

| Module | Test class | State |
|---|---|---|
| Login (TC_LOG_001-006) | `LoginTest` | done; all 6 pass on the live site (Chrome and Firefox, headless) |
| Create Bubble (TC_CRB_001-005, 007) | `CreateBubbleTest` | 5 of 6 pass on the live site; TC_CRB_002 (add members) fails while Rainbow's member search is not answering. TC_CRB_006 (name length) was removed because the limit is unknown |
| Invite Members (TC_INV_*) | `InviteMembersTest` | planned |
| Remove Members (TC_REM_*) | `RemoveMembersTest` | planned |
| Edit Bubble (TC_EDT_001, 002, 004) | `EditBubbleTest` | done; all 3 pass on the live site (TC_EDT_003 needs a member, so it waits for the member-search fix) |
| Delete Bubble (TC_DEL_001, 002, 005) | `DeleteBubbleTest` | done; all 3 pass on the live site (TC_DEL_003 and 004 need a member, so they wait for the member-search fix) |

Locators marked `// TODO verify locator` have not been checked against the real page yet.

## Tech stack

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.9+ |
| Selenium WebDriver | 4.38.0 |
| TestNG | 7.11.0 |
| Allure TestNG / Allure Maven plugin | 3.0.0 / 3.1.0 |
| AspectJ weaver (powers Allure `@Step`) | 1.9.26 |

## Project structure

```
Rainbow Bubble Tests
├── pom.xml                       Maven build; the "suite" profile picks the suite file unless -Dgroups is given
├── Jenkinsfile                   checkout -> mvn clean test (SUITE parameter, headless) -> Allure
├── testng-*.xml                  smoke, regression, fast, negative, permissions, multiuser
├── docs/test-cases.csv           the manual test cases
└── src
    ├── main/java/com/qa
    │   ├── config/ConfigReader.java     settings from -D, env vars, then config.properties
    │   ├── config/User.java             User A / B / C credentials and display names
    │   └── pages/
    │       ├── BasePage.java            explicit-wait helpers, stale/intercepted retries, clear timeout messages
    │       ├── LoginPage.java
    │       └── HomePage.java
    └── test
        ├── java/com/qa
        │   ├── factory/DriverFactory.java      chrome | firefox, headless switch
        │   ├── listeners/AllureListener.java   screenshot of every open browser on failure
        │   └── tests/
        │       ├── BaseTest.java               main browser + extra browsers for User B / C, all quit after each test
        │       └── LoginTest.java
        └── resources
            ├── config.example.properties       template (committed)
            └── config.properties               your real values (git-ignored)
```

## Setup

1. Install JDK 17+, Maven, Node.js (Allure 3 needs it) and Chrome and/or Firefox.
2. Prepare three Rainbow accounts. User A owns the bubbles. User B and User C must already be in
   User A's contacts, because the invite tests search for them there. Do this once, by hand.
3. Give the tests the credentials, with either option:
   - **Local file** (git-ignored):

     ```bash
     cp src/test/resources/config.example.properties src/test/resources/config.properties
     ```

     Then fill in `userA.email`, `userA.password`, `userA.displayName`, and the same for B and C.
   - **Environment variables**: take the key, upper-case it and turn dots into underscores, for
     example `USERA_EMAIL`, `USERA_PASSWORD` and `USERB_EMAIL`. Environment variables win over the
     file, and `-Dkey=value` wins over both.

Passwords are never written in code, and the password step is recorded in Allure without its value.

## Run the tests

```bash
mvn clean test                                        # regression suite (the default), Firefox
mvn clean test -Dsuite=testng-smoke.xml               # another suite
mvn clean test -Dsuite=testng-fast.xml                # regression without the multi-user tests
mvn clean test -Dgroups=login                         # one module: login|create|invite|remove|edit|delete
mvn clean test -Dgroups=negative                      # any CSV group works the same way
mvn clean test -Dbrowser=chrome -Dheadless=true       # Chrome, no window (what Jenkins runs)
mvn test -Dtest=LoginTest#TC_LOG_002*                 # a single test
```

Surefire ignores `-Dgroups` when a suite file is set, so `pom.xml` only adds the suite file when
`-Dgroups` is not given.

## How the tests are built

- **Independent tests.** No test depends on another. Each bubble test logs in and creates its own
  fresh bubble in setup, and deletes it in teardown, pass or fail.
- **Login failures skip instead of fail.** Bubble tests log in during `@BeforeMethod`, and TestNG
  reports a test as **skipped** when its setup fails. So a broken login shows up as one failed login
  test plus skipped bubble tests, not as dozens of failures. `dependsOnGroups` is not used, because it
  would break single-module runs like `-Dgroups=invite`.
- **Multi-user tests** open a second browser for User B or C (`BaseTest.openExtraBrowser`) while User
  A stays logged in. On failure every open browser is screenshotted into the report. Tests run one at
  a time because the three accounts are shared.
- **Waits.** Only explicit waits are used, never `Thread.sleep`. `BasePage` re-finds elements inside
  each wait to survive Angular re-renders, and turns timeouts into messages such as
  `Login email field not visible after 20s (By.id: username)`.
- **Login is submitted with Enter.** When Selenium types, the Continue/Connect button keeps
  `aria-disabled="true"` and ignores clicks, so `LoginPage` presses Enter the way a keyboard user does.
- **Locators** use ID (`#username`, `#authPwd`), CSS (`.authWindowContent__inputErrorMessage`) and
  short text-based XPath for buttons, because their ids are generated (`button-<uuid>`).

## Allure report

```bash
mvn allure:serve      # build and open the report
mvn allure:report     # write it to target/site/allure-maven-plugin/index.html
```

Run the tests first, because the report is built from `target/allure-results`. The first run
downloads the Allure CLI into `.allure/`.

## Jenkins

`Jenkinsfile` runs `mvn clean test -Dsuite=testng-<SUITE>.xml -Dheadless=true` and publishes the
Allure report and the JUnit results. You need to set up:

- the Allure Jenkins plugin;
- tools named `Maven3` and `JDK25`, or edit the names in the file;
- three "Username with password" credentials with the ids `rainbow-user-a`, `rainbow-user-b` and
  `rainbow-user-c`.

The display names (`USERA_DISPLAYNAME`, and so on) can be set as job environment variables.
