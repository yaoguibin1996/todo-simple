package com.example.gui.dialog;

import com.example.constant.GlobalConstant;
import com.example.gui.TodoGuiLauncher;
import com.example.gui.manager.*;
import com.example.model.Task;
import com.example.service.EmailService;
import com.example.service.RegisterService;
import com.example.service.TodoService;
import com.example.utils.ButtonUtils;
import com.example.utils.CommonUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 主界面对话框类，用于展示用户的待办任务列表，并提供添加、搜索、批量操作等功能。
 * <p>
 * 该类继承自 JFrame，是整个 GUI 应用的核心窗口，集成了任务表格、分页控件、系统托盘支持等组件。
 * </p>
 *
 * @author ygb
 */
public class MainUIDialog extends JFrame {
    private final TodoService todoService;
    private final CommonUtils commonUtils;
    private final EmailService emailService;
    private final RegisterService registerService;
    private final TodoGuiLauncher todoGuiLauncher;
    private final Long userId;

    private JTextField searchField;
    private JButton searchButton;
    private JButton addTaskButton;
    private JButton batchOperationButton;
    private JButton settingsButton;

    private TaskTableManager tableManager;
    private TaskDialogManager dialogManager;
    private TaskActionHandler actionHandler;

    // 分页控件
    private PaginationPanel paginationPanel;

    private JPopupMenu batchOperationMenu;

    /**
     * 构造函数，初始化主界面窗口及其相关组件。
     *
     * @param todoService       待办服务对象，用于处理任务相关的业务逻辑
     * @param commonUtils       工具类对象，提供通用工具方法
     * @param emailService      邮件服务对象，用于发送邮件通知
     * @param registerService   注册服务对象，用于用户注册和密码重置
     * @param userId            当前登录用户的唯一标识符
     * @param todoGuiLauncher   启动器对象，用于重新启动登录界面
     */
    public MainUIDialog(TodoService todoService, CommonUtils commonUtils, EmailService emailService, RegisterService registerService, Long userId, TodoGuiLauncher todoGuiLauncher) {
        this.todoService = todoService;
        this.commonUtils = commonUtils;
        this.emailService = emailService;
        this.registerService = registerService;
        this.userId = userId;
        this.todoGuiLauncher = todoGuiLauncher;

        setTitle("TodoSimple");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/icon.png")));
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));
        setPreferredSize(new Dimension(800, 600));
        setLayout(new BorderLayout());

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadTasks();

        // 添加系统托盘支持
        if (SystemTray.isSupported()) {
            setupSystemTray();
        }

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * 设置系统托盘图标和相关功能。
     * <p>
     * 如果系统支持系统托盘，则创建一个托盘图标并添加退出菜单项。点击图标可恢复窗口显示。
     * </p>
     */
    private void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            return;
        }

        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/icon.png"));
            TrayIcon trayIcon = new TrayIcon(image, "TodoSimple");
            trayIcon.setImageAutoSize(true);

            // 创建弹出菜单
            PopupMenu popup = new PopupMenu();
            popup.setFont(new Font("Arial", Font.PLAIN, 18));
            MenuItem exitItem = new MenuItem("logout");
            exitItem.addActionListener(e -> {
                tray.remove(trayIcon);
                System.exit(0);
            });

            popup.add(exitItem);
            trayIcon.setPopupMenu(popup);

            // 添加鼠标监听器
            trayIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        setVisible(true);
                        setExtendedState(JFrame.NORMAL);
                        toFront();
                    }
                }
            });

            tray.add(trayIcon);

            // 修改窗口关闭操作
            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    setVisible(false);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 初始化界面中的各个组件，包括任务表格、对话框管理器、动作处理器等。
     */
    private void initializeComponents() {
        List<Task> taskList = new ArrayList<>();
        tableManager = new TaskTableManager(todoService, userId, taskList);

        Runnable refreshCallback = this::loadTasks;
        dialogManager = new TaskDialogManager(this, todoService, taskList, refreshCallback);
        actionHandler = new TaskActionHandler(this, todoService, tableManager.getTaskTable(), dialogManager, refreshCallback);

        searchField = new JTextField(20);
        searchButton = new JButton("搜索");
        addTaskButton = new JButton("添加待办");

        batchOperationButton = new JButton("批量操作 ▼");
        createBatchOperationMenu();

        settingsButton = new JButton("设置");
        ButtonUtils.createVerticalButton(settingsButton, "/icons/settings.png");


        // 初始化分页控件
        paginationPanel = new PaginationPanel();
        paginationPanel.setPaginationListener((page, pageSize) -> {
            tableManager.setPageSize(pageSize);
            tableManager.setCurrentPage(page);
            paginationPanel.updatePagination(
                    tableManager.getTotalRecords(),
                    tableManager.getCurrentPage(),
                    tableManager.getPageSize()
            );
        });
    }

    /**
     * 创建批量操作的下拉菜单，包含完成、撤销和删除三个选项。
     */
    private void createBatchOperationMenu() {
        batchOperationMenu = new JPopupMenu();

        JMenuItem completeItem = new JMenuItem("批量完成");
        completeItem.addActionListener(e -> performBatchOperation("complete"));

        JMenuItem revertItem = new JMenuItem("批量撤销");
        revertItem.addActionListener(e -> performBatchOperation("revert"));

        JMenuItem deleteItem = new JMenuItem("批量删除");
        deleteItem.addActionListener(e -> performBatchOperation("delete"));

        batchOperationMenu.add(completeItem);
        batchOperationMenu.add(revertItem);
        batchOperationMenu.add(deleteItem);
    }

    /**
     * 执行批量操作：完成、撤销或删除选中的任务。
     *
     * @param operation 操作类型，可以是 "complete"、"revert" 或 "delete"
     */
    private void performBatchOperation(String operation) {
        List<Long> selectedIds = tableManager.getSelectedTaskIds();

        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择要操作的任务", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            switch (operation) {
                case "complete":
                    int completeConfirm = JOptionPane.showConfirmDialog(this,
                            "确定要将选中的 " + selectedIds.size() + " 个任务标记为已完成吗？",
                            "确认批量完成", JOptionPane.YES_NO_OPTION);
                    if (completeConfirm == JOptionPane.YES_OPTION) {
                        for (Long taskId : selectedIds) {
                            Task task = todoService.getTaskById(taskId);
                            if (task != null && !task.isStatus()) {
                                task.setStatus(true);
                                todoService.updateTask(task);
                            }
                        }
                        loadTasks();
                        JOptionPane.showMessageDialog(this, "批量完成操作成功");
                    }
                    break;

                case "revert":
                    int revertConfirm = JOptionPane.showConfirmDialog(this,
                            "确定要将选中的 " + selectedIds.size() + " 个任务标记为未完成吗？",
                            "确认批量撤销", JOptionPane.YES_NO_OPTION);
                    if (revertConfirm == JOptionPane.YES_OPTION) {
                        for (Long taskId : selectedIds) {
                            Task task = todoService.getTaskById(taskId);
                            if (task != null && task.isStatus()) {
                                task.setStatus(false);
                                todoService.updateTask(task);
                            }
                        }
                        loadTasks();
                        JOptionPane.showMessageDialog(this, "批量撤销操作成功");
                    }
                    break;

                case "delete":
                    int deleteConfirm = JOptionPane.showConfirmDialog(this,
                            "确定要删除选中的 " + selectedIds.size() + " 个任务吗？此操作不可恢复！",
                            "确认批量删除", JOptionPane.YES_NO_OPTION);
                    if (deleteConfirm == JOptionPane.YES_OPTION) {
                        for (Long taskId : selectedIds) {
                            todoService.deleteTaskById(taskId);
                        }
                        loadTasks();
                        JOptionPane.showMessageDialog(this, "批量删除操作成功");
                    }
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "无效的操作类型", "错误", JOptionPane.ERROR_MESSAGE);
                    break;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "批量操作失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 设置界面布局，包括顶部搜索面板、中部表格区域和底部按钮区域。
     */
    private void setupLayout() {
        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("搜索任务:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        // 添加待办和批量操作面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addTaskButton);
        buttonPanel.add(batchOperationButton);

        // 顶部面板，包括搜索面板，添加待办和批量操作面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        // 顶部面板边距
        topPanel.setBorder(BorderFactory.createEmptyBorder(GlobalConstant.TOP_DISTANCE,GlobalConstant.LEFT_DISTANCE,GlobalConstant.ZERO_DISTANCE,GlobalConstant.RIGHT_DISTANCE));
        // 表格面板
        JScrollPane scrollPane = new JScrollPane(tableManager.getTaskTable());
        add(scrollPane, BorderLayout.CENTER);
        // 表格面板上左下右间距
        scrollPane.setBorder(BorderFactory.createEmptyBorder(GlobalConstant.ZERO_DISTANCE,GlobalConstant.ZERO_DISTANCE,GlobalConstant.ZERO_DISTANCE,GlobalConstant.RIGHT_DISTANCE ));
        // 底部面板
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(GlobalConstant.ZERO_DISTANCE, GlobalConstant.ZERO_DISTANCE, GlobalConstant.ZERO_DISTANCE, GlobalConstant.RIGHT_DISTANCE));
        // 右侧放置分页控件
        JPanel rightBottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightBottomPanel.add(paginationPanel);
        bottomPanel.add(rightBottomPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // 2. 设置按钮（准确放置在左下角）
        JPanel settingsContainer = new JPanel(new BorderLayout());
        settingsContainer.setBorder(BorderFactory.createEmptyBorder(
                GlobalConstant.ZERO_DISTANCE,
                GlobalConstant.ZERO_DISTANCE,
                GlobalConstant.ZERO_DISTANCE,
                GlobalConstant.ZERO_DISTANCE
        ));

        // 3. 创建垂直按钮面板（改进版）
        JPanel verticalButtonPanel = new JPanel();
        verticalButtonPanel.setLayout(new BoxLayout(verticalButtonPanel, BoxLayout.Y_AXIS));
        verticalButtonPanel.setOpaque(false);


        settingsButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        verticalButtonPanel.add(settingsButton);

        // 4. 将按钮面板添加到容器
        settingsContainer.add(verticalButtonPanel, BorderLayout.SOUTH);
        add(settingsContainer, BorderLayout.WEST);


    }



    /**
     * 绑定事件监听器，如按钮点击、鼠标移动等交互行为。
     */
    private void setupEventHandlers() {
        addTaskButton.addActionListener(e -> dialogManager.showAddTaskDialog());
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim().toLowerCase();
            tableManager.searchTasks(keyword);
        });
        settingsButton.addActionListener(e -> showSettingsDialog());

        batchOperationButton.addActionListener(e -> {
            batchOperationMenu.show(batchOperationButton, 0, batchOperationButton.getHeight());
        });

        tableManager.getTaskTable().addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int row = tableManager.getTaskTable().rowAtPoint(e.getPoint());
                if (row >= 0 && row != actionHandler.getCurrentHoveredRow()) {
                    actionHandler.setCurrentHoveredRow(row);
                    actionHandler.showActionButtonsForRow(row, e.getPoint());
                } else if (row < 0) {
                    actionHandler.hideActionButtons();
                    actionHandler.setCurrentHoveredRow(-1);
                }
            }
        });

        tableManager.getTaskTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                Point mousePos = e.getPoint();
                if (tableManager.getTaskTable().rowAtPoint(mousePos) < 0) {
                    actionHandler.hideActionButtons();
                    actionHandler.setCurrentHoveredRow(-1);
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Point mousePos = e.getPoint();
                Point tablePos = SwingUtilities.convertPoint(MainUIDialog.this, mousePos, tableManager.getTaskTable());
                if (tableManager.getTaskTable().rowAtPoint(tablePos) < 0) {
                    actionHandler.hideActionButtons();
                    actionHandler.setCurrentHoveredRow(-1);
                }
            }
        });
    }

    /**
     * 加载任务数据并更新分页信息。
     */
    public void loadTasks() {
        tableManager.loadTasks();

        // 更新分页信息
        paginationPanel.updatePagination(
                tableManager.getTotalRecords(),
                tableManager.getCurrentPage(),
                tableManager.getPageSize()
        );
    }

    /**
     * 显示设置对话框，包含重置密码和退出登录两个选项。
     */
    public void showSettingsDialog() {
        JDialog dialog = new JDialog(this, "设置", true);
        dialog.setLayout(new GridLayout(2, 1, 10, 10));

        JButton resetPasswordButton = new JButton("重置密码");
        JButton logoutButton = new JButton("退出登录");

        resetPasswordButton.addActionListener(e -> {
            new ResetPasswordDialog(dialog,  todoService,userId,commonUtils,emailService,registerService).setVisible(true);

        });

        logoutButton.addActionListener(e -> {
            dialog.dispose();
            this.dispose();
            SwingUtilities.invokeLater(this::showLogin);
        });

        dialog.add(resetPasswordButton);
        dialog.add(logoutButton);

        dialog.pack();
        dialog.setSize(200, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * 显示登录界面。
     */
    private void showLogin() {
        todoGuiLauncher.launch();
    }

    /**
     * 获取当前登录用户的唯一标识符。
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }
}
