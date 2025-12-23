package com.huice.ai.aiworkflow.graph;

import lombok.Data;

import java.io.Serializable;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-10-31 16:53
 * @description 边
 */
@Data
public class Edge implements Serializable {
    private String id;
    private String source;
    private String target;
    private String sourceHandle;
    private String targetHandle;
}
