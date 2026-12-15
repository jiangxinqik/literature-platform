package com.literature.literature_platform.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Result 用法防复发测试（2026-12 按《04 修改计划》G4）
 *
 * <p>G1 把全项目 Controller 里的 {@code Result.success("提示语")} 统一改成了双参
 * {@code Result.success("提示语", null)}。原因：单参写法会被编译器解析成
 * {@code success(T data)}，于是提示语跑进 data 字段、msg 还是"操作成功"，
 * 前端拿到的是一个字符串——如果前端还靠 `if (res)` 判断成功，就等于埋雷。
 *
 * <p>本测试直接读 controller 源码，扫描「单参 + 字符串字面量」的写法，防止以后改回去。
 * 不拦单参传变量/表达式的真数据调用（{@code Result.success(url)}、{@code Result.success(page)} 等）。
 */
class ResultUsageTest {

    /** 要拦的坏写法：单参且直接传字符串字面量 —— Result.success("...") */
    private static final Pattern BAD_SINGLE_ARG_LITERAL = Pattern.compile("Result\\.success\\(\"[^\"]*\"\\)");

    @Test
    @DisplayName("controller 里不再出现单参字符串的 Result.success(\"...\")")
    void controllersShouldNotUseSingleArgStringSuccess() throws IOException {
        Path controllerDir = Paths.get("src/main/java/com/literature/literature_platform/controller");
        assertTrue(Files.isDirectory(controllerDir),
                "找不到 controller 目录：" + controllerDir.toAbsolutePath() + "（请从后端项目根目录运行测试）");

        List<String> bad = new ArrayList<>();
        try (Stream<Path> files = Files.list(controllerDir)) {
            List<Path> javaFiles = files
                    .filter(p -> p.toString().endsWith(".java"))
                    .sorted()
                    .collect(Collectors.toList());
            for (Path file : javaFiles) {
                List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
                boolean inBlockComment = false;
                for (int i = 0; i < lines.size(); i++) {
                    String raw = lines.get(i);
                    String line = raw;
                    // 跳过块注释 /** ... */（避免把说明文字里举的反例当成代码）
                    if (inBlockComment) {
                        if (line.contains("*/")) {
                            inBlockComment = false;
                        }
                        continue;
                    }
                    String trimmed = line.trim();
                    if (trimmed.startsWith("/*")) {
                        if (!trimmed.contains("*/")) {
                            inBlockComment = true;
                        }
                        continue;
                    }
                    // 去掉行尾单行注释后再匹配
                    int commentIdx = line.indexOf("//");
                    if (commentIdx >= 0) {
                        line = line.substring(0, commentIdx);
                    }
                    Matcher m = BAD_SINGLE_ARG_LITERAL.matcher(line);
                    if (m.find()) {
                        bad.add(file.getFileName() + ":" + (i + 1) + "  ->  " + raw.trim());
                    }
                }
            }
        }

        assertTrue(bad.isEmpty(),
                "发现单参字符串写法 Result.success(\"...\")，请改成 Result.success(\"...\", null)：\n"
                        + String.join("\n", bad));
    }
}
