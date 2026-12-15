package io.github.eggy03.papertrail.api.exceptions.mapper;

import io.github.eggy03.papertrail.api.annotation.UTCClock;
import io.github.eggy03.papertrail.api.exceptions.entity.ErrorResponse;
import io.quarkus.arc.ArcUndeclaredThrowableException;
import jakarta.persistence.EntityExistsException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;

import java.time.Clock;

@Provider
@Slf4j
public class ArcUndeclaredThrowableExceptionMapper implements ExceptionMapper<ArcUndeclaredThrowableException> {

    private final @NonNull Clock clock;
    @Context
    UriInfo uriInfo;

    public ArcUndeclaredThrowableExceptionMapper(@NonNull @UTCClock Clock clock) {
        this.clock = clock;
    }

    @Override
    public Response toResponse(ArcUndeclaredThrowableException e) {

        // ConstraintViolationException is wrapped in RollbackException which is wrapped in ArcUndeclaredThrowableException
        // Since Quarkus 4, there's an EntityExistsException in between, so we map that instead
        if (e.getCause().getCause() instanceof EntityExistsException eee) {
            return eeeResponse(eee);
        }

        return genericResponse(e);
    }

    private Response eeeResponse(EntityExistsException eee) {
        ErrorResponse errorResponse = new ErrorResponse(
                Response.Status.CONFLICT.getStatusCode(),
                eee.getClass().getSimpleName(),
                eee.getMessage() == null ? "N/A" : eee.getMessage(),
                clock.instant(),
                uriInfo.getPath() == null ? "N/A" : uriInfo.getPath()
        );

        return Response
                .status(Response.Status.CONFLICT)
                .entity(errorResponse)
                .build();
    }

    private Response genericResponse(ArcUndeclaredThrowableException e) {

        log.warn("Exception from a generated arc class", e);

        ErrorResponse errorResponse = new ErrorResponse(
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                e.getClass().getSimpleName(),
                e.getMessage() == null ? "N/A" : e.getMessage(),
                clock.instant(),
                uriInfo.getPath() == null ? "N/A" : uriInfo.getPath()
        );

        return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorResponse)
                .build();
    }
}
