package project1_2.odesolver;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import project1_2.odesolver.ODESystem.Function;
import project1_2.odesolver.ODESystem.ASTFunction;
import project1_2.odesolver.ODESystem.ASTFunction.BOperator;
import project1_2.odesolver.ODESystem.ASTFunction.Expr;
import project1_2.odesolver.ODESystem.ASTFunction.UOperator;

public class ODEParser {
    HashMap<String, Integer> variables = new HashMap<>();
    HashMap<String, Integer> parameters = new HashMap<>();
    ODESystem odeSystem;
    public class ParseError extends Exception{
        String message;
        int eqID;
        public ParseError(String message, int eqID){
            this.message = message;
            this.eqID = eqID;
        }
        @Override
        public String toString(){
            return "Error in equation # " + (eqID+1) + ": " + message;
        }
    }
    public Function parseAnalyticSolution(String str) throws ParseError{
        odeSystem = new ODESystem();
        Token[] tokens = tokenize(str);
        ShuntingYard shuntingYard = new ShuntingYard();
        Token[] rpnTokens = shuntingYard.toRPN(tokens, 0);
        return buildAST(rpnTokens, 0);
    }
    public ODESystem parse(String[] strs) throws ParseError{
        variables.clear();
        parameters.clear();
        odeSystem = new ODESystem();

        Token[][] tokensRPN = new Token[strs.length][];
        for (int i = 0; i < strs.length; i++){
            //Format: IDENTIFIER DERIVATIVE EQ EXPR
            String str = strs[i];
            Token[] tokens = tokenize(str);
            if (tokens.length > 0){
                if (tokens[0].type != Token.Type.IDENTIFIER){
                    throw new ParseError("First element of the equation should be a variable!", i);
                }
                if (variables.containsKey(tokens[0].getValue())){
                    throw new ParseError("Repeated variable: " + tokens[0].getValue(), i);
                }
                variables.put(tokens[0].getValue(), i);
            }
            else{
                throw new ParseError("Empty expression!", i);
            }
            if (tokens.length > 1){
                if (tokens[1].type != Token.Type.DERIVATIVE){
                    throw new ParseError("A derivative sign (\') should come after the variable!", i);
                }
            }
            else{
                throw new ParseError("A derivative sign (\') should come after the variable!", i);
            }
            if (tokens.length > 2){
                if (tokens[2].type != Token.Type.EQ){
                    throw new ParseError("The equals sign (\"=\") should come after the variable and derivative!", i);
                }
            }
            else{
                throw new ParseError("The equals sign (\"=\") should come after the variable and derivative!", i);
            }
            if (tokens.length == 3){
                throw new ParseError("An expression should come after the equals sign", i);
            }

            //Now it's time to parse the actual expression.
            Token[] exprTokens = Arrays.copyOfRange(tokens, 3, tokens.length);

            ShuntingYard shuntingYard = new ShuntingYard();

            tokensRPN[i] = shuntingYard.toRPN(exprTokens, i);
            //Now, we have the tokens in RPN. We're gonna need to build an AST from this, at the same time checking for errors.
        }
        int parameterCounter = 0;
        for (int i = 0; i < tokensRPN.length; i++){
            for (int j = 0; j < tokensRPN[i].length; j++){
                Token token = tokensRPN[i][j];
                if (token.type == Token.Type.IDENTIFIER){
                    if (!token.getValue().equals("t")){
                        if (!variables.containsKey(token.getValue())){
                            if (!parameters.containsKey(token.getValue())){
                                parameters.put(token.getValue(), parameterCounter);
                                parameterCounter += 1;
                            }
                        }
                    }
                }
            }
        }
        for (int i = 0; i < strs.length; i++){
            odeSystem.addAST(buildAST(tokensRPN[i], i));
        }
        String[] variableNames = new String[variables.size()];
        String[] paramNames = new String[parameters.size()];
        for (Map.Entry<String, Integer> entry : variables.entrySet()) {
            variableNames[entry.getValue()] = entry.getKey();
        }
        for (Map.Entry<String, Integer> entry : parameters.entrySet()) {
            paramNames[entry.getValue()] = entry.getKey();
        }

        odeSystem.setNames(variableNames, paramNames);
        return odeSystem;
    }
    Function buildAST(Token[] tokens, int eqID) throws ParseError{
        ASTFunction ast = odeSystem.new ASTFunction(null);
        Stack<ASTFunction.Expr> stack = new Stack<>();
        for (int i = 0; i < tokens.length; i++){
            Token token = tokens[i];
            if (token.isNumber()){
                if (token.type == Token.Type.NUM){
                    stack.push(ast.new Constant(Double.parseDouble(token.getValue())));
                }
                else if (variables.containsKey(token.getValue())){
                    stack.push(ast.new DependentVariable(variables.get(token.getValue())));
                }
                else{
                    if (token.getValue().equals("t")){
                        stack.push(ast.new Time());
                    }
                    else{
                        stack.push(ast.new Parameter(parameters.get(token.getValue())));
                    }
                }
            }
            else if (token.isOperator()){
                if (token.type == Token.Type.UOPERATOR){
                    //Unary operator
                    if (stack.isEmpty()){
                        throw new ParseError("Syntax Error: Missing operand for unary operator " + token.getValue() + ". Ensure the operator is followed by a valid operand.", eqID);
                    }
                    Expr expr = stack.pop();
                    if (token.getValue().equals("-")){
                        stack.push(ast.new UOperator(expr, UOperator.Type.NEG));
                    }
                    else{
                        throw new ParseError("Internal error.", eqID);
                    }
                }
                else{
                    //Binary operator
                    if (stack.size() < 2){
                        throw new ParseError("Syntax Error: Missing operands for binary operator " + token.getValue() + ". Ensure the operator has both left and right operands.", eqID);
                    }
                    Expr right = stack.pop();
                    Expr left = stack.pop();
                    if (token.getValue().equals("+")){
                        stack.push(ast.new BOperator(left, right, BOperator.Type.ADD));
                    }
                    else if (token.getValue().equals("-")){
                        stack.push(ast.new BOperator(left, right, BOperator.Type.SUB));
                    }
                    else if (token.getValue().equals("*")){
                        stack.push(ast.new BOperator(left, right, BOperator.Type.MUL));
                    }
                    else if (token.getValue().equals("/")){
                        stack.push(ast.new BOperator(left, right, BOperator.Type.DIV));
                    }
                    else if (token.getValue().equals("^")){
                        stack.push(ast.new BOperator(left, right, BOperator.Type.POW));
                    }
                    else{
                        throw new ParseError("Internal error.", eqID);
                    }
                }
            }
            else if (token.isFunction()){
                Expr expr = stack.pop();
                if (token.getValue().equals("abs")){
                    stack.push(ast.new UOperator(expr, UOperator.Type.ABS));
                }
                else if (token.getValue().equals("sqrt")){
                    stack.push(ast.new UOperator(expr, UOperator.Type.SQRT));
                }
                else if (token.getValue().equals("exp")){
                    stack.push(ast.new UOperator(expr, UOperator.Type.EXP));
                }
                else if (token.getValue().equals("sin")){
                    stack.push(ast.new UOperator(expr, UOperator.Type.SIN));
                }
                else if (token.getValue().equals("cos")){
                    stack.push(ast.new UOperator(expr, UOperator.Type.COS));
                }
                else if (token.getValue().equals("log")){
                    stack.push(ast.new UOperator(expr, UOperator.Type.LOG));
                }
            }
        }
        if (stack.size() != 1){
            throw new ParseError("Syntax Error: Extra operator(s) or operand(s) remaining in the expression.", eqID);
        }
        ast.expr = stack.pop();
        return ast;
    }
    Token[] tokenize(String str) throws ParseError{
        Tokenizer tokenizer = new Tokenizer(str.toCharArray());
        return tokenizer.parse();
    }
    class Tokenizer{
        String str = "";
        char[] chars;
        ArrayList<Token> tokens = new ArrayList<Token>();
        Tokenizer(char[] chars){
            this.chars = chars;
        }
        Token[] parse() throws ParseError{
            for (int id = 0; id < chars.length; id++){
                parseChar(id);
            }
            finish();
            return tokens.toArray(new Token[0]);
        }
        void parseChar(int id){
            char c = chars[id];
            
            Token.Type tokenType = null;
            switch (c){
                case '=':
                    tokenType = Token.Type.EQ;
                    break;
                case '\'':
                    tokenType = Token.Type.DERIVATIVE;
                    break;
                case '(':
                case ')':
                    tokenType = Token.Type.PAREN;
                    break;
                case '+':
                case '-':
                case '*':
                case '/':
                case '^':
                    tokenType = Token.Type.OPERATOR;
                    break;
            }
            if (tokenType == null){
                if (Character.isWhitespace(c)){
                    pushStr();
                }
                else{
                    str += c;
                }
            }
            else{
                pushStr();
                tokens.add(new Token(tokenType, c + ""));
                str = "";
            }
        }
        void pushStr(){
            if (str == ""){
                return;
            }
            try {
                Double.parseDouble(str);
                tokens.add(new Token(Token.Type.NUM, str));
            } 
            catch (NumberFormatException e) {
                if (str.equals("abs") || str.equals("sqrt") || str.equals("exp")|| str.equals("sin")|| str.equals("cos")|| str.equals("log")){
                    tokens.add(new Token(Token.Type.FUNCTION, str));
                }
                else{
                    tokens.add(new Token(Token.Type.IDENTIFIER, str));
                }
            }

            str = "";
        }
        void finish(){
            pushStr();
        }
    }
    class Token{
        enum Type{
            IDENTIFIER,
            EQ,
            DERIVATIVE,
            OPERATOR,
            UOPERATOR,
            FUNCTION,
            PAREN,
            NUM,
        }
        Type type;
        String value;
        public Token(Type type, String value){
            this.type = type;
            this.value = value;
        }
        boolean isNumber(){
            return (type == Type.IDENTIFIER || type == Type.NUM);
        }
        boolean isOperator(){
            return type == Type.OPERATOR || type == Type.UOPERATOR;
        }
        boolean isFunction(){
            return type == Type.FUNCTION;
        }
        boolean isRightAssociative() {
            return value.equals("^"); // Exponentiation is right-associative
        }
        int getPrecedence(){
            switch (value) {
                case "+":
                case "-":
                    if (type == Type.OPERATOR){
                        return 1;
                    }
                    else if (type == Type.UOPERATOR){
                        return 4;
                    }
                case "*":
                case "/":
                    return 2;
                case "^":
                    return 3;
                case "sin":
                case "cos":
                case "abs":
                case "log":
                case "exp":
                    return 4;
                default:
                    return 0;
            }
        }
        String getValue(){
            return value;
        }
    }
    class ShuntingYard{
        Token[] toRPN(Token[] tokens, int eqID) throws ParseError{
            Stack<Token> operators = new Stack<>();
            List<Token> output = new ArrayList<>();
            for (int i = 0; i < tokens.length; i++){
                Token token = tokens[i];
                if (token.getValue().equals("-") || token.getValue().equals("+")) {
                    if (i == 0 || tokens[i - 1].getValue().equals("(") || tokens[i - 1].isOperator()) {
                        token.type = Token.Type.UOPERATOR;
                    }
                }

                if (token.isNumber()){
                    output.add(token);
                }
                else if (token.isOperator()) {
                    while (!operators.isEmpty() &&
                            operators.peek().isOperator() &&
                            ((token.isRightAssociative() && precedence(operators.peek()) > precedence(token)) ||
                             (!token.isRightAssociative() && precedence(operators.peek()) >= precedence(token)))) {
                        output.add(operators.pop());
                    }
                    operators.push(token);
                }
                else if (token.getValue().equals("(")) {
                    operators.push(token);
                }
                else if (token.getValue().equals(")")) {
                    while (!operators.isEmpty() && !operators.peek().getValue().equals("(")) {
                        output.add(operators.pop());
                    }
                    if (operators.isEmpty() || !operators.peek().getValue().equals("(")) {
                        throw new ParseError("Syntax error: Mismatched parentheses", eqID);
                    }
                    operators.pop();
                    if (!operators.isEmpty() && operators.peek().isFunction()) {
                        output.add(operators.pop());
                    }
                }
                else if (token.isFunction()) {
                    // abs  (  x  )
                    // 0    1  2
                    operators.push(token);
                    if (i + 1 < tokens.length){
                        if (!tokens[i+1].getValue().equals("(")){
                            throw new ParseError("Syntax error: Function \'" + token.getValue() + "\' must be followed by an opening parenthesis.", eqID);
                        }
                    }
                    else{
                        throw new ParseError("Syntax error: Function \'" + token.getValue() + "\' must be followed by an opening parenthesis.", eqID);
                    }
                    if (i + 2 < tokens.length){
                        if (tokens[i+2].getValue().equals(")")){
                            throw new ParseError("Syntax error: \'" + token.getValue() + "\' requires an argument inside parentheses.", eqID);
                        }
                    }
                    else{
                        
                        throw new ParseError("Syntax error: After \'" + token.getValue() + "\' an expression is required inside the parentheses.", eqID);
                    }
                    
                }
            }    
            while (!operators.isEmpty()) {
                Token operator = operators.pop();
                if (operator.getValue().equals("(") || operator.getValue().equals(")")) {
                    throw new ParseError("Syntax error: Mismatched parentheses", eqID);
                }
                output.add(operator);
            }
            return output.toArray(new Token[0]);
        }
        int precedence(Token token) {
            return token.getPrecedence();
        }
    }
    
    public static void main(String[] args){
        ODEParser parser = new ODEParser();
        try {
            parser.parse(new String[]{"S' = -k*S*I + mu * (1 - S)"});
        }
        catch (ParseError e){
            System.out.println("oops error: " + e.toString());
        }
    }
}
