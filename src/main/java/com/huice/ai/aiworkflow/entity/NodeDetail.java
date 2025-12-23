package com.huice.ai.aiworkflow.entity;

import java.util.Map;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-21 14:05
 * @description 存储的节点数据
 */
public interface NodeDetail {
    /**
     * 节点编号
     * @return
     */
    String getId();

    /**
     * 节点类型
     * @return
     */
    String getType();

    // 节点标签
    String getLabel();

    /**
     * 所属工作流
     * @return
     */
    String getWorkflowId();

    /**
     * 节点数据
     */
    Map<String, Object> getData();

    /**
     * 拓展数据
     * @return
     */
    Map<String, Object> getMetadata();

    /** UI 显示位置：x */
    Double getPositionX();

    /** UI 显示位置：y */
    Double getPositionY();
}
