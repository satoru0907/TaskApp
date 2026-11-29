package com.example.taskapp.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.taskapp.dao.AssignmentDao;
import com.example.taskapp.model.Assignment;

@Controller
public class AssignmentController {

    private final AssignmentDao assignmentDao;

    public AssignmentController(AssignmentDao assignmentDao) {
        this.assignmentDao = assignmentDao;
    }

    @GetMapping("/assignments")
    public String list(Model model) {
        List<Assignment> assignmentList = assignmentDao.findAll();
        model.addAttribute("assignmentList", assignmentList);
        return "assignment-list";
    }
}
