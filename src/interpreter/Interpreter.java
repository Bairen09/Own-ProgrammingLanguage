package interpreter;

import ast.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Interpreter {

    private final Map<String, Object> variables = new HashMap<>();

    public void interpret(List<Stmt> statements) {
        for (Stmt stmt : statements) {
            execute(stmt);
        }
    }

    private void execute(Stmt stmt) {
        if (stmt instanceof VarStmt) executeVar((VarStmt) stmt);
        else if (stmt instanceof DisplayStmt) executeDisplay((DisplayStmt) stmt);
        else if (stmt instanceof IfStmt) executeIf((IfStmt) stmt);
        else if (stmt instanceof WhileStmt) executeWhile((WhileStmt) stmt);
        else if (stmt instanceof BlockStmt) executeBlock((BlockStmt) stmt);

            // 🔥 CRITICAL FIX
        else if (stmt instanceof ExpressionStmt) executeExpression((ExpressionStmt) stmt);
    }

    private void executeVar(VarStmt stmt) {
        Object value = evaluate(stmt.initializer);
        variables.put(stmt.name.lexeme, value);
    }

    private void executeDisplay(DisplayStmt stmt) {
        System.out.println(evaluate(stmt.expression));
    }

    private void executeIf(IfStmt stmt) {
        if (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.thenBranch);
        } else if (stmt.elseBranch != null) {
            execute(stmt.elseBranch);
        }
    }

    private void executeWhile(WhileStmt stmt) {
        while (true) {
            if (!isTruthy(evaluate(stmt.condition))) break;
            execute(stmt.body);
        }
    }

    private void executeBlock(BlockStmt stmt) {
        for (Stmt s : stmt.statements) execute(s);
    }

    // 🔥 NEW METHOD (IMPORTANT)
    private void executeExpression(ExpressionStmt stmt) {
        evaluate(stmt.expression);
    }

    private Object evaluate(Expr expr) {

        if (expr instanceof Literal) {
            String val = ((Literal) expr).value.toString();
            if (val.matches("\\d+")) return Integer.parseInt(val);
            return val;
        }

        if (expr instanceof Variable) {
            String name = ((Variable) expr).name.lexeme;

            if (!variables.containsKey(name)) {
                throw new RuntimeException("Undefined variable: " + name);
            }

            return variables.get(name);
        }

        if (expr instanceof Assign) {
            Assign a = (Assign) expr;
            Object val = evaluate(a.value);
            variables.put(a.name.lexeme, val);
            return val;
        }

        if (expr instanceof Binary) {
            Binary b = (Binary) expr;

            int l = Integer.parseInt(evaluate(b.left).toString());
            int r = Integer.parseInt(evaluate(b.right).toString());

            switch (b.operator.type) {
                case PLUS: return l + r;
                case MINUS: return l - r;
                case STAR: return l * r;
                case SLASH: return l / r;

                case GREATER: return l > r;
                case LESS: return l < r;
                case GREATER_EQUAL: return l >= r;
                case LESS_EQUAL: return l <= r;

                case EQUAL_EQUAL: return l == r;
                case BANG_EQUAL: return l != r;
            }
        }

        return null;
    }

    private boolean isTruthy(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (boolean) value;
        if (value instanceof Integer) return (int) value != 0;
        return true;
    }
}