package com.ahicode.AsyncTaskExecutor.config.web;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Component
public class PublicPathsConfig {

    private final List<String> allowedPaths;

    public PublicPathsConfig() {
        this.allowedPaths = List.of(
                "/api/auth/register",
                "/api/auth/activate",
                "/api/auth/login"
        );
    }
}
