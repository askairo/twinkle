package com.twinkle.common.constants;

public class BizProcessConstants {
  /** skipExpression正则表达式 */
  private static final String SKIP_EXPRESSION_REGEX =
          "^\\$\\{([a-zA-Z_][a-zA-Z0-9_]*)\\s*==\\s*([a-zA-Z_][a-zA-Z0-9_]*)\\}$";

  // =================================审批角色相关 对应字典workflow_role的标签=================================

  /**
   * 采购主管
   */
  public static final String PURCHASING_SUPERVISOR = "purchasingSupervisor";

  /**
   * 采购经理
   */
  public static final String PURCHASING_MANAGER = "purchasingManager";

  //=================================审批角色相关=================================



  //=================================供应商申请=================================
  public static final String PROCESS_DEFINITION_KEY_SUPPLIER_APPLY = "srm_supplier_apply_process";
  public static final String  SUPPLIER_APPLY_MODEL = "srm_supplier_apply";

  // ================================供应商报价开始======================================

  /** 供应商报价审批人参数key */
  public static final String SRM_QUOTE_FLOW_PARAMS = "srmQuoteFlowParams";

  /** 供应商报价审批流程key */
  public static final String SRM_QUOTE_FLOW_KEY = "srmQuoteFlowKey";

  /** 供应商报价审批流程名称 */
  public static final String SRM_QUOTE_FLOW_NAME = "供应商报价审批流程";

  /** 供应商报价单号生成key */
  public static final String SUPPLIER_QUOTE_CODE = "SUPPLIER-QUOTE-CODE";

  public static final String  SUPPLIER_QUOTE_MODEL = "srm_supplier_quote_apply";

  // ================================采购计划开始======================================

  /** 采购计划审批流程key */
  public static final String PURCHASE_PLAN_FLOW_KEY = "ppFlowKey";

  /** 采购计划审批流程名称 */
  public static final String PURCHASE_PLAN_FLOW_NAME = "采购计划审批流程";

  /** 采购计划单号生成key */
  public static final String PURCHASE_PLAN_CODE = "PURCHASE-PLAN-CODE";

  /** 采购计划表模型 */
  public static final String PURCHASE_PLAN_MODEL = "srm_purchase_plan";

  /** 运营二级审批变量名 */
  public static final String SELLER_LEVEL2 = "sellerLevel2";

  /** 运营三级审批变量名 */
  public static final String SELLER_LEVEL3 = "sellerLevel3";

  /** 采购经理nodeKey */
  public static final String PURCH_LEADER_VERIFY = "purchLeaderVerify";

  /** 采购经理节点参数名 */
  public static final String PURCH_LEADER_VERIFY_PARAM = "purchasePlanItem";

  /** 采购开发会签变量名 */
  public static final String PURCHASING_LIST = "purchasingList";

  /**
   * 采购经理/主管或审变量名
   */
  public static final String PURCHASING_PARALLEL_LIST = "purchasingParallelList";

  /** 采购合同的审批流程key */
  public static final String PURCHASE_ORDER_FLOW_KEY = "poFlowKey";

  /** 采购合同表模型 */
  public static final String PURCHASE_ORDER_MODEL = "srm_purchase_order_apply";

  public static final String PURCHASE_INVOICE_MODEL = "srm_purchase_invoice";

  /** 采购合流程的boss */
  public static final String PURCHASE_ORDER_BOSS = "boss";

  /** 采购合同生成的单号 */
  public static final String PURCHASE_ORDER_CODE = "PURCHASE-ORDER-CODE";

  /** 采购计划单号生成key */
  public static final String PURCHASE_QC_CODE = "PURCHASE_QC_CODE";

  public static final String PURCHASE_INBOUND_CODE = "PURCHASE_INBOUND_CODE";

  public static final String PMS_RE_CODE = "PMS_RE_CODE";

  public static final String SRM_APPLY_CODE = "SRM_APPLY_CODE";

  public static final String SRM_BACKUP_SUPPLIER = "SRM_BACKUP_SUPPLIER";

  public static final String SRM_BULK_SANPLE = "SRM_BULK_SANPLE";

  public static final String SPECIAL_OUT_STOCK = "SPECIAL_OUT_STOCK";

  public static final String SPECIAL_IN_STOCK = "SPECIAL_IN_STOCK";

  public static final String DEFECTS_REPORT = "DEFECTS_REPORT";

  public static final String DEFECTS_OUTBOUND = "DEFECTS_OUTBOUND";

  //overflowReport
  public static final String OVERFLOW_FLOW_REPORT = "OVERFLOW_FLOW_REPORT";

  /** 推荐开发流程key */
  public static final String RECOMMEND_FLOW_KEY = "recommendFlowKey";

  //供应商申请
  public static final String SUPPLIER_APPLY_FLOW_KEY = "supplierApplyFlowKey";

  public static final String SAMPLE_CONFIRM_FLOW_KEY = "sampleConfirmFlowKey";

  public static final String SRM_BACKUP_SUPPLIER_FLOW_KEY = "srmBackupSupplierFlowKey";

  public static final String AFTER_SALES_ORDER_FLOW_KEY = "afterSalesOrderFlowKey";

  // ================================供应商扣款申请流程相关变量 开始======================================

  /** 品质审批 流程节点key*/
  public static final String QUALITY_ASSURANCE_VERIFY = "qualityAssuranceVerify";
  /** 采购主管审批 流程节点key*/
  public static final String PURCHASING_SUPERVISOR_VERIFY = "purchasingSupervisorVerify";
  /** 财务审批 流程节点key*/
  public static final String FINANCE_VERIFY = "financeVerify";

  /** 质检专员列表 流程变量*/
  public static final String QUALITY_INSPECTOR_LIST = "qualityInspectorList";
  /** 财务专员列表 流程变量*/
  public static final String FINANCE_OFFICER_LIST = "financeOfficerList";
  /** 扣款金额 流程变量*/
  public static final String FEE = "fee";
  /** 币种 流程变量*/
  public static final String CURRENCY = "currency";

  /** 供应商编码 流程变量*/
  public static final String SUPPLIER_CODE = "supplierCode";

  /** 供应商名称 流程变量*/
  public static final String SUPPLIER_NAME = "supplierName";


  // ================================供应商扣款申请流程相关变量 结束======================================
}

