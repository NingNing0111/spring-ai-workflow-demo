package com.huice.ai.aiworkflow;

import com.huice.ai.aiworkflow.common.NodeConstant;
import com.huice.ai.aiworkflow.data.NodeIOData;
import com.huice.ai.aiworkflow.data.NodeProcessResult;
import com.huice.ai.aiworkflow.entity.EdgeDetail;
import com.huice.ai.aiworkflow.entity.NodeDetail;
import com.huice.ai.aiworkflow.entity.WorkflowDetail;
import com.huice.ai.aiworkflow.enums.WfComponentEnum;
import com.huice.ai.aiworkflow.factory.WfNodeFactory;
import com.huice.ai.aiworkflow.graph.Edge;
import com.huice.ai.aiworkflow.graph.Node;
import com.huice.ai.aiworkflow.graph.WorkflowGraph;
import com.huice.ai.aiworkflow.graph.state.WfNodeState;
import com.huice.ai.aiworkflow.graph.state.WfState;
import com.huice.ai.aiworkflow.node.AbstractNode;
import com.huice.ai.aiworkflow.node.questionClassifier.QuestionClassifierNode;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bsc.async.AsyncGenerator;
import org.bsc.langgraph4j.*;
import org.bsc.langgraph4j.action.AsyncEdgeAction;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.streaming.StreamingOutput;
import org.springframework.util.ObjectUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

import static com.huice.ai.aiworkflow.common.NodeConstant.NEXT_NODE_FIELD;

/**
 * @author PG Thinker
 * @email zdncode@gmail.com
 * @time 2025-11-03 14:35
 * @description
 */
@Slf4j
@RequiredArgsConstructor
public class WorkflowEngine {

    // 工作流信息
    private final WorkflowDetail workflowDetail;
    private final List<NodeDetail> wfNodes;
    private final List<EdgeDetail> wfEdges;

    // 工作流状态
    private WfState wfState;

    // 运行ID
    private final String runId = UUID.randomUUID().toString();

    // 运行操作
    public Flux<WorkflowResponse> run(List<NodeIOData> inputs) {
        wfState = new WfState(inputs, workflowDetail.getId());
        long start = System.currentTimeMillis();
        // 强制把所有 sink.emit 放在固定单线程执行器中
        ExecutorService executor = Executors.newSingleThreadExecutor();
        return Flux.<WorkflowResponse>create(sink -> {
            sink.next(WorkflowResponse.start(runId,workflowDetail.getId()));
            // 在独立线程真正执行 async generator
            CompletableFuture.runAsync(() -> {
                try {
                    WorkflowGraph workflowGraph = graph(sink);
                    CompiledGraph<WfNodeState> compiledGraph = compileGraph(workflowGraph, sink);
                    // PlantUML 图结构
//                    GraphRepresentation graph = compiledGraph.getGraph(GraphRepresentation.Type.PLANTUML);
                    RunnableConfig runnableConfig = runnableConfig(workflowGraph);
                    AsyncGenerator<NodeOutput<WfNodeState>> stream =
                            compiledGraph.stream(Map.of(), runnableConfig);
                    stream.forEachAsync(chunk -> {
                        if (chunk instanceof StreamingOutput<WfNodeState> streamingOutput) {
                            executor.submit(() ->
                                    {
                                    sink.next(WorkflowResponse.output(
                                            runId,  streamingOutput.chunk()
                                    ));
                                    }
                            );
                        }
                    }).whenComplete((a, b) -> {
                        executor.submit(() -> {
                            sink.next(WorkflowResponse.end(
                                    runId,  System.currentTimeMillis() - start
                            ));
                            sink.complete();
                            executor.shutdown();
                        });
                    });
                } catch (Exception ex) {
                    sink.error(ex);
                }
            });
        }).publishOn(Schedulers.boundedElastic());
    }


    // 构建图
    private WorkflowGraph graph(FluxSink<WorkflowResponse> sink) {
        // 构建节点
        List<Node> nodes = wfNodes.stream().map(item -> {
            Node node = new Node();
            node.setId(item.getId());
            node.setType(item.getType());
            node.setPosition(new Node.Position(item.getPositionX(), item.getPositionY()));
            node.setData(new Node.NodeData(item.getLabel(), item.getData()));
            return node;
        }).toList();

        // 构建边
        List<Edge> edges = wfEdges.stream().map(item -> {
            Edge edge = new Edge();
            edge.setId(item.getId());
            edge.setSource(item.getFromNodeId());
            edge.setTarget(item.getToNodeId());
            edge.setSourceHandle(item.getSourceHandle());
            return edge;
        }).toList();

        WorkflowGraph workflowGraph = new WorkflowGraph();
        workflowGraph.setEdges(edges);
        workflowGraph.setNodes(nodes);
        // 校验图
        try {
            workflowGraph.validateStrictParallel();
        } catch (Exception e) {
            sink.next(WorkflowResponse.error(runId,  e.getMessage()));
            sink.complete();
            throw new RuntimeException(e);
        }
        return workflowGraph;
    }

    // 编译图
    private CompiledGraph<WfNodeState> compileGraph(WorkflowGraph workflowGraph, FluxSink<WorkflowResponse> sink) {
        CompiledGraph<WfNodeState> compiledGraph;
        try {
            StateGraph<WfNodeState> stateGraph = new StateGraph<>(WfNodeState::new);
            List<Node> nodes = workflowGraph.getNodes();
            List<Edge> edges = workflowGraph.getEdges();
            System.out.println(edges);
            List<String> conditionalEdgeSourceHandle = new ArrayList<>();
            for (Node node : nodes) {
                stateGraph.addNode(node.getId(), AsyncNodeAction.node_async((state) -> {
                    state.setNodeId(node.getId());
                    return runNode(node, state,sink);
                }));

                // 条件边
                if(WfNodeFactory.CONDITIONAL_NODES.contains(WfComponentEnum.getByName(node.getType()))) {
                    QuestionClassifierNode.QuestionClassifierData questionClassifierData = node.converterToNodeConfig(QuestionClassifierNode.QuestionClassifierData.class);
                    List<QuestionClassifierNode.Path> paths = questionClassifierData.paths();
                    HashMap<String, String> pathMapping = new HashMap<>();
                    for(QuestionClassifierNode.Path path : paths) {
                        String sourceHandle = path.id();
                        // 根据sourceHandle找到对应的targetId
                        List<Edge> sourceHandleEdges = edges.stream().filter(item -> !ObjectUtils.isEmpty(item.getSourceHandle()) && item.getSourceHandle().equals(sourceHandle)).toList();
                        if(sourceHandleEdges.isEmpty()) {
                            throw new RuntimeException("条件边" + sourceHandle + "对应的执行节点不存在");
                        }
                        if(sourceHandleEdges.size() > 1) {
                            throw new RuntimeException("条件边" + sourceHandle + "只允许一个下游节点存在");
                        }
                        Edge sourceHandleEdge = sourceHandleEdges.getFirst();
                        conditionalEdgeSourceHandle.add(sourceHandleEdge.getSourceHandle());
                        pathMapping.put(sourceHandleEdge.getSourceHandle(), sourceHandleEdge.getTarget());
                    }
                    stateGraph.addConditionalEdges(node.getId(),AsyncEdgeAction.edge_async(res-> res.data().get(NEXT_NODE_FIELD).toString()),pathMapping);
                }
            }

            for (Edge edge : edges) {
                // 不需要重复构建 条件边
                if(conditionalEdgeSourceHandle.contains(edge.getSourceHandle())) {
                    continue;
                }
                String source = edge.getSource();
                String target = edge.getTarget();
                stateGraph.addEdge(source, target);
            }
            // 图中默认会有业务的 DEFAULT_START_ID 和 DEFAULT_END_ID,需要将他们与实际的 langgraph4j 里面的START和END加入边
            stateGraph.addEdge(StateGraph.START, NodeConstant.DEFAULT_START_ID);
            stateGraph.addEdge(NodeConstant.DEFAULT_END_ID, StateGraph.END);
            compiledGraph = stateGraph.compile();
        } catch (Exception e) {
            e.printStackTrace();
            sink.next(WorkflowResponse.error(runId,  e.getMessage()));
            sink.complete();
            throw new RuntimeException(e);
        }
        return compiledGraph;

    }

    // 单个节点执行
    private Map<String, Object> runNode(Node wfNode, WfNodeState nodeState, FluxSink<WorkflowResponse> sink) {
        Map<String, Object> resultMap = new HashMap<>();
        AbstractNode abstractNode = WfNodeFactory.create(wfNode, wfState, nodeState);
        long start = System.currentTimeMillis();
        List<NodeIOData> inputs = new ArrayList<>();
        List<NodeIOData> outputs = new ArrayList<>();
        NodeProcessResult processResult = abstractNode.process((inputConsumer) -> {
            inputs.addAll(nodeState.getInputs());
        }, (outputConsumer) -> {
            outputs.addAll(nodeState.getOutputs());
        });
        // 条件处理
        if(StringUtils.isNotBlank(processResult.getSourceHandle())) {
            resultMap.put("sourceHandle", processResult.getSourceHandle());
        }
        log.debug("节点处理结果:{}", processResult);
        long duration = System.currentTimeMillis() - start;
        sink.next(WorkflowResponse.runningData(runId, inputs,outputs, nodeState.getNodeId(), duration));
        AsyncGenerator<? extends NodeOutput<AgentState>> nodeOutputs = wfState.getNodeToStreamingGenerator().get(wfNode.getId());
        if (null != nodeOutputs) {
            resultMap.put("_streaming_messages", nodeOutputs);
        }
        return resultMap;
    }

    // 构建并行边
    private RunnableConfig runnableConfig(WorkflowGraph workflowGraph) {
        // 构造并行节点
        List<String> forkJoinNodes = workflowGraph.findForkJoinNodes();
        RunnableConfig.Builder builder = RunnableConfig.builder();
        for (String forkJoinNode : forkJoinNodes) {
            builder.addParallelNodeExecutor(forkJoinNode, ForkJoinPool.commonPool());
        }
        return builder.build();
    }

}
