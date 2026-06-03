package com.itheima.bianyi.parser;

import com.itheima.bianyi.model.Token;
import com.itheima.bianyi.model.TokenType;

import java.util.List;

/**
 * 抽象语法树 (AST) 节点定义
 * 将所有节点定义在这里，方便集中管理
 */
public abstract class AST {

    // ---------------- 1. 顶层结构 ----------------

    /**
     * 程序根节点 (PROGRAM 程序名; 声明部分 语句部分 .)
     */
    public static class Program extends AST {
        public String name;
        public List<VarDecl> varDecls; // 变量声明列表
        public BlockStmt block;        // 主体语句块

        public Program(String name, List<VarDecl> varDecls, BlockStmt block) {
            this.name = name;
            this.varDecls = varDecls;
            this.block = block;
        }
    }

    /**
     * 变量声明节点 (VAR a, b : INTEGER;)
     */
    public static class VarDecl extends AST {
        public List<String> identifiers; // 变量名列表
        public TokenType type;           // 变量类型 (INTEGER 或 BOOLEAN)

        public VarDecl(List<String> identifiers, TokenType type) {
            this.identifiers = identifiers;
            this.type = type;
        }
    }

    // ---------------- 2. 语句类节点 (Statement) ----------------

    public static abstract class Stmt extends AST {}

    /**
     * 复合语句块 (BEGIN ... END)
     */
    public static class BlockStmt extends Stmt {
        public List<Stmt> statements;

        public BlockStmt(List<Stmt> statements) {
            this.statements = statements;
        }
    }

    /**
     * 赋值语句 (a := 10;)
     */
    public static class AssignStmt extends Stmt {
        public String identifier;
        public Expr expr;

        public AssignStmt(String identifier, Expr expr) {
            this.identifier = identifier;
            this.expr = expr;
        }
    }

    /**
     * 条件语句 (IF ... THEN ... ELSE ...)
     */
    public static class IfStmt extends Stmt {
        public Expr condition;
        public Stmt thenBranch;
        public Stmt elseBranch; // 可以为 null

        public IfStmt(Expr condition, Stmt thenBranch, Stmt elseBranch) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }
    }

    /**
     * 循环语句 (WHILE ... DO ...)
     */
    public static class WhileStmt extends Stmt {
        public Expr condition;
        public Stmt body;

        public WhileStmt(Expr condition, Stmt body) {
            this.condition = condition;
            this.body = body;
        }
    }

    /**
     * 读语句 (READ(a);)
     */
    public static class ReadStmt extends Stmt {
        public String identifier;

        public ReadStmt(String identifier) {
            this.identifier = identifier;
        }
    }

    /**
     * 写语句 (WRITE(a);)
     */
    public static class WriteStmt extends Stmt {
        public Expr expr;

        public WriteStmt(Expr expr) {
            this.expr = expr;
        }
    }


    // ---------------- 3. 表达式类节点 (Expression) ----------------

    public static abstract class Expr extends AST {}

    /**
     * 二元表达式 (如 a + b, a > b, a AND b)
     */
    public static class BinaryExpr extends Expr {
        public Expr left;
        public Token operator; // 运算符 (+, -, *, /, >, <, AND, OR 等)
        public Expr right;

        public BinaryExpr(Expr left, Token operator, Expr right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }
    }

    /**
     * 一元表达式 (如 NOT a, -a)
     */
    public static class UnaryExpr extends Expr {
        public Token operator;
        public Expr expr;

        public UnaryExpr(Token operator, Expr expr) {
            this.operator = operator;
            this.expr = expr;
        }
    }

    /**
     * 标识符 (变量名)
     */
    public static class IdentifierExpr extends Expr {
        public String name;

        public IdentifierExpr(String name) {
            this.name = name;
        }
    }

    /**
     * 整数常量
     */
    public static class IntLiteralExpr extends Expr {
        public int value;

        public IntLiteralExpr(int value) {
            this.value = value;
        }
    }
}