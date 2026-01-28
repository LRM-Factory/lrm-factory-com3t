package com.senolys.com3t.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.boot.actuate.info.MapInfoContributor;

import java.util.HashMap;
import java.util.Map;

public class ActuatorConfig {
    @Bean
    public InfoContributor getInfoContributor() {
        Map<String, Object> details = new HashMap<>();
        details.put("application", "Com3t Server");
        details.put("description", "Com3t Server for data management and analysis");

        Map<String, Object> infoMap = new HashMap<>();
        infoMap.put("app-details", details);

        return new MapInfoContributor(infoMap);
    }
}
