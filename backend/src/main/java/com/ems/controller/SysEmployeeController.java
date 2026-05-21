package com.ems.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ems.common.Result;
import com.ems.dto.DeleteDTO;
import com.ems.dto.EmployeeQueryDTO;
import com.ems.entity.SysEmployee;
import com.ems.service.SysEmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/employee")
@Tag(name = "人员管理接口")
public class SysEmployeeController {

    @Autowired
    private SysEmployeeService sysEmployeeService;

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户的人员信息")
    public Result<SysEmployee> me(Authentication authentication) {
        String username = authentication == null ? null : authentication.getName();
        SysEmployee employee = sysEmployeeService.getCurrentEmployee(username);
        if (employee == null) {
            return Result.error(404, "当前账号未绑定人员信息");
        }
        return Result.success(employee);
    }

    @PostMapping("/page")
    @Operation(summary = "分页查询人员")
    public Result<Page<SysEmployee>> page(@RequestBody EmployeeQueryDTO query) {
        Page<SysEmployee> page = new Page<>(query.getCurrent(), query.getSize());
        QueryWrapper<SysEmployee> wrapper = new QueryWrapper<>();
        
        wrapper.like(StringUtils.hasText(query.getName()), "name", query.getName())
               .eq(query.getDeptId() != null, "dept_id", query.getDeptId())
               .like(StringUtils.hasText(query.getPosition()), "position", query.getPosition())
               .eq(query.getGender() != null, "gender", query.getGender())
               .ge(query.getStartDate() != null, "join_date", query.getStartDate())
               .le(query.getEndDate() != null, "join_date", query.getEndDate())
               .orderByDesc("create_time");
               
        return Result.success(sysEmployeeService.page(page, wrapper));
    }

    @PostMapping("/save")
    @Operation(summary = "新增/修改人员")
    public Result<Boolean> save(@RequestBody SysEmployee employee) {
        return Result.success(sysEmployeeService.saveOrUpdate(employee));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除单个人员")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysEmployeeService.removeById(id));
    }

    @PostMapping("/delete/batch")
    @Operation(summary = "批量删除人员")
    public Result<Boolean> deleteBatch(@RequestBody DeleteDTO dto) {
        return Result.success(sysEmployeeService.removeByIds(dto.getIds()));
    }

    @GetMapping("/export")
    @Operation(summary = "导出人员Excel")
    public void exportExcel(HttpServletResponse response) {
        sysEmployeeService.exportExcel(response);
    }

    @PostMapping("/import")
    @Operation(summary = "导入人员Excel")
    public Result<Boolean> importExcel(@RequestParam("file") MultipartFile file) {
        sysEmployeeService.importExcel(file);
        return Result.success(true);
    }

    @GetMapping("/template")
    @Operation(summary = "下载人员导入模板")
    public void downloadTemplate(HttpServletResponse response) {
        sysEmployeeService.downloadTemplate(response);
    }
}
