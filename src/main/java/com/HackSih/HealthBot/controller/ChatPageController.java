package com.HackSih.HealthBot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChatPageController {

    @GetMapping("/chat-ui")
    public String chatUi() {
        return "chat"; // Refers to chat.html under templates/
    }
}