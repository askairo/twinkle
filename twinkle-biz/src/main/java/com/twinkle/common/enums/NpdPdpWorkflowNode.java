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
public enum NpdPdpWorkflowNode {
    SELLER_INIT(0, "运营助理提交", "sellerInit", "seller"),
    SELL_LEADER_VERIFY(1, "运营主管审批", "sellLeaderVerify", "sellLeader"),
    SELL_CHIEF_VERIFY(2, "运营三级审批", "sellChiefVerify", "sellChief"),
    PURCH_LEADER_VERIFY(3, "采购总监审批", "purchLeaderVerify", "purchLeader"),
    PURCHASER_VERIFY(4, "采购开发审批", "purchaserVerify", "purchaser"),
    PURCHASER1_VERIFY(5, "采购开发审批", "purchaser1Verify", "purchaser1"),
    END(6, "结束", "end", null);

    private final int code;
    private final String info;
    private final String node;
    private final String approver;

    NpdPdpWorkflowNode(int code, String info, String node, String approver) {
        this.code = code;
        this.info = info;
        this.node = node;
        this.approver = approver;
    }

    /**
     * 通过code获取枚举类型
     *
     * @param node node
     * @return NpdPdpWorkflowNode
     */
    public static NpdPdpWorkflowNode getByNode(String node) {
        for (NpdPdpWorkflowNode npdFlowStatus : NpdPdpWorkflowNode.values()) {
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
        for (NpdPdpWorkflowNode npdFlowStatus : NpdPdpWorkflowNode.values()) {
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
    public static String getApproverByCode(int code) {
        for (NpdPdpWorkflowNode npdFlowStatus : NpdPdpWorkflowNode.values()) {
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
        for (NpdPdpWorkflowNode npdFlowStatus : NpdPdpWorkflowNode.values()) {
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
        for (NpdPdpWorkflowNode npdFlowStatus : NpdPdpWorkflowNode.values()) {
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
        switch (NpdPdpWorkflowNode.getByNode(node)) {
            case SELLER_INIT:
                status = 1;
                break;
            case SELL_LEADER_VERIFY:
                status = 2;
                break;
            case SELL_CHIEF_VERIFY:
            case PURCH_LEADER_VERIFY:
            case PURCHASER_VERIFY:
            case PURCHASER1_VERIFY:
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
        String[] nodes = new String[NpdPdpWorkflowNode.values().length];
        for (int i = 0; i < NpdPdpWorkflowNode.values().length; i++) {
            nodes[i] = NpdPdpWorkflowNode.values()[i].getNode();
        }
        return Arrays.asList(nodes);
    }


    /**
     * 传入nodeList 返回maxCode
     *
     * @param nodeList nodeList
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
    public static List<Integer> getAfterCodeByNode(String node, List<String> nodeList) {
        int code = getCodeByNode(node);
        int maxCode = getMaxCode(nodeList);
        List<Integer> list = new ArrayList<>();
        for (NpdPdpWorkflowNode npdFlowStatus : NpdPdpWorkflowNode.values()) {
            if (npdFlowStatus.getCode() > code && npdFlowStatus.getCode() != NpdPdpWorkflowNode.END.getCode()) {
                if (npdFlowStatus.getCode() <= maxCode && nodeList.contains(npdFlowStatus.getNode())) {
                    list.add(npdFlowStatus.getCode());
                } else if (npdFlowStatus.getCode() > maxCode) {
                    list.add(npdFlowStatus.getCode());
                }

            }
        }
        return list;
    }


}

