package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class OrderItemResourceTest {

    private static final String PATH = "/order-items";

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
    void getByCompositeIdReturnsEntity() {
        given()
            .when().get(PATH + "/1/1")
            .then()
            .statusCode(200)
            .body("orderId", is(1))
            .body("menuItemId", is(1))
            .body("quantity", is(2));
    }

    @Test
    void getByCompositeIdNotFound() {
        given()
            .when().get(PATH + "/99999/99999")
            .then()
            .statusCode(404);
    }

    @Test
    void createUpdateDelete() {
        // Position (Order 1, MenuItem 2) existiert in import.sql noch nicht
        given()
            .contentType(ContentType.JSON)
            .body("{\"orderId\":1,\"menuItemId\":2,\"quantity\":1,\"unitPrice\":21.00,\"note\":\"ohne Salat\"}")
            .when().post(PATH)
            .then()
            .statusCode(201)
            .body("orderId", is(1))
            .body("menuItemId", is(2));

        given()
            .contentType(ContentType.JSON)
            .body("{\"orderId\":1,\"menuItemId\":2,\"quantity\":3,\"unitPrice\":21.00,\"note\":\"ohne Salat\"}")
            .when().put(PATH + "/1/2")
            .then()
            .statusCode(200)
            .body("quantity", is(3));

        given()
            .when().delete(PATH + "/1/2")
            .then()
            .statusCode(204);

        given()
            .when().get(PATH + "/1/2")
            .then()
            .statusCode(404);
    }

    @Test
    void getByOrderAndByMenuItem() {
        given().when().get(PATH + "?orderId=1")
            .then().statusCode(200).body("orderId", everyItem(is(1)));

        given().when().get(PATH + "?menuItemId=1")
            .then().statusCode(200).body("menuItemId", everyItem(is(1)));
    }
}
