package com.twinkle.common.constants;

/**
 * @author twinkle
 * @date 2026-10-26
 */
public class NpdConstants {

    //================================新品开发计划开始======================================

    /**
     * 采购开发审批人Id
     */
    public static final String PURCHASER_ID = "purchaserId";

    /**
     * 审批状态
     */
    public static final String STATE = "state";

    /**
     * 是否存在一级领导
     */
    public static final String PDP_HAVE_LEADER0 = "haveLeader0";

    /**
     * 是否存在二级领导
     */
    public static final String PDP_HAVE_LEADER = "haveLeader";

    /**
     * 是否存在二次分配采购开发
     * 采购目前分三级（经理 主管/组长 开发）,这里指的是主管分配给开发
     */
    public static final String PDP_HAVE_PURCHASE1 = "havePurchaser1";

    /**
     * 新品开发计划审批参数key
     */
    public static final String PDP_FLOW_PARAMS = "pdpFlowParams";

    /**
     * 新品开发计划审批流程key
     */
    public static final String PDP_FLOW_KEY = "pdpFlowKey";

    /**
     * 新品开发计划审批流程名称
     */
    public static final String PDP_FLOW_NAME = "新产品开发计划审批流程";

    //================================新品开发开始======================================

    /**
     * 新品开发审批人参数key
     */
    public static final String PD_FLOW_PARAMS = "pdFlowParams";

    /**
     * 新品开发审批流程key
     */
    public static final String PD_FLOW_KEY = "pdFlowKey";

    /**
     * 新品开发审批流程名称
     */
    public static final String PD_FLOW_NAME = "新产品开发审批流程";

    /**
     * 产品开发结论
     */
    public static final String IS_SUC = "isSuc";

    /**
     * 英寸转厘米因子
     */
    public static final double INCH_CM_FACTOR = 2.54;

    /**
     * 英寸转米因子
     */
    public static final double INCH_M_FACTOR = 0.0254;

    /**
     * 镑转千克因子
     */
    public static final double LB_KG_FACTOR = 0.45359237;


}

