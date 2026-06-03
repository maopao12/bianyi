package com.itheima.bianyi.model;

/**
 * 词法记号类型枚举
 */
public enum TokenType {
    // 1. 关键字 (Keywords)
    PROGRAM, VAR, BEGIN, END, IF, THEN, ELSE, WHILE, DO, READ, WRITE,
    INTEGER, BOOLEAN,

    // 2. 标识符与字面量 (Identifiers & Literals)
    ID,         // 标识符 (变量名)
    NUM_INT,    // 无符号整数

    // 3. 算术运算符 (Arithmetic Operators)
    PLUS,       // +
    MINUS,      // -
    MUL,        // *
    DIV,        // /

    // 4. 关系运算符 (Relational Operators)
    GT,         // >
    LT,         // <
    EQ,         // =
    GE,         // >=
    LE,         // <=
    NEQ,        // <>

    // 5. 逻辑运算符 (Logical Operators)
    AND, OR, NOT,

    // 6. 赋值符号与界符 (Assignment & Delimiters)
    ASSIGN,     // :=
    SEMI,       // ;
    COMMA,      // ,
    DOT,        // .
    LPAREN,     // (
    RPAREN,     // )
    COLON,      // :

    // 7. 特殊标记
    EOF,        // 文件/代码结束标记
    ERROR       // 词法错误标记
}