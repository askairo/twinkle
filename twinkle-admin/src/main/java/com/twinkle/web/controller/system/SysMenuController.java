package com.twinkle.web.controller.system;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.constant.UserConstants;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.domain.TreeSelect;
import com.twinkle.web.domain.assembler.SystemResponseAssembler;
import com.twinkle.web.domain.vo.RoleMenuResponse;
import com.twinkle.common.core.domain.entity.SysMenu;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.service.ISysMenuService;
import com.twinkle.web.controller.appService.SysMenuAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 菜单信息
 * 
 * @author twinkle
 */
@Tag(name ="菜单")
@RestController
@RequestMapping("/system/menu")
public class SysMenuController extends BaseController
{
    @Autowired
    private ISysMenuService menuService;
    @Autowired
    private SysMenuAppService appService;

    /**
     * 获取菜单列表。
     * @param menu 查询条件 @return 现有范围内菜单集合
     */
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @GetMapping("/list")
    public AjaxResultNew<List<SysMenu>> list(SysMenu menu)
    {
        List<SysMenu> menus = menuService.selectMenuList(menu, getUserId());
        return AjaxResultNew.success(menus);
    }

    /**
     * 根据菜单编号获取详细信息。
     * @param menuId 菜单ID @return 菜单详情
     */
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    @GetMapping(value = "/{menuId}")
    public AjaxResultNew<SysMenu> getInfo(@PathVariable Long menuId)
    {
        return AjaxResultNew.success(menuService.selectMenuById(menuId));
    }

    /**
     * 获取菜单下拉树列表。
     * @param menu 查询条件 @return 现有菜单树
     */
    @GetMapping("/treeselect")
    public AjaxResultNew<List<TreeSelect>> treeselect(SysMenu menu)
    {
        List<SysMenu> menus = menuService.selectMenuList(menu, getUserId());
        return AjaxResultNew.success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 加载对应角色菜单列表树。
     * @param roleId 角色ID @return 顶层已选ID和菜单树
     */
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public RoleMenuResponse roleMenuTreeselect(@PathVariable("roleId") Long roleId)
    {
        List<SysMenu> menus = menuService.selectMenuList(getUserId());
        return SystemResponseAssembler.roleMenus(menuService.selectMenuListByRoleId(roleId),
            menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 新增菜单。
     * @param menu 菜单资料 @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResultNew<Void> add(@Validated @RequestBody SysMenu menu)
    {
        if (!menuService.checkMenuNameUnique(menu))
        {
            return AjaxResultNew.error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath()))
        {
            return AjaxResultNew.error("新增菜单'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
        }
        menu.setCreateBy(getUsername());
        return AjaxResultNew.fromRows(menuService.insertMenu(menu));
    }

    /**
     * 修改菜单。
     * @param menu 菜单资料 @return 更新结果
     */
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResultNew<Void> edit(@Validated @RequestBody SysMenu menu)
    {
        if (!menuService.checkMenuNameUnique(menu))
        {
            return AjaxResultNew.error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath()))
        {
            return AjaxResultNew.error("修改菜单'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
        }
        else if (menu.getMenuId().equals(menu.getParentId()))
        {
            return AjaxResultNew.error("修改菜单'" + menu.getMenuName() + "'失败，上级菜单不能选择自己");
        }
        menu.setUpdateBy(getUsername());
        return AjaxResultNew.fromRows(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单。
     * @param menuId 菜单ID @return 删除结果或原警告状态
     */
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{menuId}")
    public AjaxResultNew<Void> remove(@PathVariable("menuId") Long menuId)
    {
        if (menuService.hasChildByMenuId(menuId))
        {
            return AjaxResultNew.warn("存在子菜单,不允许删除");
        }
        if (menuService.checkMenuExistRole(menuId))
        {
            return AjaxResultNew.warn("菜单已分配,不允许删除");
        }
        return AjaxResultNew.fromRows(menuService.deleteMenuById(menuId));
    }

  @Operation(summary = "导出")
    @PostMapping("/importFile")
    public void importTemplate(HttpServletResponse response,@RequestParam(value = "menuId",required = false)Long menuId) throws IOException {
        appService.doGetFile(response,menuId);
    }

  /** @param file 菜单JSON文件 @param menuId 可选父菜单ID @return 导入结果消息 */
  @Operation(summary = "导入")
    @Log(title = "菜单管理", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResultNew<Void> importData(@RequestParam("file") MultipartFile file,@RequestParam(value = "menuId",required = false)Long menuId) throws Exception {
        return AjaxResultNew.success(appService.importData(file,menuId), null);
    }
}
