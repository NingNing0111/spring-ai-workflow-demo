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
 * @time 2025-11-03 14:10
 * @description Boolean类型的输出输出节点数据
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class NodeIODataBoolContent extends NodeIODataContent<Boolean> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer type = WfIODataTypeEnum.BOOL.getValue();

    private Boolean value;
}
