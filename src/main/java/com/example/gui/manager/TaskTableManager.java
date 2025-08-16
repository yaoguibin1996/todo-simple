// TaskTableManager.java
package com.example.gui.manager;

import com.example.constant.CategoryEnum;
import com.example.constant.PriorityEnum;
import com.example.gui.handler.TableRowDragHandler;
import com.example.gui.render.MyTableCellRenderer;
import com.example.gui.render.SelectAllHeaderRenderer;
import com.example.model.Task;
import com.example.service.TodoService;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 任务表格管理器，用于管理和展示用户任务列表的表格组件。
 * 提供任务加载、搜索、分页、选择等功能。
 */
public class TaskTableManager {
    private HoverTableRowTable taskTable;
    private DefaultTableModel tableModel;
    private final TodoService todoService;
    private final Long userId;
    private List<Task> taskList;
    private int currentPage = 1;
    private int pageSize = 10;
    private long totalRecords = 0;
    private String currentSearchKeyword = "";

    /**
     * 构造函数，初始化任务表格管理器。
     *
     * @param todoService 任务服务类，用于获取任务数据
     * @param userId      用户ID，用于查询该用户下的任务
     * @param taskList    任务列表，用于存储当前加载的任务数据
     */
    public TaskTableManager(TodoService todoService, Long userId, List<Task> taskList) {
        this.todoService = todoService;
        this.userId = userId;
        this.taskList = taskList;
        initializeTable();
    }

    /**
     * 初始化表格组件及其模型，设置列标识、渲染器、编辑器等。
     */
    private void initializeTable() {
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class;
                }
                return super.getColumnClass(columnIndex);
            }

        };

        taskTable = new HoverTableRowTable(tableModel);
        taskTable.setDefaultRenderer(Object.class, new MyTableCellRenderer());

        String[] columns = {"", "任务id", "任务内容", "分类", "优先级", "状态", ""};
        tableModel.setColumnIdentifiers(columns);

        setupTableStyle();

        setupTableHeaderListener();
        setupTableMouseListener();
        tableModel.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                // 只监听第一列（索引为0）的变化
                if (e.getColumn() == 0 || e.getType() == TableModelEvent.INSERT || e.getType() == TableModelEvent.DELETE) {
                    SwingUtilities.invokeLater(() -> taskTable.getTableHeader().repaint());
                }
            }
        });
    }

    /**
     * 设置表格鼠标监听器，用于处理点击空白区域时清除选择。
     */
    private void setupTableMouseListener() {
        taskTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = taskTable.rowAtPoint(e.getPoint());
                if (row < 0) {
                    taskTable.clearSelection();
                }
            }
        });
    }

    /**
     * 设置表头监听器，用于处理点击表头第一列时的全选/取消全选功能。
     */
    private void setupTableHeaderListener() {
        JTableHeader header = taskTable.getTableHeader();
        header.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int columnIndex = header.columnAtPoint(e.getPoint());
                if (columnIndex == 0) {
                    toggleSelectAll();
                    taskTable.getTableHeader().repaint();
                }
            }
        });
    }

    /**
     * 切换表格所有行的选择状态：如果全部选中则取消选中，否则全部选中。
     */
    private void toggleSelectAll() {
        if (tableModel.getRowCount() == 0) {
            return;
        }

        boolean allSelected = true;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected == null || !selected) {
                allSelected = false;
                break;
            }
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(!allSelected, i, 0);
        }

        taskTable.getTableHeader().repaint();
    }

    /**
     * 配置表格样式，包括列宽、行高、网格线、渲染器、拖拽支持等。
     */
    private void setupTableStyle() {
        adjustColumnWidths();
        taskTable.setRowHeight(30);
        taskTable.setShowGrid(false);
        taskTable.setShowHorizontalLines(true);
        taskTable.setShowVerticalLines(false);
        taskTable.setIntercellSpacing(new Dimension(0, 1));
        taskTable.setGridColor(new Color(220, 220, 220));
        taskTable.getTableHeader().setReorderingAllowed(false);

        taskTable.getTableHeader().setPreferredSize(new Dimension(0, 30));
        taskTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.darkGray));

        taskTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBackground(new Color(240, 240, 240));
                label.setForeground(Color.BLACK);
                label.setFont(label.getFont().deriveFont(Font.BOLD));
                label.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
                return label;
            }
        });

        taskTable.getColumnModel().getColumn(0).setHeaderRenderer(new SelectAllHeaderRenderer(taskTable, tableModel));

        taskTable.getColumnModel().getColumn(0).setCellRenderer(new MyTableCellRenderer());
        taskTable.getColumnModel().getColumn(0).setCellEditor(new CustomCheckBoxEditor());

        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setFillsViewportHeight(true);
        // 设置表格的拖拽处理
        taskTable.setTransferHandler(new TableRowDragHandler(taskTable, this, todoService));
        taskTable.setDragEnabled(true);
        taskTable.setDropMode(DropMode.INSERT_ROWS);
    }

    /**
     * 调整表格各列的宽度，以适应界面布局。
     */
    private void adjustColumnWidths() {
        TableColumnModel columnModel = taskTable.getColumnModel();

        if (columnModel.getColumnCount() >= 6) {
            TableColumn selectColumn = columnModel.getColumn(0);
            selectColumn.setPreferredWidth(30);
            selectColumn.setMinWidth(30);
            selectColumn.setMaxWidth(30);

            TableColumn idColumnHidden = columnModel.getColumn(1);
            idColumnHidden.setPreferredWidth(0);
            idColumnHidden.setMinWidth(0);
            idColumnHidden.setMaxWidth(0);

            columnModel.getColumn(2).setPreferredWidth(200);
            columnModel.getColumn(2).setMinWidth(150);

            columnModel.getColumn(3).setPreferredWidth(40);
            columnModel.getColumn(3).setMinWidth(30);

            columnModel.getColumn(4).setPreferredWidth(40);
            columnModel.getColumn(4).setMinWidth(30);

            columnModel.getColumn(5).setPreferredWidth(40);
            columnModel.getColumn(5).setMinWidth(30);

            TableColumn idColumn = columnModel.getColumn(6);
            idColumn.setPreferredWidth(50);
            idColumn.setMinWidth(0);
        }

        taskTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
    }

    /**
     * 加载当前页的任务数据到表格中。
     * 根据用户ID获取任务总数和当前页的任务列表，并更新表格内容。
     */
    public void loadTasks() {
        try {
            // 获取总记录数
            totalRecords = todoService.getTaskCountByUserId(userId);

            // 获取当前页数据，将页码转换为从0开始的索引
            int offset = (currentPage - 1) * pageSize;
            List<Task> tasks = todoService.getTasksByUserId(userId, offset, pageSize);
            tasks.sort(Comparator.comparingInt(Task::getSortOrder));

            taskList.clear();
            taskList.addAll(tasks);

            tableModel.setRowCount(0);
            for (Task task : tasks) {
                int priorityValue = task.getPriority();
                String priorityLabel = PriorityEnum.fromValue(priorityValue).getLabel();
                int categoryValue = task.getCategory();
                String categoryLabel = CategoryEnum.fromValue(categoryValue).getLabel();

                tableModel.addRow(new Object[]{
                        false,
                        task.getId(),
                        task.getContent(),
                        categoryLabel,
                        priorityLabel,
                        task.isStatus() ? "已完成" : "未完成",
                        ""
                });
            }

            currentSearchKeyword = ""; // 重置搜索关键字
        } catch (Exception ex) {
            throw new RuntimeException("加载任务失败: " + ex.getMessage(), ex);
        }
    }

    /**
     * 搜索任务并加载结果到表格中。
     *
     * @param keyword 搜索关键字
     */
    public void searchTasks(String keyword) {
        try {
            currentSearchKeyword = keyword;

            // 获取搜索结果总数
            totalRecords = todoService.searchTaskCountByUserId(userId, keyword);

            // 获取当前页搜索结果，将页码转换为从0开始的索引
            int offset = (currentPage - 1) * pageSize;
            List<Task> tasks = todoService.searchTasksByUserId(userId, keyword, offset, pageSize);

            taskList.clear();
            taskList.addAll(tasks);

            tableModel.setRowCount(0);
            for (Task task : tasks) {
                int priorityValue = task.getPriority();
                String priorityLabel = PriorityEnum.fromValue(priorityValue).getLabel();
                int categoryValue = task.getCategory();
                String categoryLabel = CategoryEnum.fromValue(categoryValue).getLabel();

                tableModel.addRow(new Object[]{
                        false,
                        task.getId(),
                        task.getContent(),
                        categoryLabel,
                        priorityLabel,
                        task.isStatus() ? "已完成" : "未完成",
                        ""
                });
            }
        } catch (Exception ex) {
            throw new RuntimeException("搜索任务失败: " + ex.getMessage(), ex);
        }
    }

    /**
     * 设置当前页码，并重新加载数据。
     *
     * @param page 页码
     */
    public void setCurrentPage(int page) {
        this.currentPage = page;
        if (currentSearchKeyword.isEmpty()) {
            loadTasks();
        } else {
            searchTasks(currentSearchKeyword);
        }
    }

    /**
     * 设置每页显示的任务数量，并重置到第一页。
     *
     * @param pageSize 每页显示的任务数量
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
        this.currentPage = 1; // 重置到第一页
        if (currentSearchKeyword.isEmpty()) {
            loadTasks();
        } else {
            searchTasks(currentSearchKeyword);
        }
    }

    /**
     * 获取总页数。
     *
     * @return 总页数
     */
    public int getTotalPages() {
        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    /**
     * 获取总记录数。
     *
     * @return 总记录数
     */
    public long getTotalRecords() {
        return totalRecords;
    }

    /**
     * 获取当前页码。
     *
     * @return 当前页码
     */
    public int getCurrentPage() {
        return currentPage;
    }

    /**
     * 获取每页显示的任务数量。
     *
     * @return 每页显示的任务数量
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * 获取表格中被选中的任务ID列表。
     *
     * @return 被选中的任务ID列表
     */
    public List<Long> getSelectedTaskIds() {
        List<Long> selectedIds = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                Long taskId = (Long) tableModel.getValueAt(i, 1);
                selectedIds.add(taskId);
            }
        }
        return selectedIds;
    }

    /**
     * 获取任务表格组件。
     *
     * @return 任务表格组件
     */
    public JTable getTaskTable() {
        return taskTable;
    }

    /**
     * 获取表格模型。
     *
     * @return 表格模型
     */
    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    /**
     * 获取当前加载的任务列表。
     *
     * @return 当前加载的任务列表
     */
    public List<Task> getTaskList() {
        return taskList;
    }

    /**
     * 获取用户ID。
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }
}
