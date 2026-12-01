package at.htl.api;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.exception.ConstraintViolationException;

/**
 * A database constraint failed: a unique value already exists (e-mail, table number, name)
 * or a row is still referenced (e.g. deleting an area that still has tables).
 * That is a conflict caused by the request, so answer 409 instead of 500.
 */
@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    @Override
    public Response toResponse(PersistenceException e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof ConstraintViolationException violation) {
                // PostgreSQL error codes: 23505 unique, 23503 foreign key, 23502 not null
                String state = violation.getSQLState() == null ? "" : violation.getSQLState();
                String message = switch (state) {
                    case "23505" -> "Ein Wert ist schon vergeben (z. B. E-Mail, Name oder Tischnummer)";
                    case "23503" -> "Der Eintrag wird noch verwendet und kann nicht gelöscht werden";
                    case "23502" -> "Ein Pflichtfeld fehlt";
                    default -> "Die Daten verletzen eine Regel der Datenbank";
                };
                return Response.status(Response.Status.CONFLICT)
                        .type(MediaType.TEXT_PLAIN_TYPE.withCharset("UTF-8"))
                        .entity(message)
                        .build();
            }
        }
        return Response.serverError().build();
    }
}
