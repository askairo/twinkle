package com.twinkle.system.mapper;

import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.entity.SysUserInfo;
import com.twinkle.system.domain.vo.userhandover.UserDeactivateVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表 数据层
 *
 * @author twinkle
 */
public interface SysUserMapper {
  /**
   * 根据条件分页查询用户列表
   *
   * @param sysUser 用户信息
   * @return 用户信息集合信息
   */
  public List<SysUser> selectUserList(SysUser sysUser);

  /**
   * 根据条件分页查询已配用户角色列表
   *
   * @param user 用户信息
   * @return 用户信息集合信息
   */
  public List<SysUser> selectAllocatedList(SysUser user);

  /**
   * 根据条件分页查询未分配用户角色列表
   *
   * @param user 用户信息
   * @return 用户信息集合信息
   */
  public List<SysUser> selectUnallocatedList(SysUser user);

  /**
   * 根据部门id查询用户信息
   *
   * @param deptId 部门id
   * @return 用户信息
   */
  public List<SysUser> selectUserByDeptId(Long deptId);

  /**
   * 通过用户名查询用户
   *
   * @param userName 用户名
   * @return 用户对象信息
   */
  public SysUser selectUserByUserName(String userName);

  public List<SysUserInfo> selectUserByUserNameList(List<String> userNameList);

  public List<SysUserInfo> selectUserByUserByList(List<String> userByList);

  /**
   * 通过用户ID查询用户
   *
   * @param userId 用户ID
   * @return 用户对象信息
   */
  public SysUser selectUserById(Long userId);

  /**
   * 通过用户ID集合查询用户
   *
   * @param userIds 用户ID集合
   * @return 用户对象信息
   */
  public List<SysUser> selectUserByIds(List<Long> userIds);

  /**
   * 查询直属下属用户列表
   *
   * @param leaderId 直属领导ID
   * @return 用户列表
   */
  public List<SysUser> selectDirectSubordinates(Long leaderId);

  /**
   * 获取停用用户列表
   *
   * <p>待交接的账户
   *
   * @param nickName 昵称
   * @param leaderId 直属领导Id
   * @return 停用用户列表
   */
  public List<UserDeactivateVO> selectUserDeactivateHandoverVO(
      @Param("nickName") String nickName, @Param("leaderId") long leaderId);

  /**
   * 新增用户信息
   *
   * @param user 用户信息
   * @return 结果
   */
  public int insertUser(SysUser user);

  /**
   * 修改用户信息
   *
   * @param user 用户信息
   * @return 结果
   */
  public int updateUser(SysUser user);

  /**
   * 修改用户头像
   *
   * @param userName 用户名
   * @param avatar 头像地址
   * @return 结果
   */
  public int updateUserAvatar(@Param("userName") String userName, @Param("avatar") String avatar);

  /**
   * 重置用户密码
   *
   * @param userName 用户名
   * @param password 密码
   * @param historyPwd 历史密码
   * @return 结果
   */
  public int resetUserPwd(
      @Param("userName") String userName,
      @Param("password") String password,
      @Param("historyPwd") String historyPwd);

  /**
   * 通过用户ID删除用户
   *
   * @param userId 用户ID
   * @return 结果
   */
  public int deleteUserById(Long userId);

  /**
   * 批量删除用户信息
   *
   * @param userIds 需要删除的用户ID
   * @return 结果
   */
  public int deleteUserByIds(Long[] userIds);

  /**
   * 校验用户名称是否唯一
   *
   * @param userName 用户名称
   * @return 结果
   */
  public SysUser checkUserNameUnique(String userName);

  /**
   * 校验手机号码是否唯一
   *
   * @param phonenumber 手机号码
   * @return 结果
   */
  public SysUser checkPhoneUnique(String phonenumber);

  /**
   * 校验email是否唯一
   *
   * @param email 用户邮箱
   * @return 结果
   */
  public SysUser checkEmailUnique(String email);

  /**
   * 通过账号查询用户信息
   *
   * @param userNames 用户账号
   * @return
   */
  public List<SysUser> selectUserByUserNames(String[] userNames);

  /**
   * 选人器用：仅启用且未删除账号；可选关键词匹配账号或昵称；无数据范围。
   *
   * @param keyword 可选关键词，空白表示不限制
   * @return 候选用户（调用方再做字段白名单）
   */
  public List<SysUser> selectActiveUsersByKeyword(@Param("keyword") String keyword);

  /**
   * 选人器回显：按账号精确取未删除用户（含停用），无数据范围。
   *
   * @param userNames 账号列表
   * @return 匹配用户
   */
  public List<SysUser> selectUsersByUserNamesForPicker(@Param("userNames") List<String> userNames);
}


