package com.example.taskapp.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.taskapp.model.Task;

@Controller
public class TaskController {

    private List<Task> tasks = new ArrayList<>(List.of(
        new Task(1, "Spring Bootの環境構築", true),
        new Task(2, "ControllerとHTMLの作成", true),
        new Task(3, "フォームからのデータ送信", false)
    ));

    @GetMapping("/tasks")
    public String listTasks(Model model) {
        model.addAttribute("tasks", tasks);
        return "tasks";
    }

    @PostMapping("/tasks")
    public String addTask(@RequestParam("title") String title) {
        int nextId = tasks.size() + 1;
        tasks.add(new Task(nextId, title, false));
        return "redirect:/tasks";
    }
}
