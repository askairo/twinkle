package com.twinkle.common.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 新品开发计划审批流程枚举
 *
 * @author dingsheng
 * @date 2024/6/28
 */
@Getter
public enum NpdPdWorkflowNode {
    PURCHASER_INIT(0, "采购开发提交", "purchaserInit", "purchaser"),
    SELLER_VERIFY(1, "运营助理审批", "sellerVerify", "seller"),
    ENGINEER_VERIFY(2, "产品经理审批", "engineerVerify", "engineer"),
    BOSS_VERIFY(3, "总经理审批", "bossVerify", "boss"),
    END(4, "结束", "end", null);

    private final int code;
    private final String info;
    private final String node;
    private final String approver;

    NpdPdWorkflowNode(int code, String info, String node, String approver) {
        this.code = code;
        this.info = info;
        this.node = node;
        this.approver = approver;
    }

    /**
     * 通过code获取枚举类型
     *
     * @param node node
     * @return NpdPdWorkflowNode
     */
    public static NpdPdWorkflowNode getByNode(String node) {
        for (NpdPdWorkflowNode npdFlowStatus : NpdPdWorkflowNode.values()) {
            if (npdFlowStatus.getNode()
                             .equalsIgnoreCase(node)) {
                return npdFlowStatus;
            }
        }
        throw new IllegalArgumentException("Invalid node : " + node);
    }

    /**
     * 通过node 获取approver
     *
     * @param node node
     * @return approver
     */
    public static String getApproverByNode(String node) {
        for (NpdPdWorkflowNode npdFlowStatus : NpdPdWorkflowNode.values()) {
            if (npdFlowStatus.getNode()
                             .equals(node)) {
                return npdFlowStatus.getApprover();
            }
        }
        return null;
    }

    /**
     * 通过code 获取approver
     *
     * @param code code
     * @return approver
     */
    public static String getApproverByCode(Integer code) {
        for (NpdPdWorkflowNode npdFlowStatus : NpdPdWorkflowNode.values()) {
            if (npdFlowStatus.getCode() == code) {
                return npdFlowStatus.getApprover();
            }
        }
        return null;
    }

    /**
     * 通过node 获取code
     *
     * @param node node
     * @return code
     */
    public static int getCodeByNode(String node) {
        for (NpdPdWorkflowNode npdFlowStatus : NpdPdWorkflowNode.values()) {
            if (npdFlowStatus.getNode()
                             .equals(node)) {
                return npdFlowStatus.getCode();
            }
        }
        return -1;
    }

    /**
     * 通过code 获取info
     *
     * @param code code
     * @return info
     */
    public static String getInfoByCode(int code) {
        for (NpdPdWorkflowNode npdFlowStatus : NpdPdWorkflowNode.values()) {
            if (npdFlowStatus.getCode() == code) {
                return npdFlowStatus.getInfo();
            }
        }
        return null;
    }


    /**
     * 通过node获取流程业务数据状态
     *
     * @param node 节点
     * @return 业务数据状态
     */
    public static Integer getApplyStatusByNode(String node) {
        int status = 0;
        switch (NpdPdWorkflowNode.getByNode(node)) {
            case PURCHASER_INIT:
                status = 1;
                break;
            case SELLER_VERIFY:
            case ENGINEER_VERIFY:
            case BOSS_VERIFY:
                status = 3;
                break;
            default:
                break;
        }
        return status;
    }

    /**
     * 获取全部node
     *
     * @return nodeList
     */
    public static List<String> getAllNode() {
        String[] nodes = new String[NpdPdWorkflowNode.values().length];
        for (int i = 0; i < NpdPdWorkflowNode.values().length; i++) {
            nodes[i] = NpdPdWorkflowNode.values()[i].getNode();
        }
        return Arrays.asList(nodes);
    }


    /**
     * 传入nodeList 返回maxCode
     *
     * @param nodeList 节点list
     * @return maxCode
     */
    public static int getMaxCode(List<String> nodeList) {
        int maxCode = 0;
        for (String node : nodeList) {
            int code = getCodeByNode(node);
            if (code > maxCode) {
                maxCode = code;
            }
        }
        return maxCode;
    }


    /**
     * 返回node之后的所有节点，与nodeList交叉部分取nodeList里的
     *
     * @param node     当前节点
     * @param nodeList 节点list(取自当前流程实例的审批记录)
     * @return codeList
     */
    public static List<Integer> getAfterCodeByNode(String node,List<String> nodeList) {
        int code = getCodeByNode(node);
        int maxCode = getMaxCode(nodeList);
        List<Integer> list = new ArrayList<>();
        for (NpdPdWorkflowNode npdFlowStatus : NpdPdWorkflowNode.values()) {
            if (npdFlowStatus.getCode() > code && npdFlowStatus.getCode() != 4) {
                if(npdFlowStatus.getCode() <= maxCode && nodeList.contains(npdFlowStatus.getNode())){
                    list.add(npdFlowStatus.getCode());
                }else if (npdFlowStatus.getCode()>maxCode){
                    list.add(npdFlowStatus.getCode());
                }

            }
        }
        return list;
    }


}

