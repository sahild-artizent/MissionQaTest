package mission.webImpl;

import mission.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutOverviewPage extends BasePage {

    @FindBy(css = ".cart_item [data-test='inventory-item-name']")
    private List<WebElement> itemNames;

    @FindBy(css = ".cart_item [data-test='inventory-item-price']")
    private List<WebElement> itemPrices;

    @FindBy(className = "summary_subtotal_label")
    private WebElement itemTotalLabel;

    @FindBy(className = "summary_tax_label")
    private WebElement taxLabel;

    @FindBy(className = "summary_total_label")
    private WebElement totalLabel;

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
        waitFor(ExpectedConditions.visibilityOf(itemTotalLabel),
                "Checkout overview page did not open after clicking Continue. Current URL: " + driver.getCurrentUrl());
    }

    public List<String> getItemNames() {
        return textsOf(itemNames);
    }

    public BigDecimal getSumOfItemPrices() {
        return textsOf(itemPrices).stream()
                .map(BasePage::money)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getItemTotal() {
        return money(textOf(itemTotalLabel, "Item total label"));
    }

    public BigDecimal getTax() {
        return money(textOf(taxLabel, "Tax label"));
    }

    public BigDecimal getTotal() {
        return money(textOf(totalLabel, "Total label"));
    }
}
