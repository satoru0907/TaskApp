package com.example.taskapp.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.taskapp.model.Assignment;

@Controller
public class AssignmentController {

    @GetMapping("/assignments")
    public String list(Model model) {
        List<Assignment> assignmentList = new ArrayList<>();
        assignmentList.add(new Assignment(
            1, "ソフトウェア工学", "設計課題", "画面の設計を行う",
            LocalDateTime.of(2026, 12, 1, 23, 59), false));
        assignmentList.add(new Assignment(
            2, "Java演習", "クラス設計", "クラス図を作成する",
            LocalDateTime.of(2026, 12, 5, 23, 59), true));
        assignmentList.add(new Assignment(
            3, "ソフトウェア工学", "テスト計画", "テスト項目を整理する",
            LocalDateTime.of(2026, 12, 10, 23, 59), false));

        model.addAttribute("assignmentList", assignmentList);
        return "assignment-list";
    }
}
