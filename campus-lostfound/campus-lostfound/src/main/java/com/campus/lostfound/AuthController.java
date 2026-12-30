package com.campus.lostfound;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller @RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Getter @Setter
    public static class SignupForm {
        @NotBlank @Email private String email;
        @Size(min = 8, max = 64, message = "비밀번호는 8~64자여야 합니다.") private String password;
        @NotBlank @Size(max = 50) private String nickname;
    }

    @GetMapping("/login") String login() { return "login"; }

    @GetMapping("/signup") String form(@ModelAttribute("form") SignupForm form) { return "signup"; }

    @PostMapping("/signup")
    String signup(@Valid @ModelAttribute("form") SignupForm form, BindingResult result) {
        if (result.hasErrors()) return "signup";
        String email = form.getEmail().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            result.rejectValue("email", "duplicate", "이미 가입된 이메일입니다.");
            return "signup";
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(form.getPassword()));
        user.setNickname(form.getNickname());
        users.save(user);
        return "redirect:/login?joined";
    }
}
