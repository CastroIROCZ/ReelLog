package edu.cpp.reellog.fishing;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
class PageController {
    private final AccountService accounts;

    PageController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/")
    String index() {
        return "index";
    }

    @GetMapping("/login")
    String login() {
        return "login";
    }

    @GetMapping("/register")
    String registration() {
        return "register";
    }

    @PostMapping("/register")
    String register(
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String confirmation,
            Model model) {
        try {
            accounts.register(username, password, confirmation);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registrationError", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("registrationError", "That username is already taken.");
        }
        model.addAttribute("username", username);
        return "register";
    }
}
