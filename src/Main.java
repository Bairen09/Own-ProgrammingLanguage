import ast.ASTPrinter;
import ast.Stmt;
import com.sun.net.httpserver.HttpServer;
import lexer.Lexer;
import lexer.Token;
import parser.Parser;
import service.CompilerService;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        // 👉 FILE MODE
        if (args.length > 0) {
            String code = Files.readString(Path.of(args[0]));
            String output = CompilerService.run(code);
            System.out.println(output);
            return;
        }

        // 👉 SERVER MODE
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/run", exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            String code = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String output = CompilerService.run(code);

            exchange.sendResponseHeaders(200, output.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(output.getBytes());
            os.close();
        });

        server.createContext("/tokens", exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            String code = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            var tokens = CompilerService.getTokens(code);

            StringBuilder sb = new StringBuilder();
            for (var t : tokens) {
                sb.append(t.toString()).append("\n");
            }

            byte[] response = sb.toString().getBytes();

            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        });
        server.createContext("/ast", exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            String code = new String(exchange.getRequestBody().readAllBytes());

            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.tokenize();

            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();

            String ast = ASTPrinter.print(statements);

            byte[] response = ast.getBytes();

            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        });

        server.start();
        System.out.println("Server running at http://localhost:8080");
    }
}