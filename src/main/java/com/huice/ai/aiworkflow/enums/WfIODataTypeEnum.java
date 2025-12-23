package com.huice.ai.aiworkflow.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 10:14
 * @description
 */
@Getter
@RequiredArgsConstructor
public enum WfIODataTypeEnum {
    TEXT(1, "文本"),
    NUMBER(2, "数字"),
    OPTIONS(3, "下拉选项"),
    FILES(4, "文件列表"),
    BOOL(5, "布尔值");

    private final Integer value;
    private final String desc;

    public static WfIODataTypeEnum getByValue(Integer val) {
        return Arrays.stream(WfIODataTypeEnum.values()).filter(item -> item.value.equals(val)).findFirst().orElse(null);
    }
}
