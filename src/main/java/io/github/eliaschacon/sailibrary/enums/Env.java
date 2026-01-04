package io.github.eliaschacon.sailibrary.enums;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
public enum Env {
    SAI_API_KEY("Api Key"),
    SAI_API_BASE_URL("Api Base Url");

    private final String description;

    Env(final String description) {
        this.description = description;
    }

    public String getEnvValue() {
        return System.getenv(this.name());
    }

    public static String getEnvValue(final String name) {
        try {
            final var env = Env.valueOf(name);
            return env.getEnvValue();
        } catch (IllegalArgumentException e) {
            log.error("Environment variable {} not found.", name);
            return null;
        }
    }
}
