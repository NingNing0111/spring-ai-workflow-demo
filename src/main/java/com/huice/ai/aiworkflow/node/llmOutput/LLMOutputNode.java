package com.huice.ai.aiworkflow.node.llmOutput;

import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.node.AbstractNode;
import com.huice.ai.aiworkflow.utils.SpringUtil;
import com.huice.ai.aiworkflow.utils.TemplateVariableUtils;
import lombok.extern.slf4j.Slf4j;
import org.bsc.async.AsyncGenerator;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.spring.ai.generators.StreamingChatGenerator;
import org.bsc.langgraph4j.state.AgentState;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 13:23
 * @description
 */
@Slf4j
public class LLMOutputNode extends AbstractNode {

    public LLMOutputNode(Node node, WfNodeState nodeState, WfState wfState) {
        super(node, nodeState, wfState);
    }


    @Override
    public NodeProcessResult onProcess() {

        LLMOutputData llmOutputData = this.node.converterToNodeConfig(LLMOutputData.class);
        if(!StringUtils.hasText(llmOutputData.userMessage())) {
            throw new RuntimeException("LLM配置至少需要用户提示词");
        }
        llmOutputData = handleConfigData(llmOutputData);
        // 构造对话
        ArrayList<Message> messages = new ArrayList<>();
        if(StringUtils.hasText(llmOutputData.systemMessage())) {
            messages.add(SystemMessage.builder().text(llmOutputData.systemMessage()).build());
        }
        messages.add(UserMessage.builder().text(llmOutputData.userMessage()).build());
        ChatModel chatModel = SpringUtil.getBean(ChatModel.class);
        Prompt prompt = Prompt.builder().chatOptions(
                        ChatOptions.builder()
                                .model(llmOutputData.modelName())
                                .build()
                ).messages(messages)
                .build();
        Flux<ChatResponse> stream = chatModel.stream(prompt);
        AsyncGenerator<? extends NodeOutput<AgentState>> streamChatGenerator = StreamingChatGenerator.builder()
                .startingNode(node.getId())
                .mapResult(chatResponse -> Map.of("completeResult", Objects.requireNonNull(chatResponse.getResult().getOutput().getText())))
                .startingState(nodeState)
                .build(stream);
        wfState.getNodeToStreamingGenerator().put(node.getId(), streamChatGenerator);
        return NodeProcessResult.builder().content(List.of()).build();
    }

    @Override
    public boolean validate() {
        return Boolean.TRUE;
    }

    @Override
    public boolean validateRuntime() {
        return Boolean.TRUE;
    }

    private LLMOutputData handleConfigData(LLMOutputData llmOutputData) {
        String modelName = TemplateVariableUtils.replaceVariables(llmOutputData.modelName(), wfState.getVariableMap());
        String systemMessage = TemplateVariableUtils.replaceVariables(llmOutputData.systemMessage(), wfState.getVariableMap());
        String userMessage = TemplateVariableUtils.replaceVariables(llmOutputData.userMessage(), wfState.getVariableMap());
        System.out.println(systemMessage);
        return new LLMOutputData(modelName, llmOutputData.contextLength(), llmOutputData.enableThinking(),userMessage,systemMessage,llmOutputData.stream());
    }

    public record LLMOutputData(String modelName, Integer contextLength, Boolean enableThinking, String userMessage,  String systemMessage,Boolean stream){}
}
