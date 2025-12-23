package com.huice.ai.aiworkflow.data;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @github https://github.com/NingNing0111
 * @email zdncode@gmail.com
 * @time 2025-11-03 09:46
 * @description 节点IO输入输出数据 类似 变量描述-变量类型-变量值
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NodeIODataTextContent.class, name = "1"),
        @JsonSubTypes.Type(value = NodeIODataNumberContent.class, name = "2"),
        @JsonSubTypes.Type(value = NodeIODataBoolContent.class, name = "3")
})
@Data
public abstract class NodeIODataContent<T> {
    private String label;
    private Integer type;
    private T value;
}
