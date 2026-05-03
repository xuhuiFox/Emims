package com.xuhui.emims.modules.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xuhui.emims.modules.system.entity.SysUser;
import com.xuhui.emims.modules.system.mapper.SysUserMapper;
import com.xuhui.emims.modules.system.service.SysUserService;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}
