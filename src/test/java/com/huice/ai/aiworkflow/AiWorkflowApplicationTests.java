package com.huice.ai.aiworkflow;

import cn.hutool.json.JSONUtil;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.demo.EdgeEntity;
import com.huice.ai.aiworkflow.demo.NodeEntity;
import com.huice.ai.aiworkflow.demo.WorkflowEntity;
import com.huice.ai.aiworkflow.entity.EdgeDetail;
import com.huice.ai.aiworkflow.entity.NodeDetail;
import com.huice.ai.aiworkflow.entity.WorkflowDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.util.Date;
import java.util.List;
import java.util.Map;

@SpringBootTest
class AiWorkflowApplicationTests {

    private WorkflowDetail workflowDetail;

    private List<NodeDetail> nodeDetails;

    private List<EdgeDetail> edgeDetails;

    @BeforeEach
    public void init() {
        workflowDetail = WorkflowEntity.builder()
                .id("workflow-1")
                .title("工作流 Demo")
                .description("Demo")
                .state(1)
                .updatedAt(new Date())
                .createdAt(new Date())
                .version(1)
                .userId(1L)
                .build();

        nodeDetails = List.of(
                // 开始
                NodeEntity.builder()
                        .id("START")
                        .type("start")
                        .workflowId(workflowDetail.getId())
                        .label("开始")
                        .data(
                                Map.of(
                                        "userInputs", List.of(
                                                Map.of("type", 1, "name", "userInput", "label", "用户输入", "required", true)
                                        )
                                )
                        )
                        .positionX(1D)
                        .positionY(1D)
                        .build(),
                // 问题分类器
                NodeEntity.builder()
                        .id("questionClassifier")
                        .type("questionClassifier")
                        .workflowId(workflowDetail.getId())
                        .label("问题分类器")
                        .data(
                                Map.of(
                                        "inputText", "${START.userInput}",
                                        "paths", List.of(
                                                Map.of("id","sourceHandler1","name","编程语言介绍"),
                                                Map.of("id","sourceHandler2","name","项目工程实践")
                                        )
                                )
                        )
                        .positionX(1D)
                        .positionY(1D)
                        .build(),

                NodeEntity.builder()
                        .id("llmOutput-1")
                        .type("llmOutput")
                        .workflowId("workflow-1")
                        .label("大模型输出1")
                        .data(Map.of(
                                "modelName", "qwen-plus",
                                "contextLength", 10,
                                "userMessage", "{START.userInput}",
                                "systemMessage", "你是一位专业的计算机语言编程大师，能使用通俗易懂的语言向用户解释当前主流的编程语言底层原理",
                                "enableThinking", true,
                                "stream", true
                        ))
                        // —— UI 部分 ——
                        .positionX(672d)
                        .positionY(-112d)
                        .build(),

                NodeEntity.builder()
                        .id("llmOutput-2")
                        .type("llmOutput")
                        .workflowId("workflow-1")
                        .label("大模型输出2")
                        .data(Map.of(
                                "modelName", "gpt-4o-mini",
                                "contextLength", 10,
                                "userMessage", "{START.userInput}",
                                "systemMessage", "你是一位专业的系统架构师，你需要对用户提出的实际项目问题，给出合理的技术方案",
                                "enableThinking", true,
                                "stream", true
                        ))
                        // —— UI 部分 ——
                        .positionX(672d)
                        .positionY(-112d)
                        .build(),
                NodeEntity.builder()
                        .id("END")
                        .type("end")
                        .label("结束")
                        .data(Map.of("inputConfig", List.of(), "nodeConfig", Map.of(), "nodeOutput", List.of()))
                        .build()
        );


        edgeDetails = List.of(
                EdgeEntity.builder()
                        .workflowId(workflowDetail.getId())
                        .type("")
                        .fromNodeId("START")
                        .toNodeId("questionClassifier")
                        .sourceHandle("start1")
                        .build(),

                EdgeEntity.builder()
                        .workflowId(workflowDetail.getId())
                        .type("")
                        .fromNodeId("questionClassifier")
                        .toNodeId("llmOutput-1")
                        .sourceHandle("sourceHandler1")
                        .build(),

                EdgeEntity.builder()
                        .workflowId(workflowDetail.getId())
                        .type("")
                        .fromNodeId("questionClassifier")
                        .sourceHandle("sourceHandler2")
                        .toNodeId("llmOutput-2")
                        .build(),

                EdgeEntity.builder()
                        .workflowId(workflowDetail.getId())
                        .type("")
                        .fromNodeId("llmOutput-1")
                        .toNodeId("END")
                        .sourceHandle("end1")
                        .build(),

                EdgeEntity.builder()
                        .workflowId(workflowDetail.getId())
                        .type("")
                        .fromNodeId("llmOutput-2")
                        .toNodeId("END")
                        .sourceHandle("end2")
                        .build()
        );
    }

    @Test
    void contextLoads() {
        List<NodeIOData> inputs = List.of(NodeIOData.createByText("userInput", "用户输入", "如何实现百万并发分布式项目？"));
        WorkflowEngine workflowEngine = new WorkflowEngine(workflowDetail, nodeDetails, edgeDetails);
        Flux<WorkflowResponse> response = workflowEngine.run(inputs);
        response.doOnNext(item->{
            System.out.println(JSONUtil.toJsonStr(item));
        }).blockLast();
    }

}
