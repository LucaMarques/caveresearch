package br.edu.ifpb.caveresearch.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(@NotBlank @Size(max = 100) String login,
                           @NotBlank @Size(max = 72) String senha) { }
