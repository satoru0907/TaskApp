package com.example.taskapp.controller;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.taskapp.dao.UserDao;
import com.example.taskapp.model.User;

@Controller
public class UserController {
    private final UserDao dao;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserDao dao, PasswordEncoder passwordEncoder) {
        this.dao = dao;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegister() {
        return "user-register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("name") String name,
                           @RequestParam("email") String email,
                           @RequestParam("password") String password,
                           @RequestParam("confirmPassword") String confirmPassword,
                           Model model) {
        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        if (name.isEmpty() || name.length() > 100 || email.isEmpty() || email.length() > 255 || !email.contains("@")) {
            model.addAttribute("error", "名前またはメールアドレスが正しくありません");
            return "user-register";
        }
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("error", "パスワードは8文字以上，72バイト以内にしてください");
            return "user-register";
        }
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "パスワードが一致しません");
            return "user-register";
        }
        if (dao.findByEmail(email) != null) {
            model.addAttribute("error", "既に登録されているメールアドレスです");
            return "user-register";
        }
        String encodedPassword = passwordEncoder.encode(password);
        try {
            dao.addUser(name, email, encodedPassword);
        } catch (DuplicateKeyException e) {
            model.addAttribute("error", "既に登録されているメールアドレスです");
            return "user-register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User user = dao.findByEmail(authentication.getName());
        if (user == null) {
            throw new IllegalStateException("ユーザが存在しません");
        }
        model.addAttribute("user", user);
        return "user-profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam("name") String name,
                                @RequestParam("email") String email,
                                @RequestParam("currentPassword") String currentPassword,
                                @RequestParam("newPassword") String newPassword,
                                @RequestParam("confirmPassword") String confirmPassword,
                                Authentication authentication,
                                HttpServletRequest request,
                                HttpServletResponse response,
                                Model model) {
        User user = dao.findByEmail(authentication.getName());
        if (user == null) {
            throw new IllegalStateException("ユーザが存在しません");
        }
        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        if (name.isEmpty() || name.length() > 100 || email.isEmpty() || email.length() > 255 || !email.contains("@")) {
            model.addAttribute("error", "名前またはメールアドレスが正しくありません");
            model.addAttribute("user", user);
            return "user-profile";
        }
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            model.addAttribute("error", "現在のパスワードが違います");
            model.addAttribute("user", user);
            return "user-profile";
        }
        String password = user.getPassword();
        if (!newPassword.isEmpty()) {
            if (newPassword.length() < 8 || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                model.addAttribute("error", "新しいパスワードは8文字以上，72バイト以内にしてください");
                model.addAttribute("user", user);
                return "user-profile";
            }
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "新しいパスワードが一致しません");
                model.addAttribute("user", user);
                return "user-profile";
            }
            password = passwordEncoder.encode(newPassword);
        }
        try {
            int count = dao.updateUser(user.getId(), name, email, password);
            if (count != 1) {
                throw new IllegalStateException("更新に失敗しました");
            }
        } catch (DuplicateKeyException e) {
            model.addAttribute("error", "このメールアドレスは使用されています");
            model.addAttribute("user", user);
            return "user-profile";
        }
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login?updated";
    }
}
