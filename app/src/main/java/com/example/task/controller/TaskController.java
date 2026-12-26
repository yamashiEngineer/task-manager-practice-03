package com.example.task.controller;

import com.example.task.entity.Task;
import com.example.task.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

//    // 【基本】←発展のlistメソッドを使う際はコメントアウトする（@GetMapping付きのメソッドが複数あると問題）
//    @GetMapping
//    public String list(Model model) {
//        model.addAttribute("tasks", taskService.findAll());
//        return "tasks/list";
//    }

    // 【発展：絞込】
    @GetMapping
    public String list(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            Model model) {

        model.addAttribute("tasks", taskService.findAll(categoryName, dueDate));
        model.addAttribute("categories", taskService.getCategories());
        model.addAttribute("selectedCategoryName", categoryName);
        model.addAttribute("selectedDueDate", dueDate);
        return "tasks/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("categories", taskService.getCategories());
        model.addAttribute("pageTitle", "登録");
        model.addAttribute("formAction", "/tasks");
        return "tasks/form";
    }

    @PostMapping
    public String create(@ModelAttribute Task task, Model model) {
        try {
            taskService.create(task);
            return "redirect:/tasks";
        } catch (IllegalArgumentException e) {
            // Modelの内容は設計書に記載
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("categories", taskService.getCategories());
            model.addAttribute("formAction", "/tasks");
            model.addAttribute("pageTitle", "登録");
            // tasks/form を返却（入力データを保持して再表示）
            return "tasks/form";
        }
    }

    // 「@PathVariable」はURLパスの一部を変数として受け取るアノテーション
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Task> taskOpt = taskService.findById(id);
        if (taskOpt.isEmpty()) {
            return "redirect:/tasks";
        }
        model.addAttribute("task", taskOpt.get());
        model.addAttribute("categories", taskService.getCategories());
        model.addAttribute("pageTitle", "編集");
        model.addAttribute("formAction", "/tasks/" + id);
        return "tasks/form";
    }

    // updateメソッドの呼び出しは、直接呼び出しの記述はない
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Task task, Model model) {
        try {
            taskService.update(id, task);
            return "redirect:/tasks";
        } catch (IllegalArgumentException e) {
            task.setId(id);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("categories", taskService.getCategories());
            model.addAttribute("formAction", "/tasks/" + id);
            model.addAttribute("pageTitle", "編集");
            return "tasks/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        taskService.deleteById(id);
        return "redirect:/tasks";
    }

    // このメソッドに対して、【発展】要素の追加記述は不要
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return "redirect:/tasks";
    }
}