package com.huice.ai.aiworkflow.graph.state;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huice.ai.aiworkflow.common.NodeConstant;
import com.huice.ai.aiworkflow.common.WorkflowConstant;
import com.huice.ai.aiworkflow.data.NodeIOData;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bsc.langgraph4j.state.AgentState;

import java.io.Serializable;
import java.util.*;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 11:36
 * @description 工作流节点实例状态
 */
@Getter
@Setter
@ToString(callSuper = true)
public class WfNodeState extends AgentState implements Serializable {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private int processStatus = NodeConstant.NODE_PROCESS_STATUS_READY;
    private String processStatusRemark = "";
    private List<NodeIOData> inputs = new ArrayList<>();
    private List<NodeIOData> outputs = new ArrayList<>();
    private String nodeId;

    public WfNodeState(Map<String, Object> initData) {
        super(initData);
        this.nodeId = nodeId;
    }

    public WfNodeState() {
        super(Map.of());
    }

}

