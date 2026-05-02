package com.shouzu.controller;

import com.shouzu.common.Result;
import com.shouzu.entity.SysUser;
import com.shouzu.service.SysUserService;
import com.shouzu.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            Map<String, Object> result = sysUserService.login(username, password);
            return Result.success("登录成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/user/info")
    public Result<SysUser> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.replace("Bearer ", "");
            try {
                String username = jwtUtils.getUsernameFromToken(token);
                SysUser user = sysUserService.getByUsername(username);
                if (user != null) {
                    user.setPassword(null);
                    return Result.success(user);
                }
            } catch (Exception e) {
                // token解析失败，返回空
            }
        }
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
