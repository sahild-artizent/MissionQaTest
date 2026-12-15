package mission.webImpl;

import mission.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String url) {
        driver.get(url);
        waitFor(ExpectedConditions.visibilityOf(loginButton),
                () -> "Login page did not load from " + url + ". Current URL: " + currentUrl());
        return this;
    }

    public ProductsPage login(String user, String password) {
        type(usernameField, user, "Username");
        type(passwordField, password, "Password");
        click(loginButton, "Login button");
        return new ProductsPage(driver);
    }
}
