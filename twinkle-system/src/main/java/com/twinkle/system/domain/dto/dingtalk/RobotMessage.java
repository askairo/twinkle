package com.twinkle.system.domain.dto.dingtalk;

import lombok.Data;

import java.util.List;
@Data
public class RobotMessage {
    private String title;
    private String text;
    private List<String> ats;
    /**
     * 字典标签，通过它找到 token::secret
     */
    private String dictLabel;

    public RobotMessage() {
    }

    public RobotMessage(String text, String dictLabel, List<String> ats) {
        this.text = text;
        this.dictLabel = dictLabel;
        this.ats = ats;
    }
}

