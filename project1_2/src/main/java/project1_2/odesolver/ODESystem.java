package project1_2.odesolver;

public class ODESystem {
    AST[] equations;
    double[] params = null;

    String[] variableNames;
    String[] paramNames;

    public ODESystem(AST[] equations){
        this.equations = equations;
    }
    public String[] getVariableNames(){
        return this.variableNames;
    } 
    public String[] getParamNames(){
        return this.paramNames;
    } 
    public void setNames(String[] variableNames, String[] paramNames){
        this.variableNames = variableNames;
        this.paramNames = paramNames;
    }
    public void setParams(double[] params){
        this.params = params;
    }

    public class ODE{
        int variableID;
    }

    public double[] f(double t, double[] y){
        double[] output = new double[equations.length];
        for (int i = 0; i < equations.length; i++){
            output[i] = equations[i].expr.eval(t, y);
        }
        return output;
    }

    public class AST {
        Expr expr;
    
        public AST(Expr expr){
            this.expr = expr;
        }
        public double eval(double t, double[] y){
            return this.expr.eval(t, y);
        }
        abstract class Expr{
            public abstract double eval(double t, double[] y);
        }
        public class Constant extends Expr{
            double value;
            public Constant(double value){
                this.value = value;
            }
            @Override
            public double eval(double t, double[] y){
                return value;
            }
        }
        public class Parameter extends Expr{
            int parameterID;
            public Parameter(int parameterID){
                this.parameterID = parameterID;
            }
            @Override
            public double eval(double t, double[] y){
                if (ODESystem.this.params == null || parameterID >= ODESystem.this.params.length){
                    return 0;
                }
                else{
                    return ODESystem.this.params[parameterID];
                }
            }
        }
        public class Time extends Expr{
            @Override
            public double eval(double t, double[] y){
                return t;
            }
        }
        public class DependentVariable extends Expr{
            int variableID;
            public DependentVariable(int variableID){
                this.variableID = variableID;
            }
            @Override
            public double eval(double t, double[] y){
                return y[variableID];
            }
        }
        public class IndependentVariable extends Expr{
            @Override
            public double eval(double t, double[] y){
                return t;
            }
        }
        public class UOperator extends Expr{ //unary operator
            Expr expr;
            Type type;
            public enum Type{
                SQRT,
                ABS,
                NEG,
            }
            public UOperator(Expr expr, Type type){
                this.expr = expr;
                this.type = type;
            }
            @Override
            public double eval(double t, double[] y){
                switch (type){
                    case SQRT:
                        return Math.sqrt(expr.eval(t, y));
                    case ABS:
                        return Math.abs(expr.eval(t, y));
                    case NEG:
                        return -expr.eval(t, y);
                    default:
                        throw new UnsupportedOperationException();
                }
            }
        }
        public class BOperator extends Expr{ //binary operator
            Expr left;
            Expr right;
            Type type;
            public enum Type{
                ADD, // +
                SUB, // -
                MUL, // *
                DIV, // /
                POW, // ^
            }
            public BOperator(Expr left, Expr right, Type type){
                this.left = left;
                this.right = right;
                this.type = type;
            }
            @Override
            public double eval(double t, double[] y){
                switch (type){
                    case ADD:
                        return left.eval(t, y) + right.eval(t, y);
                    case SUB:
                        return left.eval(t, y) - right.eval(t, y);
                    case MUL:
                        return left.eval(t, y) * right.eval(t, y);
                    case DIV:
                        return left.eval(t, y) / right.eval(t, y);
                    case POW:
                        return Math.pow(left.eval(t, y), right.eval(t, y));
                    default:
                        throw new UnsupportedOperationException();
                }
            }
        }
    }
    
}
