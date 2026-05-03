package com.typinggame.model;

/**
 * 游戏计时器类
 * 负责管理打字游戏的计时功能
 * 支持开始计时、暂停、重置、倒计时模式
 */
public class GameTimer {
    
    // 计时模式枚举
    public enum TimerMode {
        STOPWATCH,    // 秒表模式（从0开始累计）
        COUNTDOWN     // 倒计时模式（从设定时间开始递减）
    }
    
    // 计时模式
    private TimerMode mode;
    
    // 倒计时总时长（秒），仅在COUNTDOWN模式下有效
    private int countdownTotalSeconds;
    
    // 已用时间（秒）
    private int elapsedSeconds;
    
    // 开始时间戳（毫秒），用于精确计算已用时间
    private long startTimeMillis;
    
    // 暂停时记录的已用时间（毫秒）
    private long pausedElapsedMillis;
    
    // 计时器是否正在运行
    private boolean isRunning;
    
    // 计时器线程
    private Thread timerThread;
    
    // 计时器监听器接口，用于回调通知计时变化
    public interface TimerListener {
        /**
         * 当计时发生变化时调用
         * @param currentSeconds 当前秒数
         * @param totalSeconds 总秒数（倒计时模式下为总时长，秒表模式下为已用时间）
         */
        void onTimeChanged(int currentSeconds, int totalSeconds);
        
        /**
         * 当计时器结束时调用（仅倒计时模式）
         */
        void onTimerFinished();
    }
    
    // 计时器监听器
    private TimerListener listener;
    
    /**
     * 默认构造函数
     * 默认使用秒表模式
     */
    public GameTimer() {
        this.mode = TimerMode.STOPWATCH;
        this.countdownTotalSeconds = 60; // 默认倒计时60秒
        this.elapsedSeconds = 0;
        this.startTimeMillis = 0;
        this.pausedElapsedMillis = 0;
        this.isRunning = false;
        this.listener = null;
    }
    
    /**
     * 设置计时模式
     * @param mode 计时模式（STOPWATCH 或 COUNTDOWN）
     */
    public void setMode(TimerMode mode) {
        this.mode = mode;
    }
    
    /**
     * 获取当前计时模式
     * @return 计时模式
     */
    public TimerMode getMode() {
        return mode;
    }
    
    /**
     * 设置倒计时总时长（仅倒计时模式有效）
     * @param seconds 总秒数
     */
    public void setCountdownTotalSeconds(int seconds) {
        if (seconds > 0) {
            this.countdownTotalSeconds = seconds;
        }
    }
    
    /**
     * 获取倒计时总时长
     * @return 总秒数
     */
    public int getCountdownTotalSeconds() {
        return countdownTotalSeconds;
    }
    
    /**
     * 设置计时器监听器
     * @param listener 监听器实例
     */
    public void setTimerListener(TimerListener listener) {
        this.listener = listener;
    }
    
    /**
     * 开始计时
     */
    public void start() {
        if (isRunning) {
            return;
        }
        
        isRunning = true;
        
        // 记录开始时间戳
        if (startTimeMillis == 0) {
            startTimeMillis = System.currentTimeMillis();
        } else {
            // 从暂停中恢复：调整开始时间
            startTimeMillis = System.currentTimeMillis() - pausedElapsedMillis;
        }
        
        // 立即通知一次初始时间（如果是倒计时模式）
        if (mode == TimerMode.COUNTDOWN && elapsedSeconds == 0) {
            notifyTimeChanged(countdownTotalSeconds, countdownTotalSeconds);
        }
        
        // 创建并启动计时线程
        timerThread = new Thread(() -> {
            while (isRunning) {
                try {
                    // 等待1秒
                    Thread.sleep(1000);
                    
                    // 如果还是运行状态
                    if (isRunning) {
                        // 更新已用秒数（使用精确时间计算）
                        long currentMillis = System.currentTimeMillis();
                        elapsedSeconds = (int) ((currentMillis - startTimeMillis) / 1000);
                        
                        if (mode == TimerMode.STOPWATCH) {
                            // 秒表模式：时间增加
                            notifyTimeChanged(elapsedSeconds, elapsedSeconds);
                        } else {
                            // 倒计时模式：时间减少
                            int remaining = countdownTotalSeconds - elapsedSeconds;
                            
                            if (remaining <= 0) {
                                // 倒计时结束
                                isRunning = false;
                                remaining = 0;
                                notifyTimeChanged(0, countdownTotalSeconds);
                                notifyTimerFinished();
                            } else {
                                notifyTimeChanged(remaining, countdownTotalSeconds);
                            }
                        }
                    }
                } catch (InterruptedException e) {
                    // 线程被中断，退出循环
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        
        timerThread.setDaemon(true); // 设置为守护线程
        timerThread.start();
    }
    
    /**
     * 暂停计时
     */
    public void pause() {
        isRunning = false;
        
        // 记录暂停时已用的时间
        if (startTimeMillis > 0) {
            pausedElapsedMillis = System.currentTimeMillis() - startTimeMillis;
        }
        
        if (timerThread != null) {
            timerThread.interrupt();
        }
    }
    
    /**
     * 重置计时
     * 停止计时器并将时间归零
     */
    public void reset() {
        pause();
        elapsedSeconds = 0;
        startTimeMillis = 0;
        pausedElapsedMillis = 0;
        
        // 通知监听器重置
        if (listener != null) {
            if (mode == TimerMode.STOPWATCH) {
                listener.onTimeChanged(0, 0);
            } else {
                listener.onTimeChanged(countdownTotalSeconds, countdownTotalSeconds);
            }
        }
    }
    
    /**
     * 获取当前已用时间（毫秒）
     * 用于精确计算打字速度
     * @return 已用毫秒数
     */
    public long getElapsedMillis() {
        if (startTimeMillis == 0) {
            return 0;
        }
        if (isRunning) {
            return System.currentTimeMillis() - startTimeMillis;
        } else {
            return pausedElapsedMillis;
        }
    }
    
    /**
     * 获取当前已用时间（秒）
     * @return 已用秒数
     */
    public int getElapsedSeconds() {
        return elapsedSeconds;
    }
    
    /**
     * 获取当前剩余时间（仅倒计时模式）
     * @return 剩余秒数，如果是秒表模式则返回已用秒数
     */
    public int getRemainingSeconds() {
        if (mode == TimerMode.COUNTDOWN) {
            int remaining = countdownTotalSeconds - elapsedSeconds;
            return Math.max(remaining, 0);
        }
        return elapsedSeconds;
    }
    
    /**
     * 检查计时器是否正在运行
     * @return true表示正在运行，false表示已停止或暂停
     */
    public boolean isRunning() {
        return isRunning;
    }
    
    /**
     * 格式化时间显示
     * @param seconds 秒数
     * @return 格式化的时间字符串（格式：MM:SS）
     */
    public static String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
    
    /**
     * 通知监听器时间变化
     * @param current 当前秒数
     * @param total 总秒数
     */
    private void notifyTimeChanged(int current, int total) {
        if (listener != null) {
            listener.onTimeChanged(current, total);
        }
    }
    
    /**
     * 通知监听器计时结束
     */
    private void notifyTimerFinished() {
        if (listener != null) {
            listener.onTimerFinished();
        }
    }
}
