package com.typinggame.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyListener;

/**
 * 打字游戏主窗口类
 * 负责创建和管理游戏的图形用户界面
 * 使用 Swing 组件构建界面
 */
public class TypingGameFrame extends JFrame {
    
    // 窗口常量
    private static final String WINDOW_TITLE = "打字测速小游戏";
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    
    // 界面组件
    private JLabel titleLabel;           // 标题标签
    private JTextPane targetTextPane;    // 目标文本显示区（支持彩色显示）
    private JScrollPane targetScrollPane; // 目标文本滚动面板
    private JTextArea inputTextArea;      // 输入框
    private JScrollPane inputScrollPane;  // 输入框滚动面板
    
    private JLabel timeLabel;             // 计时显示标签
    private JLabel wpmLabel;              // 打字速度标签
    private JLabel accuracyLabel;         // 正确率标签
    private JLabel correctLabel;          // 正确字数标签
    private JLabel wrongLabel;            // 错误字数标签
    
    private JButton startButton;          // 开始按钮
    private JButton restartButton;        // 重新开始按钮
    private JButton resetButton;          // 重置按钮
    private JButton nextTextButton;       // 下一题按钮
    
    private JLabel statusLabel;           // 状态提示标签
    
    // 颜色定义
    private static final Color CORRECT_COLOR = new Color(0, 150, 0);   // 绿色
    private static final Color WRONG_COLOR = new Color(200, 0, 0);     // 红色
    private static final Color DEFAULT_COLOR = Color.BLACK;
    private static final Color PANEL_BG_COLOR = new Color(240, 248, 255); // 浅蓝背景
    
    /**
     * 构造函数
     * 初始化并显示窗口
     */
    public TypingGameFrame() {
        super(WINDOW_TITLE);
        initFrame();
        initComponents();
        layoutComponents();
        setVisible(true);
    }
    
    /**
     * 初始化窗口基本设置
     */
    private void initFrame() {
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中显示
        setResizable(true);
        setMinimumSize(new Dimension(600, 500));
    }
    
    /**
     * 初始化所有界面组件
     */
    private void initComponents() {
        // 标题标签
        titleLabel = new JLabel("打字测速小游戏", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        
        // 目标文本显示区（使用JTextPane支持彩色文本）
        targetTextPane = new JTextPane();
        targetTextPane.setEditable(false);
        targetTextPane.setFont(new Font("Consolas", Font.PLAIN, 20));
        targetTextPane.setMargin(new Insets(15, 15, 15, 15));
        targetTextPane.setBackground(Color.WHITE);
        targetTextPane.setCaretPosition(0);
        
        // 目标文本滚动面板
        targetScrollPane = new JScrollPane(targetTextPane);
        targetScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        targetScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        targetScrollPane.setBorder(createTitledBorder("目标文本"));
        
        // 输入框
        inputTextArea = new JTextArea();
        inputTextArea.setFont(new Font("Consolas", Font.PLAIN, 20));
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        inputTextArea.setMargin(new Insets(15, 15, 15, 15));
        inputTextArea.setEnabled(false); // 初始状态禁用
        inputTextArea.setBackground(Color.LIGHT_GRAY);
        
        // 输入框滚动面板
        inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        inputScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        inputScrollPane.setBorder(createTitledBorder("输入区域"));
        
        // 统计信息标签
        timeLabel = createStatLabel("时间: 00:00");
        wpmLabel = createStatLabel("速度: 0 WPM");
        accuracyLabel = createStatLabel("正确率: 100%");
        correctLabel = createStatLabel("正确: 0");
        wrongLabel = createStatLabel("错误: 0");
        
        // 按钮
        startButton = createButton("开始游戏", new Color(0, 128, 0));
        restartButton = createButton("重新开始", new Color(0, 100, 200));
        resetButton = createButton("重置", new Color(180, 100, 0));
        nextTextButton = createButton("下一题", new Color(128, 0, 128));
        
        // 状态标签
        statusLabel = new JLabel("欢迎使用打字测速小游戏！点击\"开始游戏\"开始。", JLabel.CENTER);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        statusLabel.setForeground(Color.BLUE);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    
    /**
     * 布局组件
     */
    private void layoutComponents() {
        // 使用 BorderLayout 作为主布局
        setLayout(new BorderLayout(10, 10));
        
        // 顶部标题
        add(titleLabel, BorderLayout.NORTH);
        
        // 中间内容区域
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        centerPanel.add(targetScrollPane);
        centerPanel.add(inputScrollPane);
        add(centerPanel, BorderLayout.CENTER);
        
        // 右侧统计面板
        JPanel statsPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        statsPanel.setBorder(createTitledBorder("统计信息"));
        statsPanel.setPreferredSize(new Dimension(180, 0));
        statsPanel.add(timeLabel);
        statsPanel.add(wpmLabel);
        statsPanel.add(accuracyLabel);
        statsPanel.add(correctLabel);
        statsPanel.add(wrongLabel);
        add(statsPanel, BorderLayout.EAST);
        
        // 底部面板（按钮 + 状态）
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.add(startButton);
        buttonPanel.add(restartButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(nextTextButton);
        
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // 设置背景色
        getContentPane().setBackground(PANEL_BG_COLOR);
        centerPanel.setBackground(PANEL_BG_COLOR);
        statsPanel.setBackground(PANEL_BG_COLOR);
        bottomPanel.setBackground(PANEL_BG_COLOR);
        buttonPanel.setBackground(PANEL_BG_COLOR);
    }
    
    /**
     * 创建带标题的边框
     * @param title 边框标题
     * @return 带标题的边框
     */
    private Border createTitledBorder(String title) {
        Border lineBorder = BorderFactory.createLineBorder(new Color(100, 150, 200), 2);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                lineBorder,
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(50, 100, 150)
        );
        return BorderFactory.createCompoundBorder(
                titledBorder,
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );
    }
    
    /**
     * 创建统计标签
     * @param text 初始文本
     * @return 统计标签
     */
    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return label;
    }
    
    /**
     * 创建按钮
     * @param text 按钮文本
     * @param bgColor 背景色
     * @return 按钮
     */
    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setOpaque(true);
        return button;
    }
    
    // ==================== 组件访问方法 ====================
    
    /**
     * 设置目标文本（黑色）
     * @param text 目标文本
     */
    public void setTargetText(String text) {
        targetTextPane.setText("");
        targetTextPane.setForeground(DEFAULT_COLOR);
        targetTextPane.setText(text);
    }
    
    /**
     * 带颜色高亮显示目标文本
     * @param targetText 目标文本
     * @param userInput 用户输入
     */
    public void setTargetTextWithHighlight(String targetText, String userInput) {
        if (targetText == null) {
            targetText = "";
        }
        if (userInput == null) {
            userInput = "";
        }
        
        // 清空现有内容
        targetTextPane.setText("");
        
        // 获取文档
        javax.swing.text.StyledDocument doc = targetTextPane.getStyledDocument();
        
        // 创建样式
        javax.swing.text.Style correctStyle = targetTextPane.addStyle("CorrectStyle", null);
        javax.swing.text.StyleConstants.setForeground(correctStyle, CORRECT_COLOR);
        javax.swing.text.StyleConstants.setBold(correctStyle, false);
        
        javax.swing.text.Style wrongStyle = targetTextPane.addStyle("WrongStyle", null);
        javax.swing.text.StyleConstants.setForeground(wrongStyle, WRONG_COLOR);
        javax.swing.text.StyleConstants.setBold(wrongStyle, false);
        
        javax.swing.text.Style defaultStyle = targetTextPane.addStyle("DefaultStyle", null);
        javax.swing.text.StyleConstants.setForeground(defaultStyle, DEFAULT_COLOR);
        javax.swing.text.StyleConstants.setBold(defaultStyle, false);
        
        try {
            int minLen = Math.min(userInput.length(), targetText.length());
            
            // 逐个字符处理
            for (int i = 0; i < targetText.length(); i++) {
                char c = targetText.charAt(i);
                if (i < minLen) {
                    if (userInput.charAt(i) == c) {
                        doc.insertString(doc.getLength(), String.valueOf(c), correctStyle);
                    } else {
                        doc.insertString(doc.getLength(), String.valueOf(c), wrongStyle);
                    }
                } else {
                    doc.insertString(doc.getLength(), String.valueOf(c), defaultStyle);
                }
            }
        } catch (Exception e) {
            // 出错时使用普通文本
            targetTextPane.setText(targetText);
        }
    }
    
    /**
     * 获取输入框内容
     * @return 输入框文本
     */
    public String getInputText() {
        return inputTextArea.getText();
    }
    
    /**
     * 清空输入框
     */
    public void clearInputText() {
        inputTextArea.setText("");
    }
    
    /**
     * 设置输入框是否可用
     * @param enabled 是否可用
     */
    public void setInputEnabled(boolean enabled) {
        inputTextArea.setEnabled(enabled);
        inputTextArea.setEditable(enabled);
        inputTextArea.setBackground(enabled ? Color.WHITE : Color.LIGHT_GRAY);
        if (enabled) {
            inputTextArea.requestFocusInWindow();
        }
    }
    
    /**
     * 更新时间显示
     * @param timeStr 格式化的时间字符串
     */
    public void setTimeDisplay(String timeStr) {
        timeLabel.setText("时间: " + timeStr);
    }
    
    /**
     * 更新打字速度显示
     * @param wpm 打字速度（WPM）
     */
    public void setWPMDisplay(int wpm) {
        wpmLabel.setText("速度: " + wpm + " WPM");
    }
    
    /**
     * 更新正确率显示
     * @param accuracy 正确率（百分比）
     */
    public void setAccuracyDisplay(int accuracy) {
        accuracyLabel.setText("正确率: " + accuracy + "%");
        // 正确率低时显示红色
        if (accuracy < 70) {
            accuracyLabel.setForeground(WRONG_COLOR);
        } else {
            accuracyLabel.setForeground(CORRECT_COLOR);
        }
    }
    
    /**
     * 更新正确字数显示
     * @param correct 正确字数
     */
    public void setCorrectDisplay(int correct) {
        correctLabel.setText("正确: " + correct);
    }
    
    /**
     * 更新错误字数显示
     * @param wrong 错误字数
     */
    public void setWrongDisplay(int wrong) {
        wrongLabel.setText("错误: " + wrong);
    }
    
    /**
     * 更新状态提示
     * @param status 状态文本
     */
    public void setStatusMessage(String status) {
        statusLabel.setText(status);
    }
    
    /**
     * 设置按钮状态
     * @param startEnabled 开始按钮是否可用
     * @param restartEnabled 重新开始按钮是否可用
     * @param resetEnabled 重置按钮是否可用
     * @param nextEnabled 下一题按钮是否可用
     */
    public void setButtonStates(boolean startEnabled, boolean restartEnabled, 
                                 boolean resetEnabled, boolean nextEnabled) {
        startButton.setEnabled(startEnabled);
        restartButton.setEnabled(restartEnabled);
        resetButton.setEnabled(resetEnabled);
        nextTextButton.setEnabled(nextEnabled);
    }
    
    // ==================== 事件监听方法 ====================
    
    /**
     * 添加输入框按键监听器
     * @param listener 按键监听器
     */
    public void addInputKeyListener(KeyListener listener) {
        inputTextArea.addKeyListener(listener);
    }
    
    /**
     * 添加开始按钮点击监听器
     * @param listener 动作监听器
     */
    public void addStartButtonListener(ActionListener listener) {
        startButton.addActionListener(listener);
    }
    
    /**
     * 添加重新开始按钮点击监听器
     * @param listener 动作监听器
     */
    public void addRestartButtonListener(ActionListener listener) {
        restartButton.addActionListener(listener);
    }
    
    /**
     * 添加重置按钮点击监听器
     * @param listener 动作监听器
     */
    public void addResetButtonListener(ActionListener listener) {
        resetButton.addActionListener(listener);
    }
    
    /**
     * 添加下一题按钮点击监听器
     * @param listener 动作监听器
     */
    public void addNextTextButtonListener(ActionListener listener) {
        nextTextButton.addActionListener(listener);
    }
}
