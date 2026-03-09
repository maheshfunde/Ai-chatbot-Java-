package com.aichatbot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChatWebController {

    @GetMapping({"/", "/chat"})
    public String chatPage() {
        return "chat";
    }
}
