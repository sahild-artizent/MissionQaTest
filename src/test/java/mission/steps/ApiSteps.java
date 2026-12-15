package mission.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import mission.apiImpl.APIStepDefinitionImpl;
import mission.context.TestContext;
import org.testng.Assert;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class ApiSteps {

    private static final int DELAY_SECONDS = 3;

    private final TestContext context;
    private final APIStepDefinitionImpl api = new APIStepDefinitionImpl();

    public ApiSteps(TestContext context) {
        this.context = context;
    }

    @Given("I get the default list of users for on 1st page")
    public void iGetTheDefaultListOfUsers() {
        Response response = api.getUsers();
        assertStatus(response, 200);
        Assert.assertEquals(response.jsonPath().getInt("page"), 1,
                "Default user list should start on page 1. Response body: " + response.getBody().asString());
        context.setResponse(response);
    }

    @When("I get the list of all users within every page")
    public void iGetTheListOfAllUsers() {
        int totalPages = context.getResponse().jsonPath().getInt("total_pages");
        for (int page = 1; page <= totalPages; page++) {
            Response response = api.getUsers(page);
            assertStatus(response, 200);
            context.getUserIds().addAll(response.jsonPath().getList("data.id", Integer.class));
        }
    }

    @Then("I should see total users count equals the number of user ids")
    public void iShouldMatchTotalCount() {
        int total = context.getResponse().jsonPath().getInt("total");
        Assert.assertEquals(context.getUserIds().size(), total, "Number of user ids collected from every page should equal 'total' from page 1");
    }

    @When("I make a search for user {int}")
    public void iMakeASearchForUser(int userId) {
        context.setResponse(api.getUserById(userId));
    }

    @Then("I should see the following user data")
    public void iShouldSeeFollowingUserData(DataTable dataTable) {
        Response response = context.getResponse();
        assertStatus(response, 200);
        Map<String, String> expected = Tables.singleRow(dataTable, "user data");
        for (Map.Entry<String, String> field : expected.entrySet()) {
            Assert.assertEquals(response.jsonPath().getString("data." + field.getKey()), field.getValue(),
                    "User field '" + field.getKey() + "' in " + api.lastCall());
        }
    }

    @Then("I receive error code {int} in response")
    public void iReceiveErrorCodeInResponse(int expectedCode) {
        assertStatus(context.getResponse(), expectedCode);
    }

    @When("^I create a user with following (\\S+) (\\S+)$")
    public void iCreateUserWithFollowing(String name, String job) {
        context.getSentData().put("name", name);
        context.getSentData().put("job", job);
        context.setResponse(api.createUser(name, job));
    }

    @Then("response should contain the following data")
    public void responseShouldContainTheFollowingData(DataTable dataTable) {
        Response response = context.getResponse();
        assertStatus(response, 201);
        JsonPath json = response.jsonPath();
        for (String field : dataTable.row(0)) {
            Assert.assertNotNull(json.get(field),
                    "'" + field + "' is missing from the create user response: " + response.getBody().asString());
            if (context.getSentData().containsKey(field)) {
                Assert.assertEquals(json.getString(field), context.getSentData().get(field),
                        "'" + field + "' in the create user response should match what was sent");
            }
        }
    }

    @When("I login with the following data")
    public void iLoginWithFollowingData(DataTable dataTable) {
        Map<String, String> row = Tables.singleRow(dataTable, "login data");
        Map<String, String> body = new HashMap<>();
        body.put("email", row.get("Email"));
        String password = row.get("Password");
        if (password != null && !password.isBlank()) {
            body.put("password", password);
        }
        context.getSentData().putAll(body);
        context.setResponse(api.login(body));
    }

    @Then("I should get a response code of {int}")
    public void iShouldGetAResponseCodeOf(int expectedCode) {
        Response response = context.getResponse();
        assertStatus(response, expectedCode);
        if (expectedCode == 200 && context.getSentData().containsKey("email")) {
            String token = response.jsonPath().getString("token");
            Assert.assertTrue(token != null && !token.isBlank(),
                    "Successful login should return a token, but the response was: " + response.getBody().asString());
        }
    }

    @Then("I should see the following response message:")
    public void iShouldSeeTheFollowingResponseMessage(List<String> lines) {
        for (String line : lines) {
            String[] parts = line.split(":", 2);
            Assert.assertEquals(parts.length, 2,
                    "Response message row should look like \"key\": \"value\" but was: " + line);
            String key = parts[0].replace("\"", "").trim();
            String expected = parts[1].replace("\"", "").trim();
            Assert.assertEquals(context.getResponse().jsonPath().getString(key), expected,
                    "'" + key + "' in the response body " + context.getResponse().getBody().asString());
        }
    }

    @When("I wait for the user list to load")
    public void iWaitForUserListToLoad() {
        Response first = api.getUsersWithDelay(1, DELAY_SECONDS);
        assertStatus(first, 200);
        Assert.assertTrue(first.getTime() >= DELAY_SECONDS * 1000L,
                "Expected a delay of at least " + DELAY_SECONDS + "s but got " + first.getTime() + "ms");
        context.getUserIds().addAll(first.jsonPath().getList("data.id", Integer.class));

        int totalPages = first.jsonPath().getInt("total_pages");
        for (int page = 2; page <= totalPages; page++) {
            Response response = api.getUsersWithDelay(page, DELAY_SECONDS);
            assertStatus(response, 200);
            context.getUserIds().addAll(response.jsonPath().getList("data.id", Integer.class));
        }
    }

    @Then("I should see that every user has a unique id")
    public void iShouldSeeThatEveryUserHasAUniqueId() {
        List<Integer> ids = context.getUserIds();
        Assert.assertFalse(ids.isEmpty(), "No user ids were collected from the delayed user list");
        Assert.assertEquals(new HashSet<>(ids).size(), ids.size(), "Duplicate user IDs found in " + ids);
    }

    private void assertStatus(Response response, int expected) {
        Assert.assertEquals(response.getStatusCode(), expected,
                "Status code of " + api.lastCall() + ". Response body: " + response.getBody().asString());
    }
}
