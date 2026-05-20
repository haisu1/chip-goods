package com.campus.goodsmarket.controller;

import com.campus.goodsmarket.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.servlet.http.HttpSession;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/goods/{id}")
    public String goodsDetail(@PathVariable Long id, Model model) {
        model.addAttribute("goodsId", id);
        return "goods-detail";
    }

    @GetMapping("/publish")
    public String publish() {
        return "publish";
    }

    @GetMapping("/my/goods")
    public String myGoods() {
        return "my-goods";
    }

    @GetMapping("/my/orders")
    public String myOrders() {
        return "my-orders";
    }

    @GetMapping("/message")
    public String message() {
        return "message";
    }

    @GetMapping("/message/{userId}")
    public String chat(@PathVariable Long userId, Model model) {
        model.addAttribute("otherUserId", userId);
        return "chat";
    }

    @GetMapping("/admin")
    public String admin(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        return "admin/index";
    }

    @GetMapping("/admin/goods")
    public String adminGoods(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        return "admin/goods";
    }

    @GetMapping("/admin/reports")
    public String adminReports(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        return "admin/reports";
    }

    @GetMapping("/admin/orders")
    public String adminOrders(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        return "admin/orders";
    }
}
