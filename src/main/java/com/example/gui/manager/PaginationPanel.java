// PaginationPanel.java
package com.example.gui.manager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页控件面板类
 * 提供完整的分页功能，包括页码导航、每页显示数量选择、跳转功能等
 */
public class PaginationPanel extends JPanel {
    // 当前页码
    private int currentPage = 1;

    // 总页数
    private int totalPages = 1;

    // 总记录数
    private long totalRecords = 0;

    // 每页显示记录数
    private int pageSize = 10;

    // 可选的每页显示记录数列表
    private List<Integer> pageSizes = List.of(10, 20, 50, 100);

    // 常量定义

    // 最大可见按钮数
    private static final int MAX_VISIBLE_BUTTONS = 7;

    // 当前页两侧显示的页数
    private static final int SHOW_PAGES_AROUND_CURRENT = 2;

    // 两端显示的页数
    private static final int SHOW_PAGES_AT_END = 3;

    // 总记录数标签
    private JLabel totalLabel;

    // 首页按钮
    private JButton firstPageButton;

    // 上一页按钮
    private JButton prevPageButton;

    // 下一页按钮
    private JButton nextPageButton;

    // 尾页按钮
    private JButton lastPageButton;

    // 每页显示数量下拉框
    private JComboBox<Integer> pageSizeComboBox;

    // 页码输入框
    private JTextField pageInputField;

    // 跳转按钮
    private JButton goPageButton;

    // 页码按钮列表
    private List<JButton> pageButtons;

    // 分页监听器
    private PaginationListener paginationListener;

    // 是否已初始化
    private boolean initialized = false;

    /**
     * 构造函数，初始化分页面板
     */
    public PaginationPanel() {
        initUI();
        initialized = true;
        updateUI();
    }

    /**
     * 初始化界面组件
     */
    private void initUI() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        totalLabel = new JLabel("共 0 条");

        // 创建首页按钮
        firstPageButton = new JButton("<<");
        firstPageButton.setToolTipText("首页");
        firstPageButton.setMargin(new Insets(1, 1, 1, 1));
        firstPageButton.setBorderPainted(false);
        firstPageButton.setContentAreaFilled(false);
        firstPageButton.setFocusPainted(false);

        // 创建上一页按钮
        prevPageButton = new JButton("<");
        prevPageButton.setToolTipText("上一页");
        prevPageButton.setMargin(new Insets(1, 1, 1, 1));
        prevPageButton.setBorderPainted(false);
        prevPageButton.setContentAreaFilled(false);
        prevPageButton.setFocusPainted(false);

        // 创建下一页按钮
        nextPageButton = new JButton(">");
        nextPageButton.setToolTipText("下一页");
        nextPageButton.setMargin(new Insets(1, 1, 1, 1));
        nextPageButton.setBorderPainted(false);
        nextPageButton.setContentAreaFilled(false);
        nextPageButton.setFocusPainted(false);

        // 创建尾页按钮
        lastPageButton = new JButton(">>");
        lastPageButton.setToolTipText("尾页");
        lastPageButton.setMargin(new Insets(1, 1, 1, 1));
        lastPageButton.setBorderPainted(false);
        lastPageButton.setContentAreaFilled(false);
        lastPageButton.setFocusPainted(false);

        // 创建每页显示数量下拉框
        pageSizeComboBox = new JComboBox<>(pageSizes.toArray(new Integer[0]));
        pageSizeComboBox.setSelectedItem(pageSize);
        pageSizeComboBox.setToolTipText("每页显示条数");

        // 创建页码输入框
        pageInputField = new JTextField(4);
        pageInputField.setHorizontalAlignment(JTextField.CENTER);

        // 创建跳转按钮
        goPageButton = new JButton("跳转");

        // 创建页码按钮（7个）
        pageButtons = new ArrayList<>();
        for (int i = 0; i < MAX_VISIBLE_BUTTONS; i++) {
            JButton button = new JButton();
            button.setMargin(new Insets(1, 1, 1, 1));
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            pageButtons.add(button);
        }

        // 添加组件到面板
        add(totalLabel);
        add(firstPageButton);
        add(prevPageButton);

        for (JButton button : pageButtons) {
            add(button);
        }

        add(nextPageButton);
        add(lastPageButton);
        add(new JLabel("每页:"));
        add(pageSizeComboBox);
        add(new JLabel("跳转到:"));
        add(pageInputField);
        add(goPageButton);

        setupEventListeners();
    }

    /**
     * 设置事件监听器
     */
    private void setupEventListeners() {
        // 首页按钮事件
        firstPageButton.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage = 1;
                updateUI();
                if (paginationListener != null) {
                    paginationListener.onPageChanged(currentPage, pageSize);
                }
            }
        });

        // 上一页按钮事件
        prevPageButton.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                updateUI();
                if (paginationListener != null) {
                    paginationListener.onPageChanged(currentPage, pageSize);
                }
            }
        });

        // 下一页按钮事件
        nextPageButton.addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                updateUI();
                if (paginationListener != null) {
                    paginationListener.onPageChanged(currentPage, pageSize);
                }
            }
        });

        // 尾页按钮事件
        lastPageButton.addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage = totalPages;
                updateUI();
                if (paginationListener != null) {
                    paginationListener.onPageChanged(currentPage, pageSize);
                }
            }
        });

        // 每页显示数量下拉框事件
        pageSizeComboBox.addActionListener(e -> {
            int oldPageSize = pageSize;
            pageSize = (Integer) pageSizeComboBox.getSelectedItem();
            // 保持在相同的数据位置
            int oldOffset = (currentPage - 1) * oldPageSize;
            currentPage = (oldOffset / pageSize) + 1;
            updateTotalPages();
            updateUI();
            if (paginationListener != null) {
                paginationListener.onPageChanged(currentPage, pageSize);
            }
        });

        // 跳转按钮事件
        goPageButton.addActionListener(e -> {
            try {
                int page = Integer.parseInt(pageInputField.getText().trim());
                if (page >= 1 && page <= totalPages) {
                    currentPage = page;
                    updateUI();
                    if (paginationListener != null) {
                        paginationListener.onPageChanged(currentPage, pageSize);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "请输入有效的页码（1-" + totalPages + "）", "提示", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "请输入有效的数字", "提示", JOptionPane.WARNING_MESSAGE);
            }
        });

        // 为页码按钮添加事件监听器
        for (int i = 0; i < pageButtons.size(); i++) {
            pageButtons.get(i).addActionListener(e -> {
                JButton button = (JButton) e.getSource();
                if (button.isEnabled() && !"...".equals(button.getText())) {
                    try {
                        int page = Integer.parseInt(button.getText());
                        if (page != currentPage && page >= 1 && page <= totalPages) {
                            currentPage = page;
                            updateUI();
                            if (paginationListener != null) {
                                paginationListener.onPageChanged(currentPage, pageSize);
                            }
                        }
                    } catch (NumberFormatException ignored) {
                        // 忽略无效的页码
                    }
                }
            });
        }
    }

    /**
     * 设置分页监听器
     *
     * @param listener 分页监听器
     */
    public void setPaginationListener(PaginationListener listener) {
        this.paginationListener = listener;
    }

    /**
     * 更新分页信息
     *
     * @param totalRecords 总记录数
     * @param currentPage 当前页码
     * @param pageSize 每页显示记录数
     */
    public void updatePagination(long totalRecords, int currentPage, int pageSize) {
        this.totalRecords = totalRecords;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        updateTotalPages();
        updateUI();
    }

    /**
     * 更新总页数
     */
    private void updateTotalPages() {
        totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        if (totalPages <= 0) {
            totalPages = 1;
        }
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }
        if (currentPage <= 0) {
            currentPage = 1;
        }
    }

    /**
     * 更新界面显示
     */
    @Override
    public void updateUI() {
        if (!initialized) {
            super.updateUI();
            return;
        }

        try {
            // 更新总记录数显示
            totalLabel.setText("共 " + totalRecords + " 条");

            // 更新按钮状态
            firstPageButton.setEnabled(currentPage > 1);
            prevPageButton.setEnabled(currentPage > 1);
            nextPageButton.setEnabled(currentPage < totalPages);
            lastPageButton.setEnabled(currentPage < totalPages);

            // 更新页码按钮
            updatePageButtons();

            // 更新页码输入框
            pageInputField.setText(String.valueOf(currentPage));
        } catch (Exception e) {
            // 静默处理异常
        }

        super.updateUI();
    }

    /**
     * 更新页码按钮显示
     */
    private void updatePageButtons() {
        if (!initialized || pageButtons == null || pageButtons.isEmpty()) {
            return;
        }

        // 重置所有按钮状态
        for (JButton button : pageButtons) {
            button.setVisible(true);
            button.setEnabled(false);
            button.setText("");
            button.setBackground(null);
            button.setForeground(null);
        }

        // 处理总页数为0或1的特殊情况
        if (totalPages <= 1) {
            for (JButton button : pageButtons) {
                button.setVisible(false);
            }
            return;
        }

        // 根据总页数和当前页显示不同的布局
        List<Integer> displayPages = new ArrayList<>();

        if (totalPages <= MAX_VISIBLE_BUTTONS) {
            // 总页数较少，直接显示所有页码
            for (int i = 1; i <= totalPages; i++) {
                displayPages.add(i);
            }

            // 显示页码
            for (int i = 0; i < MAX_VISIBLE_BUTTONS; i++) {
                if (i < displayPages.size()) {
                    JButton button = pageButtons.get(i);
                    int pageNum = displayPages.get(i);
                    button.setText(String.valueOf(pageNum));
                    button.setEnabled(true);

                    if (pageNum == currentPage) {
                        button.setBackground(null);
                        button.setForeground(null);
                    } else {
                        button.setForeground(Color.gray);
                    }
                } else {
                    JButton button = pageButtons.get(i);
                    button.setText("");
                    button.setVisible(false);
                }
            }
        } else {
            // 总页数较多，需要显示省略号
            if (currentPage <= SHOW_PAGES_AT_END + SHOW_PAGES_AROUND_CURRENT) {
                // 当前页在前段：1 2 3 4 5 ... 812

                // 显示前5页
                for (int i = 1; i <= SHOW_PAGES_AT_END + SHOW_PAGES_AROUND_CURRENT; i++) {
                    displayPages.add(i);
                }
                displayPages.add(-1); // 省略号
                displayPages.add(totalPages);

            } else if (currentPage >= totalPages - (SHOW_PAGES_AT_END + SHOW_PAGES_AROUND_CURRENT - 1)) {
                // 当前页在末段：1 ... 808 809 810 811 812

                // 显示第一页
                displayPages.add(1);
                displayPages.add(-1); // 省略号

                // 显示最后5页
                for (int i = totalPages - 4; i <= totalPages; i++) {
                    displayPages.add(i);
                }

            } else {
                // 当前页在中间：1 ... 3 4 5 6 7 ... 812

                // 显示第一页
                displayPages.add(1);
                displayPages.add(-1); // 前省略号

                // 当前页周围
                for (int i = currentPage - 1; i <= currentPage + 1; i++) {
                    displayPages.add(i);
                }
                displayPages.add(-1); // 后省略号
                displayPages.add(totalPages);
            }

            // 更新按钮显示
            for (int i = 0; i < MAX_VISIBLE_BUTTONS && i < displayPages.size(); i++) {
                int pageNum = displayPages.get(i);

                JButton button = pageButtons.get(i);
                if (pageNum == -1) {
                    button.setText("...");
                    button.setEnabled(false);
                } else {
                    button.setText(String.valueOf(pageNum));
                    button.setEnabled(pageNum != currentPage);

                    if (pageNum == currentPage) {
                        button.setBackground(new Color(80, 80, 80));
                        button.setForeground(Color.BLACK);
                    } else {
                        button.setBackground(null);
                        button.setForeground(null);
                    }
                }
            }

            // 隐藏剩余的按钮
            for (int i = displayPages.size(); i < MAX_VISIBLE_BUTTONS; i++) {
                pageButtons.get(i).setVisible(false);
            }
        }
    }

    /**
     * 获取当前页码
     *
     * @return 当前页码
     */
    public int getCurrentPage() {
        return currentPage;
    }

    /**
     * 获取总页数
     *
     * @return 总页数
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * 获取总记录数
     *
     * @return 总记录数
     */
    public long getTotalRecords() {
        return totalRecords;
    }

    /**
     * 获取每页显示记录数
     *
     * @return 每页显示记录数
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * 分页监听器接口
     */
    public interface PaginationListener {
        /**
         * 当页面改变时调用
         *
         * @param page 页码
         * @param pageSize 每页显示记录数
         */
        void onPageChanged(int page, int pageSize);
    }
}
