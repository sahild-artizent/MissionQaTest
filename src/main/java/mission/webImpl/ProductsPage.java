package mission.webImpl;

import mission.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductsPage extends BasePage {

    private static final By TITLE = By.cssSelector("[data-test='title']");
    private static final String ADD_BUTTON =
            "//div[@data-test='inventory-item-name' and text()='%s']/ancestor::div[@data-test='inventory-item']//button";

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        try {
            return waitFor(ExpectedConditions.textToBe(TITLE, "Products"), "Products page title did not appear");
        } catch (TimeoutException e) {
            return false;
        }
    }

    public ProductsPage addItem(String itemName) {
        click(By.xpath(String.format(ADD_BUTTON, itemName)),
                "No clickable 'Add to cart' button for product '" + itemName + "' on the products page");
        return this;
    }

    public ShoppingBagPage openCart() {
        clickCartLink();
        return new ShoppingBagPage(driver);
    }
}
