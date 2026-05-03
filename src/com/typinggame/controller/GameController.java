package com.typinggame.controller;

import com.typinggame.model.GameTimer;
import com.typinggame.model.TypingStats;
import com.typinggame.model.WordBank;
import com.typinggame.view.TypingGameFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * 游戏控制器类
 * 负责协调模型层和视图层，处理游戏逻辑
 * 实现 MVC 设计模式中的 Controller 角色
 */
public class GameController {
    
    // 游戏状态枚举
    public enum GameState {
        IDLE,       // 空闲状态（未开始）
        PLAYING,    // 游戏进行中
        PAUSED,     // 暂停状态
        FINISHED    // 游戏结束
    }
    
    // 模型层组件
    private WordBank wordBank;
    private GameTimer gameTimer;
    private TypingStats typingStats;
    
    // 视图层组件
    private TypingGameFrame gameFrame;
    
    // 游戏状态
    private GameState currentState;
    
    // 当前目标文本
    private String currentTargetText;
    
    // 倒计时时长（秒）
    private static final int COUNTDOWN_SECONDS = 60;
    
    /**
     * 构造函数
     * 初始化游戏控制器
     * @param frame 游戏窗口视图
     */
    public GameController(TypingGameFrame frame) {
        this.gameFrame = frame;
        this.wordBank = new WordBank();
        this.gameTimer = new GameTimer();
        this.typingStats = new TypingStats();
        this.currentState = GameState.IDLE;
        this.currentTargetText = "";
        
        // 初始化配置
        initConfiguration();
        
        // 注册事件监听器
        registerListeners();
        
        // 更新初始状态
        updateUIState();
        
        // 加载初始题目
        loadNewText();
    }
    
    /**
     * 初始化计时器配置
     */
    private void initConfiguration() {
        // 设置为倒计时模式
        gameTimer.setMode(GameTimer.TimerMode.COUNTDOWN);
        gameTimer.setCountdownTotalSeconds(COUNTDOWN_SECONDS);
        
        // 注册计时器监听器
        gameTimer.setTimerListener(new GameTimer.TimerListener() {
            @Override
            public void onTimeChanged(int currentSeconds, int totalSeconds) {
                // 在EDT线程中更新UI
                SwingUtilities.invokeLater(() -> {
                    gameFrame.setTimeDisplay(GameTimer.formatTime(currentSeconds));
                    updateStats();
                });
            }
            
            @Override
            public void onTimerFinished() {
                // 倒计时结束
                SwingUtilities.invokeLater(() -> {
                    endGame();
                    JOptionPane.showMessageDialog(gameFrame,
                            "时间到！\n\n" + typingStats.getStatsReport(),
                            "游戏结束",
                            JOptionPane.INFORMATION_MESSAGE);
                });
            }
        });
    }
    
    /**
     * 注册所有事件监听器
     */
    private void registerListeners() {
        // 输入框按键监听器 - 使用 keyReleased 确保获取最新输入
        gameFrame.addInputKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                // 不需要处理，使用 keyReleased
            }
            
            @Override
            public void keyPressed(KeyEvent e) {
                // 不需要处理
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                handleKeyReleased(e);
            }
        });
        
        // 按钮监听器
        gameFrame.addStartButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
        
        gameFrame.addRestartButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
        
        gameFrame.addResetButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetGame();
            }
        });
        
        gameFrame.addNextTextButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadNewText();
            }
        });
    }
    
    /**
     * 处理按键释放事件（确保获取到最新的输入内容）
     * @param e 按键事件
     */
    private void handleKeyReleased(KeyEvent e) {
        if (currentState != GameState.PLAYING) {
            return;
        }
        
        String userInput = gameFrame.getInputText();
        
        // 更新高亮显示
        gameFrame.setTargetTextWithHighlight(currentTargetText, userInput);
        
        // 更新统计
        updateStats();
        
        // 检查是否完成输入
        checkCompletion(userInput);
    }
    
    /**
     * 开始游戏
     */
    public void startGame() {
        if (currentState == GameState.PLAYING) {
            return;
        }
        
        // 如果是第一次开始或重置后，需要先加载题目
        if (currentTargetText == null || currentTargetText.isEmpty()) {
            loadNewText();
        }
        
        // 切换状态
        currentState = GameState.PLAYING;
        
        // 立即更新时间显示为初始值
        gameFrame.setTimeDisplay(GameTimer.formatTime(COUNTDOWN_SECONDS));
        
        // 启用输入框
        gameFrame.setInputEnabled(true);
        
        // 开始计时
        gameTimer.start();
        
        // 更新UI状态
        updateUIState();
        
        // 更新状态提示
        gameFrame.setStatusMessage("游戏进行中... 时间: " + COUNTDOWN_SECONDS + "秒");
    }
    
    /**
     * 结束游戏
     */
    private void endGame() {
        if (currentState != GameState.PLAYING) {
            return;
        }
        
        // 停止计时
        gameTimer.pause();
        
        // 禁用输入框
        gameFrame.setInputEnabled(false);
        
        // 更新状态
        currentState = GameState.FINISHED;
        
        // 最后更新一次统计
        updateStats();
        
        // 更新UI状态
        updateUIState();
        
        // 更新状态提示
        gameFrame.setStatusMessage("游戏结束！点击\"重新开始\"或\"下一题\"继续。");
    }
    
    /**
     * 重新开始游戏
     * 使用当前题目重新开始
     */
    public void restartGame() {
        // 停止当前计时
        gameTimer.pause();
        
        // 重置计时器
        gameTimer.reset();
        
        // 重置统计
        typingStats.reset();
        
        // 清空输入框
        gameFrame.clearInputText();
        
        // 重置文本高亮
        gameFrame.setTargetText(currentTargetText);
        
        // 重置统计显示
        resetStatsDisplay();
        
        // 开始新游戏
        startGame();
    }
    
    /**
     * 重置游戏
     * 完全重置到初始状态
     */
    public void resetGame() {
        // 停止计时
        gameTimer.pause();
        gameTimer.reset();
        
        // 重置统计
        typingStats.reset();
        
        // 清空输入
        gameFrame.clearInputText();
        gameFrame.setInputEnabled(false);
        
        // 加载新题目
        loadNewText();
        
        // 重置状态
        currentState = GameState.IDLE;
        
        // 重置统计显示
        resetStatsDisplay();
        
        // 更新UI状态
        updateUIState();
        
        // 状态提示
        gameFrame.setStatusMessage("游戏已重置。点击\"开始游戏\"开始。");
    }
    
    /**
     * 加载新题目
     */
    public void loadNewText() {
        // 从题库随机获取题目
        currentTargetText = wordBank.getRandomText();
        
        // 更新显示
        gameFrame.setTargetText(currentTargetText);
        
        // 清空输入框
        gameFrame.clearInputText();
        
        // 如果游戏正在进行，重置当前输入但不停止计时
        if (currentState == GameState.PLAYING) {
            // 保持游戏进行状态，只是换题
            gameFrame.setStatusMessage("新题目已加载，继续打字...");
        } else {
            gameFrame.setStatusMessage("新题目已加载。点击\"开始游戏\"开始。");
        }
    }
    
    /**
     * 检查是否完成输入
     * @param userInput 用户输入
     */
    private void checkCompletion(String userInput) {
        if (userInput == null || currentTargetText == null) {
            return;
        }
        
        // 如果用户输入长度等于目标文本长度，检查是否完成
        if (userInput.length() >= currentTargetText.length()) {
            // 完全匹配才认为完成
            if (userInput.equals(currentTargetText)) {
                gameFrame.setStatusMessage("太棒了！完全正确！继续下一题...");
                
                // 短暂延迟后自动加载新题目
                Timer timer = new Timer(500, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        loadNewText();
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        }
    }
    
    /**
     * 更新统计数据并刷新显示
     */
    private void updateStats() {
        if (currentState != GameState.PLAYING) {
            return;
        }
        
        String userInput = gameFrame.getInputText();
        long elapsedMillis = gameTimer.getElapsedMillis();
        
        // 使用毫秒精度更新统计模型
        typingStats.updateStatsWithMillis(userInput, currentTargetText, elapsedMillis);
        
        // 更新界面显示
        gameFrame.setWPMDisplay(typingStats.getWPMInt());
        gameFrame.setAccuracyDisplay(typingStats.getAccuracyInt());
        gameFrame.setCorrectDisplay(typingStats.getCorrectChars());
        gameFrame.setWrongDisplay(typingStats.getWrongChars());
    }
    
    /**
     * 重置统计显示
     */
    private void resetStatsDisplay() {
        gameFrame.setTimeDisplay(GameTimer.formatTime(COUNTDOWN_SECONDS));
        gameFrame.setWPMDisplay(0);
        gameFrame.setAccuracyDisplay(100);
        gameFrame.setCorrectDisplay(0);
        gameFrame.setWrongDisplay(0);
    }
    
    /**
     * 根据游戏状态更新UI
     */
    private void updateUIState() {
        switch (currentState) {
            case IDLE:
                // 空闲状态：可以开始，可以换题
                gameFrame.setButtonStates(true, false, false, true);
                gameFrame.setInputEnabled(false);
                break;
                
            case PLAYING:
                // 游戏中：开始按钮禁用，其他可用
                gameFrame.setButtonStates(false, true, true, true);
                gameFrame.setInputEnabled(true);
                break;
                
            case PAUSED:
                // 暂停状态
                gameFrame.setButtonStates(true, true, true, true);
                gameFrame.setInputEnabled(false);
                break;
                
            case FINISHED:
                // 结束状态：可以重新开始或点击开始继续
                gameFrame.setButtonStates(true, true, true, true);
                gameFrame.setInputEnabled(false);
                break;
        }
    }
    
    /**
     * 获取当前游戏状态
     * @return 游戏状态
     */
    public GameState getCurrentState() {
        return currentState;
    }
    
    /**
     * 获取当前目标文本
     * @return 目标文本
     */
    public String getCurrentTargetText() {
        return currentTargetText;
    }
}
