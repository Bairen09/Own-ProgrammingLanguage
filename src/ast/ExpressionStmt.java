package ast;

public class ExpressionStmt extends Stmt {
    public Expr expression;

    public ExpressionStmt(Expr expression) {
        this.expression = expression;
    }
}