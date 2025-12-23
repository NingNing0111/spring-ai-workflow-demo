package com.huice.ai.aiworkflow.utils;

import org.springframework.util.SerializationUtils;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author PG Thinker
 * @github https://github.com/NingNing0111
 * @blog https://pgthinker.me
 * @email zdncode@gmail.com
 * @time 2025-11-03 18:28
 * @description
 */
public class CollectionUtil {
    public static <T extends Serializable> List<T> deepCopy(List<T> source) {
        return source.stream().map(SerializationUtils::clone).collect(Collectors.toList());
    }
}
