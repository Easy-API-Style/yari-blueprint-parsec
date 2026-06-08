package blueprint;

import java.util.List;
import java.util.function.Function;

import com.easyparsingapi.yari.parsec.ApiParser;
import com.easyparsingapi.yari.parsec.OperatorTable;
import com.easyparsingapi.yari.parsec.Parser;
import com.easyparsingapi.yari.parsec.Parser.ResultContext;
import com.easyparsingapi.yari.parsec.Parsers;
import com.easyparsingapi.yari.parsec.Scanners;
import com.easyparsingapi.yari.parsec.Terminals;
import com.easyparsingapi.yari.parsec.Token;
import com.easyparsingapi.yari.parsec.Tokens;
import com.easyparsingapi.yari.parsec.functors.MapInfix;
import com.easyparsingapi.yari.parsec.functors.MapOperator;

import blueprint.ast.BlockNode;
import blueprint.ast.DeclarationNode;
import blueprint.ast.ErrorNode;
import blueprint.ast.FunctionNode;
import blueprint.ast.IdentifierNode;
import blueprint.ast.InfixNode;
import blueprint.ast.IntegerNode;
import blueprint.ast.Node;
import blueprint.ast.OperatorNode;
import blueprint.ast.PrefixNode;
import blueprint.ast.SignatureNode;

public class ProgramParser {

    /*
     * 
     * CONFIG
     * 
     */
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
    
    /*
     * 
     * TOKENIZER
     * 
     */
    static Parser<Void> delimiter = Parsers.or(Scanners.lineComment("//"), 
                                               Scanners.WHITESPACES)
                                           .skipMany();
    
    static Terminals terminals = Terminals.operators("=", "{", "}", "(", ")", 
                                                     ";", ",", 
                                                     "-", "+", "*", "/")
                                          .words(Scanners.IDENTIFIER)
                                          .keywords("function", "String", "Integer")
                                          .build();
    
    static Parser<?> tokenizer = Parsers.or(Scanners.INTEGER
                                                    .map(Tokens::integerLiteral), 
                                            terminals.tokenizer());

    /*
     * 
     * PARSER
     * 
     */
    static Parser<IdentifierNode> identifierParser = Terminals.identifier()
                                                              .map(IdentifierNode::new)
                                                              .label("identifier");
    
    static Parser<IntegerNode> integerParser = Terminals.IntegerLiteral.PARSER
                                                        .map(Integer::parseInt)
                                                        .map(IntegerNode::new)
                                                        .label("integer");
    
    static Parser<Node> operationParser;
    static {
        Parser.Reference<Node> reference = Parser.newReference();
        Parser<Node> operationOperand = Parsers.or(integerParser,
                                                   identifierParser,
                                                   reference.lazy()
                                                            .between(terminals.token("("), 
                                                                     terminals.token(")")));
        Parser<Node> operatorTable = new OperatorTable<Node>()
            .prefix(terminals.token("-")
                             .map(Token::toString)
                             .map(OperatorNode::new)
                             .map(prefix -> MapOperator.map(prefix, operand -> new PrefixNode(prefix, operand))), 
                    30)
            .infixl(Parsers.or(terminals.token("*"), 
                               terminals.token("/"))
                           .map(Token::toString)
                           .map(OperatorNode::new)
                           .map(operator -> MapInfix.map(operator, (left, right) -> new InfixNode(left, operator, right))), 
                    20)
            .infixl(Parsers.or(terminals.token("+"), 
                               terminals.token("-"))
                           .map(Token::toString)
                           .map(OperatorNode::new)
                           .map(operator -> MapInfix.map(operator, (left, right) -> new InfixNode(left, operator, right))),
                    10)
            .buildMap(operationOperand);
        reference.set(operatorTable);
        operationParser = reference.lazy().label("operation");
    }
    
    static Parser<DeclarationNode> declarationParser = 
        Parsers.sequence(Parsers.or(terminals.token("String"), 
                                    terminals.token("Integer"))
                                .map(Object::toString)
                                .map(IdentifierNode::new),
                         identifierParser,
                         terminals.token("=")
                                  .next(operationParser),
                         DeclarationNode::new)
               .label("declaration");
    
    static Parser<FunctionNode> functionParser = 
            Parsers.sequence(terminals.token("function")
                                      .next(identifierParser),
                             identifierParser.<Node>cast()
                                             .sepByBetween((a, b, c) -> new ErrorNode(a.getFailureMessage(), c, b), 
                                                           terminals.token(","),  
                                                           Parsers.never(),
                                                           Parsers.or(terminals.token(";"), 
                                                                      terminals.token("{").peek()),
                                                           terminals.token(","), 
                                                           terminals.token("("),
                                                           terminals.token(")"))
                                             .map(SignatureNode::new),
                             declarationParser.followedBy(terminals.token(";").optional())
                                              .<Node>cast()
                                              .manyBetween((a, b, c) -> new ErrorNode(a.getFailureMessage(), c, b), 
                                                           terminals.token(";"),  
                                                           Parsers.never(),
                                                           Parsers.never(),
                                                           terminals.token("{"), 
                                                           terminals.token("}"))
                                              .map(BlockNode::new),
                             FunctionNode::new)
                 .label("function");
    
    static Parser<List<Node>> unitParser = Parsers.or(declarationParser, 
                                                      functionParser)
                                                  .followedBy(terminals.token(";")
                                                                       .optional())
                                                  .many()
                                                  .label("unit");
    
}
