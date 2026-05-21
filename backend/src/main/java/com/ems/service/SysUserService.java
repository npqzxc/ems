package com.ems.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ems.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    String login(String username, String password);
}
