package com.twinkle.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.domain.EmailSendRecord;
import com.twinkle.system.domain.dto.EmailSendRecordQueryDTO;
import com.twinkle.system.domain.vo.EmailSendRecordVO;
import com.twinkle.system.mapper.EmailSendRecordMapper;
import com.twinkle.system.service.IEmailSendRecordService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EmailSendRecordServiceImpl extends ServiceImpl<EmailSendRecordMapper, EmailSendRecord>
    implements IEmailSendRecordService {

  @Override
  public List<EmailSendRecordVO> list(EmailSendRecordQueryDTO emailSendRecordQueryDTO) {
    return baseMapper.list(emailSendRecordQueryDTO);
  }

  @Override
  public List<String> errorMsgList(Long bizId, String bizModel) {
    return baseMapper.errorMsgList(bizId, bizModel);
  }
}

