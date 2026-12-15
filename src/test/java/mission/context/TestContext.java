package mission.context;

import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestContext {

    private WebDriver driver;
    private Response response;
    private final List<String> itemsInCart = new ArrayList<>();
    private final List<Integer> userIds = new ArrayList<>();
    private final Map<String, String> sentData = new HashMap<>();

    public WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("No browser started. Is the scenario tagged @UI?");
        }
        return driver;
    }

    public boolean hasDriver() {
        return driver != null;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }

    public List<String> getItemsInCart() {
        return itemsInCart;
    }

    public List<Integer> getUserIds() {
        return userIds;
    }

    public Map<String, String> getSentData() {
        return sentData;
    }
}
