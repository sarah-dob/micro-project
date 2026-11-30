package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class RestaurantOrderResourceTest {

    private static final String PATH = "/orders";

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
            .body("{\"status\":\"OPEN\",\"tableId\":1,\"waiterId\":2,\"customerId\":1}")
            .when().post(PATH)
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .extract().path("id");

        given()
            .contentType(ContentType.JSON)
            .body("{\"status\":\"PAID\",\"tableId\":1,\"waiterId\":2,\"customerId\":1}")
            .when().put(PATH + "/" + id)
            .then()
            .statusCode(200)
            .body("status", is("PAID"));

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
