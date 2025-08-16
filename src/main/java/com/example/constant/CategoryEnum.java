package com.example.constant;

import java.awt.*;

/**
 * @author ygb
 * @date 2020/5/15 10:05
 * @description
 * 类别枚举
 * 0 工作
 * 1 学习
 * 2 生活
 * 3 其它
 */

public enum CategoryEnum {
    /**
     * 工作类别
     * 值: 0
     * 显示标签: "工作"
     * 显示颜色: 红色
     */
    WORK(0, "工作", Color.RED),

    /**
     * 学习类别
     * 值: 1
     * 显示标签: "学习"
     * 显示颜色: 蓝色
     */
    STUDY(1, "学习", Color.BLUE),

    /**
     * 生活类别
     * 值: 2
     * 显示标签: "生活"
     * 显示颜色: 绿色
     */
    LIFE(2, "生活", Color.GREEN),

    /**
     * 其它类别
     * 值: 3
     * 显示标签: "其它"
     * 显示颜色: 灰色
     */
    OTHER(3, "其它", Color.GRAY);

    private final int value;
    private final String label;
    private final Color color;

    /**
     * 构造函数
     * @param value 类别值
     * @param label 类别标签
     * @param color 类别颜色
     */
    CategoryEnum(int value, String label, Color color) {
        this.value = value;
        this.label = label;
        this.color = color;
    }

    /**
     * 获取类别颜色
     * @return Color 类别对应的颜色
     */
    public Color getColor() {
        return color;
    }

    /**
     * 获取类别值
     * @return int 类别值
     */
    public int getValue() {
        return value;
    }

    /**
     * 获取类别标签
     * @return String 类别标签
     */
    public String getLabel() {
        return label;
    }

    /**
     * 根据标签获取类别枚举
     * @param label 类别标签
     * @return CategoryEnum 对应的类别枚举，如果未找到返回null
     */
    public static CategoryEnum fromLabel(String label) {
        for (CategoryEnum value : CategoryEnum.values()) {
            if (value.getLabel().equals(label)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据值获取类别枚举
     * @param value 类别值
     * @return CategoryEnum 对应的类别枚举，如果未找到返回null
     */
    public static CategoryEnum fromValue(int value) {
        for (CategoryEnum value1 : CategoryEnum.values()) {
            if (value1.getValue() == value) {
                return value1;
            }
        }
        return null;
    }
}
