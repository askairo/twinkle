package com.twinkle.generator.util;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.twinkle.common.constant.GenConstants;
import com.twinkle.common.enums.YesNoState;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.generator.config.GenConfig;
import com.twinkle.generator.domain.GenTable;
import com.twinkle.generator.domain.GenTableColumn;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.velocity.VelocityContext;

/**
 * 模板处理工具类
 *
 * @author twinkle
 */
public class VelocityUtils {
  /** 项目空间路径 */
  private static final String PROJECT_PATH = "main/java";

  /** mybatis空间路径 */
  private static final String MYBATIS_PATH = "main/resources/mapper";

  /** 默认上级菜单，系统工具 */
  private static final String DEFAULT_PARENT_MENU_ID = "3";

  /**
   * 设置模板变量，维护作者来自统一项目配置，日期采用生成当日而非历史表记录。
   * @param genTable 待生成的表定义
   * @return 模板上下文
   */
  public static VelocityContext prepareContext(GenTable genTable) {
    String moduleName = genTable.getModuleName();
    String businessName = genTable.getBusinessName();
    String packageName = genTable.getPackageName();
    String tplCategory = genTable.getTplCategory();
    String functionName = genTable.getFunctionName();

    VelocityContext velocityContext = new VelocityContext();
    velocityContext.put("tplCategory", genTable.getTplCategory());
    velocityContext.put("tableName", genTable.getTableName());
    velocityContext.put(
        "functionName", StringUtils.isNotEmpty(functionName) ? functionName : "【请填写功能名称】");
    velocityContext.put("ClassName", genTable.getClassName());
    velocityContext.put("className", StringUtils.uncapitalize(genTable.getClassName()));
    velocityContext.put("moduleName", genTable.getModuleName());
    velocityContext.put("BusinessName", StringUtils.capitalize(genTable.getBusinessName()));
    velocityContext.put("businessName", genTable.getBusinessName());
    velocityContext.put("isWorkflow", genTable.getIsWorkflow());
    velocityContext.put("bizSign", genTable.getBizSign());
    velocityContext.put("lowercaseBizSign", genTable.getBizSign().toLowerCase());
    velocityContext.put("basePackage", getPackagePrefix(packageName));
    velocityContext.put("packageName", packageName);
    velocityContext.put("author", GenConfig.getAuthor());
    velocityContext.put("datetime", DateUtils.getDate());
    velocityContext.put("pkColumn", genTable.getPkColumn());
    velocityContext.put("importList", getImportList(genTable));
    velocityContext.put("permissionPrefix", getPermissionPrefix(moduleName, businessName));
    velocityContext.put("columns", genTable.getColumns());
    velocityContext.put("table", genTable);
    velocityContext.put("dicts", getDicts(genTable));
    setMenuVelocityContext(velocityContext, genTable);
    if (GenConstants.TPL_TREE.equals(tplCategory)) {
      setTreeVelocityContext(velocityContext, genTable);
    }
    if (GenConstants.TPL_SUB.equals(tplCategory)) {
      setSubVelocityContext(velocityContext, genTable);
    }
    return velocityContext;
  }

  public static void setMenuVelocityContext(VelocityContext context, GenTable genTable) {
    String options = genTable.getOptions();
    JSONObject paramsObj = JSON.parseObject(options);
    String parentMenuId = getParentMenuId(paramsObj);
    context.put("parentMenuId", parentMenuId);
  }

  public static void setTreeVelocityContext(VelocityContext context, GenTable genTable) {
    String options = genTable.getOptions();
    JSONObject paramsObj = JSON.parseObject(options);
    String treeCode = getTreecode(paramsObj);
    String treeParentCode = getTreeParentCode(paramsObj);
    String treeName = getTreeName(paramsObj);

    context.put("treeCode", treeCode);
    context.put("treeParentCode", treeParentCode);
    context.put("treeName", treeName);
    context.put("expandColumn", getExpandColumn(genTable));
    if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
      context.put("tree_parent_code", paramsObj.getString(GenConstants.TREE_PARENT_CODE));
    }
    if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
      context.put("tree_name", paramsObj.getString(GenConstants.TREE_NAME));
    }
  }

  public static void setSubVelocityContext(VelocityContext context, GenTable genTable) {
    GenTable subTable = genTable.getSubTable();
    String subTableName = genTable.getSubTableName();
    String subTableFkName = genTable.getSubTableFkName();
    String subClassName = genTable.getSubTable().getClassName();
    String subTableFkClassName = StringUtils.convertToCamelCase(subTableFkName);

    context.put("subTable", subTable);
    context.put("subTableName", subTableName);
    context.put("subTableFkName", subTableFkName);
    context.put("subTableFkClassName", subTableFkClassName);
    context.put("subTableFkclassName", StringUtils.uncapitalize(subTableFkClassName));
    context.put("subClassName", subClassName);
    context.put("subclassName", StringUtils.uncapitalize(subClassName));
    context.put("subImportList", getImportList(genTable.getSubTable()));
  }

  /**
   * 获取模板信息
   *
   * @param tplCategory 生成的模板
   * @param tplWebType 前端类型
   * @param isWorkflow 是否是流程业务表
   * @return 模板列表
   */
  public static List<String> getTemplateList(
      String tplCategory, String tplWebType, Integer isWorkflow) {
    String useWebType = "vm/vue";
    if ("element-plus".equals(tplWebType)) {
      useWebType = "vm/vue/v3";
    }
    List<String> templates = new ArrayList<String>();
    templates.add("vm/java/domain/domain.java.vm");
    templates.add("vm/java/domain/dto/DTO.java.vm");
    templates.add("vm/java/domain/dto/importDTO.java.vm");
    templates.add("vm/java/domain/vo/exportVO.java.vm");
    templates.add("vm/java/domain/assembler/assembler.java.vm");
    templates.add("vm/java/domain/assembler/packageInfo.java.vm");
    if (ObjectUtil.equals(YesNoState.YES.getCode(), isWorkflow)) {
      templates.add("vm/java/domain/dto/applyQueryDTO.java.vm");
      templates.add("vm/java/domain/vo/applyDetailVO.java.vm");
      templates.add("vm/java/domain/vo/applyVO.java.vm");
      templates.add("vm/java/controller/applyController.java.vm");
      templates.add("vm/java/controller/processController.java.vm");
      templates.add("vm/java/service/applyService.java.vm");
      templates.add("vm/java/service/processService.java.vm");
      templates.add("vm/java/service/impl/applyServiceImpl.java.vm");
      templates.add("vm/java/service/impl/processServiceImpl.java.vm");
      templates.add("vm/java/mapper/applyMapper.java.vm");
      templates.add("vm/xml/applyMapper.xml.vm");
    } else {
      templates.add("vm/java/domain/dto/queryDTO.java.vm");
      templates.add("vm/java/domain/vo/detailVO.java.vm");
      templates.add("vm/java/domain/vo/VO.java.vm");
      templates.add("vm/java/controller/controller.java.vm");
      templates.add("vm/java/appservice/appService.java.vm");
      templates.add("vm/java/service/service.java.vm");
      templates.add("vm/java/service/impl/serviceImpl.java.vm");
      templates.add("vm/java/mapper/mapper.java.vm");
      templates.add("vm/xml/mapper.xml.vm");
    }
    templates.add("vm/sql/sql.vm");
    templates.add("vm/js/api.js.vm");
    if (GenConstants.TPL_CRUD.equals(tplCategory)) {
      templates.add(useWebType + "/index.vue.vm");
    } else if (GenConstants.TPL_TREE.equals(tplCategory)) {
      templates.add(useWebType + "/index-tree.vue.vm");
    } else if (GenConstants.TPL_SUB.equals(tplCategory)) {
      templates.add(useWebType + "/index.vue.vm");
      templates.add("vm/java/domain/sub-domain.java.vm");
    }
    return templates;
  }

  /** 获取文件名 */
  public static String getFileName(String template, GenTable genTable) {
    // 文件名称
    String fileName = "";
    // 包路径
    String packageName = genTable.getPackageName();
    // 模块名
    String moduleName = genTable.getModuleName();
    // 大写类名
    String className = genTable.getClassName();
    // 业务名称
    String businessName = genTable.getBusinessName();

    String javaPath = PROJECT_PATH + "/" + StringUtils.replace(packageName, ".", "/");
    String mybatisPath = MYBATIS_PATH + "/" + moduleName;
    String vuePath = "vue";

    if (template.contains("java.vm")) {
      fileName = getJavaFileName(template, javaPath, className);
    } else if (template.toLowerCase().contains("mapper.xml.vm")) {
      fileName = StringUtils.format("{}/{}Mapper.xml", mybatisPath, className);
    } else if (template.contains("sql.vm")) {
      fileName = businessName + "Menu.sql";
    } else if (template.contains("api.js.vm")) {
      fileName = StringUtils.format("{}/api/{}/{}.js", vuePath, moduleName, businessName);
    } else if (template.contains("index.vue.vm")) {
      fileName = StringUtils.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
    } else if (template.contains("index-tree.vue.vm")) {
      fileName = StringUtils.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
    }
    return fileName;
  }

  /**
   * 根据java.vm模板文件地址获取文件名称
   *
   * @param template 模板文件地址
   * @param javaPath java文件路径
   * @param className java类名
   * @return java文件名
   */
  private static String getJavaFileName(String template, String javaPath, String className) {
    String fileName;
    template = template.replace("apply", StrUtil.EMPTY);
    int firstDotIndex = "vm/java/".length() - 1;
    int lastSlashIndex = template.lastIndexOf("/");
    // 当前目录
    String folder = template.substring(firstDotIndex, lastSlashIndex + 1);
    // 类前缀
    String prefix =
        template.toLowerCase().contains("service.java.vm")
                && !template.toLowerCase().contains("appservice.java.vm")
            ? "I"
            : StrUtil.EMPTY;
    // 类名
    className = template.contains("packageInfo.java.vm") ? StrUtil.EMPTY : className;
    // 类后缀
    String suffix =
        template.contains("domain.java.vm")
            ? ".java"
            : StrUtil.upperFirst(template.substring(lastSlashIndex + 1, template.length() - 3));

    fileName = String.join(StrUtil.EMPTY, javaPath, folder, prefix, className, suffix);
    return fileName;
  }

  /**
   * 获取包前缀
   *
   * @param packageName 包名称
   * @return 包前缀名称
   */
  public static String getPackagePrefix(String packageName) {
    int lastIndex = packageName.lastIndexOf(".");
    return StringUtils.substring(packageName, 0, lastIndex);
  }

  /**
   * 根据列类型获取导入包
   *
   * @param genTable 业务表对象
   * @return 返回需要导入的包列表
   */
  public static HashSet<String> getImportList(GenTable genTable) {
    List<GenTableColumn> columns = genTable.getColumns();
    GenTable subGenTable = genTable.getSubTable();
    HashSet<String> importList = new HashSet<String>();
    if (StringUtils.isNotNull(subGenTable)) {
      importList.add("java.util.List");
    }
    for (GenTableColumn column : columns) {
      if (!column.isSuperColumn() && GenConstants.TYPE_DATE.equals(column.getJavaType())) {
        importList.add("java.util.Date");
        importList.add("com.fasterxml.jackson.annotation.JsonFormat");
      }
      if (!column.isSuperColumn() && GenConstants.TYPE_LOCALE_DATE.equals(column.getJavaType())) {
        importList.add("java.time.LocalDate");
        importList.add("com.fasterxml.jackson.annotation.JsonFormat");
      }
      if (!column.isSuperColumn()
          && GenConstants.TYPE_LOCALE_DATE_TIME.equals(column.getJavaType())) {
        importList.add("java.time.LocalDateTime");
        importList.add("com.fasterxml.jackson.annotation.JsonFormat");
      } else if (!column.isSuperColumn()
          && GenConstants.TYPE_BIGDECIMAL.equals(column.getJavaType())) {
        importList.add("java.math.BigDecimal");
      }
    }
    return importList;
  }

  /**
   * 根据列类型获取字典组
   *
   * @param genTable 业务表对象
   * @return 返回字典组
   */
  public static String getDicts(GenTable genTable) {
    List<GenTableColumn> columns = genTable.getColumns();
    Set<String> dicts = new HashSet<String>();
    addDicts(dicts, columns);
    if (StringUtils.isNotNull(genTable.getSubTable())) {
      List<GenTableColumn> subColumns = genTable.getSubTable().getColumns();
      addDicts(dicts, subColumns);
    }
    return StringUtils.join(dicts, ", ");
  }

  /**
   * 添加字典列表
   *
   * @param dicts 字典列表
   * @param columns 列集合
   */
  public static void addDicts(Set<String> dicts, List<GenTableColumn> columns) {
    for (GenTableColumn column : columns) {
      if (!column.isSuperColumn()
          && StringUtils.isNotEmpty(column.getDictType())
          && StringUtils.equalsAny(
              column.getHtmlType(),
              new String[] {
                GenConstants.HTML_SELECT, GenConstants.HTML_RADIO, GenConstants.HTML_CHECKBOX
              })) {
        dicts.add("'" + column.getDictType() + "'");
      }
    }
  }

  /**
   * 获取权限前缀
   *
   * @param moduleName 模块名称
   * @param businessName 业务名称
   * @return 返回权限前缀
   */
  public static String getPermissionPrefix(String moduleName, String businessName) {
    return StringUtils.format("{}:{}", moduleName, businessName);
  }

  /**
   * 获取上级菜单ID字段
   *
   * @param paramsObj 生成其他选项
   * @return 上级菜单ID字段
   */
  public static String getParentMenuId(JSONObject paramsObj) {
    if (StringUtils.isNotEmpty(paramsObj)
        && paramsObj.containsKey(GenConstants.PARENT_MENU_ID)
        && StringUtils.isNotEmpty(paramsObj.getString(GenConstants.PARENT_MENU_ID))) {
      return paramsObj.getString(GenConstants.PARENT_MENU_ID);
    }
    return DEFAULT_PARENT_MENU_ID;
  }

  /**
   * 获取树编码
   *
   * @param paramsObj 生成其他选项
   * @return 树编码
   */
  public static String getTreecode(JSONObject paramsObj) {
    if (paramsObj.containsKey(GenConstants.TREE_CODE)) {
      return StringUtils.toCamelCase(paramsObj.getString(GenConstants.TREE_CODE));
    }
    return StringUtils.EMPTY;
  }

  /**
   * 获取树父编码
   *
   * @param paramsObj 生成其他选项
   * @return 树父编码
   */
  public static String getTreeParentCode(JSONObject paramsObj) {
    if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
      return StringUtils.toCamelCase(paramsObj.getString(GenConstants.TREE_PARENT_CODE));
    }
    return StringUtils.EMPTY;
  }

  /**
   * 获取树名称
   *
   * @param paramsObj 生成其他选项
   * @return 树名称
   */
  public static String getTreeName(JSONObject paramsObj) {
    if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
      return StringUtils.toCamelCase(paramsObj.getString(GenConstants.TREE_NAME));
    }
    return StringUtils.EMPTY;
  }

  /**
   * 获取需要在哪一列上面显示展开按钮
   *
   * @param genTable 业务表对象
   * @return 展开按钮列序号
   */
  public static int getExpandColumn(GenTable genTable) {
    String options = genTable.getOptions();
    JSONObject paramsObj = JSON.parseObject(options);
    String treeName = paramsObj.getString(GenConstants.TREE_NAME);
    int num = 0;
    for (GenTableColumn column : genTable.getColumns()) {
      if (column.isList()) {
        num++;
        String columnName = column.getColumnName();
        if (columnName.equals(treeName)) {
          break;
        }
      }
    }
    return num;
  }
}

