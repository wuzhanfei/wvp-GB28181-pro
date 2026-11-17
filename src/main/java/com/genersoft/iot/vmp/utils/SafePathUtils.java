package com.genersoft.iot.vmp.utils;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件路径安全工具，用于防止路径穿越。
 */
public final class SafePathUtils {

    private SafePathUtils() {
    }

    /**
     * 将 fileName 解析为 baseDir 下的直接子路径，非法时返回 null
     */
    public static Path resolveChild(String baseDir, String fileName) {
        if (baseDir == null) {
            return null;
        }
        return resolveChild(Paths.get(baseDir), fileName);
    }

    /**
     * 将 fileName 解析为 baseDir 下的直接子路径，非法时返回 null
     */
    public static Path resolveChild(Path baseDir, String fileName) {
        if (baseDir == null || fileName == null || fileName.isEmpty()) {
            return null;
        }
        Path base = baseDir.toAbsolutePath().normalize();
        Path target = base.resolve(fileName).normalize();
        if (!base.equals(target.getParent())) {
            return null;
        }
        return target;
    }
}
