package mission.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import mission.BasePage;
import mission.config.Config;
import mission.context.TestContext;
import mission.webImpl.CheckoutOverviewPage;
import mission.webImpl.CheckoutPage;
import mission.webImpl.LoginPage;
import mission.webImpl.ProductsPage;
import mission.webImpl.ShoppingBagPage;
import org.testng.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

public class UiSteps {

    private final TestContext context;
    private LoginPage loginPage;
    private ProductsPage productsPage;
    private ShoppingBagPage shoppingBagPage;
    private CheckoutPage checkoutPage;
    private CheckoutOverviewPage overviewPage;
    private BasePage currentPage;

    public UiSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the home page")
    public void iAmOnTheHomePage() {
        loginPage = new LoginPage(context.getDriver()).open(Config.get("url"));
    }

    @When("I login in with the following details")
    public void login(DataTable dataTable) {
        Map<String, String> user = Tables.singleRow(dataTable, "login details");
        productsPage = loginPage.login(user.get("userName"), user.get("Password"));
        Assert.assertTrue(productsPage.isDisplayed(),
                "Products page did not open after logging in as '" + user.get("userName") + "'. Current URL: "
                        + productsPage.currentUrl());
        currentPage = productsPage;
    }

    @When("I add the following items to the basket")
    public void addItems(List<String> items) {
        for (String item : items) {
            productsPage.addItem(item);
            context.getItemsInCart().add(item);
        }
    }

    @Then("I should see {int} items added to the shopping cart")
    public void verifyCartCount(int expectedCount) {
        currentPage.waitForCartCount(expectedCount);
        Assert.assertEquals(currentPage.cartCount(), expectedCount,
                "Cart badge count, expected items " + context.getItemsInCart());
    }

    @When("I click on the shopping cart")
    public void openCart() {
        shoppingBagPage = productsPage.openCart();
        currentPage = shoppingBagPage;
    }

    @Then("I verify that the QTY count for each item should be {int}")
    public void verifyItemQuantity(int qty) {
        List<String> names = shoppingBagPage.getItemNames();
        assertSameItems(names, context.getItemsInCart(), "Items in the cart");
        List<Integer> quantities = shoppingBagPage.getItemQuantities();
        Assert.assertEquals(quantities.size(), names.size(),
                "Every cart row should have a quantity. Rows: " + names + ", quantities: " + quantities);
        for (int i = 0; i < names.size(); i++) {
            Assert.assertEquals((int) quantities.get(i), qty, "Quantity of '" + names.get(i) + "' in the cart");
        }
    }

    @When("I remove the following item:")
    public void removeItem(List<String> items) {
        for (String item : items) {
            shoppingBagPage.removeItem(item);
            context.getItemsInCart().remove(item);
        }
    }

    @When("I click on the CHECKOUT button")
    public void checkout() {
        checkoutPage = shoppingBagPage.checkout();
    }

    @When("I type {string} for First Name")
    public void enterFirstName(String firstName) {
        checkoutPage.enterFirstName(firstName);
    }

    @When("I type {string} for Last Name")
    public void enterLastName(String lastName) {
        checkoutPage.enterLastName(lastName);
    }

    @When("I type {string} for ZIP\\/Postal Code")
    public void enterZipPostalCode(String zip) {
        checkoutPage.enterZipPostalCode(zip);
    }

    @When("I click on the CONTINUE button")
    public void continueCheckout() {
        overviewPage = checkoutPage.clickContinue();
    }

    @Then("Item total will be equal to the total of items on the list")
    public void verifyItemTotal() {
        assertSameItems(overviewPage.getItemNames(), context.getItemsInCart(), "Items on the overview page");
        assertMoney(overviewPage.getItemTotal(), overviewPage.getSumOfItemPrices(),
                "Item total does not match the sum of item prices");
    }

    @Then("a Tax rate of {bigdecimal} % is applied to the total")
    public void verifyTax(BigDecimal taxPercent) {
        BigDecimal itemTotal = overviewPage.getItemTotal();
        BigDecimal expectedTax = itemTotal.multiply(taxPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        assertMoney(overviewPage.getTax(), expectedTax,
                "Tax at " + taxPercent + "% of item total $" + itemTotal);
        assertMoney(overviewPage.getTotal(), itemTotal.add(expectedTax),
                "Total should be item total $" + itemTotal + " plus " + taxPercent + "% tax $" + expectedTax);
    }

    private static void assertSameItems(List<String> actual, List<String> expected, String what) {
        Assert.assertEqualsNoOrder(actual.toArray(), expected.toArray(), what + " " + actual + " should be " + expected);
    }

    private static void assertMoney(BigDecimal actual, BigDecimal expected, String message) {
        Assert.assertEquals(actual.setScale(2, RoundingMode.HALF_UP), expected.setScale(2, RoundingMode.HALF_UP), message);
    }
}
