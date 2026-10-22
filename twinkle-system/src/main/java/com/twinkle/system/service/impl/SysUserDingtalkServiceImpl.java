package com.twinkle.system.service.impl;

import com.twinkle.system.domain.SysUserDingtalk;
import com.twinkle.system.mapper.SysUserDingtalkMapper;
import com.twinkle.system.service.ISysUserDingtalkService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SysUserDingtalkServiceImpl implements ISysUserDingtalkService {

  @Autowired private SysUserDingtalkMapper systemUserDingtalkMapper;

  @Override
  public List<SysUserDingtalk> selectAll() {
    return systemUserDingtalkMapper.selectAll();
  }

  @Override
  public SysUserDingtalk selectByUserId(Long userId) {
    return systemUserDingtalkMapper.selectByUserId(userId);
  }
}

