package com.example.model;

import lombok.Data;

import java.util.Date;

/**
 * 任务实体类
 * 用于表示系统中的任务信息
 */
@Data
public class Task {
    /**
     * 任务唯一标识符
     */
    private Long id;

    /**
     * 用户唯一标识符
     */
    private Long userId;

    /**
     * 任务内容
     */
    private String content;

    /**
     * 任务分类
     */
    private int category;

    /**
     * 任务优先级
     */
    private int priority;

    /**
     * 任务状态 true:已完成 false:未完成
     */
    private boolean status;

    /**
     * 任务创建时间
     */
    private Date createdAt;

    /**
     * 任务排序序号
     */
    private int sortOrder;

    /**
     * 任务详细描述
     */
    private String detail;
}

