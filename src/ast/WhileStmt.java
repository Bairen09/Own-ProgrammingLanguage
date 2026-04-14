package ast;

public class WhileStmt extends Stmt {
    public Expr condition;
    public Stmt body;

    public WhileStmt(Expr condition, Stmt body) {
        this.condition = condition;
        this.body = body;
    }
}