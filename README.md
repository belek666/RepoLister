# RepoLister

Spring Boot application acting as a proxy to the GitHub REST API.
Provides a single endpoint to list all non-fork repositories of a GitHub user with branches and last
commit SHA.

## Endpoint

```
GET /users/{username}/repositories
```

## Responses:
- 200 OK – list of repositories with branches:
```
[
    {
        "repositoryName": "repo1",
        "ownerLogin": "test",
        "branches": [
            {
                "name": "main",
                "lastCommitSha": "abc123"
            }
        ]
    }
]
```
- 404 Not Found – user does not exist:
```
{
    "status": 404,
    "message": "User not found"
}
```
## Architecture:
- Controller → Service → Client
- All classes in a single package
- Application acts as a proxy
- No pagination, security, caching, or resilience features

## Testing

- Integration tests only
- WireMock used to emulate GitHub API
- Tests retrieval of repositories and branches
- Tests handling of non-existing users


## Notes
 - Uses GitHub REST API v3: https://developer.github.com/v3
 - Designed for simplicity, clarity, and maintainability