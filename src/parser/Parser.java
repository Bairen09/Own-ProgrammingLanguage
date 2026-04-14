package parser;

import lexer.*;
import ast.*;

import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {
        List<Stmt> statements = new ArrayList<>();

        while (!isAtEnd()) {
            Stmt stmt = statement();
            if (stmt != null) statements.add(stmt);
        }

        return statements;
    }

    // ================= STATEMENTS =================

    private Stmt statement() {
        if (match(TokenType.MAKE)) return varDeclaration();
        if (match(TokenType.DISPLAY)) return displayStatement();
        if (match(TokenType.IF)) return ifStatement();
        if (match(TokenType.WHILE)) return whileStatement();
        if (match(TokenType.LEFT_BRACE)) return new BlockStmt(block());

        // 🔥 FIX: handle assignment like i = i + 1;
        return expressionStatement();
    }

    private Stmt expressionStatement() {
        Expr expr = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after expression.");
        return new ExpressionStmt(expr);
    }

    private Stmt varDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name.");
        consume(TokenType.EQUAL, "Expected '=' after variable name.");
        Expr initializer = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after declaration.");

        return new VarStmt(name, initializer);
    }

    private Stmt displayStatement() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after display.");
        Expr value = expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')'.");
        consume(TokenType.SEMICOLON, "Expected ';'.");

        return new DisplayStmt(value);
    }

    private Stmt ifStatement() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after if.");
        Expr condition = expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')'.");

        Stmt thenBranch = statement();

        Stmt elseBranch = null;
        if (match(TokenType.ELSE)) {
            elseBranch = statement();
        }

        return new IfStmt(condition, thenBranch, elseBranch);
    }

    private Stmt whileStatement() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after while.");
        Expr condition = expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')'.");

        Stmt body = statement();

        return new WhileStmt(condition, body);
    }

    private List<Stmt> block() {
        List<Stmt> statements = new ArrayList<>();

        while (!check(TokenType.RIGHT_BRACE) && !isAtEnd()) {
            Stmt stmt = statement();
            if (stmt != null) statements.add(stmt);
        }

        consume(TokenType.RIGHT_BRACE, "Expected '}'.");
        return statements;
    }

    // ================= EXPRESSIONS =================

    private Expr expression() {
        return assignment();
    }

    private Expr assignment() {
        Expr expr = comparison();

        if (match(TokenType.EQUAL)) {
            Token equals = previous();
            Expr value = assignment();

            if (expr instanceof Variable) {
                Token name = ((Variable) expr).name;
                return new Assign(name, value);
            }

            System.out.println("[Line " + equals.line + "] Invalid assignment");
        }

        return expr;
    }

    private Expr comparison() {
        Expr expr = addition();

        while (match(TokenType.GREATER, TokenType.LESS,
                TokenType.GREATER_EQUAL, TokenType.LESS_EQUAL,
                TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL)) {

            Token op = previous();
            Expr right = addition();
            expr = new Binary(expr, op, right);
        }

        return expr;
    }

    private Expr addition() {
        Expr expr = multiplication();

        while (match(TokenType.PLUS, TokenType.MINUS)) {
            Token op = previous();
            Expr right = multiplication();
            expr = new Binary(expr, op, right);
        }

        return expr;
    }

    private Expr multiplication() {
        Expr expr = primary();

        while (match(TokenType.STAR, TokenType.SLASH)) {
            Token op = previous();
            Expr right = primary();
            expr = new Binary(expr, op, right);
        }

        return expr;
    }

    private Expr primary() {
        if (match(TokenType.NUMBER)) return new Literal(previous().lexeme);
        if (match(TokenType.STRING)) return new Literal(previous().lexeme);
        if (match(TokenType.IDENTIFIER)) return new Variable(previous());

        if (match(TokenType.LEFT_PAREN)) {
            Expr expr = expression();
            consume(TokenType.RIGHT_PAREN, "Expected ')'");
            return expr;
        }

        return null;
    }

    // ================= HELPERS =================

    private boolean match(TokenType... types) {
        for (TokenType t : types) {
            if (check(t)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private Token consume(TokenType type, String msg) {
        if (check(type)) return advance();
        throw new RuntimeException("[Line " + peek().line + "] " + msg);

    }
}