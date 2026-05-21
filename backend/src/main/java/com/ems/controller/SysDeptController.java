package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.SysDept;
import com.ems.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dept")
@Tag(name = "部门管理接口")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @GetMapping("/list")
    @Operation(summary = "获取部门列表")
    public Result<List<SysDept>> list() {
        return Result.success(sysDeptService.list());
    }

    @PostMapping("/save")
    @Operation(summary = "新增/修改部门")
    public Result<Boolean> save(@RequestBody SysDept dept) {
        return Result.success(sysDeptService.saveOrUpdate(dept));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除部门")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysDeptService.removeById(id));
    }
}
