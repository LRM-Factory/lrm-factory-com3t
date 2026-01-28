package com.senolys.com3t.controller.front;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.SystemHealth;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;

@Controller()
@RequestMapping("/public/")
public class AboutController {

    @Autowired
    private InfoEndpoint infoEndpoint;

    @Autowired
    private HealthEndpoint healthEndpoint;

    @GetMapping("/about")
    public String about(Model model) {
        // Récupérer les informations Git depuis l'actuator
        Map<String, Object> info = infoEndpoint.info();
        if (info.containsKey("git")) {
            model.addAttribute("gitInfo", info.get("git"));
        }

        // Récupérer les informations de santé depuis l'actuator
        Map<String, Object> health = new HashMap<>();
        health.put("status", healthEndpoint.health().getStatus().getCode());

        // Récupérer les composants de santé
        HealthComponent healthComponent = healthEndpoint.health();
        Map<String, HealthComponent> components = new HashMap<>();
        if (healthComponent instanceof SystemHealth) {
            SystemHealth systemHealth = (SystemHealth) healthComponent;
            Map<String, HealthComponent> healthComponents = systemHealth.getComponents();
            if (healthComponents != null) {
                components.putAll(healthComponents);
            }
        }
        health.put("components", components);
        model.addAttribute("healthInfo", health);
        return "about/about";
    }
}
