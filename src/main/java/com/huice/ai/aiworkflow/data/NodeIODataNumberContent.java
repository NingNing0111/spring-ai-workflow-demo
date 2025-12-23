package com.huice.ai.aiworkflow.data;

import com.huice.ai.aiworkflow.enums.WfIODataTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 14:11
 * @description 数字类型的输入输出节点数据
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class NodeIODataNumberContent extends NodeIODataContent<Double> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer type = WfIODataTypeEnum.NUMBER.getValue();

    private Double value;
}
