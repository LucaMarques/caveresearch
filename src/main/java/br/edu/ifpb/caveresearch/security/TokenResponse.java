package br.edu.ifpb.caveresearch.security;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) { }
