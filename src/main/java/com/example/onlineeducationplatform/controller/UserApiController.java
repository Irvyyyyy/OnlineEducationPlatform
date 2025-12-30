package com.example.onlineeducationplatform.controller;

import com.example.onlineeducationplatform.dto.ApiResponse;
import com.example.onlineeducationplatform.model.User;
import com.example.onlineeducationplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserApiController {

    @Autowired
    private UserService userService;

    // 获取所有用户
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    // 分页获取用户
    @GetMapping("/users/page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUsersByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        List<User> users = userService.getAllUsers();
        int total = userService.getUserCount();

        // 简单的内存分页（实际应该用数据库分页）
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, users.size());
        List<User> pageData = users.subList(fromIndex, toIndex);

        Map<String, Object> result = new HashMap<>();
        result.put("list", pageData);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("pages", (int) Math.ceil((double) total / size));

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // 根据ID获取用户
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Integer id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, "用户不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    // 创建用户
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody User user) {
        try {
            boolean success = userService.addUser(user);
            if (success) {
                user.setPassword(null);
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.success("用户创建成功", user));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("用户创建失败"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // 更新用户
    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable Integer id, @RequestBody User user) {
        User existingUser = userService.getUserById(id);
        if (existingUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, "用户不存在"));
        }

        user.setId(id);
        boolean success = userService.updateUser(user);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("用户更新成功", user));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("用户更新失败"));
        }
    }

    // 删除用户
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Integer id) {
        boolean success = userService.deleteUser(id);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("用户删除成功", null));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("用户删除失败"));
        }
    }

    // 用户登录
    @PostMapping("/auth/login")
    public ResponseEntity<ApiResponse<User>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("用户名和密码不能为空"));
        }

        User user = userService.login(username, password);
        if (user != null) {
            return ResponseEntity.ok(ApiResponse.success("登录成功", user));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(401, "用户名或密码错误"));
        }
    }

    // 用户注册
    @PostMapping("/auth/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody User user) {
        try {
            User registeredUser = userService.register(user);
            if (registeredUser != null) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.success("注册成功", registeredUser));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("注册失败"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // 检查用户名是否存在
    @GetMapping("/auth/check-username")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkUsername(@RequestParam String username) {
        boolean exists = userService.checkUsernameExists(username);
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", exists);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // 检查邮箱是否存在
    @GetMapping("/auth/check-email")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkEmail(@RequestParam String email) {
        boolean exists = userService.checkEmailExists(email);
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", exists);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // 获取当前用户信息
    @GetMapping("/auth/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(HttpServletRequest request) {
        // 从请求头获取token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(401, "未登录或token无效"));
        }

        // 解析token获取用户ID（简化版，实际应该验证token）
        String token = authHeader.substring(7);
        try {
            String idStr = token.split("-")[1];
            Integer userId = Integer.parseInt(idStr);
            User user = userService.getUserById(userId);

            if (user != null) {
                user.setToken(authHeader);
                return ResponseEntity.ok(ApiResponse.success(user));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(401, "用户不存在"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(401, "token无效"));
        }
    }

    // 修改密码
    @PostMapping("/auth/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(@RequestBody Map<String, String> data) {
        try {
            Integer userId = Integer.parseInt(data.get("userId"));
            String oldPassword = data.get("oldPassword");
            String newPassword = data.get("newPassword");

            boolean success = userService.changePassword(userId, oldPassword, newPassword);
            if (success) {
                return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("旧密码错误或用户不存在"));
            }
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("用户ID格式错误"));
        }
    }

    // 添加在UserController类中
    @GetMapping("/comments")
    public String showComments() {
        return "comments";
    }


}