package com.huice.ai.aiworkflow.graph.state;

import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.graph.Edge;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.node.AbstractNode;
import lombok.Getter;
import lombok.Setter;
import org.bsc.async.AsyncGenerator;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.state.AgentState;

import java.util.*;
import java.util.stream.Collectors;

import static com.huice.ai.aiworkflow.common.WorkflowConstant.WORKFLOW_PROCESS_STATUS_READY;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 17:19
 * @description 工作流全局状态
 */
@Getter
@Setter
public class WfState {
    // 工作流编号
    private String workflowId;

    private Map<String, AsyncGenerator<? extends NodeOutput<AgentState>>> nodeToStreamingGenerator = new HashMap<>();

    // 已执行的节点列表
    private List<AbstractNode> completedNodes = new ArrayList<>();
    private List<NodeIOData> upstreamOutputs = new ArrayList<>();

    // 工作流开始的输入
    private List<NodeIOData> input;

    // 工作流结束的输出
    private List<NodeIOData> output = new ArrayList<>();
    // 工作流状态
    private Integer processStatus = WORKFLOW_PROCESS_STATUS_READY;

    public WfState(List<NodeIOData> input, String workflowId) {
        this.input = input;
        this.workflowId = workflowId;
    }


    public Map<String, Object> getVariableMap() {
        return this.getUpstreamOutputs().stream().distinct()
                .collect(Collectors.toMap(
                        input -> input.getFromNodeId() + "." + input.getName(),
                        input -> input.getContent().getValue()
                ));
    }

}
