package emoji;

import java.util.*;

/**
 * EMOJI BASED LANGUAGE COMPILER
 * Phases: Lexical Analysis -> Syntax Analysis -> Semantic Analysis
 *
 * EMOJI REFERENCE:
 *   😀  = PROG_START  (Program Start)
 *   😴  = PROG_END    (Program End / Block End)
 *   🤓  = DECL        (Variable Declaration)
 *   😏  = ASSIGN      (Assignment =)
 *   🙋  = INPUT       (User Input)
 *   😤  = OUTPUT      (Print)
 *   🤔  = IF          (If condition)
 *   😐  = ELSE        (Else)
 *   😵  = LOOP        (While loop)
 *   😄  = ADD         (Addition +)
 *   😢  = SUB         (Subtraction -)
 *   😡  = MUL         (Multiplication *)
 *   😎  = DIV         (Division /)
 *   😲  = GT          (Greater than >)
 *   😒  = LT          (Less than <)
 *   👀  = EQ          (Equal ==)
 *   🤩  = CLASS       (Class definition)
 *   🥺  = CHILD       (Child/subclass)
 *   🤗  = INHERIT     (Inherits from)
 *   😋  = METHOD      (Method definition)
 *   🤑  = OVERRIDE    (Method override)
 */
public class emoji_compiler {

    // ─── TOKEN TYPES ───────────────────────────────────────────────────────────
    enum Type {
        PROG_START, PROG_END, DECL, ASSIGN, INPUT, OUTPUT,
        IF, ELSE, LOOP,
        ADD, SUB, MUL, DIV, GT, LT, EQ,
        CLASS, CHILD, INHERIT, METHOD, OVERRIDE,
        IDENTIFIER, NUMBER, SEMICOLON, UNKNOWN
    }

    // ─── TOKEN ─────────────────────────────────────────────────────────────────
    static class Token {
        Type type;
        String value;
        int line;
        Token(Type t, String v, int l) { type = t; value = v; line = l; }
        public String toString() { return "[" + type + " : " + value + "]"; }
    }

    // ─── SYMBOL TABLE ENTRY ────────────────────────────────────────────────────
    static class Symbol {
        String name, kind, parent;
        int value;
        Symbol(String n, String k, int v, String p) {
            name = n; kind = k; value = v; parent = p;
        }
    }

    // ─── EMOJI → TOKEN TYPE MAP ────────────────────────────────────────────────
    static final Map<String, Type> EMOJI_MAP = new LinkedHashMap<>();
    static {
        EMOJI_MAP.put("\uD83D\uDE00", Type.PROG_START);  // 😀
        EMOJI_MAP.put("\uD83D\uDE34", Type.PROG_END);    // 😴
        EMOJI_MAP.put("\uD83E\uDD13", Type.DECL);        // 🤓
        EMOJI_MAP.put("\uD83D\uDE0F", Type.ASSIGN);      // 😏
        EMOJI_MAP.put("\uD83D\uDE4B", Type.INPUT);       // 🙋
        EMOJI_MAP.put("\uD83D\uDE24", Type.OUTPUT);      // 😤
        EMOJI_MAP.put("\uD83E\uDD14", Type.IF);          // 🤔
        EMOJI_MAP.put("\uD83D\uDE10", Type.ELSE);        // 😐
        EMOJI_MAP.put("\uD83D\uDE35", Type.LOOP);        // 😵
        EMOJI_MAP.put("\uD83D\uDE04", Type.ADD);         // 😄
        EMOJI_MAP.put("\uD83D\uDE22", Type.SUB);         // 😢
        EMOJI_MAP.put("\uD83D\uDE21", Type.MUL);         // 😡
        EMOJI_MAP.put("\uD83D\uDE0E", Type.DIV);         // 😎
        EMOJI_MAP.put("\uD83D\uDE32", Type.GT);          // 😲
        EMOJI_MAP.put("\uD83D\uDE12", Type.LT);          // 😒
        EMOJI_MAP.put("\uD83D\uDC40", Type.EQ);          // 👀
        EMOJI_MAP.put("\uD83E\uDD29", Type.CLASS);       // 🤩
        EMOJI_MAP.put("\uD83E\uDD7A", Type.CHILD);       // 🥺
        EMOJI_MAP.put("\uD83E\uDD17", Type.INHERIT);     // 🤗
        EMOJI_MAP.put("\uD83D\uDE0B", Type.METHOD);      // 😋
        EMOJI_MAP.put("\uD83E\uDD11", Type.OVERRIDE);    // 🤑
    }

    // ─── EMOJI REFERENCE TABLE (for banner display) ────────────────────────────
    static final String[][] EMOJI_REF = {
        {"😀","PROG_START","Program Start"},
        {"😴","PROG_END","Program End / Block End"},
        {"🤓","DECL","Variable Declaration"},
        {"😏","ASSIGN","Assignment  ( = )"},
        {"🙋","INPUT","User Input"},
        {"😤","OUTPUT","Print / Output"},
        {"🤔","IF","If condition"},
        {"😐","ELSE","Else"},
        {"😵","LOOP","While loop"},
        {"😄","ADD","Add  ( + )"},
        {"😢","SUB","Subtract  ( - )"},
        {"😡","MUL","Multiply  ( * )"},
        {"😎","DIV","Divide  ( / )"},
        {"😲","GT","Greater than  ( > )"},
        {"😒","LT","Less than  ( < )"},
        {"👀","EQ","Equal  ( == )"},
        {"🤩","CLASS","Class definition"},
        {"🥺","CHILD","Child / Subclass"},
        {"🤗","INHERIT","Inherits from"},
        {"😋","METHOD","Method definition"},
        {"🤑","OVERRIDE","Method override"}
    };

    // ─── GLOBALS ───────────────────────────────────────────────────────────────
    static List<Token>  tokens      = new ArrayList<>();
    static List<Symbol> symbolTable = new ArrayList<>();
    static int pos = 0;
    static int syntaxErrors   = 0;
    static int semanticErrors = 0;

    // ═══════════════════════════════════════════════════════════════════════════
    //  PHASE 1 : LEXICAL ANALYSIS
    // ═══════════════════════════════════════════════════════════════════════════
    static void tokenize(List<String> lines) {
        int lineNo = 0;
        for (String line : lines) {
            lineNo++;
            int i = 0;
            while (i < line.length()) {
                // Try 2-char emoji (surrogate pair)
                if (i + 1 < line.length() && Character.isSurrogatePair(line.charAt(i), line.charAt(i + 1))) {
                    String em = line.substring(i, i + 2);
                    Type t = EMOJI_MAP.get(em);
                    if (t != null) {
                        tokens.add(new Token(t, t.name(), lineNo));
                    } else {
                        tokens.add(new Token(Type.UNKNOWN, em, lineNo));
                    }
                    i += 2;
                    continue;
                }
                // Try 1-char emoji / BMP
                String em1 = line.substring(i, i + 1);
                if (EMOJI_MAP.containsKey(em1)) {
                    Type t = EMOJI_MAP.get(em1);
                    tokens.add(new Token(t, t.name(), lineNo));
                    i++;
                    continue;
                }
                char c = line.charAt(i);
                if (c == ';') {
                    tokens.add(new Token(Type.SEMICOLON, ";", lineNo));
                    i++;
                } else if (Character.isLetter(c)) {
                    StringBuilder sb = new StringBuilder();
                    while (i < line.length() && Character.isLetterOrDigit(line.charAt(i)))
                        sb.append(line.charAt(i++));
                    tokens.add(new Token(Type.IDENTIFIER, sb.toString(), lineNo));
                } else if (Character.isDigit(c)) {
                    StringBuilder sb = new StringBuilder();
                    while (i < line.length() && Character.isDigit(line.charAt(i)))
                        sb.append(line.charAt(i++));
                    tokens.add(new Token(Type.NUMBER, sb.toString(), lineNo));
                } else {
                    i++; // skip whitespace / unrecognized
                }
            }
        }
    }

    static void printTokens() {
        System.out.println("\n====================================================");
        System.out.println("  PHASE 1 : LEXICAL ANALYSIS");
        System.out.println("====================================================");
        System.out.printf("  %-6s%-17s%s%n", "No.", "Token Type", "Value");
        System.out.println("  ----------------------------------------------");
        for (int i = 0; i < tokens.size(); i++)
            System.out.printf("  %-6d%-17s%s%n", i + 1, tokens.get(i).type, tokens.get(i).value);
        System.out.println("  ----------------------------------------------");
        System.out.println("  Total tokens: " + tokens.size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PHASE 2 & 3 : SYNTAX + SEMANTIC ANALYSIS
    // ═══════════════════════════════════════════════════════════════════════════
    static Token peek()    { return pos < tokens.size() ? tokens.get(pos) : new Token(Type.UNKNOWN, "EOF", -1); }
    static Token advance() { return tokens.get(pos++); }
 
    static boolean match(Type t) {
        if (peek().type == t) { advance(); return true; }
        syntaxErrors++;
        System.out.printf("  [SYNTAX ERROR] Line %d: ';' missing (found '%s')%n",
                peek().line, peek().value);
        return false;
    }

    // ── Symbol helpers  ────────────────────────────────────────────────────────
    static Symbol findSymbol(String name) {
        for (Symbol s : symbolTable) if (s.name.equals(name)) return s;
        return null; 
    }
    static void declareVar(String name, int val) {
        if (findSymbol(name) != null) {
            semanticErrors++;
            System.out.println("  [SEMANTIC ERROR] Variable '" + name + "' already declared.");
            return;
        }
        symbolTable.add(new Symbol(name, "VAR", val, "-"));
    }
    static int getValue(String name, int lineNo) {
        Symbol s = findSymbol(name);
        if (s == null) {
            semanticErrors++;
            System.out.println("  [SEMANTIC ERROR] Line " + lineNo + ": '" + name + "' used before declaration.");
            return 0;
        }
        return s.value;
    }

    // ── Expression parser (handles +, -, *, /) ────────────────────────────────
    static int parseExpr() {
        int val = parseTerm();
        while (peek().type == Type.ADD || peek().type == Type.SUB) {
            Type op = advance().type;
            int right = parseTerm();
            val = (op == Type.ADD) ? val + right : val - right;
        }
        return val;
    }

    static int parseTerm() {
        int val = parseFactor();
        while (peek().type == Type.MUL || peek().type == Type.DIV) {
            Type op = advance().type;
            int right = parseFactor();
            if (op == Type.MUL) val *= right;
            else val = (right != 0) ? val / right : 0;
        }
        return val;
    }

    static int parseFactor() {
        Token t = peek();
        if (t.type == Type.NUMBER)     { advance(); return Integer.parseInt(t.value); }
        if (t.type == Type.IDENTIFIER) { advance(); return getValue(t.value, t.line); }
        syntaxErrors++;
        System.out.println("  [SYNTAX ERROR] Line " + t.line + ": expected value, found '" + t.value + "'");
        if (pos < tokens.size()) advance();
        return 0;
    }

    // ── Condition parser (>, <, ==) ───────────────────────────────────────────
    static boolean parseCondition() {
        int left = parseExpr();
        Type op = peek().type;
        if (op == Type.GT || op == Type.LT || op == Type.EQ) {
            advance();
            int right = parseExpr();
            if (op == Type.GT) return left > right;
            if (op == Type.LT) return left < right;
            return left == right;
        }
        syntaxErrors++;
        System.out.println("  [SYNTAX ERROR] Line " + peek().line + ": expected comparison operator.");
        return false;
    }

    // ── Statement parser ──────────────────────────────────────────────────────
    static void parseStatement() {
        Token t = peek();

        // DECL : 🤓 varName 😏 expr ;
        if (t.type == Type.DECL) {
            advance();
            Token id = peek();
            if (id.type != Type.IDENTIFIER) {
                syntaxErrors++;
                System.out.println("  [SYNTAX ERROR] Line " + id.line + ": expected identifier after DECL.");
                return;
            }
            advance();
            match(Type.ASSIGN);
            int val = parseExpr();
            System.out.println("  [TAC]       " + id.value + " = " + val);
            declareVar(id.value, val);
            match(Type.SEMICOLON);
            return;
        }

        // ASSIGN : varName 😏 expr ;
        if (t.type == Type.IDENTIFIER && pos + 1 < tokens.size() && tokens.get(pos + 1).type == Type.ASSIGN) {
            String varName = t.value; advance(); advance();
            Symbol s = findSymbol(varName);
            if (s == null) {
                semanticErrors++;
                System.out.println("  [SEMANTIC ERROR] Line " + t.line + ": '" + varName + "' not declared.");
            }
            int val = parseExpr();
            System.out.println("  [TAC]       " + varName + " = " + val);
            if (s != null) s.value = val;
            match(Type.SEMICOLON);
            return;
        }

        // OUTPUT : 😤 expr ;
        if (t.type == Type.OUTPUT) {
            advance();
            int val = parseExpr();
            System.out.println("  >> OUTPUT:   " + val);
            match(Type.SEMICOLON);
            return;
        }

        // INPUT : 🙋 varName ;
        if (t.type == Type.INPUT) {
            advance();
            Token id = peek();
            if (id.type == Type.IDENTIFIER) {
                advance();
                Symbol s = findSymbol(id.value);
                if (s == null) {
                    semanticErrors++;
                    System.out.println("  [SEMANTIC ERROR] Line " + id.line + ": '" + id.value + "' not declared.");
                }
                System.out.println("  [INPUT]     reading into " + id.value);
            }
            match(Type.SEMICOLON);
            return;
        }

        // IF : 🤔 condition ; statements [😐 statements] 😴
        if (t.type == Type.IF) {
            advance();
            boolean cond = parseCondition();
            match(Type.SEMICOLON);
            System.out.println("  [IF]        condition = " + cond);
            if (cond) {
                while (peek().type != Type.PROG_END && peek().type != Type.ELSE && peek().type != Type.UNKNOWN)
                    parseStatement();
                if (peek().type == Type.ELSE) {
                    advance();
                    // skip else body
                    int depth = 0;
                    while (pos < tokens.size()) {
                        Type tt = advance().type;
                        if (tt == Type.IF || tt == Type.LOOP) depth++;
                        else if (tt == Type.PROG_END) { if (depth == 0) break; depth--; }
                    }
                } else match(Type.PROG_END);
            } else {
                // skip IF body
                int depth = 0;
                while (pos < tokens.size()) {
                    Type tt = advance().type;
                    if (tt == Type.IF || tt == Type.LOOP) depth++;
                    else if (tt == Type.PROG_END) { if (depth == 0) break; depth--; }
                    else if (tt == Type.ELSE && depth == 0) break;
                }
                if (tokens.get(pos - 1).type == Type.ELSE) {
                    while (peek().type != Type.PROG_END && peek().type != Type.UNKNOWN)
                        parseStatement();
                    match(Type.PROG_END);
                }
            }
            return;
        }

        // LOOP : 😵 condition ; statements 😴
        if (t.type == Type.LOOP) {
            advance();
            int loopStart = pos;
            for (int iter = 0; iter < 1000; iter++) {
                pos = loopStart;
                boolean cond = parseCondition();
                match(Type.SEMICOLON);
                if (!cond) {
                    // skip loop body
                    int depth = 0;
                    while (pos < tokens.size()) {
                        Type tt = advance().type;
                        if (tt == Type.IF || tt == Type.LOOP) depth++;
                        else if (tt == Type.PROG_END) { if (depth == 0) break; depth--; }
                    }
                    break;
                }
                System.out.println("  [LOOP]      iteration " + (iter + 1));
                int bodyStart = pos;
                while (peek().type != Type.PROG_END && peek().type != Type.UNKNOWN)
                    parseStatement();
                match(Type.PROG_END);
                if (pos <= bodyStart) break; // no progress guard
            }
            return;
        }

        // CLASS : 🤩 ClassName 😀 methods 😴
        if (t.type == Type.CLASS) {
            advance();
            Token name = peek();
            if (name.type != Type.IDENTIFIER) {
                syntaxErrors++;
                System.out.println("  [SYNTAX ERROR] Line " + name.line + ": expected class name.");
                return;
            }
            advance();
            symbolTable.add(new Symbol(name.value, "CLASS", 0, "-"));
            System.out.println("  [CLASS]     '" + name.value + "' defined.");
            match(Type.PROG_START);
            while (peek().type != Type.PROG_END && peek().type != Type.UNKNOWN)
                parseStatement();
            match(Type.PROG_END);
            return;
        }

        // CHILD : 🥺 ChildName 🤗 ParentName 😀 methods 😴
        if (t.type == Type.CHILD) {
            advance();
            Token child = peek();
            if (child.type != Type.IDENTIFIER) {
                syntaxErrors++; System.out.println("  [SYNTAX ERROR] expected child class name."); return;
            }
            advance(); match(Type.INHERIT);
            Token parent = peek();
            if (parent.type != Type.IDENTIFIER) {
                syntaxErrors++; System.out.println("  [SYNTAX ERROR] expected parent class name."); return;
            }
            advance();
            if (findSymbol(parent.value) == null) {
                semanticErrors++;
                System.out.println("  [SEMANTIC ERROR] Parent class '" + parent.value + "' not declared.");
            }
            symbolTable.add(new Symbol(child.value, "CHILD", 0, parent.value));
            System.out.println("  [CHILD]     '" + child.value + "' inherits from '" + parent.value + "'.");
            match(Type.PROG_START);
            while (peek().type != Type.PROG_END && peek().type != Type.UNKNOWN)
                parseStatement();
            match(Type.PROG_END);
            return;
        }

        // METHOD : 😋 methodName ; body 😴
        if (t.type == Type.METHOD) {
            advance();
            Token name = peek();
            if (name.type == Type.IDENTIFIER) advance();
            match(Type.SEMICOLON);
            System.out.println("  [METHOD]    '" + (name.type == Type.IDENTIFIER ? name.value : "?") + "' defined.");
            while (peek().type != Type.PROG_END && peek().type != Type.UNKNOWN)
                parseStatement();
            match(Type.PROG_END);
            return;
        }

        // OVERRIDE : 🤑 methodName ; body 😴
        if (t.type == Type.OVERRIDE) {
            advance();
            Token name = peek();
            if (name.type == Type.IDENTIFIER) advance();
            match(Type.SEMICOLON);
            System.out.println("  [OVERRIDE]  '" + (name.type == Type.IDENTIFIER ? name.value : "?") + "' overridden.");
            while (peek().type != Type.PROG_END && peek().type != Type.UNKNOWN)
                parseStatement();
            match(Type.PROG_END);
            return;
        }

        // Unknown / skip
        System.out.println("  [SKIP]      Unknown token '" + t.value + "' on line " + t.line);
        advance();
    }

    static void parseProgram() {
        System.out.println("\n====================================================");
        System.out.println("  PHASE 2 : SYNTAX ANALYSIS");
        System.out.println("  PHASE 3 : SEMANTIC ANALYSIS");
        System.out.println("====================================================");

        if (peek().type != Type.PROG_START) {
            System.out.println("  [SYNTAX ERROR] Program must start with 😀");
            syntaxErrors++; return;
        }
        advance();
        System.out.println("  [SYNTAX]    PROG_START found — parsing started");

        while (pos < tokens.size() && peek().type != Type.PROG_END)
            parseStatement();

        if (peek().type == Type.PROG_END) {
            advance();
            System.out.println("  [SYNTAX]    PROG_END found — parsing complete");
        } else {
            System.out.println("  [SYNTAX ERROR] Program must end with 😴");
            syntaxErrors++;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SYMBOL TABLE PRINT
    // ═══════════════════════════════════════════════════════════════════════════
    static void printSymbolTable() {
        System.out.println("\n====================================================");
        System.out.println("  SYMBOL TABLE");
        System.out.println("====================================================");
        System.out.printf("  %-17s%-11s%-9s%s%n", "Name", "Kind", "Value", "Parent");
        System.out.println("  ----------------------------------------------");
        for (Symbol s : symbolTable)
            System.out.printf("  %-17s%-11s%-9d%s%n", s.name, s.kind, s.value, s.parent);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  COMPILATION REPORT
    // ═══════════════════════════════════════════════════════════════════════════
    static void printReport() {
        System.out.println("\n====================================================");
        System.out.println("  COMPILATION REPORT");
        System.out.println("====================================================");
        System.out.printf("  %-16s: %s%n", "Status",
                (syntaxErrors + semanticErrors == 0) ? "SUCCESS" : "FAILED");
        System.out.printf("  %-16s: %d%n", "Syntax errors",   syntaxErrors);
        System.out.printf("  %-16s: %d%n", "Semantic errors", semanticErrors);
        System.out.println("====================================================");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BANNER
    // ═══════════════════════════════════════════════════════════════════════════
    static void printBanner() {
        System.out.println("============================================");
        System.out.println("   EMOJI BASED LANGUAGE COMPILER (JAVA)");
        System.out.println("============================================");
        System.out.println();
        System.out.println("  EMOJI REFERENCE TABLE:");
        for (String[] row : EMOJI_REF)
            System.out.printf("  %s  = %-13s (%s)%n", row[0], row[1], row[2]);
        System.out.println();
        System.out.println("  RULES:");
        System.out.println("  1. Every statement must end with  ;");
        System.out.println("  2. Program must start with \uD83D\uDE00");
        System.out.println("  3. Program must end with \uD83D\uDE34");
        System.out.println();
        System.out.println("  EXAMPLE:");
        System.out.println("  \uD83D\uDE00");
        System.out.println("  \uD83E\uDD13 x \uD83D\uDE0F 5 ;");
        System.out.println("  \uD83E\uDD13 y \uD83D\uDE0F 3 ;");
        System.out.println("  \uD83D\uDE24 x \uD83D\uDE04 y ;");
        System.out.println("  \uD83D\uDE34");
        System.out.println("--------------------------------------------");
        System.out.println("Enter your emoji program below (one statement per line).");
        System.out.println("Program starts with \uD83D\uDE00 and ends with \uD83D\uDE34");
        System.out.println("Compilation runs automatically once \uD83D\uDE34 is entered.");
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  READ USER INPUT
    // ═══════════════════════════════════════════════════════════════════════════
    static List<String> readUserProgram(Scanner sc) {
        List<String> lines = new ArrayList<>();
        int depth = 0;       // counts open blocks needing a 😴 to close
        int lineNo = 0;

        while (true) {
            lineNo++;
            System.out.print("Line " + lineNo + " > ");
            if (!sc.hasNextLine()) break;
            String line = sc.nextLine().trim();
            lines.add(line);

            // Count how many 😴 this line needs from block-openers
            // Block openers that need a 😴: IF, LOOP, CLASS, CHILD, METHOD, OVERRIDE
            // We scan for emoji surrogate pairs in the line
            int i = 0;
            while (i < line.length()) {
                if (i + 1 < line.length() && Character.isSurrogatePair(line.charAt(i), line.charAt(i + 1))) {
                    String em = line.substring(i, i + 2);
                    Type t = EMOJI_MAP.get(em);
                    if (t == Type.PROG_START) depth++;
                    else if (t == Type.IF || t == Type.LOOP || t == Type.METHOD || t == Type.OVERRIDE) depth++;
                    else if (t == Type.CHILD || t == Type.CLASS) depth++;  // they have inner PROG_START too
                    else if (t == Type.PROG_END) depth--;
                    i += 2;
                } else i++;
            }

            if (depth <= 0) break;  // outermost 😴 reached
        }
        return lines;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ═══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Set console to UTF-8 (needed for Eclipse / Windows CMD)
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        Scanner sc = new Scanner(System.in, "UTF-8");

        printBanner();

        List<String> lines = readUserProgram(sc);

        // Reset state
        tokens.clear();
        symbolTable.clear();
        pos = 0;
        syntaxErrors   = 0;
        semanticErrors = 0;

        tokenize(lines);
        printTokens();
        parseProgram();
        printSymbolTable();
        printReport();

        sc.close();
    }
}