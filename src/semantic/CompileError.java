package semantic;

public class CompileError {
    public final int line;
    public final String message;

    public CompileError(int line, String message) {
        this.line = line;
        this.message = message;
    }

    @Override
    public String toString() {
        return "[Line " + line + "] Error: " + message;
    }
}