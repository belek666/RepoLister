package com.example.RepoLister;

record GithubRepo(
        String name,
        boolean fork,
        GithubOwner owner) {
}
