package project1_2.odesolver;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import project1_2.odesolver.ODEParser.ParseError;
import project1_2.odesolver.ODEParser.Token;
import project1_2.odesolver.ODESystem.ASTFunction;

public class ODEParserTest {

    private ODEParser parser = new ODEParser();

    // Helper to convert Token array to List of Strings for easier comparison
    private List<String> tokensToStringList(Token[] tokens) {
        if (tokens == null) return null;
        return Arrays.stream(tokens).map(Token::getValue).collect(Collectors.toList());
    }
    
    // Helper to convert Token array to List of Token.Type for easier comparison
    private List<Token.Type> tokensToTypeList(Token[] tokens) {
        if (tokens == null) return null;
        return Arrays.stream(tokens).map(t -> t.type).collect(Collectors.toList());
    }

    @Test
    void testTokenize_simpleExpression() throws ParseError {
        String expr = "y' = y + t - 5 * k";
        Token[] tokens = parser.tokenize(expr);
        
        List<String> expectedValues = List.of("y", "'", "=", "y", "+", "t", "-", "5", "*", "k");
        List<Token.Type> expectedTypes = List.of(
            Token.Type.IDENTIFIER, Token.Type.DERIVATIVE, Token.Type.EQ, Token.Type.IDENTIFIER,
            Token.Type.OPERATOR, Token.Type.IDENTIFIER, Token.Type.OPERATOR, Token.Type.NUM,
            Token.Type.OPERATOR, Token.Type.IDENTIFIER
        );
        
        assertEquals(expectedValues, tokensToStringList(tokens));
        assertEquals(expectedTypes, tokensToTypeList(tokens));
    }

    @Test
    void testTokenize_withFunctionsAndParentheses() throws ParseError {
        String expr = "x' = abs ( -y ) + sqrt ( k*k )";
        Token[] tokens = parser.tokenize(expr);

        List<String> expectedValues = List.of("x", "'", "=", "abs", "(", "-", "y", ")", "+", "sqrt", "(", "k", "*", "k", ")");
        List<Token.Type> expectedTypes = List.of(
            Token.Type.IDENTIFIER, Token.Type.DERIVATIVE, Token.Type.EQ, Token.Type.FUNCTION,
            Token.Type.PAREN, Token.Type.OPERATOR, Token.Type.IDENTIFIER, Token.Type.PAREN, Token.Type.OPERATOR,
            Token.Type.FUNCTION, Token.Type.PAREN, Token.Type.IDENTIFIER, Token.Type.OPERATOR, Token.Type.IDENTIFIER, Token.Type.PAREN
        );
        assertEquals(expectedValues, tokensToStringList(tokens));
        assertEquals(expectedTypes, tokensToTypeList(tokens));
    }
    
    @Test
    void testShuntingYard_simple() throws ParseError {
        ODEParser.ShuntingYard sy = parser.new ShuntingYard();
        Token[] inputTokens = { // "a + b * c"
            parser.new Token(Token.Type.IDENTIFIER, "a"),
            parser.new Token(Token.Type.OPERATOR, "+"),
            parser.new Token(Token.Type.IDENTIFIER, "b"),
            parser.new Token(Token.Type.OPERATOR, "*"),
            parser.new Token(Token.Type.IDENTIFIER, "c")
        };
        Token[] rpnTokens = sy.toRPN(inputTokens, 0);
        List<String> expectedRPNValues = List.of("a", "b", "c", "*", "+"); // Expected: a b c * +
        assertEquals(expectedRPNValues, tokensToStringList(rpnTokens));
    }

    @Test
    void testShuntingYard_withParentheses() throws ParseError {
        ODEParser.ShuntingYard sy = parser.new ShuntingYard();
        Token[] inputTokens = { // "(a + b) * c"
            parser.new Token(Token.Type.PAREN, "("),
            parser.new Token(Token.Type.IDENTIFIER, "a"),
            parser.new Token(Token.Type.OPERATOR, "+"),
            parser.new Token(Token.Type.IDENTIFIER, "b"),
            parser.new Token(Token.Type.PAREN, ")"),
            parser.new Token(Token.Type.OPERATOR, "*"),
            parser.new Token(Token.Type.IDENTIFIER, "c")
        };
        Token[] rpnTokens = sy.toRPN(inputTokens, 0);
        List<String> expectedRPNValues = List.of("a", "b", "+", "c", "*"); // Expected: a b + c *
        assertEquals(expectedRPNValues, tokensToStringList(rpnTokens));
    }
    
    @Test
    void testShuntingYard_unaryMinus() throws ParseError {
        ODEParser.ShuntingYard sy = parser.new ShuntingYard();
        // Input for ShuntingYard for expression "-a+b"
        // Tokenizer identifies leading/contextual '-' as UOPERATOR.
        Token[] inputTokensForSY = { 
            parser.new Token(Token.Type.OPERATOR, "-"), 
            parser.new Token(Token.Type.IDENTIFIER, "a"),
            parser.new Token(Token.Type.OPERATOR, "+"),
            parser.new Token(Token.Type.IDENTIFIER, "b")
        };
        // ShuntingYard itself re-classifies OPERATOR "-" to UOPERATOR if contextually appropriate.
        Token[] rpnTokens = sy.toRPN(inputTokensForSY, 0);
        List<String> expectedRPNValues = List.of("a", "-", "b", "+"); // Expected: a (unary)- b +
        assertEquals(expectedRPNValues, tokensToStringList(rpnTokens));
        assertEquals(Token.Type.UOPERATOR, rpnTokens[1].type, "Unary minus should be UOPERATOR type in RPN.");
    }

    @Test
    void testParse_simpleODE_singleVariable() throws ParseError {
        String[] odeStrings = {"y' = -0.5 * y"};
        ODESystem system = parser.parse(odeStrings);

        assertNotNull(system);
        assertEquals(1, system.equations.size());
        assertArrayEquals(new String[]{"y"}, system.getVariableNames());
        assertEquals(0, system.getParamNames().length); // No parameters like 'k'

        ASTFunction astFunc = (ASTFunction) system.equations.get(0);
        double[] y_val = {2.0}; // y = 2
        // Expected: -0.5 * 2.0 = -1.0
        assertEquals(-1.0, astFunc.eval(0.0, y_val), 1e-9);
    }

    @Test
    void testParse_twoVariables_withParams() throws ParseError {
        String[] odeStrings = {
            "x' = a * x - b * x * y",
            "y' = c * x * y - d * y"
        };
        ODESystem system = parser.parse(odeStrings);
        assertNotNull(system);
        assertEquals(2, system.equations.size());
        assertArrayEquals(new String[]{"x", "y"}, system.getVariableNames());
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, system.getParamNames()); // Order of appearance

        ASTFunction astFuncX = (ASTFunction) system.equations.get(0);
        double[] vars = {10.0, 2.0}; // x=10, y=2
        double[] params = {0.1, 0.02, 0.01, 0.2}; // a, b, c, d
        system.setParams(params);
        
        // x' = 0.1*10 - 0.02*10*2 = 1 - 0.4 = 0.6
        assertEquals(0.6, astFuncX.eval(0.0, vars), 1e-9);
        
        ASTFunction astFuncY = (ASTFunction) system.equations.get(1);
        // y' = 0.01*10*2 - 0.2*2 = 0.2 - 0.4 = -0.2
        assertEquals(-0.2, astFuncY.eval(0.0, vars), 1e-9);
    }
    
    @Test
    void testParse_withFunctionCall() throws ParseError {
        String[] odeStrings = {"z' = sqrt(z) + abs(-k)"};
        ODESystem system = parser.parse(odeStrings);
        assertNotNull(system);
        assertEquals(1, system.equations.size());
        assertArrayEquals(new String[]{"z"}, system.getVariableNames());
        assertArrayEquals(new String[]{"k"}, system.getParamNames());

        ASTFunction astFunc = (ASTFunction) system.equations.get(0);
        double[] z_val = {4.0};
        double[] params = {3.0}; // k=3
        system.setParams(params);
        // z' = sqrt(4) + abs(-3) = 2 + 3 = 5
        assertEquals(5.0, astFunc.eval(0.0, z_val), 1e-9);
    }

    @Test
    void testParse_syntaxError_missingOperand() {
        String[] odeStrings = {"x' = x * "};
        ParseError e = assertThrows(ParseError.class, () -> parser.parse(odeStrings));
        assertTrue(e.toString().contains("Missing operands") || e.toString().contains("Extra operator"));
    }
    
    @Test
    void testParse_syntaxError_mismatchedParentheses() {
        String[] odeStrings = {"x' = (x + y"};
        ParseError e = assertThrows(ParseError.class, () -> parser.parse(odeStrings));
        assertTrue(e.toString().contains("Mismatched parentheses"));
    }

    @Test
    void testParse_syntaxError_invalidEquationStart() {
        String[] odeStrings = {"= x + y"};
        ParseError e = assertThrows(ParseError.class, () -> parser.parse(odeStrings));
        assertTrue(e.toString().contains("First element of the equation should be a variable"));
    }
    
    @Test
    void testParse_syntaxError_missingDerivativeSign() {
        String[] odeStrings = {"x = x + y"};
        ParseError e = assertThrows(ParseError.class, () -> parser.parse(odeStrings));
        assertTrue(e.toString().contains("A derivative sign (\') should come after the variable"));
    }

    @Test
    void testParse_syntaxError_missingEqualsSign() {
        String[] odeStrings = {"x' x + y"};
        ParseError e = assertThrows(ParseError.class, () -> parser.parse(odeStrings));
        assertTrue(e.toString().contains("The equals sign (\"=\") should come after"));
    }
    
    @Test
    void testParse_syntaxError_emptyExpressionAfterEquals() {
        String[] odeStrings = {"x' = "};
        ParseError e = assertThrows(ParseError.class, () -> parser.parse(odeStrings));
        assertTrue(e.toString().contains("An expression should come after the equals sign"));
    }
}
