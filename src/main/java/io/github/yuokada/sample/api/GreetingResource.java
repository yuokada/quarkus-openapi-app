package io.github.yuokada.sample.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/")
@Produces(MediaType.TEXT_PLAIN)
public class GreetingResource {
    private final String applicationVersion;

    @Inject
    public GreetingResource(
            @ConfigProperty(name = "application.version", defaultValue = "unknown")
            String applicationVersion) {
        this.applicationVersion = applicationVersion;
    }

    @GET
    @Path("/hello")
    @Operation(summary = "Return a plain-text greeting")
    @APIResponse(responseCode = "200", description = "Greeting",
        content = @Content(mediaType = MediaType.TEXT_PLAIN,
            schema = @Schema(type = SchemaType.STRING)))
    public String hello() {
        return "Hello from Quarkus REST";
    }

    @GET
    @Path("/version")
    @Operation(summary = "Return the configured application version")
    @APIResponse(responseCode = "200", description = "Configured application version",
        content = @Content(mediaType = MediaType.TEXT_PLAIN,
            schema = @Schema(type = SchemaType.STRING)))
    public String version() {
        return applicationVersion;
    }
}
