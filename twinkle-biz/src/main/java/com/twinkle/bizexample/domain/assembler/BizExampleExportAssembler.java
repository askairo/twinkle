package com.twinkle.bizexample.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.bizexample.domain.dto.BizExampleQueryDTO;
import com.twinkle.bizexample.domain.vo.BizExampleExportRow;
import com.twinkle.bizexample.domain.vo.BizExampleVO;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** 业务功能示例导出边界纯转换，不引入联系人/附件或额外数据范围。 */
public final class BizExampleExportAssembler {
  private static final Map<String, String> LABELS =
      Map.of("draft", "草稿", "in_review", "审批中", "returned", "已退回", "approved", "已通过");

  /** 禁止实例化。 */
  private BizExampleExportAssembler() {}

  /**
   * @param query 提交时的已应用筛选
   * @return 深复制日期且不含页码/身份的查询快照
   */
  public static BizExampleQueryDTO snapshot(BizExampleQueryDTO query) {
    var frozen = new BizExampleQueryDTO();
    frozen.setKeyword(query.getKeyword());
    frozen.setStatus(query.getStatus());
    frozen.setTodo(query.getTodo());
    frozen.setPersonParam(
        query.getPersonParam() == null ? null : List.copyOf(query.getPersonParam()));
    frozen.setCreatedFrom(
        query.getCreatedFrom() == null ? null : new Date(query.getCreatedFrom().getTime()));
    frozen.setCreatedTo(
        query.getCreatedTo() == null ? null : new Date(query.getCreatedTo().getTime()));
    return frozen;
  }

  /**
   * @param source 同一列表权限下的供应商视图
   * @return 保留分页计数语义的Excel白名单
   */
  public static List<BizExampleExportRow> rows(List<BizExampleVO> source) {
    var mapped = source.stream().map(BizExampleExportAssembler::row).toList();
    if (source instanceof Page<?> original) {
      var page = new Page<BizExampleExportRow>(original.getPageNum(), original.getPageSize());
      page.setTotal(original.getTotal());
      page.addAll(mapped);
      return page;
    }
    return mapped;
  }

  /**
   * @param source 已授权主记录
   * @return 文本ID、中文状态、白名单字段
   */
  private static BizExampleExportRow row(BizExampleVO source) {
    var row = new BizExampleExportRow();
    row.setId(source.id());
    row.setBizExampleCode(source.bizExampleCode());
    row.setBizExampleName(source.bizExampleName());
    row.setShortName(source.shortName());
    row.setCreditCode(source.creditCode());
    row.setAddress(source.address());
    row.setApprovalStatus(LABELS.getOrDefault(source.approvalStatus(), source.approvalStatus()));
    row.setApplicantName(source.applicantName());
    row.setApplicantId(source.applicantId());
    row.setCreateTime(source.createTime());
    row.setUpdateTime(source.updateTime());
    row.setRemark(source.remark());
    return row;
  }
}
