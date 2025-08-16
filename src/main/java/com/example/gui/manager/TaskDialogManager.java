package com.example.gui.manager;

import com.example.constant.CategoryEnum;
import com.example.constant.PriorityEnum;
import com.example.model.Task;
import com.example.service.TodoService;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 任务对话框管理器，用于显示添加、编辑和查看任务详情的对话框。
 */
public class TaskDialogManager {
    private final JFrame parentFrame;
    private final TodoService todoService;
    private final List<Task> taskList;
    private final Runnable refreshCallback;

    /**
     * 构造函数，初始化任务对话框管理器。
     *
     * @param parentFrame 父窗口，用于模态对话框定位
     * @param todoService 任务服务，用于执行任务的增删改查操作
     * @param taskList 任务列表，用于维护当前任务集合
     * @param refreshCallback 刷新回调函数，用于在任务变更后刷新界面
     */
    public TaskDialogManager(JFrame parentFrame, TodoService todoService, List<Task> taskList, Runnable refreshCallback) {
        this.parentFrame = parentFrame;
        this.todoService = todoService;
        this.taskList = taskList;
        this.refreshCallback = refreshCallback;
    }

    /**
     * 显示添加任务对话框，允许用户输入新任务的信息并保存。
     */
    public void showAddTaskDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2));

        JTextField contentField = new JTextField();
        JTextField detailField = new JTextField();
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"工作", "学习", "生活", "其它"});
        JComboBox<String> priorityBox = new JComboBox<>(new String[]{"低", "中", "高"});

        panel.add(new JLabel("任务内容:"));
        panel.add(contentField);
        panel.add(new JLabel("详情:"));
        panel.add(detailField);
        panel.add(new JLabel("分类:"));
        panel.add(categoryBox);
        panel.add(new JLabel("优先级:"));
        panel.add(priorityBox);

        int result = JOptionPane.showConfirmDialog(parentFrame, panel, "添加任务", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Task newTask = new Task();
                newTask.setUserId(((com.example.gui.dialog.MainUIDialog) parentFrame).getUserId());
                newTask.setContent(contentField.getText());
                String selectedCategory = (String) categoryBox.getSelectedItem();
                int categoryValue = Objects.requireNonNull(CategoryEnum.fromLabel(selectedCategory)).getValue();
                newTask.setCategory(categoryValue);
                String selectedPriorityLabel = (String) priorityBox.getSelectedItem();
                int priorityValue = PriorityEnum.fromLabel(selectedPriorityLabel).getValue();
                newTask.setPriority(priorityValue);
                newTask.setStatus(false);
                newTask.setSortOrder(taskList.size());
                newTask.setCreatedAt(new Date());
                newTask.setDetail(detailField.getText());
                todoService.createTask(newTask);
                taskList.add(newTask);
                refreshCallback.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parentFrame, "添加任务失败: " + ex.getMessage());
            }
        }
    }

    /**
     * 显示编辑任务对话框，允许用户修改指定任务的信息。
     *
     * @param taskId 要编辑的任务ID
     */
    public void showEditTaskDialog(Long taskId) {
        try {
            Task task = todoService.getTaskById(taskId);
            if (task == null) {
                JOptionPane.showMessageDialog(parentFrame, "任务不存在");
                return;
            }

            JDialog editDialog = new JDialog(parentFrame, "编辑任务", true);
            editDialog.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            JTextField contentField = new JTextField(task.getContent(), 20);
            JTextField detailField = new JTextField(task.getDetail() != null ? task.getDetail() : "", 20);

            JComboBox<String> categoryBox = new JComboBox<>(new String[]{"工作", "学习", "生活", "其它"});
            String currentCategoryLabel = CategoryEnum.fromValue(task.getCategory()).getLabel();
            categoryBox.setSelectedItem(currentCategoryLabel);

            JComboBox<String> priorityBox = new JComboBox<>(new String[]{"低", "中", "高"});
            String currentPriorityLabel = PriorityEnum.fromValue(task.getPriority()).getLabel();
            priorityBox.setSelectedItem(currentPriorityLabel);

            JComboBox<String> statusBox = new JComboBox<>(new String[]{"未完成", "已完成"});
            statusBox.setSelectedItem(task.isStatus() ? "已完成" : "未完成");

            gbc.gridx = 0;
            gbc.gridy = 0;
            editDialog.add(new JLabel("任务内容:"), gbc);
            gbc.gridx = 1;
            editDialog.add(contentField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            editDialog.add(new JLabel("详情:"), gbc);
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JPanel detailPanel = new JPanel(new BorderLayout(5, 0));
            detailPanel.add(detailField, BorderLayout.CENTER);

            JButton editDetailButton = new JButton("编辑");
            editDetailButton.setPreferredSize(new Dimension(60, 25));
            setupButtonStyle(editDetailButton);
            detailPanel.add(editDetailButton, BorderLayout.EAST);

            editDialog.add(detailPanel, gbc);

            // 为详情字段添加编辑按钮事件监听器
            editDetailButton.addActionListener(e -> {
                showDetailEditorDialog(detailField, editDialog);
            });

            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0.0;
            gbc.gridx = 0;
            gbc.gridy = 2;
            editDialog.add(new JLabel("分类:"), gbc);
            gbc.gridx = 1;
            editDialog.add(categoryBox, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            editDialog.add(new JLabel("优先级:"), gbc);
            gbc.gridx = 1;
            editDialog.add(priorityBox, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            editDialog.add(new JLabel("状态:"), gbc);
            gbc.gridx = 1;
            editDialog.add(statusBox, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton saveButton = new JButton("保存");
            JButton cancelButton = new JButton("取消");
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            gbc.gridx = 0;
            gbc.gridy = 5;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            editDialog.add(buttonPanel, gbc);

            // 保存按钮事件处理
            saveButton.addActionListener(e -> {
                try {
                    task.setContent(contentField.getText());
                    task.setDetail(detailField.getText());

                    String selectedCategory = (String) categoryBox.getSelectedItem();
                    int categoryValue = Objects.requireNonNull(CategoryEnum.fromLabel(selectedCategory)).getValue();
                    task.setCategory(categoryValue);

                    String selectedPriorityLabel = (String) priorityBox.getSelectedItem();
                    int priorityValue = PriorityEnum.fromLabel(selectedPriorityLabel).getValue();
                    task.setPriority(priorityValue);

                    String selectedStatus = (String) statusBox.getSelectedItem();
                    task.setStatus("已完成".equals(selectedStatus));

                    todoService.updateTask(task);
                    refreshCallback.run();
                    editDialog.dispose();
                    JOptionPane.showMessageDialog(parentFrame, "任务更新成功");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(editDialog, "更新任务失败: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> editDialog.dispose());

            editDialog.pack();
            adjustEditDialogSize(editDialog);
            editDialog.setLocationRelativeTo(parentFrame);
            editDialog.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentFrame, "加载任务信息失败: " + ex.getMessage());
        }
    }

    /**
     * 显示任务详情对话框，展示指定任务的详细信息。
     *
     * @param taskId 要查看的任务ID
     */
    public void showDetailTaskDialog(Long taskId) {
        try {
            Task task = todoService.getTaskById(taskId);
            if (task == null) {
                JOptionPane.showMessageDialog(parentFrame, "任务不存在");
                return;
            }

            JDialog detailDialog = new JDialog(parentFrame, "任务详情", true);
            detailDialog.setLayout(new BorderLayout());

            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JPanel infoPanel = new JPanel(new GridBagLayout());
            infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
            infoPanel.add(new JLabel("创建时间:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            String createTimeStr = formatCreateTime(task.getCreatedAt());
            JTextField createTimeField = new JTextField(createTimeStr);
            createTimeField.setEditable(false);
            styleTextField(createTimeField);
            infoPanel.add(createTimeField, gbc);

            JTextArea detailArea = new JTextArea(task.getDetail() != null ? task.getDetail() : "无详情内容");
            detailArea.setEditable(false);
            detailArea.setLineWrap(true);
            detailArea.setWrapStyleWord(true);
            detailArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            detailArea.setBackground(Color.WHITE);
            detailArea.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            JScrollPane detailScrollPane = new JScrollPane(detailArea);
            detailScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            detailScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            detailScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            JButton closeButton = new JButton("关闭");
            closeButton.setPreferredSize(new Dimension(80, 30));
            setupButtonStyle(closeButton);
            buttonPanel.add(closeButton);

            closeButton.addActionListener(e -> detailDialog.dispose());

            mainPanel.add(infoPanel, BorderLayout.NORTH);
            mainPanel.add(detailScrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            detailDialog.add(mainPanel, BorderLayout.CENTER);

            detailDialog.setSize(600, 450);
            detailDialog.setLocationRelativeTo(parentFrame);
            detailDialog.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentFrame, "加载任务详情失败: " + ex.getMessage());
        }
    }

    /**
     * 格式化任务创建时间。
     *
     * @param createdAt 任务创建时间
     * @return 格式化后的时间字符串
     */
    private String formatCreateTime(Date createdAt) {
        if (createdAt == null) {
            return "未知";
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss");
        return formatter.format(createdAt);
    }

    /**
     * 设置文本框样式。
     *
     * @param textField 要设置样式的文本框
     */
    private void styleTextField(JTextField textField) {
        textField.setEditable(false);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        textField.setBackground(new Color(245, 245, 245));
        textField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
    }

    /**
     * 设置按钮样式。
     *
     * @param button 要设置样式的按钮
     */
    private void setupButtonStyle(JButton button) {
        button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        button.setPreferredSize(new Dimension(60, 20));
        button.setFocusPainted(false);

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 120, 120), 1, true),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));

        button.setBackground(new Color(180, 180, 180));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
    }

    /**
     * 显示详情编辑对话框，允许用户编辑任务详情内容。
     *
     * @param detailField 详情文本框
     * @param parentDialog 父对话框
     */
    private void showDetailEditorDialog(JTextField detailField, JDialog parentDialog) {
        JDialog detailEditorDialog = new JDialog(parentDialog, "编辑详情", true);
        detailEditorDialog.setLayout(new BorderLayout());

        JTextArea detailArea = new JTextArea(detailField.getText());
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(detailArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        setupButtonStyle(saveButton);
        setupButtonStyle(cancelButton);

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            detailField.setText(detailArea.getText());
            detailEditorDialog.dispose();
        });

        cancelButton.addActionListener(e -> detailEditorDialog.dispose());

        detailEditorDialog.add(scrollPane, BorderLayout.CENTER);
        detailEditorDialog.add(buttonPanel, BorderLayout.SOUTH);

        detailEditorDialog.pack();
        detailEditorDialog.setLocationRelativeTo(parentDialog);
        detailEditorDialog.setVisible(true);
    }

    /**
     * 调整编辑对话框大小，使其适应屏幕和父窗口尺寸。
     *
     * @param dialog 要调整大小的对话框
     */
    private void adjustEditDialogSize(JDialog dialog) {
        Dimension parentSize = parentFrame.getSize();
        int dialogWidth = Math.max(500, (int) (parentSize.width * 0.25));
        int dialogHeight = Math.max(400, (int) (parentSize.height * 0.6));

        dialog.setSize(dialogWidth, dialogHeight);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        dialogWidth = Math.min(dialogWidth, (int) (screenSize.width * 0.4));
        dialogHeight = Math.min(dialogHeight, (int) (screenSize.height * 0.4));
        dialog.setSize(dialogWidth, dialogHeight);
    }
}
