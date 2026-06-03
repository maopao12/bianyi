package com.itheima.bianyi.parser;

import com.itheima.bianyi.model.Token;
import com.itheima.bianyi.model.TokenType;

import java.util.ArrayList;
import java.util.List;

/**
 * 语法分析器 (递归下降分析)
 */
public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ---------------- 1. 顶层入口 ----------------

    /**
     * 解析入口：程序 -> PROGRAM 标识符 ; 声明部分 语句部分 .
     */
    public AST.Program parse() {
        match(TokenType.PROGRAM, "Expected 'PROGRAM' keyword.");
        Token name = match(TokenType.ID, "Expected program name.");
        match(TokenType.SEMI, "Expected ';' after program name.");

        List<AST.VarDecl> varDecls = parseVarDeclarations();
        AST.BlockStmt block = parseBlockStmt();

        match(TokenType.DOT, "Expected '.' at the end of the program.");

        return new AST.Program(name.getLexeme(), varDecls, block);
    }

    // ---------------- 2. 声明解析 ----------------

    /**
     * 声明部分 -> VAR 变量表 : 类型 ; (支持多行VAR)
     */
    private List<AST.VarDecl> parseVarDeclarations() {
        List<AST.VarDecl> declarations = new ArrayList<>();

        if (check(TokenType.VAR)) {
            advance(); // 消费 'VAR'

            // 只要遇到标识符，就继续解析变量声明行
            while (check(TokenType.ID)) {
                List<String> identifiers = new ArrayList<>();
                do {
                    identifiers.add(match(TokenType.ID, "Expected variable name.").getLexeme());
                } while (matchIf(TokenType.COMMA)); // 如果有逗号，继续读下一个变量名

                match(TokenType.COLON, "Expected ':' after variable names.");

                // 解析类型
                TokenType type;
                if (matchIf(TokenType.INTEGER)) {
                    type = TokenType.INTEGER;
                } else if (matchIf(TokenType.BOOLEAN)) {
                    type = TokenType.BOOLEAN;
                } else {
                    throw error(peek(), "Expected type 'INTEGER' or 'BOOLEAN'.");
                }

                match(TokenType.SEMI, "Expected ';' after variable declaration.");
                declarations.add(new AST.VarDecl(identifiers, type));
            }
        }
        return declarations;
    }

    // ---------------- 3. 语句解析 ----------------

    private AST.Stmt parseStatement() {
        if (check(TokenType.BEGIN)) return parseBlockStmt();
        if (check(TokenType.IF)) return parseIfStmt();
        if (check(TokenType.WHILE)) return parseWhileStmt();
        if (check(TokenType.READ)) return parseReadStmt();
        if (check(TokenType.WRITE)) return parseWriteStmt();
        if (check(TokenType.ID)) return parseAssignStmt();

        throw error(peek(), "Expected a statement.");
    }

    /**
     * 复合语句 -> BEGIN 语句序列 END
     */
    private AST.BlockStmt parseBlockStmt() {
        match(TokenType.BEGIN, "Expected 'BEGIN'.");
        List<AST.Stmt> statements = new ArrayList<>();

        while (!check(TokenType.END) && !isAtEnd()) {
            statements.add(parseStatement());
            // 语句之间可能有分号，兼容 Pascal 语法
            matchIf(TokenType.SEMI);
        }

        match(TokenType.END, "Expected 'END' after block.");
        return new AST.BlockStmt(statements);
    }

    /**
     * 赋值语句 -> 标识符 := 表达式
     */
    private AST.AssignStmt parseAssignStmt() {
        Token id = match(TokenType.ID, "Expected identifier.");
        match(TokenType.ASSIGN, "Expected ':='.");
        AST.Expr expr = parseExpression();
        return new AST.AssignStmt(id.getLexeme(), expr);
    }

    /**
     * 条件语句 -> IF 表达式 THEN 语句 [ELSE 语句]
     */
    private AST.IfStmt parseIfStmt() {
        match(TokenType.IF, "Expected 'IF'.");
        AST.Expr condition = parseExpression();
        match(TokenType.THEN, "Expected 'THEN'.");

        AST.Stmt thenBranch = parseStatement();
        matchIf(TokenType.SEMI); // 可选的分号

        AST.Stmt elseBranch = null;
        if (matchIf(TokenType.ELSE)) {
            elseBranch = parseStatement();
        }
        return new AST.IfStmt(condition, thenBranch, elseBranch);
    }

    /**
     * 循环语句 -> WHILE 表达式 DO 语句
     */
    private AST.WhileStmt parseWhileStmt() {
        match(TokenType.WHILE, "Expected 'WHILE'.");
        AST.Expr condition = parseExpression();
        match(TokenType.DO, "Expected 'DO'.");
        AST.Stmt body = parseStatement();
        return new AST.WhileStmt(condition, body);
    }

    private AST.ReadStmt parseReadStmt() {
        match(TokenType.READ, "Expected 'READ'.");
        match(TokenType.LPAREN, "Expected '(' after READ.");
        Token id = match(TokenType.ID, "Expected variable name in READ.");
        match(TokenType.RPAREN, "Expected ')' after variable name.");
        return new AST.ReadStmt(id.getLexeme());
    }

    private AST.WriteStmt parseWriteStmt() {
        match(TokenType.WRITE, "Expected 'WRITE'.");
        match(TokenType.LPAREN, "Expected '(' after WRITE.");
        AST.Expr expr = parseExpression();
        match(TokenType.RPAREN, "Expected ')' after expression.");
        return new AST.WriteStmt(expr);
    }

    // ---------------- 4. 表达式解析 ----------------

    /**
     * 表达式 -> 简单表达式 [ 关系运算符 简单表达式 ]
     */
    private AST.Expr parseExpression() {
        AST.Expr expr = parseSimpleExpression();

        if (matchIf(TokenType.EQ, TokenType.NEQ, TokenType.LT, TokenType.LE, TokenType.GT, TokenType.GE)) {
            Token operator = previous();
            AST.Expr right = parseSimpleExpression();
            expr = new AST.BinaryExpr(expr, operator, right);
        }
        return expr;
    }

    /**
     * 简单表达式 -> 项 { 加法运算符 项 }
     */
    private AST.Expr parseSimpleExpression() {
        AST.Expr expr = parseTerm();

        while (matchIf(TokenType.PLUS, TokenType.MINUS, TokenType.OR)) {
            Token operator = previous();
            AST.Expr right = parseTerm();
            expr = new AST.BinaryExpr(expr, operator, right);
        }
        return expr;
    }

    /**
     * 项 -> 因子 { 乘法运算符 因子 }
     */
    private AST.Expr parseTerm() {
        AST.Expr expr = parseFactor();

        while (matchIf(TokenType.MUL, TokenType.DIV, TokenType.AND)) {
            Token operator = previous();
            AST.Expr right = parseFactor();
            expr = new AST.BinaryExpr(expr, operator, right);
        }
        return expr;
    }

    /**
     * 因子 -> 标识符 | 整数 | ( 表达式 ) | NOT 因子
     */
    private AST.Expr parseFactor() {
        if (matchIf(TokenType.NOT)) {
            Token operator = previous();
            AST.Expr right = parseFactor();
            return new AST.UnaryExpr(operator, right);
        }

        if (matchIf(TokenType.NUM_INT)) {
            return new AST.IntLiteralExpr(Integer.parseInt(previous().getLexeme()));
        }

        if (matchIf(TokenType.ID)) {
            return new AST.IdentifierExpr(previous().getLexeme());
        }

        if (matchIf(TokenType.LPAREN)) {
            AST.Expr expr = parseExpression();
            match(TokenType.RPAREN, "Expected ')' after expression.");
            return expr;
        }

        throw error(peek(), "Expected expression.");
    }

    // ---------------- 5. 辅助方法 ----------------

    private boolean matchIf(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token match(TokenType type, String errorMessage) {
        if (check(type)) return advance();
        throw error(peek(), errorMessage);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().getType() == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().getType() == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private RuntimeException error(Token token, String message) {
        String err = String.format("[Line %d] Error at '%s': %s", token.getLine(), token.getLexeme(), message);
        return new RuntimeException(err);
    }
}