package mission;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class BasePage {

    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By CART_LINK = By.className("shopping_cart_link");

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    protected <T> T waitFor(ExpectedCondition<T> condition, String failureMessage) {
        return waitFor(condition, () -> failureMessage);
    }

    protected <T> T waitFor(ExpectedCondition<T> condition, Supplier<String> failureMessage) {
        return new WebDriverWait(driver, TIMEOUT).withMessage(failureMessage).until(condition);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    protected void click(WebElement element, String name) {
        waitFor(ExpectedConditions.elementToBeClickable(element), name + " is not clickable").click();
    }

    protected void click(By locator, String failureMessage) {
        waitFor(ExpectedConditions.elementToBeClickable(locator), failureMessage).click();
    }

    protected void type(WebElement element, String text, String fieldName) {
        WebElement field = waitFor(ExpectedConditions.visibilityOf(element), fieldName + " field is not visible");
        field.clear();
        field.sendKeys(text);
    }

    protected String textOf(WebElement element, String name) {
        return waitFor(ExpectedConditions.visibilityOf(element), name + " is not visible").getText();
    }

    protected List<String> textsOf(List<WebElement> elements) {
        return elements.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    protected static BigDecimal money(String text) {
        return new BigDecimal(text.substring(text.indexOf('$') + 1).trim());
    }

    // the badge can lag behind the last click, so give it time to reach the expected value
    public void waitForCartCount(int expected) {
        ExpectedCondition<?> condition = expected == 0
                ? ExpectedConditions.invisibilityOfElementLocated(CART_BADGE)
                : ExpectedConditions.textToBe(CART_BADGE, String.valueOf(expected));
        waitFor(condition, () -> "Cart badge should show " + expected + " but shows " + describeCartBadge());
    }

    public int cartCount() {
        String text = cartBadgeText();
        if (text.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Cart badge text is not a number: '" + text + "'", e);
        }
    }

    private String cartBadgeText() {
        List<WebElement> badge = driver.findElements(CART_BADGE);
        return badge.isEmpty() ? "" : badge.get(0).getText().trim();
    }

    private String describeCartBadge() {
        String text = cartBadgeText();
        return text.isEmpty() ? "no badge (empty cart)" : "'" + text + "'";
    }

    protected void clickCartLink() {
        click(CART_LINK, "Cart icon in the header is not clickable");
    }
}
