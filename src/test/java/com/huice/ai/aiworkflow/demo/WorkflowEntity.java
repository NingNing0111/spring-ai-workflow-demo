package com.huice.ai.aiworkflow.demo;

import com.huice.ai.aiworkflow.entity.WorkflowDetail;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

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
public class WorkflowEntity implements WorkflowDetail {
    /** 工作流唯一ID */
    private String id;

    /** 工作流名称 */
    private String title;

    /** 工作流简介 */
    private String description;

    /** 所属用户（Integer, Long, String 都可以，因此接口定义 Object） */
    private Long userId;

    /** 工作流启用状态：0=禁用，1=启用，2=草稿等 */
    private Integer state;

    /** 工作流版本号（可选） */
    private Integer version;

    /** 创建时间 */
    private Date createdAt;

    /** 更新时间 */
    private Date updatedAt;
}
