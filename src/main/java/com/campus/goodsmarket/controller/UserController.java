package com.campus.goodsmarket.controller;

import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.dto.LoginDTO;
import com.campus.goodsmarket.dto.RegisterDTO;
import com.campus.goodsmarket.entity.User;
import com.campus.goodsmarket.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Api(tags = "用户管理")
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login/submit")
    public String loginForm(@RequestParam String username, @RequestParam String password,
                           HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            LoginDTO loginDTO = new LoginDTO();
            loginDTO.setUsername(username);
            loginDTO.setPassword(password);
            User user = userService.login(loginDTO);
            user.setPassword(null);
            session.setAttribute("currentUser", user);
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    @PostMapping("/register/submit")
    public String registerForm(@RequestParam String username, @RequestParam String password,
                              @RequestParam String realName, @RequestParam String studentId,
                              @RequestParam(required = false) String phone, @RequestParam(required = false) String email,
                              RedirectAttributes redirectAttributes) {
        try {
            RegisterDTO registerDTO = new RegisterDTO();
            registerDTO.setUsername(username);
            registerDTO.setPassword(password);
            registerDTO.setRealName(realName);
            registerDTO.setStudentId(studentId);
            registerDTO.setPhone(phone);
            registerDTO.setEmail(email);
            userService.register(registerDTO);
            redirectAttributes.addFlashAttribute("error", "注册成功，请登录");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @ApiOperation("用户登录")
    @PostMapping("/api/user/login")
    @ResponseBody
    public Result<User> login(@Validated @RequestBody LoginDTO loginDTO, HttpSession session) {
        User user = userService.login(loginDTO);
        user.setPassword(null);
        session.setAttribute("currentUser", user);
        return Result.success(user);
    }

    @ApiOperation("用户注册")
    @PostMapping("/api/user/register")
    @ResponseBody
    public Result<Void> register(@Validated @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success();
    }

    @ApiOperation("用户登出")
    @PostMapping("/api/user/logout")
    @ResponseBody
    public Result<Void> logout(HttpSession session) {
        session.removeAttribute("currentUser");
        return Result.success();
    }

    @ApiOperation("获取当前登录用户")
    @GetMapping("/api/user/current")
    @ResponseBody
    public Result<User> getCurrentUser(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
}
