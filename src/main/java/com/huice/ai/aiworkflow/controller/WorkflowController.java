package com.huice.ai.aiworkflow.controller;

import com.huice.ai.aiworkflow.WorkflowEngine;
import com.huice.ai.aiworkflow.WorkflowResponse;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.entity.EdgeDetail;
import com.huice.ai.aiworkflow.entity.NodeDetail;
import com.huice.ai.aiworkflow.entity.impl.DefaultEdgeDetail;
import com.huice.ai.aiworkflow.entity.impl.DefaultNodeDetail;
import com.huice.ai.aiworkflow.entity.impl.DefaultWorkflowDetail;
import com.huice.ai.aiworkflow.graph.Edge;
import com.huice.ai.aiworkflow.graph.Node;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-12-23 10:36
 * @description
 */
@RestController
@RequestMapping("/workflow")
public class WorkflowController {

    public record DebugWorkflowRequest(String workflowId, List<Edge> edges, List<Node> nodes, List<NodeIOData> inputs){}

    @PostMapping(value = "/debug", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<WorkflowResponse> debugWorkflow(@RequestBody DebugWorkflowRequest debugWorkflowRequest) {
        String workflowId = debugWorkflowRequest.workflowId();
        List<Edge> edges = debugWorkflowRequest.edges();
        List<Node> nodes = debugWorkflowRequest.nodes();
        List<NodeIOData> inputs = debugWorkflowRequest.inputs();
        // 模拟从workflowId中查询工作流信息
        DefaultWorkflowDetail workflowDetail = DefaultWorkflowDetail.builder()
                .title("测试")
                .id(workflowId)
                .build();

        // 正常执行状态下 可以根据workflowId 去检索存储的edge、node
        // 但是在Debug情况下 edge 和 node 都是处于草稿状态 没有实际落库 （可以根据实际业务做调整，例如Debug前 做一次草稿入库 然后从草稿里获取）
        List<EdgeDetail> edgeDetails = edges.stream().map(item -> (EdgeDetail)DefaultEdgeDetail.builder()
                .id(item.getId())
                .fromNodeId(item.getSource())
                .toNodeId(item.getTarget())
                .workflowId(workflowId)
                .sourceHandle(item.getSourceHandle())
                .build()).toList();

        List<NodeDetail> nodeDetails = nodes.stream().map(item -> (NodeDetail)DefaultNodeDetail.builder()
                .id(item.getId())
                .label(item.getData().label())
                .type(item.getType())
                .data(item.getNodeConfig())
                .positionX(item.getPosition().x())
                .positionY(item.getPosition().y())
                .build()).toList();

        WorkflowEngine workflowEngine = new WorkflowEngine(workflowDetail, nodeDetails, edgeDetails);
        return workflowEngine.run(inputs);
    }
}
