package com.huice.ai.aiworkflow.entity.impl;

import com.huice.ai.aiworkflow.entity.NodeDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-12-16 11:37
 * @description
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DefaultNodeDetail implements NodeDetail, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String label;
    private String type;
    private String workflowId;
    private Map<String, Object> data;
    private Map<String, Object> metadata;
    private Double positionX;
    private Double positionY;
}
