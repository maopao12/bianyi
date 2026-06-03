package com.itheima.bianyi.icg;

import com.itheima.bianyi.model.Quad;
import com.itheima.bianyi.model.TokenType;
import com.itheima.bianyi.parser.AST;

import java.util.ArrayList;
import java.util.List;

/**
 * 中间代码生成器 (生成四元式)
 */
public class ICGenerator {
    private final List<Quad> quads = new ArrayList<>();

    // 临时变量与标签的计数器
    private int tempCount = 1;
    private int labelCount = 1;

    /**
     * 主入口
     */
    public List<Quad> generate(AST.Program program) {
        generateStmt(program.block);
        return quads;
    }

    // ---------------- 辅助方法 ----------------

    // 生成一个新的临时变量 (t1, t2, ...)
    private String newTemp() {
        return "t" + (tempCount++);
    }

    // 生成一个新的标签 (L1, L2, ...)
    private String newLabel() {
        return "L" + (labelCount++);
    }

    // 输出（添加）一条四元式
    private void emit(String op, String arg1, String arg2, String result) {
        quads.add(new Quad(op, arg1, arg2, result));
    }

    // 输出一个标签声明四元式
    private void emitLabel(String label) {
        emit("LABEL", "_", "_", label);
    }

    // ---------------- 语句生成 ----------------

    private void generateStmt(AST.Stmt stmt) {
        if (stmt instanceof AST.BlockStmt) {
            for (AST.Stmt s : ((AST.BlockStmt) stmt).statements) {
                generateStmt(s);
            }
        } else if (stmt instanceof AST.AssignStmt) {
            AST.AssignStmt assign = (AST.AssignStmt) stmt;
            // 先计算等号右边的表达式，得到结果存放的变量名（可能是临时变量或常量）
            String exprRes = generateExpr(assign.expr);
            // 生成赋值四元式：(:=, exprRes, _, 标识符)
            emit(":=", exprRes, "_", assign.identifier);

        } else if (stmt instanceof AST.IfStmt) {
            /*
             * IF 语句的四元式结构：
             * cond_res = eval(condition)
             * (jfalse, cond_res, _, L_else)  // 如果条件为假，跳到 else
             * eval(thenBranch)
             * (j, _, _, L_end)               // then 执行完，无条件跳到结尾
             * L_else:
             * eval(elseBranch)
             * L_end:
             */
            AST.IfStmt ifStmt = (AST.IfStmt) stmt;
            String condRes = generateExpr(ifStmt.condition);

            String labelElse = newLabel();
            String labelEnd = newLabel();

            emit("jfalse", condRes, "_", labelElse);
            generateStmt(ifStmt.thenBranch);
            emit("j", "_", "_", labelEnd);

            emitLabel(labelElse);
            if (ifStmt.elseBranch != null) {
                generateStmt(ifStmt.elseBranch);
            }
            emitLabel(labelEnd);

        } else if (stmt instanceof AST.WhileStmt) {
            /*
             * WHILE 语句的四元式结构：
             * L_start:
             * cond_res = eval(condition)
             * (jfalse, cond_res, _, L_end)   // 如果条件为假，退出循环
             * eval(body)
             * (j, _, _, L_start)             // 无条件跳回循环开始
             * L_end:
             */
            AST.WhileStmt whileStmt = (AST.WhileStmt) stmt;
            String labelStart = newLabel();
            String labelEnd = newLabel();

            emitLabel(labelStart);
            String condRes = generateExpr(whileStmt.condition);
            emit("jfalse", condRes, "_", labelEnd);

            generateStmt(whileStmt.body);
            emit("j", "_", "_", labelStart);

            emitLabel(labelEnd);

        } else if (stmt instanceof AST.ReadStmt) {
            emit("READ", "_", "_", ((AST.ReadStmt) stmt).identifier);
        } else if (stmt instanceof AST.WriteStmt) {
            String exprRes = generateExpr(((AST.WriteStmt) stmt).expr);
            emit("WRITE", "_", "_", exprRes);
        }
    }

    // ---------------- 表达式生成 ----------------

    /**
     * 计算表达式，并返回存储结果的变量名（或字面量本身）
     */
    private String generateExpr(AST.Expr expr) {
        if (expr instanceof AST.IntLiteralExpr) {
            // 常量直接返回其字符串形式
            return String.valueOf(((AST.IntLiteralExpr) expr).value);

        } else if (expr instanceof AST.IdentifierExpr) {
            // 变量直接返回其名字
            return ((AST.IdentifierExpr) expr).name;

        } else if (expr instanceof AST.UnaryExpr) {
            AST.UnaryExpr unary = (AST.UnaryExpr) expr;
            String operand = generateExpr(unary.expr);
            String temp = newTemp();
            emit(unary.operator.getLexeme(), operand, "_", temp);
            return temp;

        } else if (expr instanceof AST.BinaryExpr) {
            AST.BinaryExpr binary = (AST.BinaryExpr) expr;
            // 后序遍历：先算左边，再算右边
            String leftRes = generateExpr(binary.left);
            String rightRes = generateExpr(binary.right);

            String temp = newTemp();
            // 生成二元运算四元式：(op, left, right, temp)
            emit(binary.operator.getLexeme(), leftRes, rightRes, temp);
            return temp;
        }
        return "_";
    }
}