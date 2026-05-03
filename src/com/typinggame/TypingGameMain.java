package com.typinggame;

import com.typinggame.controller.GameController;
import com.typinggame.view.TypingGameFrame;

import javax.swing.*;

/**
 * 打字测速小游戏 - 主程序入口类
 * 
 * 项目说明：
 * 这是一个使用 Java Swing 开发的图形化打字测速小游戏。
 * 
 * 功能特点：
 * 1. 窗口界面：
 *    - 题目显示区（带颜色高亮）
 *    - 输入框区域
 *    - 计时显示（倒计时模式，默认60秒）
 *    - 统计显示（WPM速度、正确率、正确/错误字数）
 * 
 * 2. 题库系统：
 *    - 内置英文短句题库
 *    - 内置英文词语题库
 *    - 随机抽取题目
 * 
 * 3. 计时系统：
 *    - 倒计时模式（默认60秒）
 *    - 实时更新显示
 *    - 时间到自动结束游戏
 * 
 * 4. 统计系统：
 *    - 打字速度（WPM - Words Per Minute）
 *    - 正确率（百分比）
 *    - 正确字符数
 *    - 错误字符数
 * 
 * 5. 游戏控制：
 *    - 开始游戏
 *    - 重新开始（当前题目）
 *    - 重置游戏（回到初始状态）
 *    - 下一题（换一道新题目）
 * 
 * 项目结构（MVC设计模式）：
 * - model 包：数据模型层
 *   - WordBank.java：题库管理
 *   - GameTimer.java：计时器
 *   - TypingStats.java：打字统计
 * 
 * - view 包：视图层
 *   - TypingGameFrame.java：主窗口界面
 * 
 * - controller 包：控制层
 *   - GameController.java：游戏控制器
 * 
 * @author Typing Game
 * @version 1.0
 */
public class TypingGameMain {
    
    /**
     * 主方法 - 程序入口
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        // 设置界面外观为系统默认风格
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("无法设置系统外观，使用默认外观：" + e.getMessage());
        }
        
        // 在事件分发线程（EDT）中启动GUI
        // 这是Swing应用的标准做法，确保线程安全
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }
    
    /**
     * 创建并显示图形用户界面
     * 此方法应该在事件分发线程中调用
     */
    private static void createAndShowGUI() {
        try {
            // 1. 创建视图层（主窗口）
            TypingGameFrame gameFrame = new TypingGameFrame();
            
            // 2. 创建控制器，连接模型和视图
            GameController controller = new GameController(gameFrame);
            
            // 3. 显示欢迎信息
            showWelcomeMessage(gameFrame);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "程序启动失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * 显示欢迎对话框
     * @param parent 父组件
     */
    private static void showWelcomeMessage(JFrame parent) {
        String welcomeMsg = 
                "╔════════════════════════════════════════╗\n" +
                "║        欢迎使用打字测速小游戏           ║\n" +
                "╠════════════════════════════════════════╣\n" +
                "║  游戏规则：                              ║\n" +
                "║  1. 点击\"开始游戏\"按钮开始计时         ║\n" +
                "║  2. 在输入框中准确输入上方显示的文本     ║\n" +
                "║  3. 正确的字符会显示为绿色，错误为红色    ║\n" +
                "║  4. 时间为60秒倒计时                      ║\n" +
                "║  5. 系统会统计你的打字速度和正确率        ║\n" +
                "╠════════════════════════════════════════╣\n" +
                "║  快捷键提示：                            ║\n" +
                "║  - 输入完全正确会自动加载下一题          ║\n" +
                "║  - 点击\"下一题\"可手动切换题目           ║\n" +
                "╚════════════════════════════════════════╝";
        
        // 使用非模态对话框，不阻塞主窗口
        JOptionPane.showMessageDialog(parent,
                welcomeMsg,
                "打字测速小游戏 - 欢迎",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
