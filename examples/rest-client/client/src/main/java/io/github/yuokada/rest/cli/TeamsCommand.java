package io.github.yuokada.rest.cli;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.yuokada.rest.generated.api.BmsBasicApiApi;
import io.quarkus.picocli.runtime.annotations.TopCommand;
import jakarta.inject.Inject;
import java.util.concurrent.Callable;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@TopCommand
@Command(name = "teams", mixinStandardHelpOptions = true,
    description = "List teams from the example server as JSON.")
public class TeamsCommand implements Callable<Integer> {
    private final BmsBasicApiApi api;
    private final ObjectMapper mapper;

    @Spec
    CommandSpec spec;

    @Inject
    public TeamsCommand(@RestClient BmsBasicApiApi api, ObjectMapper mapper) {
        this.api = api;
        this.mapper = mapper;
    }

    @Override
    public Integer call() throws JsonProcessingException {
        spec.commandLine().getOut().println(mapper.writeValueAsString(api.listTeams()));
        return 0;
    }
}
