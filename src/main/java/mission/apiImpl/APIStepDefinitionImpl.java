package mission.apiImpl;

import io.restassured.response.Response;
import mission.apiImpl.apiRequest.APIRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class APIStepDefinitionImpl {

    private static final Logger LOG = LoggerFactory.getLogger(APIStepDefinitionImpl.class);

    private final APIRequest apiRequest = new APIRequest();
    private String lastCall = "no request sent";

    public Response getUsers() {
        return log("GET /users", apiRequest.request().get("/users"));
    }

    public Response getUsers(int page) {
        return log("GET /users?page=" + page,
                apiRequest.request().queryParam("page", page).get("/users"));
    }

    public Response getUsersWithDelay(int page, int delaySeconds) {
        return log("GET /users?page=" + page + "&delay=" + delaySeconds,
                apiRequest.request().queryParam("page", page).queryParam("delay", delaySeconds).get("/users"));
    }

    public Response getUserById(int userId) {
        return log("GET /users/" + userId, apiRequest.request().get("/users/{id}", userId));
    }

    public Response createUser(String name, String job) {
        return log("POST /users", apiRequest.request().body(Map.of("name", name, "job", job)).post("/users"));
    }

    public Response login(Map<String, String> body) {
        return log("POST /login", apiRequest.request().body(body).post("/login"));
    }

    public String lastCall() {
        return lastCall;
    }

    private Response log(String call, Response response) {
        lastCall = call;
        LOG.info("{} -> {} ({} ms)", call, response.getStatusCode(), response.getTime());
        return response;
    }
}
