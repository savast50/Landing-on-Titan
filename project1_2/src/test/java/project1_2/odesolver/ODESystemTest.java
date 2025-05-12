package project1_2.odesolver;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import project1_2.odesolver.ODESystem.ASTFunction;
import project1_2.odesolver.ODESystem.Function;

public class ODESystemTest {

    private ODESystem odeSystem;
    private ASTFunction.Expr constOne, constTwo, varY0, varY1, timeT, paramP0;

    @BeforeEach
    void setUp() {
        odeSystem = new ODESystem();
        // Reusable AST nodes for constructing test expressions.
        ASTFunction dummyAstFunc = odeSystem.new ASTFunction(null); 
        constOne = dummyAstFunc.new Constant(1.0);
        constTwo = dummyAstFunc.new Constant(2.0);
        varY0 = dummyAstFunc.new DependentVariable(0); 
        varY1 = dummyAstFunc.new DependentVariable(1); 
        timeT = dummyAstFunc.new Time();
        paramP0 = dummyAstFunc.new Parameter(0); 
    }

    @Test
    void testAddAndGetNames() {
        String[] varNames = {"x", "y"};
        String[] paramNames = {"k", "m"};
        odeSystem.setNames(varNames, paramNames);
        assertArrayEquals(varNames, odeSystem.getVariableNames());
        assertArrayEquals(paramNames, odeSystem.getParamNames());
    }

    @Test
    void testSetAndUseParametersInEval() {
        // Test: y' = p0 * y
        ASTFunction astFunc = odeSystem.new ASTFunction(null); 
        ASTFunction.Expr expr = astFunc.new BOperator(paramP0, varY0, ASTFunction.BOperator.Type.MUL);
        astFunc.expr = expr;
        
        odeSystem.addAST(astFunc);
        odeSystem.setNames(new String[]{"y"}, new String[]{"p0"});
        
        double[] y_val = {10.0}; 
        double t_val = 0.0;
        
        // Parameter.eval returns 0 if params not set or ID out of bounds.
        assertEquals(0.0, astFunc.eval(t_val, y_val), 1e-9, "Eval with null params should use default for param.");

        double[] params = {0.5}; // p0 = 0.5
        odeSystem.setParams(params);
        assertEquals(5.0, astFunc.eval(t_val, y_val), 1e-9, "Eval with set params failed (0.5 * 10.0 = 5.0).");
    }

    @Test
    void testF_singleEquation_native() {
        // Test y' = -2*y using a native Java function.
        Function eq = (t, y) -> -2.0 * y[0];
        odeSystem.addAST(eq); 
        odeSystem.setNames(new String[]{"y"}, null);
        
        double t = 1.0;
        double[] y = {3.0};
        double[] result_f = odeSystem.f(t, y);

        assertNotNull(result_f);
        assertEquals(1, result_f.length);
        assertEquals(-6.0, result_f[0], 1e-9); // -2.0 * 3.0 = -6.0
    }

    @Test
    void testF_multipleEquations_AST() {
        // System: x' = y;  y' = -x - p0*y + t
        ASTFunction astFuncX, astFuncY;

        astFuncX = odeSystem.new ASTFunction(varY1); // x' = y (y is varY1)
        odeSystem.addAST(astFuncX);
        
        ASTFunction dummyAst = odeSystem.new ASTFunction(null); 
        ASTFunction.Expr negX = dummyAst.new UOperator(varY0, ASTFunction.UOperator.Type.NEG);
        ASTFunction.Expr p0_mul_y = dummyAst.new BOperator(paramP0, varY1, ASTFunction.BOperator.Type.MUL);
        ASTFunction.Expr negX_minus_p0y = dummyAst.new BOperator(negX, p0_mul_y, ASTFunction.BOperator.Type.SUB);
        ASTFunction.Expr finalExprY = dummyAst.new BOperator(negX_minus_p0y, timeT, ASTFunction.BOperator.Type.ADD); // y' = ((-x) - (p0*y)) + t
        
        astFuncY = odeSystem.new ASTFunction(finalExprY);
        odeSystem.addAST(astFuncY);

        odeSystem.setNames(new String[]{"x", "y"}, new String[]{"p0"});
        odeSystem.setParams(new double[]{0.1}); // p0 = 0.1

        double t_val = 2.0;
        double[] vars = {1.0, 0.5}; // x=1, y=0.5
        double[] result_f = odeSystem.f(t_val, vars);

        assertNotNull(result_f);
        assertEquals(2, result_f.length);

        assertEquals(0.5, result_f[0], 1e-9, "x' = y failed."); // x' = 0.5
        assertEquals(0.95, result_f[1], 1e-9, "y' = -x - p0*y + t failed."); // y' = -1.0 - 0.1*0.5 + 2.0 = 0.95
    }
    
    @Test
    void testParameterNode_outOfBounds() {
        // Test Parameter node behavior when paramID is out of bounds or params array is not set.
        ASTFunction astFunc = odeSystem.new ASTFunction(paramP0); 
        odeSystem.addAST(astFunc);
        odeSystem.setNames(new String[]{"y"}, new String[]{"p0"});

        assertEquals(0.0, astFunc.eval(0.0, new double[]{0.0}), 1e-9, "Parameter eval should be 0 if params not set.");

        odeSystem.setParams(new double[]{}); // Empty params array
        assertEquals(0.0, astFunc.eval(0.0, new double[]{0.0}), 1e-9, "Parameter eval should be 0 if paramID out of bounds.");
    }
}
