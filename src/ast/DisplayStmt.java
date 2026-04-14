package ast;

public class DisplayStmt extends Stmt {
    public Expr expression;

    public DisplayStmt(Expr expression) {
        this.expression = expression;
    }
}