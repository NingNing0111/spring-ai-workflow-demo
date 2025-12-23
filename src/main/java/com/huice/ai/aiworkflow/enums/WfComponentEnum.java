package com.huice.ai.aiworkflow.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 09:51
 * @description
 */
@Getter
@RequiredArgsConstructor
public enum WfComponentEnum {


    // 开始 结束节点
    START("start"),

    // 结束节点
    END("end"),

    // 问题分类
    QUESTION_CLASSIFIER("questionClassifier"),

    // 提示词选择器
    PROMPT_SELECTOR("promptSelector"),

    // 大模型输出
    LLM_OUTPUT("llmOutput");


    private final String name;

    public static WfComponentEnum getByName(String name) {
        return Arrays.stream(WfComponentEnum.values()).filter(item -> item.name.equals(name)).findFirst().orElseThrow();
    }
}
