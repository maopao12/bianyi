package com.itheima.bianyi.semantic;

import com.itheima.bianyi.model.TokenType;
import com.itheima.bianyi.parser.AST;

import java.util.HashMap;
import java.util.Map;

/**
 * 语义分析器：负责符号表管理与类型检查
 */
public class SemanticAnalyzer {

    // 符号表：记录变量名及其对应的类型 (INTEGER 或 BOOLEAN)
    // 因为我们的类 Pascal 语言非常简单，没有局部作用域，所以只需要一个全局的 HashMap 即可
    private final Map<String, TokenType> symbolTable = new HashMap<>();

    /**
     * 语义分析主入口
     */
    public void analyze(AST.Program program) {
        // 1. 扫描变量声明，填充符号表
        for (AST.VarDecl varDecl : program.varDecls) {
            for (String id : varDecl.identifiers) {
                if (symbolTable.containsKey(id)) {
                    // 查重：变量重复声明
                    throw new RuntimeException("语义错误 [Semantic Error]: 变量 '" + id + "' 已经被声明过。");
                }
                symbolTable.put(id, varDecl.type);
            }
        }

        // 2. 递归检查主程序块中的每一条语句
        checkStmt(program.block);
    }

    /**
     * 语句检查
     */
    private void checkStmt(AST.Stmt stmt) {
        if (stmt instanceof AST.BlockStmt) {
            for (AST.Stmt s : ((AST.BlockStmt) stmt).statements) {
                checkStmt(s);
            }
        } else if (stmt instanceof AST.AssignStmt) {
            AST.AssignStmt assign = (AST.AssignStmt) stmt;

            // 检查：赋值语句左侧的变量是否已声明
            if (!symbolTable.containsKey(assign.identifier)) {
                throw new RuntimeException("语义错误 [Semantic Error]: 变量 '" + assign.identifier + "' 未声明即被使用。");
            }

            TokenType varType = symbolTable.get(assign.identifier);
            TokenType exprType = checkExpr(assign.expr);

            // 检查：赋值左右两侧类型是否匹配
            if (varType != exprType) {
                throw new RuntimeException("语义错误 [Semantic Error]: 类型不匹配。变量 '" + assign.identifier + "' 是 " + varType + " 类型，但被赋予了 " + exprType + " 类型的值。");
            }

        } else if (stmt instanceof AST.IfStmt) {
            AST.IfStmt ifStmt = (AST.IfStmt) stmt;
            TokenType condType = checkExpr(ifStmt.condition);

            // 检查：IF 的条件必须是布尔类型
            if (condType != TokenType.BOOLEAN) {
                throw new RuntimeException("语义错误 [Semantic Error]: IF 语句的条件表达式必须是 BOOLEAN 类型。");
            }
            checkStmt(ifStmt.thenBranch);
            if (ifStmt.elseBranch != null) {
                checkStmt(ifStmt.elseBranch);
            }

        } else if (stmt instanceof AST.WhileStmt) {
            AST.WhileStmt whileStmt = (AST.WhileStmt) stmt;
            TokenType condType = checkExpr(whileStmt.condition);

            // 检查：WHILE 的条件必须是布尔类型
            if (condType != TokenType.BOOLEAN) {
                throw new RuntimeException("语义错误 [Semantic Error]: WHILE 语句的条件表达式必须是 BOOLEAN 类型。");
            }
            checkStmt(whileStmt.body);

        } else if (stmt instanceof AST.ReadStmt) {
            AST.ReadStmt readStmt = (AST.ReadStmt) stmt;
            if (!symbolTable.containsKey(readStmt.identifier)) {
                throw new RuntimeException("语义错误 [Semantic Error]: READ 语句中的变量 '" + readStmt.identifier + "' 未声明。");
            }

        } else if (stmt instanceof AST.WriteStmt) {
            checkExpr(((AST.WriteStmt) stmt).expr);
        }
    }

    /**
     * 表达式检查，计算并返回表达式的最终类型
     */
    private TokenType checkExpr(AST.Expr expr) {
        if (expr instanceof AST.IntLiteralExpr) {
            return TokenType.INTEGER;
        } else if (expr instanceof AST.IdentifierExpr) {
            String name = ((AST.IdentifierExpr) expr).name;
            if (!symbolTable.containsKey(name)) {
                throw new RuntimeException("语义错误 [Semantic Error]: 变量 '" + name + "' 未声明。");
            }
            return symbolTable.get(name);
        } else if (expr instanceof AST.UnaryExpr) {
            AST.UnaryExpr unary = (AST.UnaryExpr) expr;
            TokenType type = checkExpr(unary.expr);

            if (unary.operator.getType() == TokenType.NOT) {
                if (type != TokenType.BOOLEAN) {
                    throw new RuntimeException("语义错误 [Semantic Error]: 'NOT' 运算符只能用于 BOOLEAN 类型的操作数。");
                }
                return TokenType.BOOLEAN;
            }

        } else if (expr instanceof AST.BinaryExpr) {
            AST.BinaryExpr binary = (AST.BinaryExpr) expr;
            TokenType leftType = checkExpr(binary.left);
            TokenType rightType = checkExpr(binary.right);
            TokenType opType = binary.operator.getType();

            // 算术运算符 (+, -, *, /) 要求两边都是 INTEGER，结果也是 INTEGER
            if (opType == TokenType.PLUS || opType == TokenType.MINUS || opType == TokenType.MUL || opType == TokenType.DIV) {
                if (leftType != TokenType.INTEGER || rightType != TokenType.INTEGER) {
                    throw new RuntimeException("语义错误 [Semantic Error]: 算术运算符 (" + binary.operator.getLexeme() + ") 要求两边都是 INTEGER。");
                }
                return TokenType.INTEGER;
            }
            // 关系运算符 (>, <, =, >=, <=, <>) 要求两边都是 INTEGER，结果是 BOOLEAN
            else if (opType == TokenType.GT || opType == TokenType.LT || opType == TokenType.EQ || opType == TokenType.GE || opType == TokenType.LE || opType == TokenType.NEQ) {
                if (leftType != TokenType.INTEGER || rightType != TokenType.INTEGER) {
                    throw new RuntimeException("语义错误 [Semantic Error]: 关系运算符 (" + binary.operator.getLexeme() + ") 要求两边都是 INTEGER。");
                }
                return TokenType.BOOLEAN;
            }
            // 逻辑运算符 (AND, OR) 要求两边都是 BOOLEAN，结果是 BOOLEAN
            else if (opType == TokenType.AND || opType == TokenType.OR) {
                if (leftType != TokenType.BOOLEAN || rightType != TokenType.BOOLEAN) {
                    throw new RuntimeException("语义错误 [Semantic Error]: 逻辑运算符 (" + binary.operator.getLexeme() + ") 要求两边都是 BOOLEAN。");
                }
                return TokenType.BOOLEAN;
            }
        }
        throw new RuntimeException("系统异常: 未知的表达式类型。");
    }

    /**
     * 获取最终生成的符号表（后续可以在前端界面展示）
     */
    public Map<String, TokenType> getSymbolTable() {
        return symbolTable;
    }
}