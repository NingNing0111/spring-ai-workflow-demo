package com.huice.ai.aiworkflow.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 10:10
 * @description 节点输入输出数据 可理解为每个节点的变量：变量名-变量描述-变量类型-变量值
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class NodeIOData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // 来自哪个节点
    protected String fromNodeId;
    // 变量名
    protected String name;
    // 变量值
    protected NodeIODataContent<?> content;

    public String valueToString() {
        return content.getValue().toString();
    }

    public static NodeIOData createByText(String fromNodeId,String name, String label, String value) {
        NodeIODataTextContent datContent = new NodeIODataTextContent();
        datContent.setValue(value);
        datContent.setLabel(label);
        return NodeIOData.builder().fromNodeId(fromNodeId).name(name).content(datContent).build();
    }

    public static NodeIOData createByText(String name, String label, String value) {
        NodeIODataTextContent datContent = new NodeIODataTextContent();
        datContent.setValue(value);
        datContent.setLabel(label);
        return NodeIOData.builder().name(name).content(datContent).build();
    }

    public static NodeIOData createByNumber(String name, String label, Double value) {
        NodeIODataNumberContent datContent = new NodeIODataNumberContent();
        datContent.setValue(value);
        datContent.setLabel(label);
        return NodeIOData.builder().name(name).content(datContent).build();
    }

    public static NodeIOData createByBool(String name, String label, Boolean value) {
        NodeIODataBoolContent datContent = new NodeIODataBoolContent();
        datContent.setValue(value);
        datContent.setLabel(label);
        return NodeIOData.builder().name(name).content(datContent).build();
    }
}
