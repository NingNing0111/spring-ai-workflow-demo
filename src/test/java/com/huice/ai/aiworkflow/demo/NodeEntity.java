package com.huice.ai.aiworkflow.demo;

import com.huice.ai.aiworkflow.entity.NodeDetail;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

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
public class NodeEntity implements NodeDetail {
    /** 节点ID */
    private String id;

    /** 节点类型（LLM / HttpRequest / If / Loop / Custom 等） */
    private String type;

    /** 节点标签（显示名称） */
    private String label;

    /** 所属工作流 */
    private String workflowId;

    /** 节点业务数据（参数、prompt、变量映射等） */
    private Map<String, Object> data;

    /** 拓展数据（如 UI 属性、个性化配置） */
    private Map<String, Object> metadata;

    /** 节点在编辑器中的位置（前端编辑器使用） */
    private Double positionX;
    private Double positionY;
}
