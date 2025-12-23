package com.huice.ai.aiworkflow.node;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.utils.CollectionUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.huice.ai.aiworkflow.common.NodeConstant.*;
import static com.huice.ai.aiworkflow.common.WorkflowConstant.WORKFLOW_PROCESS_STATUS_FAIL;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 14:50
 * @description 节点组件 抽象类
 */
@Data
@Slf4j
public abstract class AbstractNode {

    // 节点数据
    protected final Node node;
    // 节点状态管理
    protected final WfNodeState nodeState;
    // 工作流状态
    protected final WfState wfState;

    // 节点初始化输入
    // 其它节点的输出数据 作为当前节点的输入数据
    private void initInput() {

        Map<String, Object> nodeConfig = node.getNodeConfig();
        // 节点为end 或 开始节点
        if (ObjectUtils.isEmpty(nodeConfig) || wfState.getCompletedNodes().isEmpty()) {
            return;
        }
        // 从工作流中获取所有的上游输出节点数据
        List<NodeIOData> upstreamOutputs = wfState.getUpstreamOutputs();
        if (upstreamOutputs.isEmpty()) {
            log.warn("upstream output params is empty");
            return;
        }

        // 先深拷贝整个 List
        List<NodeIOData> copied = CollectionUtil.deepCopy(upstreamOutputs);

        nodeState.getInputs().addAll(copied.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                NodeIOData::getFromNodeId,
                                Function.identity(),
                                (a, b) -> a,
                                LinkedHashMap::new
                        ),
                        m -> new ArrayList<>(m.values())
                )));
    }


    // 每个节点的执行逻辑
    public NodeProcessResult process(Consumer<WfNodeState> inputConsumer, Consumer<WfNodeState> outputConsumer) {
        // 节点开始执行
        nodeState.setProcessStatus(NODE_PROCESS_STATUS_DOING);
        // 初始化输入数据
        initInput();

        if (!ObjectUtils.isEmpty(inputConsumer)) {
            inputConsumer.accept(nodeState);
        }
        // 开始处理节点流程
        NodeProcessResult processResult;
        try {
            processResult = onProcess();
            if (!ObjectUtils.isEmpty(processResult.getContent()) && !processResult.getContent().isEmpty()) {
                nodeState.setOutputs(processResult.getContent());
                wfState.getUpstreamOutputs().addAll(processResult.getContent());
            }
            nodeState.setProcessStatus(NODE_PROCESS_STATUS_SUCCESS);
            wfState.getCompletedNodes().add(this);
        } catch (Exception e) {

            // 设置节点执行异常状态
            nodeState.setProcessStatus(NODE_PROCESS_STATUS_FAIL);
            nodeState.setProcessStatusRemark("Process Error:{}" + e.getMessage());
            // 设置工作流执行异常状态
            wfState.setProcessStatus(WORKFLOW_PROCESS_STATUS_FAIL);
            throw new RuntimeException(e);
        }

        if (!ObjectUtils.isEmpty(outputConsumer)) {
            outputConsumer.accept(nodeState);
        }

        return processResult;


    }

    // 节点的处理流程
    public abstract NodeProcessResult onProcess() throws JsonProcessingException;

    // 节点静态校验（nodeConfig）
    public abstract boolean validate();

    // 节点动态校验
    public abstract boolean validateRuntime();

}
