# yari-blueprint-parsec

Minimal blueprint for the **parser-combinator** module (`parsec`) of the [yari](https://github.com/easyparsingapi) framework. It defines a tiny C-like mini-language, builds a tokenizer and a parser for it entirely from combinators, produces a typed AST with source locations, and walks the result — the starting point for writing your own language front-end with yari.

## What it shows

| Concept | Where | yari API |
|---|---|---|
| Tokenizing | `ProgramParser.tokenizer` / `delimiter` | `Terminals.operators().words().keywords()`, `Scanners`, `Tokens` |
| Expressions with precedence | `ProgramParser.operationParser` | `OperatorTable` (`prefix`, `infixl`), `MapInfix`, `MapOperator`, lazy `Parser.Reference` |
| Structural parsing | `declarationParser`, `functionParser`, `unitParser` | `Parsers.sequence`, `or`, `many`, `between`, `sepByBetween`, `manyBetween` |
| Error recovery | `functionParser` | `ErrorNode` factories passed to `sepByBetween` / `manyBetween` |
| Typed AST + traversal | `blueprint.ast.*` | `Node.astStream()` / `astChildren()`, `SourceLocation` mapping via `ApiParser.Config` |

## The mini-language

The blueprint parses a small typed language made of **declarations** and **functions**:

```
function fct_1(p_1, p_2) {
    Integer var_1 = var_2;
    // comment
    String var_3 = var_4 + 10 * (var_5 / 8);
};
Integer var_6 = var_7;
```

Informal grammar:

```
unit        := ( declaration | function ) ';'? *
declaration := ('String' | 'Integer') identifier '=' operation
function    := 'function' identifier '(' params ')' '{' declaration* '}'
operation   := expression over integers, identifiers and '( )',
               with prefix '-' and infix '* / + -' (precedence-ordered)
```

Line comments (`//`) and whitespace are ignored.

## Project structure

```
yari-blueprint-parsec/
└── src/main/java/
    ├── blueprint/
    │   ├── ProgramParser.java   # tokenizer + parser, built from combinators
    │   ├── Main_1.java          # entry point: parses a valid program
    │   ├── Main_2.java          # entry point: recoverable errors -> ErrorNode in the tree
    │   ├── Main_3.java          # entry point: an unrecoverable, top-level error fails the parse
    │   └── Main_4.java          # entry point: standalone arithmetic evaluator (no AST)
    │   └── ast/                 # typed AST node classes
    │       ├── Node.java            # base interface: astChildren() / astStream()
    │       ├── ProgramNode.java     # top-level program
    │       ├── FunctionNode.java    # function (name + signature + block)
    │       ├── SignatureNode.java   # parameter list
    │       ├── BlockNode.java       # function body
    │       ├── DeclarationNode.java # typed variable declaration
    │       ├── InfixNode.java       # binary operation (a + b)
    │       ├── PrefixNode.java      # unary operation (-a)
    │       ├── OperatorNode.java    # operator leaf
    │       ├── IdentifierNode.java  # identifier / type name leaf
    │       ├── IntegerNode.java     # integer literal leaf
    │       └── ErrorNode.java       # captured parse error + offending tokens
    └── logback-test.xml         # logging config (dev)
```

## Prerequisites

- Java 25+
- yari dependencies (see `build.gradle`):
  - `com.easyparsingapi:yari-html-parser:VERSION` — provides the `com.easyparsingapi.yari.parsec` API

## Gradle commands

```bash
# Build the project (compile + resources)
./gradlew build

# Clean build outputs
./gradlew clean

# List all available tasks
./gradlew tasks
```

`Main_1` through `Main_4` each have their own `main` method. The build doesn't apply the `application` plugin, so run them from your IDE (run `Main_1`, `Main_2`, `Main_3` or `Main_4`), or build a runtime classpath and launch with `java -cp <classpath> blueprint.Main_1`.

## How it works

Everything follows the yari two-phase shape: **lex** a source string into a flat list of tokens, then **parse** that token stream into a typed AST. Both phases are assembled from small combinators in `ProgramParser` and driven by `ApiParser`.

**1. Config — attach source locations.** A single `ApiParser.Config` hook copies each parse result's source range onto the AST node it produced, so every node carries its position:

```java
static ApiParser.Config config = new ApiParser.Config() {
    @Override
    public Function<ResultContext, Object> onMap() {
        return v -> {
            if (v.value() instanceof Node ast) {
                ast.setSourceLocation(v.sourceLocation());
            }
            return v.value();
        };
    }
};
```

**2. Tokenizer.** `delimiter` skips line comments and whitespace; `terminals` declares the operators, keywords (`function`, `String`, `Integer`) and identifier rule; `tokenizer` adds integer literals:

```java
static Parser<Void> delimiter = Parsers.or(Scanners.lineComment("//"), Scanners.WHITESPACES).skipMany();

static Terminals terminals = Terminals.operators("=", "{", "}", "(", ")", ";", ",", "-", "+", "*", "/")
                                      .words(Scanners.IDENTIFIER)
                                      .keywords("function", "String", "Integer")
                                      .build();

static Parser<?> tokenizer = Parsers.or(Scanners.INTEGER.map(Tokens::integerLiteral), terminals.tokenizer());
```

**3. Expressions via an operator table.** Arithmetic is the interesting part: an `OperatorTable` declares prefix and left-associative infix operators with explicit precedence (higher binds tighter), and a lazy `Parser.Reference` lets parenthesised sub-expressions recurse:

```java
Parser<Node> operatorTable = new OperatorTable<Node>()
    .prefix(/* unary - */, 30)
    .infixl(/* * and / */, 20)
    .infixl(/* + and - */, 10)
    .buildMap(operationOperand);
```

So `var_4 + 10 * (var_5 / 8)` parses into the correctly nested `InfixNode` / `PrefixNode` tree, not a flat list.

**4. Structure.** `declarationParser` sequences `type identifier = operation`; `functionParser` sequences the header, a parenthesised parameter list, and a brace-delimited block of declarations; `unitParser` repeats declarations and functions to form the whole program.

**5. Error recovery — and its limits.** Rather than aborting on the first mistake, the parameter list (`sepByBetween`) and the function body (`manyBetween`) are given factories that wrap the offending tokens in an `ErrorNode` and keep going. This only works *where* such a handler is wired in:

- **`Main_2`** feeds a malformed signature (`function fct_1(p_1, +, p_2)`) **and** a bad declaration inside the body (`abc xyz;`). Both sit inside recovery-aware combinators, so the parser still returns a complete tree with each bad fragment isolated as an `ErrorNode`.
- **`Main_3`** keeps those same recoverable mistakes but adds an invalid statement at the **top level** (`efg hij;`). `unitParser` is a plain `many()` with no error handler, so there is nothing to recover into — the parse fails and throws. This is the deliberate counter-example showing where recovery stops.

**6. Traversal.** Every node implements `Node`, which provides `astChildren()` (its direct children) and a default `astStream()` that flattens the whole subtree. `Main_1`, `Main_2` and `Main_3` all print the lexed tokens, then stream and log every node of the resulting program:

```java
List<Token> tokens = ApiParser.lex(tokenizer, delimiter, source);

List<Node> program = ApiParser.parse(unitParser, tokenizer, delimiter, source);
for (Node node : program) {
    node.astStream().forEach(n -> LOGGER.info("   {}", n));
}
```

**7. Evaluating instead of building (`Main_4`).** An `OperatorTable` doesn't have to produce AST nodes — it can carry any value type. `Main_4` is a fully self-contained example (it doesn't use `ProgramParser`) that builds a calculator: each operator maps directly to its arithmetic effect, so parsing *is* evaluating:

```java
Parser<Integer> expr = new OperatorTable<Integer>()
    .prefix(terms.token("-").retn(MapOperator.map("-", (Integer n) -> -n)), 100)
    .infixl(terms.token("*").retn(MapInfix.map("*", (Integer a, Integer b) -> a * b)), 20)
    .infixl(terms.token("/").retn(MapInfix.map("/", (Integer a, Integer b) -> a / b)), 20)
    .infixl(terms.token("+").retn(MapInfix.map("+", (Integer a, Integer b) -> a + b)), 10)
    .infixl(terms.token("-").retn(MapInfix.map("-", (Integer a, Integer b) -> a - b)), 10)
    .buildMap(atom);

int result = ApiParser.parse(expr, /* tokenizer */, /* delimiter */, "2 + 3 * 4"); // → 14
```

Precedence (`*` and `/` at 20, `+` and `-` at 10) ensures `2 + 3 * 4` yields `14`, not `20`. Same `OperatorTable` machinery as step 3, but the semantic action returns a number rather than an `InfixNode`.

## Why parser combinators

Instead of writing a hand-rolled lexer and recursive-descent parser, the entire front-end is composed from reusable building blocks: scanners and terminals for tokens, `sequence` / `or` / `many` / `between` for structure, and an `OperatorTable` for precedence. The grammar reads top-down as Java, source locations are attached automatically, and errors become first-class `ErrorNode`s in the tree rather than exceptions — so a single parse can recover from mistakes and still hand you a walkable AST.
