package com.typinggame.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 题库管理类
 * 负责管理打字游戏的题目库，包括英文短句和词语
 * 支持随机获取题目
 */
public class WordBank {
    
    // 英文短句题库
    private final List<String> sentences;
    
    // 英文词语题库
    private final List<String> words;
    
    // 随机数生成器
    private final Random random;
    
    /**
     * 构造函数
     * 初始化题库数据
     */
    public WordBank() {
        this.sentences = new ArrayList<>();
        this.words = new ArrayList<>();
        this.random = new Random();
        
        // 初始化题库
        initSentences();
        initWords();
    }
    
    /**
     * 初始化英文短句题库
     */
    private void initSentences() {
        sentences.add("The quick brown fox jumps over the lazy dog.");
        sentences.add("Practice makes perfect in everything you do.");
        sentences.add("Technology makes our lives easier and better.");
        sentences.add("Learning to type fast is a valuable skill today.");
        sentences.add("Java is a popular programming language worldwide.");
        sentences.add("Swing provides a rich set of GUI components.");
        sentences.add("Time management is crucial for productivity.");
        sentences.add("Every day is a chance to learn something new.");
        sentences.add("Consistency is the key to mastering any skill.");
        sentences.add("The future belongs to those who believe in their dreams.");
        sentences.add("Success is not final, failure is not fatal.");
        sentences.add("It is the courage to continue that counts.");
        sentences.add("Life is what happens when you are busy making other plans.");
        sentences.add("The only way to do great work is to love what you do.");
        sentences.add("Innovation distinguishes between a leader and a follower.");
        sentences.add("Stay hungry stay foolish is great advice.");
        sentences.add("Code is like humor when you have to explain it it is bad.");
        sentences.add("Programs must be written for people to read.");
        sentences.add("First solve the problem then write the code.");
        sentences.add("Experience is the name everyone gives to their mistakes.");
    }
    
    /**
     * 初始化英文词语题库
     */
    private void initWords() {
        words.add("program");
        words.add("computer");
        words.add("software");
        words.add("hardware");
        words.add("network");
        words.add("database");
        words.add("algorithm");
        words.add("function");
        words.add("variable");
        words.add("constant");
        words.add("interface");
        words.add("implement");
        words.add("inheritance");
        words.add("polymorphism");
        words.add("encapsulation");
        words.add("abstraction");
        words.add("exception");
        words.add("collection");
        words.add("framework");
        words.add("library");
        words.add("debug");
        words.add("compile");
        words.add("execute");
        words.add("deploy");
        words.add("optimize");
        words.add("refactor");
        words.add("maintain");
        words.add("document");
        words.add("version");
        words.add("repository");
        words.add("branch");
        words.add("merge");
        words.add("commit");
        words.add("push");
        words.add("pull");
        words.add("clone");
        words.add("fork");
        words.add("issue");
        words.add("feature");
        words.add("bug");
        words.add("fix");
        words.add("test");
        words.add("deploy");
        words.add("server");
        words.add("client");
        words.add("protocol");
        words.add("request");
        words.add("response");
    }
    
    /**
     * 随机获取一个英文短句
     * @return 随机的英文短句
     */
    public String getRandomSentence() {
        if (sentences.isEmpty()) {
            return "";
        }
        int index = random.nextInt(sentences.size());
        return sentences.get(index);
    }
    
    /**
     * 随机获取一个英文词语
     * @return 随机的英文词语
     */
    public String getRandomWord() {
        if (words.isEmpty()) {
            return "";
        }
        int index = random.nextInt(words.size());
        return words.get(index);
    }
    
    /**
     * 随机获取一组词语（多个词语组成的短语）
     * @param wordCount 词语数量
     * @return 由空格连接的词语短语
     */
    public String getRandomPhrase(int wordCount) {
        if (words.isEmpty() || wordCount <= 0) {
            return "";
        }
        
        StringBuilder phrase = new StringBuilder();
        for (int i = 0; i < wordCount; i++) {
            if (i > 0) {
                phrase.append(" ");
            }
            phrase.append(getRandomWord());
        }
        return phrase.toString();
    }
    
    /**
     * 随机获取题目（随机选择短句或词语短语）
     * @return 随机题目
     */
    public String getRandomText() {
        // 50% 概率返回短句，50% 概率返回词语短语（2-5个词语）
        if (random.nextBoolean()) {
            return getRandomSentence();
        } else {
            int wordCount = 2 + random.nextInt(4); // 2-5个词语
            return getRandomPhrase(wordCount);
        }
    }
    
    /**
     * 添加自定义句子到题库
     * @param sentence 要添加的句子
     */
    public void addSentence(String sentence) {
        if (sentence != null && !sentence.trim().isEmpty()) {
            sentences.add(sentence.trim());
        }
    }
    
    /**
     * 添加自定义词语到题库
     * @param word 要添加的词语
     */
    public void addWord(String word) {
        if (word != null && !word.trim().isEmpty() && !word.contains(" ")) {
            words.add(word.trim().toLowerCase());
        }
    }
    
    /**
     * 获取短句题库大小
     * @return 短句数量
     */
    public int getSentenceCount() {
        return sentences.size();
    }
    
    /**
     * 获取词语题库大小
     * @return 词语数量
     */
    public int getWordCount() {
        return words.size();
    }
}
