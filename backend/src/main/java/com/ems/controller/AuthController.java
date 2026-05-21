package com.ems.controller;

import com.ems.common.Result;
import com.ems.dto.LoginDTO;
import com.ems.entity.SysUser;
import com.ems.service.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<Map<String, String>> login(@RequestBody LoginDTO loginDTO) {
        String token = sysUserService.login(loginDTO.getUsername(), loginDTO.getPassword());
        SysUser user = sysUserService.getOne(new QueryWrapper<SysUser>().eq("username", loginDTO.getUsername()));
        Map<String, String> map = new HashMap<>();
        map.put("token", token);
        map.put("roleName", user != null && "ROLE_ADMIN".equals(user.getRole()) ? "管理员" : "普通员工");
        return Result.success(map);
    }
}
