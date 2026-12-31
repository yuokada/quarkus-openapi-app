package io.github.yuokada.rest.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.yuokada.rest.service.LocalMockJsonServer;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.main.Launch;
import io.quarkus.test.junit.main.LaunchResult;
import io.quarkus.test.junit.main.QuarkusMainTest;
import org.junit.jupiter.api.Test;

@QuarkusMainTest
@QuarkusTestResource(value = LocalMockJsonServer.class, restrictToAnnotatedClass = true)
class TeamsCommandTest {
    @Test
    @Launch({})
    void listsTeamsUsingTheGeneratedClient(LaunchResult result) throws Exception {
        var teams = new ObjectMapper().readTree(result.getOutput());
        assertEquals(1, teams.size());
        assertEquals("Example team", teams.get(0).get("name").asText());
        assertEquals(3.1, teams.get(0).get("at_bats").asDouble());
    }

    @Test
    @Launch("--help")
    void showsCommandHelp(LaunchResult result) {
        assertTrue(result.getOutput().contains("Usage: teams"));
    }
}
