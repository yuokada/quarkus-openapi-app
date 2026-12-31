package io.github.yuokada.rest.service;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ServerResourceTest {
    @Test
    void servesSampleTeams() {
        given()
            .when().get("/api/v1/teams")
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", hasSize(12));
    }

    @Test
    void servesTheOpenApiDefinition() {
        given()
            .when().get("/q/openapi?format=json")
            .then()
            .statusCode(200)
            .body("paths.'/api/v1/teams'.get.responses.'200'", notNullValue())
            .body("paths.'/api/v1/teams'.get.operationId", is("listTeams"));
    }
}
