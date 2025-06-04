package project1_2.odesolver;

import java.util.ArrayList;
import java.util.Arrays;

public class ODESystem {
    ArrayList<Function> equations = new ArrayList<>();
    double[] params = null;

    String[] variableNames;
    String[] paramNames;

    public ODESystem(){}
    public ODESystem(Function[] equations){
        this.equations = new ArrayList<>(Arrays.asList(equations));
    }
    public void addAST(Function eq){
        this.equations.add(eq);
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
        double[] output = new double[equations.size()];
        for (int i = 0; i < equations.size(); i++){
            output[i] = equations.get(i).eval(t, y);
        }
        return output;
    }
    public interface Function{
        public double eval(double t, double[] y);
    }
    public class NativeFunction implements Function{
        ODEFunction f;
        public NativeFunction(ODEFunction f){
            this.f = f;
        }
        @Override
        public double eval(double t, double[] y){
            return f.eval(t, y);
        }

        @FunctionalInterface
        public interface ODEFunction{
            double eval(double t, double[] y);
        }
    }
    public class ASTFunction implements Function{
        Expr expr;
    
        public ASTFunction(Expr expr){
            this.expr = expr;
        }
        @Override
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
                EXP,
                SIN,
                COS,
                LOG,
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
                    case EXP:
                        return Math.exp(expr.eval(t,y));
                    case SIN:
                        return Math.sin(expr.eval(t,y));
                    case COS:
                        return Math.cos(expr.eval(t,y));
                    case LOG:{
                        double a = expr.eval(t, y);
                        if (a > 0){
                            return Math.log(a);
                        }
                        else{
                            return 0;
                        }
                    }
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
