package com.huice.ai.aiworkflow;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.huice.ai.aiworkflow.common.WorkflowConstant;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.enums.WfComponentEnum;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-21 14:34
 * @description 工作流执行流程 响应数据
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Builder
public class WorkflowResponse implements Serializable {

    // 工作流执行ID
    private String runId;

    // 工作流ID
    private String workflowId;

    // 工作流状态
    private Integer status;

    // 执行的节点
    private WfComponentEnum component;

    // 耗时
    private Long duration;

    // 报错信息
    private String error;

    // 输入数据
    private List<NodeIOData> inputs;

    // 输出数据
    private List<NodeIOData> outputs;

    private String output;

    private String nodeId;

    /**
     * 工作流开始
     * @param runId
     * @param workflowId
     * @return
     */
    public static WorkflowResponse start(String runId, String workflowId) {
        return WorkflowResponse.builder().runId(runId).workflowId(workflowId).status(WorkflowConstant.WORKFLOW_PROCESS_STATUS_READY).build();
    }

    // 构建异常数据
    public static WorkflowResponse error(String runId,String error) {
        return WorkflowResponse.builder().runId(runId).status(WorkflowConstant.WORKFLOW_PROCESS_STATUS_FAIL).error(error).build();
    }

    public static WorkflowResponse output(String runId, String output) {
        return WorkflowResponse.builder().runId(runId).status(WorkflowConstant.WORKFLOW_PROCESS_STATUS_DOING).output(output).build();
    }

    public static WorkflowResponse runningData(String runId, List<NodeIOData> inputs,List<NodeIOData> outputs, String nodeId, Long duration) {
        return WorkflowResponse.builder().runId(runId).status(WorkflowConstant.WORKFLOW_PROCESS_STATUS_DOING).inputs(inputs).outputs(outputs).nodeId(nodeId).duration(duration).build();
    }

    public static WorkflowResponse end(String runId,  Long duration) {
        return WorkflowResponse.builder().runId(runId).status(WorkflowConstant.WORKFLOW_PROCESS_STATUS_SUCCESS).duration(duration).build();
    }
}
