package blueprint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.easyparsingapi.yari.parsec.ApiParser;
import com.easyparsingapi.yari.parsec.OperatorTable;
import com.easyparsingapi.yari.parsec.Parser;
import com.easyparsingapi.yari.parsec.Parsers;
import com.easyparsingapi.yari.parsec.Scanners;
import com.easyparsingapi.yari.parsec.Terminals;
import com.easyparsingapi.yari.parsec.functors.MapInfix;
import com.easyparsingapi.yari.parsec.functors.MapOperator;

public class Main_4 {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main_4.class);
    
    public static void main(String[] args) {
        Terminals terms = Terminals.operators("+", "-", "*", "/", "(", ")");
        
        Parser<Integer> NUMBER = Terminals.IntegerLiteral.PARSER.map(Integer::parseInt);

        Parser<Integer> atom = NUMBER.or(Parsers.between(terms.token("("), NUMBER, terms.token(")")));

        Parser<Integer> expr = new OperatorTable<Integer>()
            .prefix(terms.token("-").retn(MapOperator.map("-", (Integer n) -> -n)), 100)
            .infixl(terms.token("*").retn(MapInfix.map("*", (Integer a, Integer b) -> a * b)), 20)
            .infixl(terms.token("/").retn(MapInfix.map("/", (Integer a, Integer b) -> a / b)), 20)
            .infixl(terms.token("+").retn(MapInfix.map("+", (Integer a, Integer b) -> a + b)), 10)
            .infixl(terms.token("-").retn(MapInfix.map("-", (Integer a, Integer b) -> a - b)), 10)
            .buildMap(atom);

        int result = ApiParser.parse(expr,
                                     Parsers.or(terms.tokenizer(), 
                                                Terminals.IntegerLiteral.TOKENIZER),
                                     Scanners.WHITESPACES.skipMany(),
                                     "2 + 3 * 4");  // → 14
        LOGGER.info("result: {}", result);
       
    }

}
