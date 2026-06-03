package com.itheima.bianyi.lexer;

import com.itheima.bianyi.model.Token;
import com.itheima.bianyi.model.TokenType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 词法分析器
 */
public class Lexer {
    private final String input;
    private int pos;        // 当前扫描位置
    private int line;       // 当前行号
    private final int length;

    // 存储语言的关键字
    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();

    static {
        // 初始化关键字映射表
        KEYWORDS.put("PROGRAM", TokenType.PROGRAM);
        KEYWORDS.put("VAR", TokenType.VAR);
        KEYWORDS.put("BEGIN", TokenType.BEGIN);
        KEYWORDS.put("END", TokenType.END);
        KEYWORDS.put("IF", TokenType.IF);
        KEYWORDS.put("THEN", TokenType.THEN);
        KEYWORDS.put("ELSE", TokenType.ELSE);
        KEYWORDS.put("WHILE", TokenType.WHILE);
        KEYWORDS.put("DO", TokenType.DO);
        KEYWORDS.put("READ", TokenType.READ);
        KEYWORDS.put("WRITE", TokenType.WRITE);
        KEYWORDS.put("INTEGER", TokenType.INTEGER);
        KEYWORDS.put("BOOLEAN", TokenType.BOOLEAN);
        KEYWORDS.put("AND", TokenType.AND);
        KEYWORDS.put("OR", TokenType.OR);
        KEYWORDS.put("NOT", TokenType.NOT);
    }

    public Lexer(String input) {
        this.input = input;
        this.pos = 0;
        this.line = 1;
        this.length = input.length();
    }

    /**
     * 执行完整的词法分析，返回 Token 列表
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        while (pos < length) {
            Token token = nextToken();
            if (token != null) {
                tokens.add(token);
                if (token.getType() == TokenType.EOF) {
                    break;
                }
            }
        }
        return tokens;
    }

    /**
     * 获取下一个 Token
     */
    private Token nextToken() {
        skipWhitespaceAndComments();

        if (pos >= length) {
            return new Token(TokenType.EOF, "EOF", line);
        }

        char currentChar = input.charAt(pos);

        // 1. 处理标识符和关键字 (字母开头，后跟字母或数字)
        if (Character.isLetter(currentChar)) {
            return scanIdentifierOrKeyword();
        }

        // 2. 处理无符号整数
        if (Character.isDigit(currentChar)) {
            return scanNumber();
        }

        // 3. 处理运算符和界符
        return scanOperatorOrDelimiter();
    }

    /**
     * 跳过空白字符和换行符
     */
    private void skipWhitespaceAndComments() {
        while (pos < length) {
            char c = input.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\r') {
                pos++;
            } else if (c == '\n') {
                pos++;
                line++;
            } else {
                break; // 不是空白字符，退出循环
            }
        }
    }

    /**
     * 扫描标识符或关键字
     */
    private Token scanIdentifierOrKeyword() {
        StringBuilder sb = new StringBuilder();
        while (pos < length && (Character.isLetterOrDigit(input.charAt(pos)))) {
            sb.append(input.charAt(pos));
            pos++;
        }
        String lexeme = sb.toString();
        // 如果是关键字，返回关键字的Token；否则返回标识符(ID)的Token
        TokenType type = KEYWORDS.getOrDefault(lexeme.toUpperCase(), TokenType.ID);
        return new Token(type, lexeme, line);
    }

    /**
     * 扫描无符号整数
     */
    private Token scanNumber() {
        StringBuilder sb = new StringBuilder();
        while (pos < length && Character.isDigit(input.charAt(pos))) {
            sb.append(input.charAt(pos));
            pos++;
        }
        return new Token(TokenType.NUM_INT, sb.toString(), line);
    }

    /**
     * 扫描运算符或界符
     */
    private Token scanOperatorOrDelimiter() {
        char c = input.charAt(pos);
        pos++; // 消费当前字符

        switch (c) {
            case '+': return new Token(TokenType.PLUS, "+", line);
            case '-': return new Token(TokenType.MINUS, "-", line);
            case '*': return new Token(TokenType.MUL, "*", line);
            case '/': return new Token(TokenType.DIV, "/", line);
            case '=': return new Token(TokenType.EQ, "=", line);
            case ';': return new Token(TokenType.SEMI, ";", line);
            case ',': return new Token(TokenType.COMMA, ",", line);
            case '.': return new Token(TokenType.DOT, ".", line);
            case '(': return new Token(TokenType.LPAREN, "(", line);
            case ')': return new Token(TokenType.RPAREN, ")", line);

            case ':':
                // 判断是赋值号 := 还是冒号 :
                if (pos < length && input.charAt(pos) == '=') {
                    pos++;
                    return new Token(TokenType.ASSIGN, ":=", line);
                }
                return new Token(TokenType.COLON, ":", line);

            case '>':
                // 判断是 >= 还是 >
                if (pos < length && input.charAt(pos) == '=') {
                    pos++;
                    return new Token(TokenType.GE, ">=", line);
                }
                return new Token(TokenType.GT, ">", line);

            case '<':
                // 判断是 <=, <>, 还是 <
                if (pos < length) {
                    if (input.charAt(pos) == '=') {
                        pos++;
                        return new Token(TokenType.LE, "<=", line);
                    } else if (input.charAt(pos) == '>') {
                        pos++;
                        return new Token(TokenType.NEQ, "<>", line);
                    }
                }
                return new Token(TokenType.LT, "<", line);

            default:
                // 遇到不认识的字符，作为错误处理
                return new Token(TokenType.ERROR, String.valueOf(c), line);
        }
    }
}