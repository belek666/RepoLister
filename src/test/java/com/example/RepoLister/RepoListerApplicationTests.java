package com.example.RepoLister;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RepoListerApplicationTests {

    @LocalServerPort
    int port;

    static WireMockServer wireMockServer;

    @BeforeAll
    static void setup() {
        wireMockServer = new WireMockServer(
                WireMockConfiguration.options().dynamicPort()
        );
        wireMockServer.start();

        WireMock.configureFor(
                "localhost",
                wireMockServer.port()
        );

        System.setProperty(
                "github.api.url",
                "http://localhost:" + wireMockServer.port()
        );
    }

    @AfterAll
    static void teardown() {
        wireMockServer.stop();
    }


    @Test
    void shouldReturnRepositories() {
        WireMock.stubFor(WireMock.get("/users/test/repos")
                .willReturn(WireMock.okJson("""
                    [{
                      "name": "repo1",
                      "fork": false,
                      "owner": { "login": "test" }
                    }]
                """)));

        WireMock.stubFor(WireMock.get("/repos/test/repo1/branches")
                .willReturn(WireMock.okJson("""
                    [{
                      "name": "main",
                      "commit": { "sha": "abc123" }
                    }]
                """)));

        var client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        var response = client.get()
                .uri("/users/test/repositories")
                .retrieve()
                .toEntity(RepositoryResponse[].class);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assert response.getBody() != null;

        var repo = response.getBody()[0];
        assertThat(repo.repositoryName()).isEqualTo("repo1");
        assertThat(repo.ownerLogin()).isEqualTo("test");
        assertThat(repo.branches().getFirst().name()).isEqualTo("main");
        assertThat(repo.branches().getFirst().lastCommitSha()).isEqualTo("abc123");
    }

    @Test
    void shouldReturn404WhenUserNotFound() {
        WireMock.stubFor(WireMock.get("/users/unknown/repos")
                .willReturn(WireMock.notFound()));

        var client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        var response = client.get()
                .uri("/users/unknown/repositories")
                .exchange((request, res) ->
                        ResponseEntity
                                .status(res.getStatusCode())
                                .body(res.bodyTo(ErrorResponse.class))
                );

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assert response.getBody() != null;
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message()).isEqualTo("User not found");
    }
}
