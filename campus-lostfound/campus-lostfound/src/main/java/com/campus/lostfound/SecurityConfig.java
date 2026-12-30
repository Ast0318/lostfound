package com.campus.lostfound;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(email.trim().toLowerCase())
            .map(u -> org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail()).password(u.getPassword()).roles(u.getRole()).build())
            .orElseThrow(() -> new UsernameNotFoundException(email));
    }

    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/items/new").authenticated()
                .requestMatchers("/", "/items", "/items/{id:\\d+}", "/signup", "/login",
                    "/uploads/**", "/style.css", "/error", "/h2-console/**").permitAll()
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/items").permitAll())
            .logout(l -> l.logoutSuccessUrl("/items"))
            .csrf(c -> c.ignoringRequestMatchers("/h2-console/**"))
            .headers(h -> h.frameOptions(o -> o.sameOrigin()))
            .build();
    }
}
