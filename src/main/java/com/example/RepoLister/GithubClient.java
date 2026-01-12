package com.example.RepoLister;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
class GithubClient
{
    private final RestClient restClient;

    public GithubClient(RestClient.Builder builder,
     @Value("${github.api.url:https://api.github.com}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public List<GithubRepo> getRepositories(String username) {
        return restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve().body(new ParameterizedTypeReference<>() {
                });
    }

    public List<GithubBranch> getBranches(String owner , String repo) {
        return restClient.get().
                uri("/repos/{owner}/{repo}//branches", owner , repo)
                .retrieve().body(new ParameterizedTypeReference<>() {
                });
    }

}
