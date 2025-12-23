package com.huice.ai.aiworkflow.graph;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huice.ai.aiworkflow.data.NodeIOData;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-10-31 16:53
 * @description 节点
 */
@Data
public class Node implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String type;
    private NodeData data;
    private Position position;
    private Measured measured;

    public <T> T converterToNodeConfig(Class<T> type){
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.convertValue(this.data.nodeConfig,type);
    }


    public Map<String, Object> getNodeConfig() {
        return data.nodeConfig;
    }

    public record Position(Double x, Double y) { }
    public record Measured(double width, double height) {}

    /**
     * 节点数据
     * @param nodeConfig  节点配置
     */
    @JsonIgnoreProperties
    public record NodeData(String label,  Map<String, Object> nodeConfig){

    }

}
