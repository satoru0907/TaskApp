package com.example.taskapp.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.taskapp.dao.AssignmentDao;
import com.example.taskapp.dao.UserDao;
import com.example.taskapp.model.Assignment;
import com.example.taskapp.model.User;

@Controller
public class AssignmentController {
    private final AssignmentDao dao;
    private final UserDao userDao;

    public AssignmentController(AssignmentDao dao, UserDao userDao) {
        this.dao = dao;
        this.userDao = userDao;
    }

    private int getUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userDao.findByEmail(email);
        if (user == null) {
            throw new IllegalStateException("ログイン中のユーザが存在しません");
        }
        return user.getId();
    }

    @GetMapping("/assignments")
    public String list(Model model, Authentication authentication) {
        int userId = getUserId(authentication);
        List<Assignment> assignmentList = dao.getAssignments(userId);
        System.out.println("取得した課題数：" + assignmentList.size());
        model.addAttribute("assignmentList", assignmentList);
        return "assignment-list";
    }

    @GetMapping("/assignments/new")
    public String showForm() {
        return "assignment-form";
    }

    @PostMapping("/assignments")
    public String add(@RequestParam("courseName") String courseName,
                      @RequestParam("title") String title,
                      @RequestParam("description") String description,
                      @RequestParam("deadline") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime deadline,
                      Authentication authentication) {
        int userId = getUserId(authentication);
        int count = dao.addAssignment(userId, courseName, title, description, deadline);
        System.out.println("登録件数：" + count);
        return "redirect:/assignments";
    }

    @PostMapping("/assignments/status")
    public String updateStatus(@RequestParam("id") int id,
                               @RequestParam("submitted") boolean submitted,
                               Authentication authentication) {
        int userId = getUserId(authentication);
        int count = dao.updateStatus(id, userId, submitted);
        System.out.println("更新件数：" + count);
        return "redirect:/assignments";
    }

    @PostMapping("/assignments/delete")
    public String delete(@RequestParam("id") int id, Authentication authentication) {
        int userId = getUserId(authentication);
        int count = dao.deleteAssignment(id, userId);
        System.out.println("削除件数：" + count);
        return "redirect:/assignments";
    }
}
