package ast;

import lexer.Token;

public class Variable extends Expr {
    public Token name;

    public Variable(Token name) {
        this.name = name;
    }
}