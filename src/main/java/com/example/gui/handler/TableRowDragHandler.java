package com.example.gui.handler;

import com.example.gui.manager.HoverTableRowTable;
import com.example.gui.manager.TaskTableManager;
import com.example.model.Task;
import com.example.service.TodoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.util.List;

/**
 * @author ygb
 */
public class TableRowDragHandler extends TransferHandler {
    private static final Logger logger = LoggerFactory.getLogger(TableRowDragHandler.class);

    private final HoverTableRowTable table;
    private final TaskTableManager tableManager;
    private final TodoService todoService;

    /**
     * 构造函数，初始化拖拽处理器所需的组件和服务。
     *
     * @param table        表格组件，用于获取选中行和进行视图更新
     * @param tableManager 任务表格管理器，用于操作任务列表和模型
     * @param todoService  任务服务类，用于批量更新任务排序
     */
    public TableRowDragHandler(HoverTableRowTable table, TaskTableManager tableManager, TodoService todoService) {
        this.table = table;
        this.tableManager = tableManager;
        this.todoService = todoService;
    }

    /**
     * 指定支持的拖拽动作为移动（MOVE）。
     *
     * @param c 拖拽源组件
     * @return 支持的拖拽动作类型，此处为 MOVE
     */
    @Override
    public int getSourceActions(JComponent c) {
        return MOVE;
    }

    /**
     * 创建一个 Transferable 对象，用于传输被拖拽行的索引。
     *
     * @param c 拖拽源组件
     * @return 包含源行索引的 Transferable 对象，若无选中行则返回 null
     */
    @Override
    protected Transferable createTransferable(JComponent c) {
        int sourceRow = table.getSelectedRow();
        if (sourceRow == -1) {
            return null;
        }
        return new IntegerTransferable(sourceRow);
    }

    /**
     * 判断是否可以导入拖拽数据。
     *
     * @param support TransferSupport 对象，包含拖拽相关信息
     * @return 若是拖放操作且支持字符串格式的数据风味，则返回 true
     */
    @Override
    public boolean canImport(TransferSupport support) {
        return support.isDrop() && support.isDataFlavorSupported(DataFlavor.stringFlavor);
    }

    /**
     * 处理拖拽数据的导入，执行行移动逻辑。
     *
     * @param support TransferSupport 对象，包含拖拽相关信息
     * @return 成功导入并移动行则返回 true，否则返回 false
     */
    @Override
    public boolean importData(TransferSupport support) {
        if (!canImport(support)) {
            return false;
        }

        try {
            Transferable transferable = support.getTransferable();
            int source = (int) transferable.getTransferData(DataFlavor.stringFlavor);
            int target = table.convertRowIndexToModel(((JTable.DropLocation) support.getDropLocation()).getRow());

            if (source == target) {
                return false;
            }

            moveRow(source, target);
            return true;
        } catch (Exception ex) {
            logger.error("数据移动失败", ex);
            return false;
        }
    }

    /**
     * 执行行移动操作，并更新任务排序字段，保存到数据库。
     *
     * @param from 源行索引
     * @param to   目标行索引
     */
    private void moveRow(int from, int to) {
        List<Task> tasks = tableManager.getTaskList();
        Task task = tasks.remove(from);
        tasks.add(to, task);

        // 更新排序字段
        for (int i = 0; i < tasks.size(); i++) {
            tasks.get(i).setSortOrder(i);
        }

        // 保存到数据库
        try {
            todoService.batchUpdateTaskSortOrder(tasks);
        } catch (Exception ex) {
            // 回滚
            tasks.clear();
            tasks.addAll(todoService.getTasksByUserId(tableManager.getUserId(), 0, tasks.size()));
            throw new RuntimeException("保存任务失败: " + ex.getMessage());
        }
        tableManager.getTableModel().fireTableDataChanged();
        tableManager.loadTasks();
        table.repaint();
    }

    /**
     * 自定义 Transferable 实现类，用于传输整数类型的行索引。
     */
    private static class IntegerTransferable implements Transferable {
        private final Integer value;

        /**
         * 构造函数，初始化要传输的整数值。
         *
         * @param value 要传输的整数对象
         */
        public IntegerTransferable(Integer value) {
            this.value = value;
        }

        /**
         * 获取支持的数据风味列表。
         *
         * @return 数据风味数组，仅包含 stringFlavor
         */
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.stringFlavor};
        }

        /**
         * 判断指定的数据风味是否受支持。
         *
         * @param flavor 待判断的数据风味
         * @return 若为 stringFlavor 则返回 true，否则返回 false
         */
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return flavor.equals(DataFlavor.stringFlavor);
        }

        /**
         * 获取传输数据。
         *
         * @param flavor 请求的数据风味
         * @return 传输的整数对象
         */
        @Override
        public Object getTransferData(DataFlavor flavor) {
            return value;
        }
    }
}
