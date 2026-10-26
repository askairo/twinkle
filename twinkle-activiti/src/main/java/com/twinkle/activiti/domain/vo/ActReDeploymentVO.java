package com.twinkle.activiti.domain.vo;

import java.util.Date;

/**
 * Twinkle
 * 创建日期:2026-10-26
 * 版本   开发者     日期
 * 1.0    twinkle    2026-10-26
 */
public class ActReDeploymentVO {
    private String id;
    private Date deployTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getDeployTime() {
        return deployTime;
    }

    public void setDeployTime(Date deployTime) {
        this.deployTime = deployTime;
    }
}

