package com.twinkle.web.controller.appService;

import com.twinkle.common.core.domain.entity.SysMenu;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.system.service.ISysMenuService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.json.JsonMapper;

@Service
public class SysMenuAppService {
  @Autowired private ISysMenuService menuService;

  /**
   * Exports a menu tree with the Jackson 3 JSON implementation.
   *
   * @param resp download response
   * @param menuId optional subtree root
   * @throws IOException response stream failure
   */
  public void doGetFile(HttpServletResponse resp, Long menuId) throws IOException {

    List<SysMenu> allMenuList = menuService.selectMenuList(1L);
    List<SysMenu> menuTrees = menuService.buildMenuTree(allMenuList);
    SysMenu sysMenu = null;
    if (menuId == null) {
      sysMenu = new SysMenu();
      sysMenu.setChildren(menuTrees);
    } else {
      sysMenu = findMenuInTree(menuTrees, menuId);
    }
    JsonMapper objectMapper = JsonMapper.builder().build();
    // 设置响应头
    resp.setContentType("application/json");
    resp.setCharacterEncoding("UTF-8");
    String fileName = "菜单" + DateUtils.dateTimeNow() + ".json";
    String percentEncodedFileName =
        URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()).replaceAll("\\+", "%20");
    resp.setHeader(
        "Content-Disposition", "attachment; filename=\"" + percentEncodedFileName + "\"");
    resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    resp.setHeader("Pragma", "no-cache");
    resp.setDateHeader("Expires", 0);

    String contentDispositionValue =
        "inline;filename="
            + percentEncodedFileName
            + ";"
            + "filename*="
            + "utf-8''"
            + percentEncodedFileName;

    resp.addHeader("Access-Control-Expose-Headers", "Content-Disposition,download-filename");
    resp.setHeader("Content-disposition", contentDispositionValue.toString());
    resp.setHeader("download-filename", percentEncodedFileName);
    // 将对象写入响应输出流
    try (OutputStream out = resp.getOutputStream()) {
      objectMapper.writeValue(out, sysMenu);
    }
  }

  private SysMenu findMenuInTree(List<SysMenu> menuTrees, Long targetId) {
    for (SysMenu menu : menuTrees) {
      if (menu.getMenuId().equals(targetId)) {
        return menu; // 找到当前节点，立即返回
      }

      if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
        SysMenu found = findMenuInTree(menu.getChildren(), targetId);
        if (found != null) {
          return found; // 子树中找到，继续向上返回
        }
      }
    }
    return null; // 没有找到
  }

  /**
   * Imports a menu JSON subtree.
   *
   * @param file uploaded JSON document
   * @param menuId optional parent menu
   * @return operation result
   * @throws Exception malformed input or persistence failure
   */
  public String importData(MultipartFile file, Long menuId) throws Exception {
    if (file.isEmpty()) {
      return "上传的文件不能为空";
    }

    if (!Objects.requireNonNull(file.getOriginalFilename()).endsWith(".json")) {
      return "请上传JSON格式的文件";
    }

    SysMenu sysMenu = JsonMapper.builder().build().readValue(file.getInputStream(), SysMenu.class);
    sysMenu.setMenuId(null);
    if (menuId != null) {
      sysMenu.setParentId(menuId);

    } else {
      sysMenu.setParentId(0L);
    }
    if (sysMenu == null) {
      return "上传的文件对象不能为空";
    }
    menuService.insertMenu(sysMenu);
    // 循环处理
    doSave(sysMenu.getChildren(), sysMenu.getMenuId());
    return "导入成功";
  }

  private void doSave(List<SysMenu> children, Long parentId) {
    if (children != null && !children.isEmpty()) {
      for (SysMenu child : children) {
        child.setMenuId(null);
        child.setParentId(parentId);
        menuService.insertMenu(child);
        doSave(child.getChildren(), child.getMenuId());
      }
    } else {
      return;
    }
  }
}
