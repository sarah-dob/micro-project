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

    // Erst aktivieren, wenn CustomerServiceImpl.createCustomer/getCustomer/... implementiert sind
    // (aktuell geben sie null zurück).
    //
    // @Test void getByIdReturnsEntity() { ... GET /customers/1 -> 200, firstName == "Anna" }
    // @Test void createUpdateDelete()   { ... POST 201, PUT 200, DELETE 204 }
}
