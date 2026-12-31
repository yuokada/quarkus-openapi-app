package io.github.yuokada.sample.api;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.yuokada.sample.api.model.PlayerValidationError;
import io.github.yuokada.sample.api.model.PlayerValidationRequest;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/v1/api/players/validate")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PlayerValidationResource {
    private final Validator validator;

    @Inject
    public PlayerValidationResource(Validator validator) {
        this.validator = validator;
    }

    @POST
    @Operation(summary = "Validate a player name without saving it")
    @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
        schema = @Schema(implementation = PlayerValidationRequest.class)))
    @APIResponse(responseCode = "204", description = "The player name is valid")
    @APIResponse(responseCode = "400", description = "Invalid input. A readable JSON body gets the error below; malformed JSON uses Quarkus error handling.",
        content = @Content(mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(implementation = PlayerValidationError.class)))
    public Response validate(JsonNode body) {
        if (body == null || !body.isObject()) {
            return invalid(List.of("body"));
        }
        JsonNode name = body.path("name");
        if (!name.isTextual() || name.textValue().codePoints()
            .allMatch(character -> Character.isWhitespace(character) || Character.isSpaceChar(character))) {
            return invalid(List.of("name"));
        }

        List<String> fields = validator.validate(new PlayerValidationRequest(name.textValue())).stream()
            .map(violation -> violation.getPropertyPath().toString())
            .distinct()
            .sorted()
            .toList();

        return fields.isEmpty() ? Response.noContent().build() : invalid(fields);
    }

    private static Response invalid(List<String> fields) {
        return Response.status(Response.Status.BAD_REQUEST)
            .entity(new PlayerValidationError("validation_failed", fields))
            .build();
    }
}
