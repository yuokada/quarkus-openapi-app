package io.github.yuokada.sample;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.contains;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
class PlayerValidationResourceTest {
    private static final String PATH = "/v1/api/players/validate";

    @Test
    void acceptsValidNamesAndLengthBoundaries() {
        for (String name : new String[]{"Alice", "abcd", "a".repeat(64)}) {
            post(Map.of("name", name)).statusCode(204).body(is(""));
        }
    }

    @Test
    void rejectsMissingName() {
        assertViolation(Map.of(), "name");
    }

    @Test
    void rejectsBlankAndOutOfRangeNames() {
        for (String name : new String[]{"    ", "\u3000".repeat(4), "abc", "a".repeat(65)}) {
            assertViolation(Map.of("name", name), "name");
        }
    }

    @Test
    void rejectsNonStringNames() {
        assertViolation(Map.of("name", true), "name");
        assertViolation(Map.of("name", 1234), "name");
    }

    @Test
    void rejectsJsonNullBody() {
        assertViolation("null", "body");
    }

    @Test
    void rejectsMalformedJson() {
        post("{").statusCode(400);
    }

    @Test
    void openApiDescribesRequestAndResponses() {
        given()
            .when().get("/q/openapi?format=json")
            .then()
            .statusCode(200)
            .body("paths.'%s'.post.responses.'204'".formatted(PATH), notNullValue())
            .body("paths.'%s'.post.responses.'400'".formatted(PATH), notNullValue())
            .body("paths.'%s'.post.requestBody.required".formatted(PATH), is(true));
    }

    private static void assertViolation(Object body, String field) {
        post(body).statusCode(400)
            .contentType(ContentType.JSON)
            .body("error", is("validation_failed"))
            .body("fields", contains(field));
    }

    private static ValidatableResponse post(Object body) {
        var request = given().contentType(ContentType.JSON);
        if (body instanceof String json) {
            request.body(json);
        } else {
            request.body(body);
        }
        return request.when().post(PATH).then();
    }
}
