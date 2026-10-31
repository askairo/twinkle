package com.twinkle.common.appservice;

import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.*;
import com.twinkle.common.domain.VO.*;
import com.twinkle.common.domain.assembler.CommonAttachmentHttpAssembler;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.service.ICommonAttachmentService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 旧通用HTTP隔离边界，受保护模型只能使用业务入口。 */
@Service
@RequiredArgsConstructor
public class CommonAttachmentHttpAppService {
  private final ICommonAttachmentService attachments;
  private final ObjectProvider<ProtectedAttachmentModel> protectedModels;

  /**
   * @param query 旧查询 @return 不含受保护模型的分页
   */
  @Transactional(readOnly = true)
  public List<CommonAttachmentVO> list(CommonAttachmentQueryDTO query) {
    return CommonAttachmentHttpAssembler.views(rows(query));
  }

  /**
   * @param query 旧查询 @return 不含受保护模型的导出
   */
  @Transactional(readOnly = true)
  public List<BizCommonAttachmentExportVO> export(CommonAttachmentQueryDTO query) {
    return CommonAttachmentHttpAssembler.exports(rows(query));
  }

  /**
   * @param id 旧关系ID @return 非受保护关系
   */
  @Transactional(readOnly = true)
  public CommonAttachment detail(Long id) {
    CommonAttachment row = attachments.getById(id);
    if (row == null) throw new ServiceException("附件关系不存在。");
    guard(row.getBizModel());
    return row;
  }

  /**
   * @param input 旧表单 @return 是否创建
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean add(CommonAttachmentDTO input) {
    var row = CommonAttachmentHttpAssembler.entity(input);
    if (row.getId() != null) throw new ServiceException("新增不能指定既有附件ID。");
    row.setCreateTime(new Date());
    return attachments.save(row);
  }

  /**
   * @param input 旧表单 @return 是否更新；受保护的旧ID也必须拒绝
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean edit(CommonAttachmentDTO input) {
    if (input.getId() == null) throw new ServiceException("修改附件必须提供关系ID。");
    var old = detail(input.getId());
    var row = CommonAttachmentHttpAssembler.entity(input);
    row.setBizModel(old.getBizModel());
    row.setBizType(old.getBizType());
    row.setUpdateTime(new Date());
    return attachments.updateById(row);
  }

  /**
   * @param id 旧关系ID @return 是否删除
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean remove(Long id) {
    detail(id);
    return attachments.removeById(id);
  }

  /**
   * @param query 旧过滤 @return 不会因后置过滤破坏total的实体查询
   */
  private List<CommonAttachment> rows(CommonAttachmentQueryDTO query) {
    var models = protectedModels.orderedStream().map(ProtectedAttachmentModel::model).toList();
    if (models.contains(query.getBizModel())) throw new ServiceException("该模型附件请通过业务资料页访问。", 403);
    return attachments.httpVisible(CommonAttachmentHttpAssembler.query(query), models);
  }

  /**
   * @param model 已存储关系模型
   */
  private void guard(String model) {
    if (protectedModels.orderedStream().anyMatch(policy -> policy.model().equals(model)))
      throw new ServiceException("此附件由业务入口管理，通用接口不能绕过业务权限或状态。", 403);
  }
}
