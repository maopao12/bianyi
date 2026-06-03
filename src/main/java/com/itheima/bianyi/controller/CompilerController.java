package com.itheima.bianyi.controller;

import com.itheima.bianyi.icg.ICGenerator;
import com.itheima.bianyi.lexer.Lexer;
import com.itheima.bianyi.model.*;
import com.itheima.bianyi.parser.AST;
import com.itheima.bianyi.parser.Parser;
import com.itheima.bianyi.semantic.SemanticAnalyzer;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compiler")
@CrossOrigin // 允许跨域请求，方便前端联调
public class CompilerController {

    @PostMapping("/run")
    public CompileResponse runCompiler(@RequestBody CompileRequest request) {
        CompileResponse response = new CompileResponse();

        try {
            String code = request.getSourceCode();
            if (code == null || code.trim().isEmpty()) {
                throw new RuntimeException("源代码不能为空！");
            }

            // 1. 词法分析
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.tokenize();
            response.setTokens(tokens);

            // 检查词法分析是否有未知错误标记
            for (Token token : tokens) {
                if (token.getType() == TokenType.ERROR) {
                    throw new RuntimeException("词法错误 [Lexical Error]: 无法识别的字符 '" + token.getLexeme() + "' at line " + token.getLine());
                }
            }

            // 2. 语法分析
            Parser parser = new Parser(tokens);
            AST.Program ast = parser.parse();
            response.setAst(ast);

            // 3. 语义分析
            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.analyze(ast);
            response.setSymbolTable(semanticAnalyzer.getSymbolTable());

            // 4. 中间代码生成
            ICGenerator icGenerator = new ICGenerator();
            List<Quad> quads = icGenerator.generate(ast);
            response.setQuads(quads);

            response.setSuccess(true);
            response.setErrorMessage("编译成功！");

        } catch (Exception e) {
            // 捕获所有编译阶段抛出的异常，返回给前端
            response.setSuccess(false);
            response.setErrorMessage(e.getMessage());
        }

        return response;
    }
}