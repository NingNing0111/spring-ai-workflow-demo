package com.huice.ai.aiworkflow.node.end;

import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.node.AbstractNode;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-20 16:53
 * @description
 */
@Slf4j
public class EndNode extends AbstractNode {
    public EndNode(Node node, WfNodeState nodeState, WfState wfState) {
        super(node, nodeState, wfState);
    }

    @Override
    public NodeProcessResult onProcess() {
        List<NodeIOData> upstreamOutputs = wfState.getUpstreamOutputs();
        return NodeProcessResult.builder().content(upstreamOutputs).build();
    }

    @Override
    public boolean validate() {
        return Boolean.TRUE;
    }

    @Override
    public boolean validateRuntime() {
        return Boolean.TRUE;
    }
}
