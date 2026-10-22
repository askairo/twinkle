package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.EmailSendRecord;
import com.twinkle.system.domain.dto.EmailSendRecordQueryDTO;
import com.twinkle.system.domain.vo.EmailSendRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 描述: 邮件发送记录Mapper接口
 *
 * <p>创建日期: 2025-07-09
 *
 * @author dingsheng
 */
public interface EmailSendRecordMapper extends BaseMapper<EmailSendRecord> {

  public List<EmailSendRecordVO> list(EmailSendRecordQueryDTO emailSendRecordQueryDTO);

  public List<String> errorMsgList(@Param("bizId") Long bizId, @Param("bizModel") String bizModel);

  public int batchUpdate(List<EmailSendRecord> emailSendRecords);
}
