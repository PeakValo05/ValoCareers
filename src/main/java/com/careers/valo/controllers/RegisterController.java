package com.careers.valo.controllers;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.careers.valo.controllers.models.UserModel;
import com.careers.valo.controllers.services.UserService;


@Controller
public class RegisterController {
    
    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String getSignUpPage(Model model){
        model.addAttribute("user", new UserModel());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") UserModel user) {
        try {
            // Attempt to register the user
            userService.registerUser(user);
            return "redirect:/login?register";
        } catch (IllegalArgumentException e) {
            // Handle registration failure
            e.printStackTrace();
        }
        return "register";

    }   
}