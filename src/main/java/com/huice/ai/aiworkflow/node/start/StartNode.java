package com.huice.ai.aiworkflow.node.start;

import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.enums.WfIODataTypeEnum;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.node.AbstractNode;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-17 20:12
 * @description 开始节点 从开始节点的配置中校验输入数据是否满足并转换作为输出节点
 *
 *
 */
@Slf4j
public class StartNode extends AbstractNode {
    public StartNode(Node node, WfNodeState nodeState, WfState wfState) {
        super(node, nodeState, wfState);
    }

    @Override
    public NodeProcessResult onProcess() {
        StartNodeConfig startNodeConfig = node.converterToNodeConfig(StartNodeConfig.class);
        List<UserInput> userInputs = startNodeConfig.userInputs();
        // 输出数据
        List<NodeIOData> nodeOutputs = new ArrayList<>();
        List<NodeIOData> wfInputs = wfState.getInput();

        // 2. 先构建输入 map（便于快速查找）
        Map<String, NodeIOData> wfInputMap = wfInputs.stream()
                .collect(Collectors.toMap(NodeIOData::getName, x -> x));


        // 工作流节点的输入数据
        for(UserInput userInput: userInputs) {
            if(wfInputMap.containsKey(userInput.name())) {
                nodeOutputs.add(processUserInput(userInput, wfInputMap.get(userInput.name())));
            }
        }
        return NodeProcessResult.builder()
                .content(nodeOutputs)
                .build();
    }

    @Override
    public boolean validate() {
        StartNodeConfig startNodeConfig = node.converterToNodeConfig(StartNodeConfig.class);
        List<UserInput> userInputs = startNodeConfig.userInputs();

        // 1. 工作流输入
        List<NodeIOData> wfInputs = wfState.getInput();

        // 2. 先构建输入 map（便于快速查找）
        Map<String, NodeIOData> wfInputMap = wfInputs.stream()
                .collect(Collectors.toMap(NodeIOData::getName, x -> x));
        // 3. 校验必填项是否在工作流输入数据中
        List<UserInput> requiredInputs = userInputs.stream()
                .filter(UserInput::required)
                .toList();

        for (UserInput required : requiredInputs) {
            if (!wfInputMap.containsKey(required.name())) {
                throw new IllegalArgumentException(
                        "缺少必填参数: " + required.name()
                );
            }
        }
        return Boolean.TRUE;
    }

    @Override
    public boolean validateRuntime() {
        return Boolean.TRUE;
    }

    private NodeIOData processUserInput(UserInput userInput, NodeIOData inputData) {
        String variableName = userInput.name();
        Object value = inputData.getContent().getValue();
        WfIODataTypeEnum typeEnum = WfIODataTypeEnum.getByValue(userInput.type());
        if (typeEnum == null) {
            log.error("未知的数据类型: {}", userInput.type());
            throw new IllegalArgumentException("未知的数据类型: " + userInput.type());
        }

        try {
            return switch (typeEnum) {
                case TEXT -> NodeIOData.createByText(node.getId(),variableName, userInput.label(), castToString(value));
                case BOOL -> NodeIOData.createByBool(variableName, userInput.label(), castToBoolean(value));
                case NUMBER -> NodeIOData.createByNumber(variableName, userInput.label(), castToDouble(value));
                default -> throw new IllegalStateException("Unexpected value: " + typeEnum);
            };
        } catch (ClassCastException e) {
            log.error("变量 '{}' 类型不匹配，期望: {}, 实际: {}", variableName, typeEnum, value.getClass().getSimpleName());
            throw new IllegalArgumentException("类型不匹配: " + variableName, e);
        }
    }

    private Boolean castToBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        if (value instanceof String s) {
            return Boolean.parseBoolean(s);
        }
        throw new ClassCastException("无法转换为 Boolean");
    }

    private String castToString(Object value) {
        if (value instanceof String s) {
            return s;
        }
        return value.toString();
    }

    private Double castToDouble(Object value) {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        if (value instanceof String s) {
            return Double.parseDouble(s);
        }
        throw new ClassCastException("无法转换为 Double");
    }

    public record UserInput(String label, String name, Boolean required, Integer type) implements Serializable {}
    public record StartNodeConfig(List<UserInput> userInputs) implements Serializable {}


}
