package com.huice.ai.aiworkflow.factory;

import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.enums.WfComponentEnum;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.node.AbstractNode;
import com.huice.ai.aiworkflow.node.end.EndNode;
import com.huice.ai.aiworkflow.node.llmOutput.LLMOutputNode;
import com.huice.ai.aiworkflow.node.promptSelector.PromptSelectorNode;
import com.huice.ai.aiworkflow.node.questionClassifier.QuestionClassifierNode;
import com.huice.ai.aiworkflow.node.start.StartNode;

import java.util.List;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 14:48
 * @description
 */
public class WfNodeFactory {

    // 路由节点
    public final static List<WfComponentEnum> CONDITIONAL_NODES = List.of(WfComponentEnum.QUESTION_CLASSIFIER);

    public static AbstractNode create(Node node, WfState wfState, WfNodeState nodeState) {
        AbstractNode wfNode;
        switch (WfComponentEnum.getByName(node.getType())) {
            case START -> {
                wfNode = new StartNode(node,nodeState,wfState);
            }
            case PROMPT_SELECTOR -> {
                wfNode = new PromptSelectorNode(node,nodeState,wfState);
            }
            case LLM_OUTPUT -> {
                wfNode = new LLMOutputNode(node,nodeState,wfState);
            }
            case END -> {
                wfNode = new EndNode(node,nodeState,wfState);
            }
            case QUESTION_CLASSIFIER -> {
                wfNode = new QuestionClassifierNode(node,nodeState,wfState);
            }
            default -> {
                throw  new RuntimeException("未知节点类型");
            }
        }
        return wfNode;
    }
}
