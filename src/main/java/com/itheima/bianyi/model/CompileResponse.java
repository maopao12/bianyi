package com.itheima.bianyi.model;

import com.itheima.bianyi.parser.AST;
import java.util.List;
import java.util.Map;

public class CompileResponse {
    private boolean success;
    private String errorMessage;
    private List<Token> tokens;
    private Map<String, TokenType> symbolTable;
    private List<Quad> quads;


    private AST.Program ast;
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public List<Token> getTokens() { return tokens; }
    public void setTokens(List<Token> tokens) { this.tokens = tokens; }
    public Map<String, TokenType> getSymbolTable() { return symbolTable; }
    public void setSymbolTable(Map<String, TokenType> symbolTable) { this.symbolTable = symbolTable; }
    public List<Quad> getQuads() { return quads; }
    public void setQuads(List<Quad> quads) { this.quads = quads; }
    public AST.Program getAst() { return ast; }
    public void setAst(AST.Program ast) { this.ast = ast; }
}