package io.github.yuokada.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

@QuarkusTest
@QuarkusTestResource(value = LocalMockJsonServer.class, restrictToAnnotatedClass = true)
class MockJsonServiceTest {
    @Inject
    @RestClient
    MockJsonService mockJsonService;

    @Test
    void readsTeam() {
        Team team = mockJsonService.getTeamById(1);
        assertEquals(1, team.id());
        assertNotNull(team.urlPath());
        assertNotNull(team.regulationAtBats());
    }

    @Test
    void listsTeams() {
        assertEquals(10, mockJsonService.listTeams().size());
    }

    @Test
    void listsGames() {
        assertEquals(5, mockJsonService.listGames().size());
    }

    @Test
    void readsGame() {
        Game game = mockJsonService.getGameById(1);
        assertEquals(1, game.id());
        assertEquals(LocalDate.of(2014, 3, 1), game.date());
        assertEquals(LocalTime.of(18, 0), game.startTime());
    }

    @Test
    void reportsMissingGame() {
        WebApplicationException error = assertThrows(WebApplicationException.class,
            () -> mockJsonService.getGameById(100000));
        assertEquals(404, error.getResponse().getStatus());
    }
}
