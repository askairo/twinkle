package com.twinkle.system.service;

import com.dingtalk.api.response.OapiV2DepartmentListsubResponse;
import com.dingtalk.api.response.OapiV2UserListResponse;
import com.twinkle.common.config.AliDingTalkConfig;
import com.twinkle.system.client.DingTalkClient;
import com.twinkle.system.domain.dto.dingtalk.DepartmentRequest;
import com.twinkle.system.domain.dto.dingtalk.DingtalkDepartment;
import com.twinkle.system.domain.dto.dingtalk.DingtalkUser;
import com.twinkle.system.domain.dto.dingtalk.UserRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DingTalkUserService {
  @Autowired private AliDingTalkConfig aliDingTalkConfig;
  @Autowired private DingTalkTokenService dingTalkTokenService;
  @Autowired private DingTalkClient dingTalkClient;
  private static final Long ROOT_DEPT_ID = 1L;
  private static final Long MAX_SIZE = 100L;

  public List<DingtalkUser> getAllUsers() {
    return getAllDepartments().stream()
        .filter(Objects::nonNull)
        .map(DingtalkDepartment::deptId)
        .map(this::getUsersByDeptId)
        .filter(Objects::nonNull)
        .flatMap(List::stream)
        .toList();
  }

  public List<DingtalkUser> getUsersByDeptId(Long deptId) {
    OapiV2UserListResponse response =
        dingTalkClient.execute(
            UserRequest.builder().deptId(deptId).cursor(0L).size(MAX_SIZE).build());
    if (response.isSuccess()) {
      return response.getResult().getList().stream()
          .map(
              user ->
                  new DingtalkUser(user.getUserid(), user.getName(), user.getDeptIdList().get(0)))
          .toList();
    }
    return Lists.newArrayList();
  }

  public List<DingtalkDepartment> getAllDepartments() {
    List<DingtalkDepartment> allDingtalkDepartments = new ArrayList<>();
    // 从根部门开始遍历(通常根部门ID为1)
    getAllDepartmentsRecursive(ROOT_DEPT_ID, allDingtalkDepartments);
    return allDingtalkDepartments;
  }

  public List<DingtalkDepartment> getDepartmentsByParentId(Long parentId) {
    OapiV2DepartmentListsubResponse response =
        dingTalkClient.execute(DepartmentRequest.builder().deptId(parentId).build());
    return response.getResult().stream()
        .map(dept -> new DingtalkDepartment(dept.getDeptId(), dept.getParentId(), dept.getName()))
        .toList();
  }

  private void getAllDepartmentsRecursive(Long parentId, List<DingtalkDepartment> result) {
    try {
      List<DingtalkDepartment> departments = getDepartmentsByParentId(parentId);
      result.addAll(departments);
      // 递归获取子部门
      for (DingtalkDepartment department : departments) {
        getAllDepartmentsRecursive(department.deptId(), result);
      }
    } catch (Exception e) {
      // 记录日志但不中断整个流程
      log.warn("获取部门信息失败，parentId: {}", parentId, e);
    }
  }
}
