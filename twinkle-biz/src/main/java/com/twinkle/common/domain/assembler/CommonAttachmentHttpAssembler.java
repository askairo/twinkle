package com.twinkle.common.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.*;
import com.twinkle.common.domain.VO.*;
import java.util.List;

/** 旧通用附件HTTP的纯转换，保留分页并移除Controller中的Bean拷贝。 */
public final class CommonAttachmentHttpAssembler {
  /** 禁止实例化。 */
  private CommonAttachmentHttpAssembler() {}

  /**
   * @param input 查询边界 @return 实体过滤条件
   */
  public static CommonAttachment query(CommonAttachmentQueryDTO input) {
    CommonAttachment row = new CommonAttachment();
    row.setId(input.getId());
    row.setBizId(input.getBizId());
    row.setBizModel(input.getBizModel());
    row.setBizType(input.getBizType());
    row.setFileId(input.getFileId());
    row.setFileName(input.getFileName());
    row.setFileType(input.getFileType());
    return row;
  }

  /**
   * @param input 旧表单白名单 @return 未设置业务模型的旧关联
   */
  public static CommonAttachment entity(CommonAttachmentDTO input) {
    CommonAttachment row = new CommonAttachment();
    row.setId(input.getId());
    row.setBizId(input.getBizId());
    row.setFileId(input.getFileId());
    row.setFileName(input.getFileName());
    return row;
  }

  /**
   * @param rows 实体分页 @return 同形状旧HTTP视图
   */
  public static List<CommonAttachmentVO> views(List<CommonAttachment> rows) {
    List<CommonAttachmentVO> result =
        rows.stream()
            .map(
                row ->
                    new CommonAttachmentVO(
                        row.getId(),
                        row.getBizId(),
                        row.getBizModel(),
                        row.getBizType(),
                        row.getFileId(),
                        row.getFileName(),
                        row.getFileType()))
            .toList();
    if (rows instanceof Page<?> source) {
      Page<CommonAttachmentVO> page = new Page<>(source.getPageNum(), source.getPageSize());
      page.setTotal(source.getTotal());
      page.addAll(result);
      return page;
    }
    return result;
  }

  /**
   * @param rows 实体集合 @return 导出视图
   */
  public static List<BizCommonAttachmentExportVO> exports(List<CommonAttachment> rows) {
    return rows.stream()
        .map(
            row ->
                new BizCommonAttachmentExportVO(
                    row.getId(),
                    row.getBizId(),
                    row.getBizModel(),
                    row.getBizType(),
                    row.getFileId(),
                    row.getFileName(),
                    row.getFileType()))
        .toList();
  }
}
