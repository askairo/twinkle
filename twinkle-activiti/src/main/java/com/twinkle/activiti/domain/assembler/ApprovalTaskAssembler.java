package com.twinkle.activiti.domain.assembler;

import com.twinkle.activiti.domain.vo.ApprovalProgressVO;
import com.twinkle.activiti.domain.vo.ApprovalTaskVO;
import com.twinkle.activiti.service.MultiApprovalService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.task.Comment;

/** Pure engine-history to stable per-person/round view conversion. */
public final class ApprovalTaskAssembler {
  /** No instances. */
  private ApprovalTaskAssembler() {}

  /**
   * @param history native task history @param comments process comments @return stable task views
   */
  public static List<ApprovalTaskVO> toVOs(
      List<HistoricTaskInstance> history, List<Comment> comments) {
    return history.stream()
        .map(
            task -> {
              Map<String, Object> locals =
                  task.getTaskLocalVariables() == null ? Map.of() : task.getTaskLocalVariables();
              ApprovalTaskVO vo = new ApprovalTaskVO();
              vo.setTaskId(task.getId());
              vo.setRoundId(
                  String.valueOf(locals.getOrDefault(MultiApprovalService.ROUND, task.getId())));
              vo.setMode(String.valueOf(locals.getOrDefault(MultiApprovalService.MODE, "single")));
              vo.setNodeId(task.getTaskDefinitionKey());
              vo.setNodeName(task.getName());
              vo.setAssignee(task.getAssignee());
              vo.setCreatedAt(task.getCreateTime());
              vo.setEndedAt(task.getEndTime());
              String decision = (String) locals.get(MultiApprovalService.DECISION);
              if (task.getEndTime() == null) vo.setStatus("pending");
              else if (decision != null) vo.setStatus(decision);
              else vo.setStatus(task.getDeleteReason() == null ? "approved" : "cancelled");
              vo.setReason(task.getDeleteReason());
              for (Comment comment : comments)
                if (task.getId().equals(comment.getTaskId())) {
                  if ("cancelReason".equals(comment.getType()))
                    vo.setReason(comment.getFullMessage());
                  if ("comment".equals(comment.getType())) vo.setRemark(comment.getFullMessage());
                  if (decision == null
                      && "state".equals(comment.getType())
                      && "0".equals(comment.getFullMessage())) vo.setStatus("rejected");
                }
              return vo;
            })
        .toList();
  }

  /**
   * @param records legacy history groups @param tasks full per-person history including
   *     cancellations
   */
  public static void enrichRecords(
      java.util.List<com.twinkle.activiti.domain.vo.ApprovalRecordGroupVO> records,
      List<ApprovalTaskVO> tasks) {
    for (var group : records)
      group.setParticipants(
          tasks.stream().filter(task -> group.getTaskDefKey().equals(task.getNodeId())).toList());
  }

  /**
   * Enrich legacy node progress without discarding any historical round.
   *
   * @param progress legacy node views @param tasks per-person history
   */
  public static void enrich(List<ApprovalProgressVO> progress, List<ApprovalTaskVO> tasks) {
    for (ApprovalProgressVO node : progress) {
      List<ApprovalTaskVO> members =
          tasks.stream().filter(task -> node.getTaskDefKey().equals(task.getNodeId())).toList();
      node.setParticipants(members);
      List<ApprovalTaskVO> active =
          members.stream().filter(task -> "pending".equals(task.getStatus())).toList();
      if (!active.isEmpty()) {
        node.setFlowStatus("3");
        String accounts =
            active.stream()
                .map(ApprovalTaskVO::getAssignee)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(", "));
        node.setApproveBy(accounts);
        node.setApproveName(accounts);
      }
    }
  }
}
