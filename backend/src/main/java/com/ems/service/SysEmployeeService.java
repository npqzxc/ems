package com.ems.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ems.entity.SysEmployee;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

public interface SysEmployeeService extends IService<SysEmployee> {
    void exportExcel(HttpServletResponse response);

    void importExcel(MultipartFile file);

    void downloadTemplate(HttpServletResponse response);

    SysEmployee getCurrentEmployee(String username);
}
