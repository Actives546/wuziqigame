package com.typinggame.model;

/**
 * 打字统计类
 * 负责统计打字游戏中的各项数据：
 * - 正确字数
 * - 错误字数
 * - 打字速度 (WPM - Words Per Minute)
 * - 正确率
 */
public class TypingStats {
    
    // 正确输入的字符数
    private int correctChars;
    
    // 错误输入的字符数
    private int wrongChars;
    
    // 正确输入的单词数（用于计算WPM）
    private int correctWords;
    
    // 总输入字符数
    private int totalChars;
    
    // 已用时间（秒）
    private int elapsedSeconds;
    
    // 已用时间（毫秒）- 用于更精确的WPM计算
    private long elapsedMillis;
    
    /**
     * 构造函数
     * 初始化所有统计数据为0
     */
    public TypingStats() {
        reset();
    }
    
    /**
     * 重置所有统计数据
     */
    public void reset() {
        this.correctChars = 0;
        this.wrongChars = 0;
        this.correctWords = 0;
        this.totalChars = 0;
        this.elapsedSeconds = 0;
        this.elapsedMillis = 0;
    }
    
    /**
     * 更新统计数据（使用毫秒，更精确）
     * @param userInput 用户输入的文本
     * @param targetText 目标文本
     * @param elapsedMillis 已用时间（毫秒）
     */
    public void updateStatsWithMillis(String userInput, String targetText, long elapsedMillis) {
        if (userInput == null || targetText == null) {
            return;
        }
        
        this.elapsedMillis = elapsedMillis;
        this.elapsedSeconds = (int) (elapsedMillis / 1000);
        this.totalChars = userInput.length();
        
        // 重置正确和错误计数
        this.correctChars = 0;
        this.wrongChars = 0;
        this.correctWords = 0;
        
        char[] userChars = userInput.toCharArray();
        char[] targetChars = targetText.toCharArray();
        
        // 比较每个字符
        int minLength = Math.min(userChars.length, targetChars.length);
        
        for (int i = 0; i < minLength; i++) {
            if (userChars[i] == targetChars[i]) {
                correctChars++;
            } else {
                wrongChars++;
            }
        }
        
        // 如果用户输入超过目标长度，多出的部分算错误
        if (userChars.length > targetChars.length) {
            wrongChars += (userChars.length - targetChars.length);
        }
        
        // 计算正确单词数
        // 按照标准WPM计算方式：1个单词 = 5个字符（包括空格）
        this.correctWords = correctChars / 5;
    }
    
    /**
     * 更新统计数据
     * @param userInput 用户输入的文本
     * @param targetText 目标文本
     * @param elapsedSeconds 已用时间（秒）
     */
    public void updateStats(String userInput, String targetText, int elapsedSeconds) {
        updateStatsWithMillis(userInput, targetText, (long) elapsedSeconds * 1000);
    }
    
    /**
     * 获取打字速度 (WPM - Words Per Minute)
     * 标准计算方式：(正确字符数 / 5) / 分钟数
     * 使用毫秒级精度计算
     * @return 打字速度（WPM），如果时间为0则返回0
     */
    public double getWPM() {
        // 优先使用毫秒计算，更精确
        if (elapsedMillis > 0) {
            double minutes = elapsedMillis / 60000.0; // 60 * 1000
            return (correctChars / 5.0) / minutes;
        }
        
        // 降级使用秒计算
        if (elapsedSeconds <= 0) {
            return 0.0;
        }
        double minutes = elapsedSeconds / 60.0;
        return (correctChars / 5.0) / minutes;
    }
    
    /**
     * 获取打字速度（取整）
     * @return 打字速度（整数WPM）
     */
    public int getWPMInt() {
        return (int) Math.round(getWPM());
    }
    
    /**
     * 获取正确率
     * @return 正确率（0-100之间的百分比）
     */
    public double getAccuracy() {
        if (totalChars <= 0) {
            return 100.0;
        }
        return (correctChars * 100.0) / totalChars;
    }
    
    /**
     * 获取正确率（取整）
     * @return 正确率（整数百分比）
     */
    public int getAccuracyInt() {
        return (int) Math.round(getAccuracy());
    }
    
    /**
     * 获取正确字符数
     * @return 正确字符数
     */
    public int getCorrectChars() {
        return correctChars;
    }
    
    /**
     * 获取错误字符数
     * @return 错误字符数
     */
    public int getWrongChars() {
        return wrongChars;
    }
    
    /**
     * 获取总输入字符数
     * @return 总输入字符数
     */
    public int getTotalChars() {
        return totalChars;
    }
    
    /**
     * 获取正确单词数
     * @return 正确单词数
     */
    public int getCorrectWords() {
        return correctWords;
    }
    
    /**
     * 获取已用时间
     * @return 已用时间（秒）
     */
    public int getElapsedSeconds() {
        return elapsedSeconds;
    }
    
    /**
     * 设置已用时间
     * @param seconds 已用时间（秒）
     */
    public void setElapsedSeconds(int seconds) {
        this.elapsedSeconds = seconds;
    }
    
    /**
     * 生成统计报告
     * @return 格式化的统计报告字符串
     */
    public String getStatsReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== 打字统计报告 ===\n");
        report.append(String.format("打字速度: %d WPM\n", getWPMInt()));
        report.append(String.format("正确率: %d%%\n", getAccuracyInt()));
        report.append(String.format("正确字符: %d\n", correctChars));
        report.append(String.format("错误字符: %d\n", wrongChars));
        report.append(String.format("总字符数: %d\n", totalChars));
        report.append(String.format("用时: %s\n", GameTimer.formatTime(elapsedSeconds)));
        return report.toString();
    }
    
    /**
     * 获取实时统计信息（用于界面显示）
     * @return 格式化的实时统计字符串
     */
    public String getRealTimeStats() {
        return String.format("速度: %d WPM | 正确率: %d%% | 正确: %d | 错误: %d",
                getWPMInt(), getAccuracyInt(), correctChars, wrongChars);
    }
}
