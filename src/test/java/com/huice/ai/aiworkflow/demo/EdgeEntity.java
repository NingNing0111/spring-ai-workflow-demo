package com.huice.ai.aiworkflow.demo;

import com.huice.ai.aiworkflow.entity.EdgeDetail;
import lombok.Builder;
import lombok.Data;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-21 15:42
 * @description
 */
@Data
@Builder
public class EdgeEntity implements EdgeDetail {
    /** 边唯一 ID */
    private String id;

    /** 所属工作流 ID */
    private String workflowId;

    /** 起始节点 ID */
    private String fromNodeId;

    /** 目标节点 ID */
    private String toNodeId;

    /** 边的类型（普通连接 / 条件 / 事件 / 异常 / 循环等） */
    private String type;

    /** 路由器名称（通常用于前端 UI，如 polyline / straight） */
    private String sourceHandle;
}
