package lexer;

public enum TokenType {

    // Keywords
    MAKE, DISPLAY, IF, ELSE, WHILE,

    // Identifiers & literals
    IDENTIFIER,
    NUMBER,
    STRING,

    // Operators
    PLUS, MINUS, STAR, SLASH,
    EQUAL, EQUAL_EQUAL,
    GREATER, LESS, GREATER_EQUAL, LESS_EQUAL,
    BANG_EQUAL,

    // Symbols
    SEMICOLON,
    LEFT_PAREN, RIGHT_PAREN,
    LEFT_BRACE, RIGHT_BRACE,

    // End of file
    EOF
}