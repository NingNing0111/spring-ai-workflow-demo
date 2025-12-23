package com.huice.ai.aiworkflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.factory.WfNodeFactory;
import com.huice.ai.aiworkflow.graph.Edge;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.graph.WorkflowGraph;
import com.huice.ai.aiworkflow.node.AbstractNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.bsc.async.AsyncGenerator;
import org.bsc.langgraph4j.*;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.streaming.StreamingOutput;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ForkJoinPool;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-10-31 16:05
 * @description
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoreService {


    @Value("classpath:workflow.json")
    private Resource workflowJson;

    private final ObjectMapper objectMapper;

    private WfState wfState;






}
