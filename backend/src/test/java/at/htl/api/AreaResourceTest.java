package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class AreaResourceTest {

    private static final String PATH = "/areas";

    @Test
    void getAllReturnsList() {
        given()
                .when().get(PATH)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    void getByIdReturnsEntity() {
        given()
                .when().get(PATH + "/1")
                .then()
                .statusCode(200)
                .body("id", notNullValue());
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
                .body("{\"name\":\"Test-Bereich-NEU\",\"smokingAllowed\":false}")
                .when().post(PATH)
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Test-Bereich-UPD\",\"smokingAllowed\":true}")
                .when().put(PATH + "/" + id)
                .then()
                .statusCode(200)
                .body("name", is("Test-Bereich-UPD"));

        given()
                .when().delete(PATH + "/" + id)
                .then()
                .statusCode(204);

        given()
                .when().get(PATH + "/" + id)
                .then()
                .statusCode(404);
    }
}