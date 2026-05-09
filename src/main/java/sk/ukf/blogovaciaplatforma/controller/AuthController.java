package sk.ukf.blogovaciaplatforma.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import sk.ukf.blogovaciaplatforma.entity.User;
import sk.ukf.blogovaciaplatforma.service.UserService;
import sk.ukf.blogovaciaplatforma.validation.PasswordValidation;

import java.util.Collections;
import java.util.Date;

@Controller
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "auth/login";
    }

    @GetMapping("/registracia")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/registracia")
    public String registerUser(@ModelAttribute("user") @Valid User user, BindingResult bindingResult, @RequestParam("pwdrepeat") String passwordConfirm, Model model) {
        //validacia
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        PasswordValidation validatePassword = new PasswordValidation();
        String passwordCheck = validatePassword.isPasswordValid(user.getPassword(), passwordConfirm);
        if (passwordCheck.equals("OK")) { //validacia na heslo
            user.setRegisteredAt(new Date());
            user.setRole("reader");
            userService.saveUser(user);
            return "redirect:/login?register";
        } else{
            model.addAttribute("passwordError", passwordCheck);
            return "auth/register";
        }
    }

}
