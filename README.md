# QA Automation Assignment

We have added two tests: the first task is API-Test.feature and the second is UI-Test.feature.
- For the API-Test.feature, please visit https://reqres.in/. This should contain all the requirements.
- UI-Test.feature please visit https://www.saucedemo.com/


Please DO use Page objects, make sure the code is reusable and feel free to improve the current code.

**Note: We have intentionally added some bugs for you to debug.**

Please contact the Mission Team if you have any questions.


Good luck!

## Test Automation Framework

- This is a Maven based framework
- `pom.xml` should have everything you need to create and run the tests. Please add further dependencies if you require it.

The following folder `src/test/java/AutomationTest/mission` contains the following class:

- `Hook` - this is the before and after. This launches and kills the browser.
- `RunnerTest` - contains the CucumberOptions which runs the BDD's

The following folder `src/main/java/AutomationTest/mission` contains the following class:

- `BrowserSetup` - This contains the setup of a given browser based on what is set to Browser property within `TestData.properties`


## Steps to execute this project

- Pre-requisites
    - JAVA SDK 17 or higher
    - Maven CLI 3.9 or higher
    - Google Chrome. Selenium Manager downloads the matching driver, so no driver binaries are needed
    - Optional: a reqres.in API key, free at https://reqres.in/

- Steps
    - Clone the project to local
    - Go to command line or any IDE that supports JAVA & Maven dependencies
    - Execute the command: `mvn clean test`
    - Without a key the API tests use the reqres.in keyless demo tier (20 requests a minute, a full run uses about 11), and a warning is logged. If you hit `429` or prefer your own quota, set a key. It is never stored in the repo:
        - Windows (PowerShell): `$env:REQRES_API_KEY = "<your key>"`
        - macOS / Linux: `export REQRES_API_KEY=<your key>`
        - or pass it to Maven instead: `mvn clean test -Dreqres.api.key=<your key>`
    - Alternatively, run it from the IDE (see "Running from IntelliJ IDEA" below)
    - Result will be captured in `test-output` folder. Open `test-output/cucumber-reports/cucumber.html` for the Cucumber report; failed UI scenarios have a screenshot attached

- Running from IntelliJ IDEA
    - Open the project with File > Open > `pom.xml` > Open as Project and wait for the Maven import to finish
    - File > Project Structure > Project: set SDK and Language level to 17
    - If classes show as missing, use "Reload All Maven Projects" in the Maven tool window
    - Set the run configuration templates once (IntelliJ does not pick up environment variables set in a terminal):
        - Run > Edit Configurations > Edit configuration templates...
        - Cucumber Java: Glue = `mission`, and optionally Environment variables = `REQRES_API_KEY=<your key>`
        - TestNG: optionally Environment variables = `REQRES_API_KEY=<your key>`
        - Delete any run configurations created before this, as they do not inherit the template
    - Right-click `testng.xml` > Run to run the whole suite (same as `mvn clean test`), or use the green arrow on a feature file or scenario to run just that one

- Running a subset or another browser
    - UI tests only: `mvn clean test "-Dcucumber.filter.tags=@UI"`
    - API tests only: `mvn clean test "-Dcucumber.filter.tags=@API"`
    - Browser is read from the `Browser` property in `src/test/resources/TestData.properties`. Supported values are `chrome` (default), `chromeHeadless`, `edge` and `firefox`
    - Any property in `TestData.properties` can be overridden from the command line, e.g. `mvn clean test -DBrowser=chromeHeadless`

- Troubleshooting
    - `429 rate_limit_exceeded` from reqres.in: without a key the limit is 20 requests a minute, so wait a minute or set a key. A free key allows 250 requests a day (reset at 00:00 UTC)
    - `403 Missing/invalid key`: the key in `REQRES_API_KEY` is wrong or revoked. Fix it, or unset it to run keyless
    - `NoClassDefFoundError: com/sun/jna/FunctionMapper` warning when running a feature file in IntelliJ: the Glue field of the run configuration is empty, set it to `mission`
    - `TestData.properties not found on the classpath`: the project was not imported as Maven, so `src/test/resources` is not on the classpath. Re-open it from `pom.xml`
    - Compile errors such as `cannot access org.openqa.selenium.By` or `release version 17 not supported`: Maven is running on Java older than 17. Check with `mvn -v` and point `JAVA_HOME` at a JDK 17

## Project layout

The class locations listed in the assignment text above are from the original template. The solution is organised as:

- `src/main/java/mission`
    - `BrowserSetup` - creates the WebDriver for the `Browser` property
    - `BasePage` - shared page helpers; every wait goes through `waitFor` with a failure message
    - `webImpl` - page objects for saucedemo.com (login, products, cart, checkout, checkout overview)
    - `apiImpl` - reqres.in API client (`APIStepDefinitionImpl`) and the shared request setup (`apiRequest/APIRequest`)
    - `config/Config` - reads `TestData.properties` from the classpath, with `-D` overrides
- `src/test/java/mission`
    - `RunnerTest` - Cucumber options, run through `testng.xml`
    - `Hook` - starts and quits the browser for `@UI` scenarios and attaches a screenshot on failure
    - `context/TestContext` - per-scenario state shared between step classes (PicoContainer)
    - `steps` - `ApiSteps`, `UiSteps` and the `Tables` helper
- `src/test/resources`
    - `features` - `API-Test.feature`, `UI-Test.feature` and `SampleTest.feature` (a smoke test that the login page loads)
    - `TestData.properties` - browser, site URL and API URL