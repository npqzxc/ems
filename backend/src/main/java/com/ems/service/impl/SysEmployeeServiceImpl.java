package com.ems.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ems.entity.SysEmployee;
import com.ems.entity.SysUser;
import com.ems.mapper.SysEmployeeMapper;
import com.ems.mapper.SysUserMapper;
import com.ems.service.SysEmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SysEmployeeServiceImpl extends ServiceImpl<SysEmployeeMapper, SysEmployee> implements SysEmployeeService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public void exportExcel(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("人员信息", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            List<SysEmployee> list = this.list();
            EasyExcel.write(response.getOutputStream(), SysEmployee.class).sheet("人员信息").doWrite(list);
        } catch (IOException e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    @Override
    public void importExcel(MultipartFile file) {
        try {
            EasyExcel.read(file.getInputStream(), SysEmployee.class, new ReadListener<SysEmployee>() {
                private static final int BATCH_COUNT = 100;
                private List<SysEmployee> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);

                @Override
                public void invoke(SysEmployee data, AnalysisContext context) {
                    cachedDataList.add(data);
                    if (cachedDataList.size() >= BATCH_COUNT) {
                        saveData();
                        cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
                    }
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    saveData();
                }

                private void saveData() {
                    if (!cachedDataList.isEmpty()) {
                        saveBatch(cachedDataList);
                    }
                }
            }).sheet().doRead();
        } catch (IOException e) {
            throw new RuntimeException("导入Excel失败", e);
        }
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("人员导入模板", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            List<SysEmployee> list = new ArrayList<>();
            SysEmployee example = new SysEmployee();
            example.setName("模板测例(请覆盖)");
            example.setGender(1);
            example.setAge(25);
            example.setDeptId(1L);
            example.setPosition("工程师");
            example.setJoinDate(LocalDate.now());
            example.setPhone("13912345678");
            list.add(example);
            EasyExcel.write(response.getOutputStream(), SysEmployee.class).sheet("导入模板").doWrite(list);
        } catch (IOException e) {
            throw new RuntimeException("下载模板失败", e);
        }
    }

    @Override
    public SysEmployee getCurrentEmployee(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }

        SysUser user = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if (user == null) {
            return null;
        }

        // 当前项目未建立 user->employee 外键，默认按相同 ID 做映射（与初始化数据保持一致）
        SysEmployee employee = this.getById(user.getId());
        if (employee != null) {
            return employee;
        }

        // 兜底：若用户名与人员姓名一致，则返回第一条匹配记录
        return this.getOne(new QueryWrapper<SysEmployee>().eq("name", username).last("limit 1"), false);
    }
}
