package com.huice.ai.aiworkflow.node.questionClassifier;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.node.AbstractNode;
import com.huice.ai.aiworkflow.utils.SpringUtil;
import com.huice.ai.aiworkflow.utils.TemplateVariableUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-12-19 20:14
 * @description
 */
@Slf4j
public class QuestionClassifierNode extends AbstractNode {

    private final static String CLASSIFIER_PROMPT_TEMPLATE = """
你是一个严格的标签分类器。

给定以下标签列表（JSON 数组）：
{classifier}

请根据用户输入选择**最匹配的一个标签**，并且 **只能输出该标签的 id 值**。

输出规则（非常重要）：
- 只允许输出一个 id
- 只能输出 id 的字符串本身，例如：sourceHandler1
- 不要输出 name
- 不要输出解释、标点、引号、空格或换行
- 不要输出除 id 以外的任何内容

如果无法判断，也必须从列表中选择一个最可能的 id 并输出。
            

            """;


    public QuestionClassifierNode(Node node, WfNodeState nodeState, WfState wfState) {
        super(node, nodeState, wfState);
    }

    @Override
    public NodeProcessResult onProcess() throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();

        ChatModel chatModel = SpringUtil.getBean(ChatModel.class);
        QuestionClassifierData questionClassifierData = this.node.converterToNodeConfig(QuestionClassifierData.class);
        // 简化路径描述
        // id name
        List<Path> paths = questionClassifierData.paths();
        // 使用有序序号 1,2,3...做路径映射 避免长id产生的大模型幻觉
        Map<String, Path> indexPathMap = new LinkedHashMap<>();
        for (int i = 0; i < paths.size(); i++) {
            indexPathMap.put(String.valueOf(i + 1), paths.get(i));
        }
        // 分类描述
        List<Map<String, String>> classifierDesc = new ArrayList<>();
        for (Map.Entry<String, Path> entry : indexPathMap.entrySet()) {
            classifierDesc.add(Map.of("id", entry.getKey(), "name", entry.getValue().name()));
        }
        String inputText = questionClassifierData.inputText();
        String replacedVariables = TemplateVariableUtils.replaceVariables(inputText, wfState.getVariableMap());
        String classifier = objectMapper.writeValueAsString(classifierDesc);
        Message systemMessage = SystemPromptTemplate.builder().template(CLASSIFIER_PROMPT_TEMPLATE).variables(Map.of("classifier", classifier)).build().createMessage();
        UserMessage userMessage = UserMessage.builder().text(replacedVariables).build();
        ChatResponse chatResponse = chatModel.call(Prompt.builder().messages(systemMessage, userMessage).chatOptions(ChatOptions.builder().model("gpt-4o-mini").build()).build());
        String classResult = chatResponse.getResult().getOutput().getText();
        Path path = indexPathMap.get(classResult);
        return NodeProcessResult.builder().sourceHandle(path.id()).build();
    }

    @Override
    public boolean validate() {
        return Boolean.TRUE;
    }

    @Override
    public boolean validateRuntime() {
        return Boolean.TRUE;
    }

    public record Path(String id, String name) {}

    public record QuestionClassifierData(String inputText, List<Path> paths){}


}
