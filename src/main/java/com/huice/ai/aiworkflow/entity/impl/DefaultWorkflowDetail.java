package com.huice.ai.aiworkflow.entity.impl;

import com.huice.ai.aiworkflow.entity.WorkflowDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-12-16 11:40
 * @description
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DefaultWorkflowDetail implements WorkflowDetail, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String description;
    private Long userId;
    private Integer state;
}
