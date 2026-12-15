package mission.webImpl;

import mission.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

public class ShoppingBagPage extends BasePage {

    private static final By CART_LIST = By.className("cart_list");
    private static final String REMOVE_BUTTON =
            "//div[@data-test='inventory-item-name' and text()='%s']/ancestor::div[@class='cart_item']//button";

    @FindBy(className = "cart_item")
    private List<WebElement> cartItems;

    @FindBy(css = ".cart_item [data-test='inventory-item-name']")
    private List<WebElement> itemNames;

    @FindBy(className = "cart_quantity")
    private List<WebElement> itemQuantities;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    public ShoppingBagPage(WebDriver driver) {
        super(driver);
        waitFor(ExpectedConditions.visibilityOfElementLocated(CART_LIST), "Cart page did not open");
    }

    public List<String> getItemNames() {
        return textsOf(itemNames);
    }

    public List<Integer> getItemQuantities() {
        return textsOf(itemQuantities).stream()
                .map(q -> Integer.parseInt(q.trim()))
                .collect(Collectors.toList());
    }

    public ShoppingBagPage removeItem(String itemName) {
        int before = cartItems.size();
        click(By.xpath(String.format(REMOVE_BUTTON, itemName)),
                "No 'Remove' button for '" + itemName + "' in the cart");
        waitFor(ExpectedConditions.numberOfElementsToBe(By.className("cart_item"), before - 1),
                "'" + itemName + "' is still in the cart after clicking Remove");
        return this;
    }

    public CheckoutPage checkout() {
        click(checkoutButton, "Checkout button");
        return new CheckoutPage(driver);
    }
}
