package com.example.RepoLister;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class GithubService {
    private final GithubClient client;

    GithubService(GithubClient client) {
        this.client = client;
    }

    List<RepositoryResponse> getUserRepositories(String username) {
        try {
            return client.getRepositories(username).stream()
                    .filter(repo -> !repo.fork())
                    .map(
                            repo -> new RepositoryResponse(
                                    repo.name(),
                                    repo.owner().login(),
                                    client.getBranches(repo.owner().login(), repo.name()).stream().
                                            map(branch -> new BranchResponse(
                                                    branch.name(),
                                                    branch.commit().sha()
                                            )).toList()
                            )
                    ).toList();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }
    }
}
