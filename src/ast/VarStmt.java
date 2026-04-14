package ast;

import lexer.Token;

public class VarStmt extends Stmt {
    public Token name;
    public Expr initializer;

    public VarStmt(Token name, Expr initializer) {
        this.name = name;
        this.initializer = initializer;
    }
}