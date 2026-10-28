package com.twinkle.system.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.DataScope;
import com.twinkle.common.constant.UserConstants;
import com.twinkle.common.core.domain.TreeSelect;
import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.entity.SysUserInfo;
import com.twinkle.common.enums.YesNoState;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.bean.BeanValidators;
import com.twinkle.common.utils.spring.SpringUtils;
import com.twinkle.system.domain.*;
import com.twinkle.system.domain.dto.userextend.UserExtendPropertyQueryDTO;
import com.twinkle.system.domain.vo.*;
import com.twinkle.system.domain.vo.userhandover.UserDeactivateVO;
import com.twinkle.system.event.SysUserUpdatedEvent;
import com.twinkle.system.mapper.*;
import com.twinkle.system.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.twinkle.common.utils.StringUtils.isNotEmpty;

/**
 * 用户 业务层处理
 * 
 * @author twinkle
 */
@Service
public class SysUserServiceImpl implements ISysUserService
{
    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);
    private static final int MAX_HISTORY = 10;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPostMapper postMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    protected Validator validator;

    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private ISysUserPlatformStoreService sysUserPlatformStoreService;

    @Autowired
    private IUserExtendPropertyService userExtendPropertyService;

    /**
     * 根据条件分页查询用户列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUserList(SysUser user)
    {
        return userMapper.selectUserList(user);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectAllocatedList(SysUser user)
    {
        return userMapper.selectAllocatedList(user);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUnallocatedList(SysUser user)
    {
        return userMapper.selectUnallocatedList(user);
    }

    /**
     * 通过用户名查询用户
     * 
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByUserName(String userName)
    {
        return userMapper.selectUserByUserName(userName);
    }
    @Override
    public List<SysUserInfo> selectUserByUserNameList(List<String> userNameList){
        return userMapper.selectUserByUserNameList(userNameList);
    }

    @Override
    public List<SysUserInfo> selectUserByUserByList(List<String> userByList){
        return userMapper.selectUserByUserByList(userByList);
    }

    /**
     * 通过用户ID查询用户
     * 
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserById(Long userId)
    {
        return userMapper.selectUserById(userId);
    }

    @Override
    public SysUser selectLeaderUser(Long userId) {
        SysUser sysUser = this.selectUserById(userId);
        if(ObjectUtil.isNull(sysUser) || ObjectUtil.isNull(sysUser.getLeaderId())){
            return null;
        }
        SysUser leaderSysUser = this.selectUserById(sysUser.getLeaderId());
        if (leaderSysUser == null
            || StrUtil.equals(leaderSysUser.getDelFlag(), "2")
            || StrUtil.equals(leaderSysUser.getStatus(), "1")) {
          return null;
        }
        return leaderSysUser;
    }

    @Override
    public List<SysUser> selectUserByIds(List<Long> userIds) {
        return userMapper.selectUserByIds(userIds);
    }

    @Override
    public List<SysUser> selectDirectSubordinates(Long leaderId) {
        if (leaderId == null || leaderId <= 0) {
            return Collections.emptyList();
        }
        return userMapper.selectDirectSubordinates(leaderId);
    }

    /**
     * 查询用户所属角色组
     * 
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName)
    {
        List<SysRole> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysRole::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     * 
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName)
    {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysPost::getPostName).collect(Collectors.joining(","));
    }

    @Override
    public List<UserDeactivateVO> selectUserDeactivateHandoverVO(String nickName, long leaderId) {
        return userMapper.selectUserDeactivateHandoverVO(nickName,leaderId);
    }

    /**
     * 校验用户名称是否唯一
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkUserNameUnique(user.getUserName());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkPhoneUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkEmailUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkEmailUnique(user.getEmail());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     * 
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(SysUser user)
    {
        if (StringUtils.isNotNull(user.getUserId()) && user.isAdmin())
        {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户是否有数据权限
     * 
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId)
    {
        if (!SysUser.isAdmin(SecurityUtils.getUserId()))
        {
            SysUser user = new SysUser();
            user.setUserId(userId);
            List<SysUser> users = SpringUtils.getAopProxy(this).selectUserList(user);
            if (StringUtils.isEmpty(users))
            {
                throw new ServiceException("没有权限访问用户数据！");
            }
        }
    }

    /**
     * 新增保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertUser(SysUser user)
    {
        // 根据userId查询nickname
        Optional<String> optional = Optional.ofNullable(userMapper.selectUserById(user.getLeaderId()))
                .map(SysUser::getNickName);
        optional.ifPresent(user::setLeaderName);

        // 新增用户信息
        int rows = userMapper.insertUser(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 注册用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(SysUser user)
    {
        return userMapper.insertUser(user) > 0;
    }

    /**
     * 修改保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateUser(SysUser user)
    {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        // 设置直属领导信息
        String leaderName = Optional.ofNullable(userMapper.selectUserById(user.getLeaderId()))
                .map(SysUser::getNickName).orElse(StringUtils.EMPTY);
        user.setLeaderName(leaderName);
        userMapper.updateUser(user);

        // 发布RoleUpdateEvent 更新已登录用户的认证信息
        applicationEventPublisher.publishEvent(new SysUserUpdatedEvent(this, user.getUserName()));

        return 1;
    }

    /**
     * 用户授权角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional
    public void insertUserAuth(Long userId, Long[] roleIds)
    {
        SysUser user = selectUserById(userId);
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);

        // 发布RoleUpdateEvent 更新已登录用户的认证信息
        applicationEventPublisher.publishEvent(new SysUserUpdatedEvent(this, user.getUserName()));
    }

    /**
     * 修改用户状态
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户基本信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户头像
     * 
     * @param userName 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(String userName, String avatar)
    {
        return userMapper.updateUserAvatar(userName, avatar) > 0;
    }

    /**
     * 重置用户密码
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 重置用户密码
     * 
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    @Override
    public int resetUserPwd(String userName, String password)
    {
        SysUser sysUser =  selectUserByUserName(userName);
        if(ObjectUtil.isNull(sysUser)){
            return 0;
        }

        List<String> history = StrUtil.split(sysUser.getHistoryPwd(), ",");
        if (history.size() >= MAX_HISTORY) {
            history.remove(0);
        }
        history.add(password);
        String historyPwd = String.join(",", history);

        return userMapper.resetUserPwd(userName, password, historyPwd);
    }

    /**
     * 新增用户角色信息
     * 
     * @param user 用户对象
     */
    public void insertUserRole(SysUser user)
    {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户岗位信息
     * 
     * @param user 用户对象
     */
    public void insertUserPost(SysUser user)
    {
        Long[] posts = user.getPostIds();
        if (StringUtils.isNotEmpty(posts))
        {
            // 新增用户与岗位管理
            List<SysUserPost> list = new ArrayList<SysUserPost>(posts.length);
            for (Long postId : posts)
            {
                SysUserPost up = new SysUserPost();
                up.setUserId(user.getUserId());
                up.setPostId(postId);
                list.add(up);
            }
            userPostMapper.batchUserPost(list);
        }
    }

    /**
     * 新增用户角色信息
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds)
    {
        if (StringUtils.isNotEmpty(roleIds))
        {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<SysUserRole>(roleIds.length);
            for (Long roleId : roleIds)
            {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 通过用户ID删除用户
     * 
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserById(Long userId)
    {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds)
    {
        for (Long userId : userIds)
        {
            checkUserAllowed(new SysUser(userId));
            checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     * 
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName)
    {
        if (StringUtils.isNull(userList) || userList.size() == 0)
        {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (SysUser user : userList)
        {
            try
            {
                // 验证是否存在这个用户
                SysUser u = userMapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u))
                {
                    BeanValidators.validateWithException(validator, user);
                    deptService.checkDeptDataScope(user.getDeptId());
                    String password = configService.selectConfigByKey("sys.user.initPassword");
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insertUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                }
                else if (isUpdateSupport)
                {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    deptService.checkDeptDataScope(user.getDeptId());
                    user.setUserId(u.getUserId());
                    user.setUpdateBy(operName);
                    userMapper.updateUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public List<DeptUserTreeVO> userTree() {
        List<SysDept> depts = deptMapper.selectDeptList(new SysDept());
        Assert.notEmpty(depts, "部门信息缺失");
        List<TreeSelect> treeSelects = deptService.buildDeptTreeSelect(depts);

        List<DeptUserTreeVO> list = new ArrayList<>();
        // 遍历树结构 分别通过id作为deptId查询用户信息 并组装children
        treeSelects.forEach(treeSelect -> {
            // 递归调用
            DeptUserTreeVO deptUserTreeVO = getDeptUserTreeVO(treeSelect);
            list.add(deptUserTreeVO);
        });
        return list;
    }

    @Override
    public List<NewDeptUserTreeVO> newUserTree() {
        List<SysDept> depts = deptMapper.selectDeptList(new SysDept());
        Assert.notEmpty(depts, "部门信息缺失");
        List<TreeSelect> treeSelects = deptService.buildDeptTreeSelect(depts);

        List<NewDeptUserTreeVO> list = new ArrayList<>();
        // 遍历树结构 分别通过id作为deptId查询用户信息 并组装children
        treeSelects.forEach(treeSelect -> {
            NewDeptUserTreeVO deptUserTreeVO = getNewDeptUserTreeVO(treeSelect);
            list.add(deptUserTreeVO);
        });
        return list;
    }

    @Override
    public List<SysUser> selectUserByUserNames(String[] userNames) {
        return userMapper.selectUserByUserNames(userNames);
    }

    @Override
    public UserPlatformStoreTreeVO userPlatformStoreTree(Long userId) {
        // 查询用户
        SysUser sysUser = userMapper.selectUserById(userId);
        Assert.notNull(sysUser, "用户不存在");

        // 查询用户所属的平台店铺
        List<SysUserPlatformStore> userPlatformStores = sysUserPlatformStoreService.selectByUserId(userId);
        List<String> platformStoreIds = userPlatformStores.stream()
                                                          .map(SysUserPlatformStore::getPlatformStoreId)
                                                          .collect(Collectors.toList());

        // 构建平台店铺树VO
        List<PlatformStoreTreeVO> platformStoreTreeVOS = sysUserPlatformStoreService.platformStoreTree();

        return UserPlatformStoreTreeVO.builder()
                                      .platformStoreIds(platformStoreIds)
                                      .platformStoreTreeVOS(platformStoreTreeVOS)
                                      .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUserPlatform(SysUser user) {
        long userId = user.getUserId();
        List<String> platformStoreIds = user.getPlatformStoreIds();

        // 删除旧的
        sysUserPlatformStoreService.deleteByUserId(user.getUserId());

        // 处理新的
        if (isNotEmpty(platformStoreIds)) {
            // 新增用户与角色管理
            sysUserPlatformStoreService.batchInsert(SysUserPlatformStore.buildUserPlatformStores(platformStoreIds, userId));
        }

        // 发布UserUpdateEvent 更新已登录用户的认证信息
        applicationEventPublisher.publishEvent(new SysUserUpdatedEvent(this, user.getUserName()));
        return 1;
    }

    @Override
    public SysUserVO getUserWithExtendProperty(Long userId) {
        SysUser user= userMapper.selectUserById(userId);
        List<UserExtendPropertyVO> userExtendProperties = userExtendPropertyService.list(UserExtendPropertyQueryDTO.builder().userId(userId).build());
        if(user!=null){
            return SysUserVO.of(user.getUserId(), user.getUserName(), user.getNickName(), userExtendProperties);
        }
        return null;
    }

    /**
     * 获取部门用户树结构
     *
     * @param treeSelect 部门树节点
     * @return 部门用户树结构
     */
    private DeptUserTreeVO getDeptUserTreeVO(TreeSelect treeSelect) {
        DeptUserTreeVO deptUserTreeVO = new DeptUserTreeVO();
        deptUserTreeVO.setValue(treeSelect.getId());
        deptUserTreeVO.setLabel(treeSelect.getLabel());
        List<DeptUserTreeVO.UserVO> users = getUsersVOByDeptId(deptUserTreeVO.getValue());
        if(!CollectionUtils.isEmpty(users)){
            deptUserTreeVO.setUserList(users);
        }
        List<TreeSelect> children = treeSelect.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            // 递归调用 直至没有children
            List<DeptUserTreeVO> childrenVO = new ArrayList<>();
            children.forEach(child -> {
                childrenVO.add(getDeptUserTreeVO(child));
            });
            deptUserTreeVO.setChildren(childrenVO);
        }
        return deptUserTreeVO;
    }

    /**
     * 获取部门用户树结构
     *
     * @param treeSelect 部门树节点
     * @return 部门用户树结构
     */
    private NewDeptUserTreeVO getNewDeptUserTreeVO(TreeSelect treeSelect) {
        NewDeptUserTreeVO deptUserTreeVO = new NewDeptUserTreeVO();
        deptUserTreeVO.setValue(treeSelect.getId());
        deptUserTreeVO.setLabel(treeSelect.getLabel());
        //deptUserTreeVO.setDataType(0);
        List<NewDeptUserTreeVO.UserVO> users = getNewUsersVOByDeptId(deptUserTreeVO.getValue());
        if(!CollectionUtils.isEmpty(users)){
            deptUserTreeVO.setUserList(users);
        }
        List<TreeSelect> children = treeSelect.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            // 递归调用 直至没有children
            List<NewDeptUserTreeVO> childrenVO = new ArrayList<>();
            children.forEach(child -> {
                childrenVO.add(getNewDeptUserTreeVO(child));
            });
            deptUserTreeVO.setChildren(childrenVO);
        }
        return deptUserTreeVO;
    }

    /**
     * 获取用户信息
     *
     * @param deptId 部门id
     * @return 用户信息
     */
    private List<DeptUserTreeVO.UserVO> getUsersVOByDeptId(Long deptId) {
        List<SysUser> userList = userMapper.selectUserByDeptId(deptId);
        List<DeptUserTreeVO.UserVO> userVOList = new ArrayList<>();
        userList.forEach(user -> {
            DeptUserTreeVO.UserVO userVO = new DeptUserTreeVO.UserVO();
            userVO.setValue(user.getUserId());
            userVO.setLabel(String.valueOf(YesNoState.YES.getCode())
                                  .equalsIgnoreCase(user.getStatus()) ?
                                    user.getNickName() + "（停用）" :
                                    user.getNickName());
            userVOList.add(userVO);
        });
        return userVOList;
    }

    /**
     * 获取用户信息
     *
     * @param deptId 部门id
     * @return 用户信息
     */
    private List<NewDeptUserTreeVO.UserVO> getNewUsersVOByDeptId(Long deptId) {
        List<SysUser> userList = userMapper.selectUserByDeptId(deptId);
        List<NewDeptUserTreeVO.UserVO> userVOList = new ArrayList<>();

        userList.forEach(user -> {
            NewDeptUserTreeVO.UserVO userVO = new NewDeptUserTreeVO.UserVO();
            userVO.setValue(user.getUserId());
            userVO.setLabel(String.valueOf(YesNoState.YES.getCode())
                                  .equalsIgnoreCase(user.getStatus()) ?
                                    user.getNickName() + "（停用）" :
                                    user.getNickName());
            //userVO.setDataType(1);
            if(user.getStatus().equals(String.valueOf(YesNoState.NO.getCode()))){
                userVOList.add(userVO);
            }
        });
        return userVOList;
    }



    /**
     * 选人搜索：仅启用账号，故意不加 @DataScope，避免普通业务选人被部门范围挡住。
     * @param keyword 可选关键词
     * @return 候选实体
     */
    @Override
    public List<SysUser> searchActiveByKeyword(String keyword)
    {
        return userMapper.selectActiveUsersByKeyword(keyword);
    }

    /**
     * 选人回显：含停用，不加 @DataScope。
     * @param userNames 账号列表
     * @return 匹配实体
     */
    @Override
    public List<SysUser> findByUserNamesForPicker(List<String> userNames)
    {
        return userMapper.selectUsersByUserNamesForPicker(userNames);
    }
}
