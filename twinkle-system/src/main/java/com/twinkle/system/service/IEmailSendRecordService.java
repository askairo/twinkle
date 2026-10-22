package com.twinkle.system.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.EmailSendRecord;
import com.twinkle.system.domain.dto.EmailSendRecordQueryDTO;
import com.twinkle.system.domain.vo.EmailSendRecordVO;

/**
 * 描述: 邮件发送记录Service接口
 *
 * <p>创建日期: 2025-07-09
 *
 * @author dingsheng
 */
public interface IEmailSendRecordService extends IService<EmailSendRecord> {

  public List<EmailSendRecordVO> list(EmailSendRecordQueryDTO emailSendRecordQueryDTO);

  public List<String> errorMsgList(Long bizId,String bizModel);
}

