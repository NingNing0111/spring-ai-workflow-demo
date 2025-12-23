package com.huice.ai.aiworkflow.node.promptSelector;

import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.node.AbstractNode;
import com.huice.ai.aiworkflow.utils.TemplateVariableUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 14:56
 * @description 提示词选择器
 * 通过提示词编码 获取提示词模板 抽取提示词变量 判断输入数据是否满足提示词变量
 */
@Slf4j
public class PromptSelectorNode extends AbstractNode {

    public PromptSelectorNode(Node node, WfNodeState nodeState, WfState wfState) {
        super(node, nodeState, wfState);
    }

    @Override
    public NodeProcessResult onProcess() {
        PromptSelectorData promptSelectorData = this.node.converterToNodeConfig(PromptSelectorData.class);
        // 构建nodeId.name -> value Map
        String nodeId = node.getId();
        String promptMessage = TemplateVariableUtils.replaceVariables(promptSelectorData.promptMessage, wfState.getVariableMap());
        // 构造响应结果
        return NodeProcessResult.builder().content(List.of(NodeIOData.createByText(nodeId,"promptMessage","提示词",promptMessage))).build();
    }

    @Override
    public boolean validate() {
        return Boolean.TRUE;
    }

    @Override
    public boolean validateRuntime() {
        return Boolean.TRUE;
    }

    public record PromptSelectorData(String promptCode, String promptType, String promptMessage) implements Serializable {}
}
