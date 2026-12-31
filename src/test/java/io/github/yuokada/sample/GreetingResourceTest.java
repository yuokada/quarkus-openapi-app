package io.github.yuokada.sample;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
class GreetingResourceTest {
    @Test
    void testHelloEndpoint() {
        given()
            .when().get("/hello")
            .then()
            .statusCode(200)
            .contentType(ContentType.TEXT)
            .body(is("Hello from Quarkus REST"));
    }

    @Test
    void testVersionUsesDefault() {
        given()
            .when().get("/version")
            .then()
            .statusCode(200)
            .contentType(ContentType.TEXT)
            .body(is("unknown"));
    }

    @Test
    void testEnvironmentIsNotExposed() {
        given()
            .when().get("/environment")
            .then()
            .statusCode(404);
    }

    @Test
    void testExistingPlayerEndpoints() {
        for (String path : new String[]{"/v1/api/players", "/v1/api/stub/players"}) {
            given()
                .when().get(path)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", is(10));
        }
    }

    @Test
    void testOpenApiDescribesGreetingEndpoints() {
        given()
            .when().get("/q/openapi?format=json")
            .then()
            .statusCode(200)
            .body("paths.'/hello'.get.responses.'200'.content.'text/plain'.schema.type",
                is("string"))
            .body("paths.'/version'.get.responses.'200'.content.'text/plain'.schema.type",
                is("string"));
    }
}
