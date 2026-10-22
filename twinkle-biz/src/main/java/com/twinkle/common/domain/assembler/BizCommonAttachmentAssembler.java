package com.twinkle.common.domain.assembler;

import cn.hutool.core.collection.CollectionUtil;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.AnnexDTO;
import com.twinkle.common.domain.VO.AnnexVO;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 描述: 通用业务附件 Assembler
 *
 * <p>创建日期: 2025/06/25
 *
 * @author dingsheng
 */
public class BizCommonAttachmentAssembler {

  public static CommonAttachment toEntity(AnnexDTO annexDTO) {
    if (annexDTO == null) {
      return null;
    }
    CommonAttachment bizCommonAttachment = new CommonAttachment();
    bizCommonAttachment.setFileId(annexDTO.getFileId());
    bizCommonAttachment.setFileName(annexDTO.getFileName());
    bizCommonAttachment.setFileType(annexDTO.getFileScope());
    return bizCommonAttachment;
  }

  public static List<CommonAttachment> toEntitys(List<AnnexDTO> annexDTOs) {
    if (CollectionUtil.isEmpty(annexDTOs)) {
      return Collections.emptyList();
    }

    return annexDTOs.stream()
        .map(BizCommonAttachmentAssembler::toEntity)
        .collect(Collectors.toList());
  }

  public static AnnexVO toVO(CommonAttachment bizCommonAttachment) {
    if (bizCommonAttachment == null) {
      return null;
    }
    AnnexVO annexVO = new AnnexVO();
    annexVO.setFileId(bizCommonAttachment.getFileId());
    annexVO.setFileName(bizCommonAttachment.getFileName());
    annexVO.setFileScope(bizCommonAttachment.getFileType());
    return annexVO;
  }

  public static List<AnnexVO> toVOs(List<CommonAttachment> bizCommonAttachmentList) {
    if (CollectionUtil.isEmpty(bizCommonAttachmentList)) {
      return Collections.emptyList();
    }
    return bizCommonAttachmentList.stream()
        .map(BizCommonAttachmentAssembler::toVO)
        .collect(Collectors.toList());
  }
}

