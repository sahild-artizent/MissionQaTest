package mission;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import mission.config.Config;
import mission.context.TestContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Hook {

    private static final Logger LOG = LoggerFactory.getLogger(Hook.class);

    private final TestContext context;

    public Hook(TestContext context) {
        this.context = context;
    }

    @Before("@UI")
    public void startBrowser() {
        context.setDriver(BrowserSetup.create(Config.get("Browser")));
    }

    @After("@UI")
    public void closeBrowser(Scenario scenario) {
        if (!context.hasDriver()) {
            return;
        }
        if (scenario.isFailed()) {
            attachScreenshot(scenario);
        }
        try {
            context.getDriver().quit();
        } catch (RuntimeException e) {
            LOG.warn("Could not quit the browser after '{}'", scenario.getName(), e);
        }
    }

    // a broken screenshot must not hide the scenario's own failure
    private void attachScreenshot(Scenario scenario) {
        try {
            byte[] png = ((TakesScreenshot) context.getDriver()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", scenario.getName());
        } catch (RuntimeException e) {
            LOG.warn("Could not attach a screenshot for '{}'", scenario.getName(), e);
        }
    }
}
