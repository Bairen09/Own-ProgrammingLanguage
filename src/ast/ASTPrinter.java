package ast;

import java.util.List;

public class ASTPrinter {

    public static String print(List<Stmt> statements) {
        StringBuilder sb = new StringBuilder();

        for (Stmt stmt : statements) {
            printStmt(stmt, sb, "", true);
        }

        return sb.toString();
    }

    private static void printStmt(Stmt stmt, StringBuilder sb, String prefix, boolean isLast) {
        sb.append(prefix)
                .append(isLast ? "└── " : "├── ")
                .append(stmtName(stmt))
                .append("\n");

        String newPrefix = prefix + (isLast ? "    " : "│   ");

        if (stmt instanceof VarStmt) {
            VarStmt v = (VarStmt) stmt;
            printExpr(v.initializer, sb, newPrefix, true);
        }

        else if (stmt instanceof DisplayStmt) {
            DisplayStmt d = (DisplayStmt) stmt;
            printExpr(d.expression, sb, newPrefix, true);
        }

        else if (stmt instanceof ExpressionStmt) {
            ExpressionStmt e = (ExpressionStmt) stmt;
            printExpr(e.expression, sb, newPrefix, true);
        }

        else if (stmt instanceof BlockStmt) {
            BlockStmt b = (BlockStmt) stmt;
            for (int i = 0; i < b.statements.size(); i++) {
                printStmt(b.statements.get(i), sb, newPrefix, i == b.statements.size() - 1);
            }
        }

        else if (stmt instanceof WhileStmt) {
            WhileStmt w = (WhileStmt) stmt;
            printExpr(w.condition, sb, newPrefix, false);
            printStmt(w.body, sb, newPrefix, true);
        }

        else if (stmt instanceof IfStmt) {
            IfStmt i = (IfStmt) stmt;
            printExpr(i.condition, sb, newPrefix, false);
            printStmt(i.thenBranch, sb, newPrefix, true);
        }
    }

    private static void printExpr(Expr expr, StringBuilder sb, String prefix, boolean isLast) {
        sb.append(prefix)
                .append(isLast ? "└── " : "├── ")
                .append(exprName(expr))
                .append("\n");

        String newPrefix = prefix + (isLast ? "    " : "│   ");

        if (expr instanceof Binary) {
            Binary b = (Binary) expr;
            printExpr(b.left, sb, newPrefix, false);
            printExpr(b.right, sb, newPrefix, true);
        }

        else if (expr instanceof Assign) {
            Assign a = (Assign) expr;
            sb.append(newPrefix).append("├── ").append(a.name.lexeme).append("\n");
            printExpr(a.value, sb, newPrefix, true);
        }
    }

    private static String stmtName(Stmt stmt) {
        if (stmt instanceof VarStmt) return "VarStmt";
        if (stmt instanceof DisplayStmt) return "Display";
        if (stmt instanceof WhileStmt) return "While";
        if (stmt instanceof IfStmt) return "If";
        if (stmt instanceof BlockStmt) return "Block";
        if (stmt instanceof ExpressionStmt) return "Expr";
        return "UnknownStmt";
    }

    private static String exprName(Expr expr) {
        if (expr instanceof Literal) return ((Literal) expr).value.toString();
        if (expr instanceof Variable) return ((Variable) expr).name.lexeme;
        if (expr instanceof Binary) return ((Binary) expr).operator.lexeme;
        if (expr instanceof Assign) return "=";
        return "UnknownExpr";
    }
}