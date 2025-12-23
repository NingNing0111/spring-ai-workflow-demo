package com.huice.ai.aiworkflow.entity.impl;

import com.huice.ai.aiworkflow.entity.EdgeDetail;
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
 * @time 2025-12-16 11:35
 * @description
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DefaultEdgeDetail implements EdgeDetail, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String workflowId;
    private String fromNodeId;
    private String toNodeId;
    private String sourceHandle;
}
