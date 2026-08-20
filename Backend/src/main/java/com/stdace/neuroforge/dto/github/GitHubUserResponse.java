package com.stdace.neuroforge.dto.github;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GitHubUserResponse {
    private String login;
    private Long id;
    private String name;
    private String email;
    private String avatarUrl;
}
