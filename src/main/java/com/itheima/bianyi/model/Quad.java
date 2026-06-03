package com.itheima.bianyi.model;

/**
 * 四元式实体类
 * 格式：(运算符, 操作数1, 操作数2, 结果)
 */
public class Quad {
    private String op;      // 运算符 (如 +, -, *, /, :=, j, jfalse 等)
    private String arg1;    // 操作数1 (可以是变量名、常量、临时变量 t1, t2)
    private String arg2;    // 操作数2 (如果没有则为 "_")
    private String result;  // 结果或跳转的标签 (如 t3, L1)

    public Quad(String op, String arg1, String arg2, String result) {
        this.op = op != null ? op : "_";
        this.arg1 = arg1 != null ? arg1 : "_";
        this.arg2 = arg2 != null ? arg2 : "_";
        this.result = result != null ? result : "_";
    }

    // Getters
    public String getOp() { return op; }
    public String getArg1() { return arg1; }
    public String getArg2() { return arg2; }
    public String getResult() { return result; }

    @Override
    public String toString() {
        // 如果是标签声明，特殊格式化方便阅读
        if ("LABEL".equals(op)) {
            return result + ":";
        }
        return String.format("(%s, %s, %s, %s)", op, arg1, arg2, result);
    }
}