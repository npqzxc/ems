package com.ems.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_employee")
public class SysEmployee {
    @TableId(type = IdType.AUTO)
    @ExcelProperty("ID")
    private Long id;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("性别(1男2女)")
    private Integer gender;

    @ExcelProperty("年龄")
    private Integer age;

    @ExcelProperty("部门ID")
    private Long deptId;

    @ExcelProperty("岗位")
    private String position;

    @ExcelProperty("入职日期")
    private LocalDate joinDate;

    @ExcelProperty("电话")
    private String phone;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
