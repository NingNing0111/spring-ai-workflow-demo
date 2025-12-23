package com.huice.ai.aiworkflow.graph;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-10-31 16:53
 * @description 图结构
 */
@Data
public class WorkflowGraph implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private List<Node> nodes;
    private List<Edge> edges;

    /**
     * 找出 WorkflowGraph 中所有符合严格 Fork/Join 模式的节点
     */
    public List<String> findForkJoinNodes() {
        Map<String, List<Edge>> outgoingMap = this.edges.stream()
                .collect(Collectors.groupingBy(Edge::getSource));

        Map<String, List<Edge>> incomingMap = this.edges.stream()
                .collect(Collectors.groupingBy(Edge::getTarget));

        List<String> forkNodes = new ArrayList<>();

        for (Map.Entry<String, List<Edge>> entry : outgoingMap.entrySet()) {
            String candidateFork = entry.getKey();
            List<Edge> outEdges = entry.getValue();

            // 必须至少有两条 outgoing 边
            if (outEdges.size() < 2) {
                continue;
            }

            // 找所有 outgoing 节点
            Set<String> forkTargets = outEdges.stream().map(Edge::getTarget).collect(Collectors.toSet());

            // 检查 forkTargets 是否直接汇合到同一个节点
            Set<String> joinCandidates = new HashSet<>();
            boolean valid = true;

            for (String target : forkTargets) {
                List<Edge> targetOutgoing = outgoingMap.getOrDefault(target, List.of());

                if (targetOutgoing.size() > 1) {
                    valid = false;
                    break;
                }

                if (targetOutgoing.size() == 1) {
                    joinCandidates.add(targetOutgoing.getFirst().getTarget());
                }
            }

            if (!valid || joinCandidates.size() != 1) {
                continue;
            }

            // 严格验证 Join 节点的 incoming 边是否正好来自 forkTargets
            String joinNode = joinCandidates.iterator().next();
            Set<String> actualForkSources = incomingMap.getOrDefault(joinNode, List.of()).stream()
                    .map(Edge::getSource)
                    .collect(Collectors.toSet());

            if (!actualForkSources.equals(forkTargets)) {
                continue;
            }

            forkNodes.add(candidateFork);
        }

        return forkNodes;
    }

    /**
     * 验证严格的并行 Fork/Join
     */
    public void validateStrictParallel() {
        List<String> forkNodes = findForkJoinNodes();
        if (forkNodes.size() > 1) {
            throw new IllegalStateException("Only one parallel fork node is allowed. Found: " + forkNodes);
        }
    }
}
