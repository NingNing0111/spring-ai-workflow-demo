package com.huice.ai.aiworkflow.utils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author PG Thinker
 * @email zdncode@gmail.com
 * @time 2025-11-20 16:29
 * @description 模板变量工具
 */
public class TemplateVariableUtils {


    // 提取模板中的变量 xxx{variable}xxx
    public static List<String> extractVariables(String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }

        // 匹配 {xxx}，非贪婪，避免匹配跨多个 {}
        Pattern pattern = Pattern.compile("\\{([^{}]+?)\\}");
        Matcher matcher = pattern.matcher(text);

        // 使用 LinkedHashSet 去重并保证顺序
        LinkedHashSet<String> variables = new LinkedHashSet<>();

        while (matcher.find()) {
            String var = matcher.group(1).trim();
            if (!var.isEmpty()) {
                variables.add(var);
            }
        }

        return new ArrayList<>(variables);
    }

    // 将变量进行替换
    public static String replaceVariables(String text, Map<String, Object> variables) {
        if (text == null || text.isEmpty() || variables == null || variables.isEmpty()) {
            return text;
        }

        Pattern pattern = Pattern.compile("\\{([^{}]+?)\\}");
        Matcher matcher = pattern.matcher(text);

        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            String key = matcher.group(1).trim();

            Object value = variables.get(key);
            String replacement = (value != null) ? value.toString() : matcher.group(0);
            // 如果变量不存在，则保持原样 → {var}

            // 注意：appendReplacement 需要 escape
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    public static void main(String[] args) {
        String template = """
            订单号：{orderNo}, 用户：{ user }, 金额{amount}, success:{success}
            """;

        Map<String, Object> vars = Map.of(
                "orderNo", "NO-001",

                "success", true,
                "user","小明"
        );

        String result = replaceVariables(template, vars);
        System.out.println(result);
    }
}
