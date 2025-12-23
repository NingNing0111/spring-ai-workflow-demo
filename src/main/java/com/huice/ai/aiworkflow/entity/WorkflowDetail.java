package com.huice.ai.aiworkflow.entity;

import java.util.Date;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-21 14:06
 * @description 存储的工作流信息
 */
public interface WorkflowDetail {

    /**
     * 工作流 id
     * @return
     */
    String getId();

    /**
     * 工作流标题
     * @return
     */
    String getTitle();

    /**
     * 工作流描述
     * @return
     */
    String getDescription();

    /**
     * 创建该工作流的用户
     * @return
     */
    Long getUserId();

    /**
     * 工作流状态
     * @return
     */
    Integer getState();

}
