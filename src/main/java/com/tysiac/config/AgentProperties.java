package com.tysiac.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

//Ustawienia agenta
@ConfigurationProperties(prefix = "tysiac.agent")
public record AgentProperties(String modelsDir, String defaultModel) {
}
