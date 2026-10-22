package com.twinkle.common.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 描述: 业务通用附件实体 biz_common_attachment
 *
 * <p>创建日期: 2025-06-07
 *
 * @author xukangcong
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "biz_common_attachment")
public class CommonAttachment {

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 业务ID关联业务主键 */
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  private String bizModel;

  /** 业务类型product_pic:商品图片
attachment:附件 */
  private String bizType;

  /** 文件ID */
  private String fileId;

  /** 文件名称 */
  private String fileName;

  /** 文件类型 */
  private String fileType;

  /** 创建时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /** 更新时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;

}

