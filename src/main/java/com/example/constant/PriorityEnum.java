package com.example.constant;

import java.awt.*;
import java.util.Arrays;

/**
 * 任务优先级枚举类
 * 定义了任务的优先级等级，包括低、中、高三个级别
 * 每个优先级都有对应的数值、标签和颜色表示
 */
public enum PriorityEnum {
    /**
     * 低优先级
     * 值: 0
     * 标签: "低"
     * 颜色: 灰色
     */
    LOW(0, "低", Color.GRAY),

    /**
     * 中优先级
     * 值: 1
     * 标签: "中"
     * 颜色: 绿色
     */
    MEDIUM(1, "中", Color.GREEN),

    /**
     * 高优先级
     * 值: 2
     * 标签: "高"
     * 颜色: 红色
     */
    HIGH(2, "高", Color.RED);

    private final int value;
    private final String label;
    private final Color color;

    /**
     * 优先级枚举构造函数
     * @param value 优先级数值
     * @param label 优先级标签
     * @param color 优先级颜色
     */
    PriorityEnum(int value, String label, Color color) {
        this.value = value;
        this.label = label;
        this.color = color;
    }

    /**
     * 获取优先级数值
     * @return int 优先级数值
     */
    public int getValue() {
        return value;
    }

    /**
     * 获取优先级标签
     * @return String 优先级标签
     */
    public String getLabel() {
        return label;
    }

    /**
     * 获取优先级颜色
     * @return Color 优先级颜色
     */
    public Color getColor() {
        return color;
    }

    /**
     * 根据标签获取对应的优先级枚举
     * @param label 优先级标签
     * @return PriorityEnum 对应的优先级枚举
     * @throws IllegalArgumentException 当标签不匹配任何优先级时抛出异常
     */
    public static PriorityEnum fromLabel(String label) {
        return Arrays.stream(values())
                .filter(e -> e.label.equals(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知优先级: " + label));
    }

    /**
     * 根据数值获取对应的优先级枚举
     * @param value 优先级数值
     * @return PriorityEnum 对应的优先级枚举
     * @throws IllegalArgumentException 当数值不匹配任何优先级时抛出异常
     */
    public static PriorityEnum fromValue(int value) {
        return Arrays.stream(values())
                .filter(e -> e.value == value)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知优先级值: " + value));
    }
}
