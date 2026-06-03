package com.itheima.bianyi.model;

/**
 * 词法记号实体类
 */
public class Token {
    private TokenType type; // 记号类型
    private String lexeme;  // 原始字符串（例如变量名叫 "a"，或者数字 "123"）
    private int line;       // 所在行号，用于报错

    public Token(TokenType type, String lexeme, int line) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
    }

    // Getters
    public TokenType getType() { return type; }
    public String getLexeme() { return lexeme; }
    public int getLine() { return line; }

    @Override
    public String toString() {
        return String.format("<%s, %s> at line %d", type.name(), lexeme, line);
    }
}