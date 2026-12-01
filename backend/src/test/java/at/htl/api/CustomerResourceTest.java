package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class CustomerResourceTest {

    private static final String PATH = "/customers";

    @Test
    void getAllReturnsList() {
        given()
            .when().get(PATH)
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("size()", greaterThanOrEqualTo(1))
            .body("firstName", hasItem("Anna"));
    }

    @Test
    void getByIdReturnsEntity() {
        given()
            .when().get(PATH + "/1")
            .then()
            .statusCode(200)
            .body("firstName", is("Anna"));
    }

    @Test
    void getByIdNotFound() {
        given()
            .when().get(PATH + "/99999")
            .then()
            .statusCode(404);
    }

    @Test
    void createUpdateDelete() {
        int id = given()
            .contentType(ContentType.JSON)
            .body("{\"firstName\":\"Test\",\"lastName\":\"Gast\",\"email\":\"test.gast@example.com\",\"loyaltyPoints\":5,\"registeredSince\":\"2026-01-01\"}")
            .when().post(PATH)
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("firstName", is("Test"))
            .extract().path("id");

        given()
            .contentType(ContentType.JSON)
            .body("{\"firstName\":\"Test\",\"lastName\":\"Stammgast\",\"email\":\"test.gast@example.com\",\"loyaltyPoints\":50,\"registeredSince\":\"2026-01-01\"}")
            .when().put(PATH + "/" + id)
            .then()
            .statusCode(200)
            .body("lastName", is("Stammgast"))
            .body("loyaltyPoints", is(50));

        given()
            .when().delete(PATH + "/" + id)
            .then()
            .statusCode(204);

        given()
            .when().get(PATH + "/" + id)
            .then()
            .statusCode(404);
    }

    @Test
    void createWithoutNameIsRejected() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"lastName\":\"Gast\"}")
            .when().post(PATH)
            .then()
            .statusCode(400);
    }

    @Test
    void duplicateEmailIsConflict() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"firstName\":\"Doppelt\",\"lastName\":\"Gast\",\"email\":\"anna.huber@example.com\"}")
            .when().post(PATH)
            .then()
            .statusCode(409);
    }
}
