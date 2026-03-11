package com.ahicode.AsyncTaskExecutor.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Component
public class AllowedPathsConfig {

    private final List<String> allowedPaths;

    public AllowedPathsConfig() {
        this.allowedPaths = List.of(
                "/api/auth/register",
                "/api/auth/activate",
                "/api/auth/login"
        );
    }
}
