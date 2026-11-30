package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class EmployeeResourceTest {

    private static final String PATH = "/employees";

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
            .body("{\"firstName\":\"Test\",\"lastName\":\"Koch\",\"email\":\"test.koch@example.com\",\"hireDate\":\"2025-01-01\",\"hourlyWage\":14.50,\"role\":\"COOK\"}")
            .when().post(PATH)
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .extract().path("id");

        given()
            .contentType(ContentType.JSON)
            .body("{\"firstName\":\"Test\",\"lastName\":\"Chef\",\"email\":\"test.koch@example.com\",\"hireDate\":\"2025-01-01\",\"hourlyWage\":20.00,\"role\":\"MANAGER\"}")
            .when().put(PATH + "/" + id)
            .then()
            .statusCode(200)
            .body("role", is("MANAGER"));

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
