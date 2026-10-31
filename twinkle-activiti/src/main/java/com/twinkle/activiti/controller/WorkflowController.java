package com.twinkle.activiti.controller;

import com.twinkle.activiti.appservice.WorkflowBatchApprovalAppService;
import com.twinkle.activiti.appservice.WorkflowEntryAppService;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.BatchApprovalDTO;
import com.twinkle.activiti.domain.dto.WorkflowApprovalRecordDTO;
import com.twinkle.activiti.domain.vo.ApprovalProgressVO;
import com.twinkle.activiti.domain.vo.ApprovalRecordGroupVO;
import com.twinkle.activiti.domain.vo.ApprovalTaskVO;
import com.twinkle.activiti.domain.vo.BatchApprovalResultVO;
import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Twinkle 通用审批 HTTP 边界，全部业务与权限由 AppService 承接。 */
@RestController
@RequestMapping("/activiti/workflow")
@Tag(name = "Twinkle 审批")
@RequiredArgsConstructor
public class WorkflowController extends BaseController {
  private final WorkflowEntryAppService entry;
  private final WorkflowBatchApprovalAppService batch;

  /**
   * 查询审批进度。
   *
   * @param bizModel 业务模型
   * @param bizId 业务 ID
   * @return 进度列表
   */
  @GetMapping("/approval/progress")
  @Operation(summary = "审批进度")
  public PageResult<List<ApprovalProgressVO>> progress(
      @RequestParam String bizModel, @RequestParam Long bizId) {
    return getDataTable(entry.progress(bizModel, bizId));
  }

  /**
   * @param bizModel business model @param bizId business id @return actual per-person task rounds
   */
  @GetMapping("/approval/tasks")
  @Operation(summary = "审批人员及轮次")
  public PageResult<List<ApprovalTaskVO>> tasks(
      @RequestParam String bizModel, @RequestParam Long bizId) {
    return getDataTable(entry.tasks(bizModel, bizId));
  }

  /**
   * 查询审批记录。
   *
   * @param bizModel 业务模型
   * @param bizId 业务 ID
   * @return 审批记录
   */
  @GetMapping("/approval/record")
  @Operation(summary = "审批记录")
  public PageResult<List<ApprovalRecordGroupVO>> record(
      @RequestParam String bizModel, @RequestParam Long bizId) {
    return getDataTable(entry.records(bizModel, bizId));
  }

  /**
   * 查询当前用户允许驳回的节点。
   *
   * @param bizModel 业务模型
   * @param bizId 业务 ID
   * @return 目标节点标识
   */
  @GetMapping("/approval/rollback-targets")
  @Operation(summary = "可驳回历史节点")
  public ApiResult<List<String>> rollbackTargets(
      @RequestParam String bizModel, @RequestParam Long bizId) {
    return ApiResult.success("成功", entry.rollbackTargets(bizModel, bizId));
  }

  /**
   * 通过或驳回当前用户任务。
   *
   * @param dto 审批请求
   * @return 执行结果
   */
  @PostMapping("/approval")
  @Operation(summary = "审批或驳回")
  @RepeatSubmit
  public ApiResult<Void> approval(@Valid @RequestBody ApprovalInfo2DTO dto) {
    entry.approval(dto);
    return ApiResult.success();
  }

  /**
   * 批量通过或驳回：逐条独立事务，返回成功/失败汇总。
   *
   * @param dto 批量审批请求
   * @return 汇总结果
   */
  @PostMapping("/approval/batch")
  @Operation(summary = "批量审批或驳回")
  @RepeatSubmit
  public ApiResult<BatchApprovalResultVO> batchApproval(@Valid @RequestBody BatchApprovalDTO dto) {
    return ApiResult.success(batch.batchApproval(dto));
  }

  /**
   * 作废流程。
   *
   * @param dto 作废请求
   * @return 执行结果
   */
  @PostMapping("/approval/invalid")
  @Operation(summary = "作废流程")
  @RepeatSubmit
  public ApiResult<Void> invalid(@Valid @RequestBody ApprovalInfo2DTO dto) {
    entry.invalid(dto);
    return ApiResult.success();
  }

  /**
   * 补充审批记录。
   *
   * @param dto 补充记录
   * @return 执行结果
   */
  @PostMapping("/approval/supplement")
  @RepeatSubmit
  public ApiResult<Void> supplement(@Valid @RequestBody WorkflowApprovalRecordDTO dto) {
    entry.supplement(dto);
    return ApiResult.success();
  }
}
