package com.twinkle.web.controller.system;



import java.io.IOException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.system.domain.dto.SysRoleColumnDTO;
import com.twinkle.system.service.ISysRoleColumnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.web.domain.assembler.SystemResponseAssembler;
import com.twinkle.web.domain.vo.RoleDeptResponse;
import com.twinkle.common.core.domain.entity.SysDept;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.framework.web.service.SysPermissionService;
import com.twinkle.framework.web.service.TokenService;
import com.twinkle.system.domain.SysUserRole;
import com.twinkle.system.service.ISysDeptService;
import com.twinkle.system.service.ISysRoleService;
import com.twinkle.system.service.ISysUserService;

/**
 * 角色信息
 * 
 * @author twinkle
 */
@Tag(name ="角色")
@RestController
@RequestMapping("/system/role")
public class SysRoleController extends BaseController
{
    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysDeptService deptService;
    @Autowired private ISysRoleColumnService roleColumnService;

    @PreAuthorize("@ss.hasPermi('system:role:list')")
    /** @param role 查询条件 @return 角色行数组与原分页元数据 */
    @GetMapping("/list")
    public TableDataInfo<List<SysRole>> list(SysRole role)
    {
        startPage();
        List<SysRole> list = roleService.selectRoleList(role);
        return getDataTable(list);
    }

    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:role:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysRole role) throws IOException
    {
        List<SysRole> list = roleService.selectRoleList(role);
        EasyExcelUtil.export(response, "角色数据", list, SysRole.class);
    }

    /**
     * 根据角色编号获取详细信息。
     * @param roleId 角色ID @return 可见角色详情
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping(value = "/{roleId}")
    public AjaxResultNew<SysRole> getInfo(@PathVariable Long roleId)
    {
        roleService.checkRoleDataScope(roleId);
        return AjaxResultNew.success(roleService.selectRoleById(roleId));
    }

    /**
     * 新增角色。
     * @param role 待新增角色 @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResultNew<Void> add(@Validated @RequestBody SysRole role)
    {
        if (!roleService.checkRoleNameUnique(role))
        {
            return AjaxResultNew.error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        }
        else if (!roleService.checkRoleKeyUnique(role))
        {
            return AjaxResultNew.error("新增角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setCreateBy(getUsername());
        return AjaxResultNew.fromRows(roleService.insertRole(role));

    }

    /**
     * 修改保存角色。
     * @param role 待更新角色 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResultNew<Void> edit(@Validated @RequestBody SysRole role)
    {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        if (!roleService.checkRoleNameUnique(role))
        {
            return AjaxResultNew.error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        }
        else if (!roleService.checkRoleKeyUnique(role))
        {
            return AjaxResultNew.error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(getUsername());
        
        if (roleService.updateRole(role) > 0)
        {
            // 更新缓存用户权限
            LoginUser loginUser = getLoginUser();
            if (StringUtils.isNotNull(loginUser.getUser()) && !loginUser.getUser().isAdmin())
            {
                loginUser.setPermissions(permissionService.getMenuPermission(loginUser.getUser()));
                loginUser.setUser(userService.selectUserByUserName(loginUser.getUser().getUserName()));
                tokenService.setLoginUser(loginUser);
            }
            return AjaxResultNew.success();
        }
        return AjaxResultNew.error("修改角色'" + role.getRoleName() + "'失败，请联系管理员");
    }

    /**
     * 修改保存数据权限。
     * @param role 角色与数据范围 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/dataScope")
    public AjaxResultNew<Void> dataScope(@RequestBody SysRole role)
    {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        return AjaxResultNew.fromRows(roleService.authDataScope(role));
    }

    /**
     * 状态修改。
     * @param role 目标角色和状态 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResultNew<Void> changeStatus(@RequestBody SysRole role)
    {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        role.setUpdateBy(getUsername());
        return AjaxResultNew.fromRows(roleService.updateRoleStatus(role));
    }

    /**
     * 删除角色。
     * @param roleIds 角色ID集合 @return 删除结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{roleIds}")
    public AjaxResultNew<Void> remove(@PathVariable Long[] roleIds)
    {
        return AjaxResultNew.fromRows(roleService.deleteRoleByIds(roleIds));
    }

    /**
     * 获取角色选择框列表。
     * @return 现有可选角色
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping("/optionselect")
    public AjaxResultNew<List<SysRole>> optionselect()
    {
        return AjaxResultNew.success(roleService.selectRoleAll());
    }

    /**
     * 查询已分配用户角色列表。
     * @param user 查询条件 @return 用户行数组与原分页元数据
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/authUser/allocatedList")
    public TableDataInfo<List<SysUser>> allocatedList(SysUser user)
    {
        startPage();
        List<SysUser> list = userService.selectAllocatedList(user);
        return getDataTable(list);
    }

    /**
     * 查询未分配用户角色列表。
     * @param user 查询条件 @return 用户行数组与原分页元数据
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/authUser/unallocatedList")
    public TableDataInfo<List<SysUser>> unallocatedList(SysUser user)
    {
        startPage();
        List<SysUser> list = userService.selectUnallocatedList(user);
        return getDataTable(list);
    }

    /**
     * 取消授权用户。
     * @param userRole 用户角色关联 @return 取消结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancel")
    public AjaxResultNew<Void> cancelAuthUser(@RequestBody SysUserRole userRole)
    {
        return AjaxResultNew.fromRows(roleService.deleteAuthUser(userRole));
    }

    /**
     * 批量取消授权用户。
     * @param roleId 角色ID @param userIds 用户ID集合 @return 取消结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancelAll")
    public AjaxResultNew<Void> cancelAuthUserAll(Long roleId, Long[] userIds)
    {
        return AjaxResultNew.fromRows(roleService.deleteAuthUsers(roleId, userIds));
    }

    /**
     * 批量选择用户授权。
     * @param roleId 角色ID @param userIds 用户ID集合 @return 授权结果
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/selectAll")
    public AjaxResultNew<Void> selectAuthUserAll(Long roleId, Long[] userIds)
    {
        roleService.checkRoleDataScope(roleId);
        return AjaxResultNew.fromRows(roleService.insertAuthUsers(roleId, userIds));
    }

    /**
     * 获取对应角色部门树列表。
     * @param roleId 角色ID @return 现有已选部门与部门树
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping(value = "/deptTree/{roleId}")
    public RoleDeptResponse deptTree(@PathVariable("roleId") Long roleId)
    {
        return SystemResponseAssembler.roleDepartments(deptService.selectDeptListByRoleId(roleId),
            deptService.selectDeptTreeList(new SysDept()));
    }


  @Operation(summary = "字段权限")
    @Log(title = "角色管理", businessType = BusinessType.OTHER)
    @PostMapping(value = "/column")
    public AjaxResultNew<Integer> updateRoleColumn(@Valid @RequestBody SysRoleColumnDTO roleColumn) {
        return AjaxResultNew.success(roleColumnService.updateRoleColumn(roleColumn));
    }
}

