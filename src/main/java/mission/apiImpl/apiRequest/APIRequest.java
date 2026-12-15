package mission.apiImpl.apiRequest;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import mission.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static io.restassured.RestAssured.given;

public class APIRequest {

    private static final Logger LOG = LoggerFactory.getLogger(APIRequest.class);
    private static final AtomicBoolean KEYLESS_WARNED = new AtomicBoolean();

    private final RequestSpecification spec = buildSpec();

    public RequestSpecification request() {
        return given().spec(spec);
    }

    private static RequestSpecification buildSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(Config.get("API_URL"))
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON);
        Optional<String> apiKey = Config.apiKey();
        if (apiKey.isPresent()) {
            builder.addHeader("x-api-key", apiKey.get());
        } else if (KEYLESS_WARNED.compareAndSet(false, true)) {
            LOG.warn("No reqres API key set, using the keyless demo tier (lower rate limit). "
                    + "Set REQRES_API_KEY or -Dreqres.api.key to use your own key");
        }
        return builder.build();
    }
}
