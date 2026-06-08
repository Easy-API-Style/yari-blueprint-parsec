package blueprint;

import static blueprint.ProgramParser.delimiter;
import static blueprint.ProgramParser.tokenizer;
import static blueprint.ProgramParser.unitParser;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.easyparsingapi.yari.parsec.ApiParser;
import com.easyparsingapi.yari.parsec.Token;
import com.easyparsingapi.yari.parsec.Tokens.Fragment;

import blueprint.ast.Node;

public class Main_3 {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(Main_3.class);

    public static void main(String[] args) {
        String source = """
            function fct_1(p_1, +, p_2) {
                Integer var_1 = var_2;
                // here ErrorNode, managed with .manyBetwee(...)
                abc xyz;
                // comment
                String var_3 = var_4 + 10 * (var_5 / 8);
            }
            Integer var_6 = 33;
            // here throw exception
            efg hij;
        """;
        
        LOGGER.info("tokens:");
        List<Token> tokens = ApiParser.lex(tokenizer, delimiter, source);
        for (Token token : tokens) {
            Fragment fragment = (Fragment) token.value();
            LOGGER.info("   {} [{}]", fragment, fragment.tag());
        }
        
        LOGGER.info("program:");
        List<Node> program = ApiParser.parse(unitParser, tokenizer, delimiter, source);
        for (Node node : program) {
            node.astStream()
                .forEach(n -> LOGGER.info("   {}", n));
        }
    }
    
}
