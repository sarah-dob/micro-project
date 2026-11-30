package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
class ReservationValidationTest {

    private static final String PATH = "/reservations";

    @Test
    void endBeforeStartIsRejected() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"reservedFrom\":\"2026-12-24T20:00:00\",\"reservedTo\":\"2026-12-24T18:00:00\",\"partySize\":2,\"status\":\"CONFIRMED\",\"customerId\":1,\"tableId\":1}")
            .when().post(PATH)
            .then()
            .statusCode(400);
    }

    @Test
    void tooManyGuestsIsRejected() {
        // Table 1 has 2 seats
        given()
            .contentType(ContentType.JSON)
            .body("{\"reservedFrom\":\"2026-12-25T18:00:00\",\"reservedTo\":\"2026-12-25T20:00:00\",\"partySize\":5,\"status\":\"CONFIRMED\",\"customerId\":1,\"tableId\":1}")
            .when().post(PATH)
            .then()
            .statusCode(400);
    }

    @Test
    void doubleBookingIsRejected() {
        // Seed data: table 2 is reserved on 2026-11-30 from 19:00 to 21:00
        given()
            .contentType(ContentType.JSON)
            .body("{\"reservedFrom\":\"2026-11-30T20:00:00\",\"reservedTo\":\"2026-11-30T22:00:00\",\"partySize\":2,\"status\":\"CONFIRMED\",\"customerId\":3,\"tableId\":2}")
            .when().post(PATH)
            .then()
            .statusCode(400);
    }
}
