package com.twinkle.common.core.domain.entity;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.twinkle.common.utils.easyexcel.converter.ReadConverterExpConverter;
import com.twinkle.common.annotation.ReadConverterExp;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.twinkle.common.core.domain.BaseEntity;
import com.twinkle.common.core.domain.dto.SysPostDTO;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.xss.Xss;

import java.util.Date;
import java.util.List;
import java.util.Set;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户对象 sys_user
 *
 * @author twinkle
 */
@ExcelIgnoreUnannotated
public class SysUser extends BaseEntity {
  private static final long serialVersionUID = 1L;

  /** 用户ID */
  @Getter
  @ExcelProperty("用户序号")
  private Long userId;

  /** 部门ID */
  @Getter
  @ExcelProperty("部门编号")
  private Long deptId;

  @Getter
  private String warehouseCode;
  @Schema(description = "是否勾选,false未勾选，true勾选")
  @Getter
  private boolean tickFlag = false;

  /** 用户账号 */
  @ExcelProperty("登录名称")
  private String userName;

  /** 用户昵称 */
  @ExcelProperty("用户名称")
  private String nickName;

  /** 用户邮箱 */
  @ExcelProperty("用户邮箱")
  private String email;

  /** 手机号码 */
  @ExcelProperty("手机号码")
  private String phonenumber;

  /** 用户性别 */
  @Getter
  @ExcelProperty(value = "用户性别", converter = ReadConverterExpConverter.class)
  @ReadConverterExp("0=男,1=女,2=未知")
  private String sex;

  /** 用户头像 */
  @Getter
  private String avatar;

  /** 密码 */
  @Getter
  @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
  private String password;

  /** 帐号状态（0正常 1停用） */
  @Getter
  @ExcelProperty(value = "帐号状态", converter = ReadConverterExpConverter.class)
  @ReadConverterExp("0=正常,1=停用")
  private String status;

  /** 删除标志（0代表存在 2代表删除） */
  @Getter
  private String delFlag;

  /** 最后登录IP */
  @Getter
  @ExcelProperty("最后登录IP")
  private String loginIp;

  /** 最后登录时间 */
  @Getter
  @ExcelProperty("最后登录时间")
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  @ColumnWidth(30)
  private Date loginDate;

  @Getter
  @Setter
  @ExcelProperty("供应商编号")
  private String supplierCode;

  /** 密码修改时间 */
  @Getter
  private Date pwdTime;

  /** 历史密码 */
  @Getter
  @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
  private String historyPwd;

  /** 部门名称（Excel） */
  @Getter
  @ExcelProperty("部门名称")
  private String deptName;

  /** 部门负责人（Excel） */
  @ExcelProperty("部门负责人")
  private String deptLeader;

  /** 部门对象 */
  @Getter
  private SysDept dept;

  /** 角色对象 */
  @Getter
  private List<SysRole> roles;

  /** 岗位组 */
  @Getter
  private List<SysPostDTO> posts;

  /** 角色组 */
  @Getter
  @Setter
  private Long[] roleIds;

  /** 岗位组 */
  @Getter
  private Long[] postIds;

  /** 角色ID */
  @Getter
  private Long roleId;

  /** 直属领导id */
  @Getter
  @Schema(description = "直属领导id")
  private Long leaderId;

  @Getter
  @Schema(description = "直属领导名称")
  private String leaderName;
  @Getter
  @Schema(description = "直属领导账号")
  private String leaderUserName;

  @Getter
  @Schema(description = "多平台店铺ID")
  private List<String> platformStoreIds;

  @Getter
  @Schema(description = "字段权限")
  private Set<String> columnPermissions;

  public SysUser() {}

  public SysUser(Long userId) {
    this.userId = userId;
  }

    public void setUserId(Long userId) {
    this.userId = userId;
  }

  public boolean isAdmin() {
    return isAdmin(this.userId);
  }

  public static boolean isAdmin(Long userId) {
    return userId != null && 1L == userId;
  }

    public void setDeptId(Long deptId) {
    this.deptId = deptId;
  }

  @Xss(message = "用户昵称不能包含脚本字符")
  @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
  public String getNickName() {
    return nickName;
  }

  public void setNickName(String nickName) {
    this.nickName = nickName;
  }

  @Xss(message = "用户账号不能包含脚本字符")
  @NotBlank(message = "用户账号不能为空")
  @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  @Email(message = "邮箱格式不正确")
  @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
  public String getPhonenumber() {
    return phonenumber;
  }

  public void setPhonenumber(String phonenumber) {
    this.phonenumber = phonenumber;
  }

    public void setSex(String sex) {
    this.sex = sex;
  }

    public void setAvatar(String avatar) {
    this.avatar = avatar;
  }

    public void setPassword(String password) {
    this.password = password;
  }

    public void setStatus(String status) {
    this.status = status;
  }

    public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

    public void setLoginIp(String loginIp) {
    this.loginIp = loginIp;
  }

    public void setLoginDate(Date loginDate) {
    this.loginDate = loginDate;
  }

    public void setDept(SysDept dept) {
    this.dept = dept;
  }

    public void setRoles(List<SysRole> roles) {
    this.roles = roles;
  }

    public void setRoleIds(Long[] roleIds) {
    this.roleIds = roleIds;
  }

    public void setPostIds(Long[] postIds) {
    this.postIds = postIds;
  }

    public void setRoleId(Long roleId) {
    this.roleId = roleId;
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
        .append("userId", getUserId())
        .append("deptId", getDeptId())
        .append("userName", getUserName())
        .append("nickName", getNickName())
        .append("email", getEmail())
        .append("phonenumber", getPhonenumber())
        .append("sex", getSex())
        .append("avatar", getAvatar())
        .append("status", getStatus())
        .append("delFlag", getDelFlag())
        .append("loginIp", getLoginIp())
        .append("loginDate", getLoginDate())
        .append("createBy", getCreateBy())
        .append("createTime", getCreateTime())
        .append("updateBy", getUpdateBy())
        .append("updateTime", getUpdateTime())
        .append("remark", getRemark())
        .append("dept", getDept())
        .toString();
  }

  public boolean isTickFlag() {
    return tickFlag;
  }

  public void setTickFlag(boolean tickFlag) {
    this.tickFlag = tickFlag;
  }

  public String getWarehouseCode() {
    return warehouseCode;
  }

  public void setWarehouseCode(String warehouseCode) {
    this.warehouseCode = warehouseCode;
  }

  public void setLeaderId(Long leaderId) {
    this.leaderId = leaderId;
  }

    public void setLeaderName(String leaderName) {
    this.leaderName = leaderName;
  }

  public void setLeaderUserName(String leaderUserName) {
    this.leaderUserName = leaderUserName;
  }

    public void setPosts(List<SysPostDTO> posts) {
    this.posts = posts;
  }

    public void setPlatformStoreIds(List<String> platformStoreIds) {
    this.platformStoreIds = platformStoreIds;
  }

    public void setPwdTime(Date pwdTime) {
    this.pwdTime = pwdTime;
  }

    public void setHistoryPwd(String historyPwd) {
    this.historyPwd = historyPwd;
  }

    public void setColumnPermissions(Set<String> columnPermissions) {
    this.columnPermissions = columnPermissions;
  }



  public String getDeptName() {
    return deptName;
  }

  public void setDeptName(String deptName) {
    this.deptName = deptName;
  }

  public String getDeptLeader() {
    return deptLeader;
  }

  public void setDeptLeader(String deptLeader) {
    this.deptLeader = deptLeader;
  }

  /** 是否合作伙伴，扩展属性有供应商编码的用户为合作伙伴* */
  public boolean isPartner() {
    return StringUtils.isNotEmpty(supplierCode);
  }


}

