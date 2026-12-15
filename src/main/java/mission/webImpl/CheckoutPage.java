package mission.webImpl;

import mission.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckoutPage extends BasePage {

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement zipCodeField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    public CheckoutPage(WebDriver driver) {
        super(driver);
        waitFor(ExpectedConditions.visibilityOf(firstNameField), "Checkout information page did not open");
    }

    public CheckoutPage enterFirstName(String name) {
        type(firstNameField, name, "First Name");
        return this;
    }

    public CheckoutPage enterLastName(String name) {
        type(lastNameField, name, "Last Name");
        return this;
    }

    public CheckoutPage enterZipPostalCode(String code) {
        type(zipCodeField, code, "Zip/Postal Code");
        return this;
    }

    public CheckoutOverviewPage clickContinue() {
        click(continueButton, "Continue button");
        return new CheckoutOverviewPage(driver);
    }
}
