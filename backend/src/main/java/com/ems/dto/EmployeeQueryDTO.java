package com.ems.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EmployeeQueryDTO {
    private String name;
    private Long deptId;
    private String position;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer gender;
    private Integer current = 1;
    private Integer size = 10;
}
