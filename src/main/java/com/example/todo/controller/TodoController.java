package com.example.todo.controller;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TodoController {

    @Autowired
    private TodoRepository todoRepository;

    // Hiển thị danh sách
    @GetMapping("/")
    public String listTodos(Model model, @ModelAttribute("message") String message) {
        model.addAttribute("todos", todoRepository.findAll());
        model.addAttribute("message", message);
        return "list";
    }


    // Form thêm mới
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("todo", new Todo());
        return "form";
    }

    // Xử lý thêm mới hoặc cập nhật
    @PostMapping("/save")
    public String saveTodo(@Valid @ModelAttribute("todo") Todo todo,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "form";
        }
        todoRepository.save(todo);
        redirectAttributes.addFlashAttribute("message", "Lưu công việc thành công!");
        return "redirect:/";
    }

    // Form sửa
    @GetMapping("/edit/{id}")
    public String editTodo(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Todo todo = todoRepository.findById(id).orElse(null);
        if (todo == null) {
            redirectAttributes.addFlashAttribute("message", "Không tìm thấy công việc!");
            return "redirect:/";
        }
        model.addAttribute("todo", todo);
        return "form";
    }

    // Xóa
    @GetMapping("/delete/{id}")
    public String deleteTodo(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Xóa công việc thành công!");
        } else {
            redirectAttributes.addFlashAttribute("message", "Công việc không tồn tại!");
        }
        return "redirect:/";
    }
}
