package com.example.gui.manager;

import com.example.model.Task;
import com.example.service.TodoService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 任务操作处理器类，用于处理任务表格中的各种操作按钮事件。
 * 包括编辑、删除、标记完成、撤销标记和查看详情等功能。
 */
public class TaskActionHandler {
    private final JFrame parentFrame;
    private final TodoService todoService;
    private final JTable taskTable;
    private final TaskDialogManager dialogManager;
    private final Runnable refreshCallback;
    private int currentHoveredRow = -1;
    private JPanel actionsPanel;
    private JButton editButton;
    private JButton deleteButton;
    private JButton completeButton;
    private JButton undoButton;
    private JButton detailButton;

    /**
     * 构造函数，初始化任务操作处理器。
     *
     * @param parentFrame    父级 JFrame 窗口
     * @param todoService    任务服务类，用于执行任务相关操作
     * @param taskTable      显示任务的表格组件
     * @param dialogManager  任务对话框管理器，用于显示编辑/详情对话框
     * @param refreshCallback 刷新回调函数，用于在操作完成后刷新界面
     */
    public TaskActionHandler(JFrame parentFrame, TodoService todoService, JTable taskTable,
                             TaskDialogManager dialogManager, Runnable refreshCallback) {
        this.parentFrame = parentFrame;
        this.todoService = todoService;
        this.taskTable = taskTable;
        this.dialogManager = dialogManager;
        this.refreshCallback = refreshCallback;
        initializeActionButtons();
    }

    /**
     * 初始化操作按钮及其面板。
     * 创建编辑、删除、完成、撤销和详情按钮，并设置样式和事件监听器。
     */
    public void initializeActionButtons() {
        actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setVisible(false);

        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        completeButton = new JButton("标记完成");
        undoButton = new JButton("撤销标记");
        detailButton = new JButton("详情");

        UIComponentManager.setupButtonStyle(editButton);
        UIComponentManager.setupButtonStyle(deleteButton);
        UIComponentManager.setupButtonStyle(completeButton);
        UIComponentManager.setupButtonStyle(undoButton);
        UIComponentManager.setupButtonStyle(detailButton);

        actionsPanel.add(editButton);
        actionsPanel.add(deleteButton);
        actionsPanel.add(completeButton);
        actionsPanel.add(undoButton);
        actionsPanel.add(detailButton);

        parentFrame.getLayeredPane().add(actionsPanel, JLayeredPane.PALETTE_LAYER);

        setupActionButtonListeners();

        // 添加表格单元格点击事件监听器
        setupTableCellListener();
    }

    /**
     * 设置表格单元格点击事件监听器。
     * 当用户点击表格最后一列（操作列）时，显示对应行的操作按钮面板。
     */
    private void setupTableCellListener() {
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = taskTable.rowAtPoint(e.getPoint());
                int column = taskTable.columnAtPoint(e.getPoint());

                // 如果点击的是操作列
                if (row >= 0 && column == taskTable.getColumnCount() - 1) {
                    // 显示操作面板
                    currentHoveredRow = row;
                    showActionButtonsForRow(row, e.getPoint());
                }
            }
        });
    }

    /**
     * 设置各个操作按钮的事件监听器。
     * 分别绑定编辑、删除、完成、撤销和详情按钮的点击事件处理方法。
     */
    private void setupActionButtonListeners() {
        editButton.addActionListener(e -> handleEditTask());
        deleteButton.addActionListener(e -> handleDeleteTask());
        completeButton.addActionListener(e -> handleCompleteTask());
        undoButton.addActionListener(e -> handleUndoTask());
        detailButton.addActionListener(e -> handleDetailTask());
    }

    /**
     * 处理查看任务详情事件。
     * 根据当前选中行获取任务ID，并调用对话框管理器展示详情对话框。
     */
    private void handleDetailTask() {
        if (currentHoveredRow >= 0 && currentHoveredRow < taskTable.getRowCount()) {
            try {
                // 获取任务ID（现在在第2列）
                Object taskId = taskTable.getValueAt(currentHoveredRow, 1);
                if (taskId != null) {
                    dialogManager.showDetailTaskDialog((Long) taskId);
                } else {
                    JOptionPane.showMessageDialog(parentFrame, "无法获取任务ID");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentFrame, "查看任务详情失败: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(parentFrame, "请先选择要查看详情的任务");
        }
    }

    /**
     * 处理编辑任务事件。
     * 根据当前选中行获取任务ID，并调用对话框管理器展示编辑对话框。
     */
    private void handleEditTask() {
        if (currentHoveredRow >= 0 && currentHoveredRow < taskTable.getRowCount()) {
            try {
                // 获取任务ID（现在在第2列）
                Object taskId = taskTable.getValueAt(currentHoveredRow, 1);
                if (taskId != null) {
                    dialogManager.showEditTaskDialog((Long) taskId);
                } else {
                    JOptionPane.showMessageDialog(parentFrame, "无法获取任务ID");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentFrame, "编辑任务失败: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(parentFrame, "请先选择要编辑的任务");
        }
    }

    /**
     * 处理删除任务事件。
     * 弹出确认对话框后，根据当前选中行获取任务ID并执行删除操作。
     */
    private void handleDeleteTask() {
        if (currentHoveredRow >= 0 && currentHoveredRow < taskTable.getRowCount()) {
            try {
                // 获取任务ID（现在在第2列）
                Object taskId = taskTable.getValueAt(currentHoveredRow, 1);
                int result = JOptionPane.showConfirmDialog(parentFrame,
                        "确定要删除这个任务吗？", "确认删除",
                        JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) {
                    try {
                        todoService.deleteTaskById((Long) taskId);
                        refreshCallback.run();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(parentFrame, "删除任务失败: " + ex.getMessage());
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentFrame, "删除任务失败: " + ex.getMessage());
            }
        }
    }

    /**
     * 处理标记任务为已完成事件。
     * 根据当前选中行获取任务ID，更新任务状态为已完成，并刷新界面。
     */
    private void handleCompleteTask() {
        if (currentHoveredRow >= 0 && currentHoveredRow < taskTable.getRowCount()) {
            try {
                // 获取任务ID（现在在第2列）
                Object taskId = taskTable.getValueAt(currentHoveredRow, 1);
                try {
                    Task task = todoService.getTaskById((Long) taskId);
                    if (task != null) {
                        task.setStatus(true);
                        todoService.updateTask(task);
                        refreshCallback.run();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parentFrame, "更新任务状态失败: " + ex.getMessage());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentFrame, "更新任务状态失败: " + ex.getMessage());
            }
        }
    }

    /**
     * 处理撤销任务完成状态事件。
     * 根据当前选中行获取任务ID，更新任务状态为未完成，并刷新界面。
     */
    private void handleUndoTask() {
        if (currentHoveredRow >= 0 && currentHoveredRow < taskTable.getRowCount()) {
            try {
                // 获取任务ID（现在在第2列）
                Object taskId = taskTable.getValueAt(currentHoveredRow, 1);
                try {
                    Task task = todoService.getTaskById((Long) taskId);
                    if (task != null) {
                        task.setStatus(false);
                        todoService.updateTask(task);
                        refreshCallback.run();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parentFrame, "更新任务状态失败: " + ex.getMessage());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentFrame, "更新任务状态失败: " + ex.getMessage());
            }
        }
    }

    /**
     * 在指定行附近显示操作按钮面板。
     *
     * @param row        表格行索引
     * @param mousePoint 鼠标点击位置
     */
    public void showActionButtonsForRow(int row, Point mousePoint) {
        try {
            // 获取当前行的矩形区域
            Rectangle cellRect = taskTable.getCellRect(row, 0, true);

            // 计算位置
            Container parent = taskTable.getParent();
            Point viewPosition = new Point(0, 0);
            JScrollPane scrollPane = null;

            if (parent instanceof JViewport) {
                JViewport viewport = (JViewport) parent;
                viewPosition = viewport.getViewPosition();
                Component parentComponent = viewport.getParent();
                if (parentComponent instanceof JScrollPane) {
                    scrollPane = (JScrollPane) parentComponent;
                }
            }

            // 计算按钮位置
            Point tableLocation = SwingUtilities.convertPoint(taskTable, new Point(0, 0), parentFrame);
            int panelX = tableLocation.x + taskTable.getWidth() - actionsPanel.getPreferredSize().width - 10;
            int panelY = tableLocation.y + cellRect.y + (cellRect.height - actionsPanel.getPreferredSize().height) / 2;

            // 处理滚动情况
            if (scrollPane != null) {
                Point scrollPaneLocation = SwingUtilities.convertPoint(scrollPane, new Point(0, 0), parentFrame);
                panelY = scrollPaneLocation.y + cellRect.y - viewPosition.y + (cellRect.height - actionsPanel.getPreferredSize().height) / 2;
            }


            // 确保按钮不会超出窗口范围
            if (panelX < tableLocation.x + 10) {
                panelX = tableLocation.x + 10;
            }

            // 设置按钮位置并显示
            actionsPanel.setBounds(panelX, panelY,
                    actionsPanel.getPreferredSize().width,
                    actionsPanel.getPreferredSize().height);
            actionsPanel.setVisible(true);
            actionsPanel.repaint();

        } catch (Exception e) {
            hideActionButtons();
        }
    }

    /**
     * 隐藏操作按钮面板。
     */
    public void hideActionButtons() {
        actionsPanel.setVisible(false);
    }

    /**
     * 设置当前悬停行索引。
     *
     * @param row 行索引
     */
    public void setCurrentHoveredRow(int row) {
        this.currentHoveredRow = row;
    }

    /**
     * 获取当前悬停行索引。
     *
     * @return 当前悬停行索引
     */
    public int getCurrentHoveredRow() {
        return currentHoveredRow;
    }

}
