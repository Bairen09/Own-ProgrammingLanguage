package service;

import lexer.*;
import parser.*;
import interpreter.*;
import ast.*;

import java.util.List;

public class CompilerService {

    public static String run(String code) {
        try {
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.tokenize();

            // 🔥 ADD THIS (PRINT TOKENS IN CONSOLE)
            System.out.println("===== TOKENS =====");
            for (Token t : tokens) {
                System.out.println(t);
            }
            System.out.println("==================");
            System.out.println("----OUTPUT----");

            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();

            Interpreter interpreter = new Interpreter();

            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            java.io.PrintStream oldOut = System.out;

            System.setOut(new java.io.PrintStream(output));

            interpreter.interpret(statements);

            System.setOut(oldOut);

            return output.toString();

        } catch (Exception e) {
            return "[Error] " + e.getMessage();
        }
    }

    public static List<Token> getTokens(String code) {
        Lexer lexer = new Lexer(code);
        return lexer.tokenize();
    }
}