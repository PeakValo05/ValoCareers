package com.careers.valo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainEngine {

    @GetMapping("/Jobs")
    public String mainEngine() {
        return "main-engine";
    }
    
}
