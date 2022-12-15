import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.w3c.dom.css.CSSImportRule;

import java.sql.SQLOutput;
import java.util.*;

public class SimpleLangChecker extends AbstractParseTreeVisitor<SimpleTypes> implements SimpleLangVisitor<SimpleTypes> {

    // Map of 'function name' to map of variables in that scope ('variable identifier' : 'type')
    private final Map<String, Map<String, SimpleTypes>> vars = new HashMap<>();

    private final Map<String, Map<String, SimpleTypes>> params = new HashMap<>();

    private Map<String, SimpleLangParser.DecContext> funcs = new HashMap<>();

    private String currentMethod;

    @Override
    public SimpleTypes visitProg(SimpleLangParser.ProgContext ctx) {
        SimpleLangParser.DecContext mainFunctionDec = null;
        boolean mainExists = false;

        // Loop through each method declaration in the program
        for (int i = 0; i < ctx.dec().size(); ++i) {
            if (ctx.dec(i).Idfr().getText().equals("main")) {
                mainFunctionDec = ctx.dec(i);
                mainExists = true;
            } else {
                visit(ctx.dec(i));
            }
        }
        // check main exists
        if (!mainExists && !mainFunctionDec.equals(null)) {
            throw new TypeException().noMainFuncError();
        }
        // get return type of (and visit) main function
        SimpleTypes mainReturnType = visit(mainFunctionDec);
        // check return type of main is an INT
        if (!mainReturnType.equals(SimpleTypes.INT)) {
            throw new TypeException().mainReturnTypeError();
        }
        return mainReturnType;




//        If any one of these conditions fail, your program will throw an instance of a custom RuntimeException class
//        that we provide. The exception should be caught by the main method in your Java code, which should then invoke
//        the report method of the exception like below:
//
//        try {
//        ...(run your type checker on the parse tree)...
//        } catch (TypeException ex) {
//            System.out.println(ex.report());
//        }
    }

    @Override
    public SimpleTypes visitDec(SimpleLangParser.DecContext ctx) {
        currentMethod = ctx.Idfr().getText();
        // function may have been visited already, so clear these:
        vars.remove(currentMethod);
        params.remove(currentMethod);

        // check if function already declared with this name
        String functionIdentifier = ctx.Idfr().getText();
        if (vars.containsKey(functionIdentifier)) {
            throw new TypeException().duplicatedFuncError();
        } else {
            // Otherwise add the function to the map
            vars.put(functionIdentifier, new HashMap<String, SimpleTypes>());
        }

        // Also add the function to the params map if it is not already on there
        if (!params.containsKey(functionIdentifier)) {
            params.put(functionIdentifier, new HashMap<String, SimpleTypes>());
        }

        // Add to functions map if not already included
        if (!funcs.containsKey(functionIdentifier)) {
            funcs.put(functionIdentifier, ctx);
        }

        // Visit parameter declarations for the function
        visit(ctx.vardec());

        // check if type of returned value matches functions declared return type
        SimpleTypes declaredReturnType = visit(ctx.type());
        SimpleTypes actualReturnType = visit(ctx.body());
        if (declaredReturnType != actualReturnType) {
            throw new TypeException().functionBodyError();
        }

        return actualReturnType;
    }

    @Override
    public SimpleTypes visitVardec(SimpleLangParser.VardecContext ctx) {
        // for each type, identifier in the parameters declared...
        for (int i = 0; i < ctx.Idfr().size(); ++i) {
            String identifier = ctx.Idfr(i).getText();
            SimpleTypes type = visit(ctx.type(i));

            // check if duplicated parameters
            if (vars.get(currentMethod).containsKey(identifier)) {
                throw new TypeException().duplicatedVarError();
            }
            // check if parameter names clash with function name
            if (vars.containsKey(identifier)) {
                throw new TypeException().clashedVarError();
            }
            // check parameters are not unit type
            if (type.equals(SimpleTypes.UNIT)) {
                throw new TypeException().unitVarError();
            }
            // add variable to map
            vars.get(currentMethod).put(identifier, type);
            params.get(currentMethod).put(identifier, type);
        }
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitBody(SimpleLangParser.BodyContext ctx) {
        // for each type, identifier in the local variables declared...
        for (int i = 0; i < ctx.exp().size(); ++i) {
            String identifier = ctx.Idfr(i).getText();
            SimpleTypes type = visit(ctx.exp(i));

            // check if duplicated variable names, or variable name matches parameter name
            if (vars.get(currentMethod).containsKey(identifier) || params.get(currentMethod).containsKey(identifier)) {
                throw new TypeException().duplicatedVarError();
            }
            // check if local variable names clash with function name
            if (vars.containsKey(identifier)) {
                throw new TypeException().clashedVarError();
            }
            // check local variables are not unit type
            if (type.equals(SimpleTypes.UNIT)) {
                throw new TypeException().unitVarError();
            }
            // add variable to map
            vars.get(currentMethod).put(identifier, type);
        }

        // Then visit the rest of the function body and determine the return type
        SimpleTypes returnType = visit(ctx.ene());
        return returnType;
    }

    @Override
    public SimpleTypes visitBlock(SimpleLangParser.BlockContext ctx) {
        SimpleTypes returnType = null;
        for (int i = 0; i < ctx.exps.size(); ++i) {
            returnType = visit(ctx.exps.get(i));
        }
        return returnType;
    }

    @Override
    public SimpleTypes visitEne(SimpleLangParser.EneContext ctx) {
        SimpleTypes returnType = null;
        // Use the last type returned within the method body to be returned by the method
        for (int i = 0; i < ctx.exp().size(); ++i) {
            returnType = visit(ctx.exp(i));
        }
        return returnType;
    }

    @Override
    public SimpleTypes visitIdExpr(SimpleLangParser.IdExprContext ctx) {
        String identifier = ctx.Idfr().getText();
        // check if variable does not exist
        if (!vars.get(currentMethod).containsKey(identifier)) {
            throw new TypeException().undefinedVarError();
        }
        return vars.get(currentMethod).get(identifier);
    }

    @Override
    public SimpleTypes visitIntExpr(SimpleLangParser.IntExprContext ctx) {
        return SimpleTypes.INT;
    }

    @Override
    public SimpleTypes visitBoolExpr(SimpleLangParser.BoolExprContext ctx) {
        return SimpleTypes.BOOL;
    }

    @Override
    public SimpleTypes visitAssignExpr(SimpleLangParser.AssignExprContext ctx) {
        String identifier = ctx.Idfr().getText();
        SimpleTypes type = vars.get(currentMethod).get(identifier);
        SimpleTypes newValueType = visit(ctx.exp());

        // make sure variable already exists in order to assign its value
        if (!vars.get(currentMethod).containsKey(identifier)) {
            throw new TypeException().undefinedVarError();
        }
        // check if we are assigning a value of the right type
        if (!type.equals(newValueType)) {
            throw new TypeException().assignmentError();
        }
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitBinOpExpr(SimpleLangParser.BinOpExprContext ctx) {
        SimpleTypes operand1Type = visit(ctx.exp(0));
        SimpleTypes operand2Type = visit(ctx.exp(1));

        return switch (((TerminalNode) (ctx.binop().getChild(0))).getSymbol().getType()) {

            case SimpleLangParser.Eq -> {
                // check if operands are both INT or both BOOL
                if (operand1Type == SimpleTypes.INT && operand2Type == SimpleTypes.INT) {
                    yield SimpleTypes.BOOL;
                } else if (operand1Type == SimpleTypes.BOOL && operand2Type == SimpleTypes.BOOL) {
                    yield SimpleTypes.BOOL;
                }
                throw new TypeException().comparisonError();
            }
            case SimpleLangParser.Less, SimpleLangParser.LessEq, SimpleLangParser.Greater, SimpleLangParser.GreaterEq ->  {
                // check that both operands in arithmetic boolean expressions are of type INT
                if (operand1Type != SimpleTypes.INT || operand2Type != SimpleTypes.INT) {
                    throw new TypeException().logicalError();
                }
                yield SimpleTypes.BOOL;
            }
            case SimpleLangParser.Plus, SimpleLangParser.Minus, SimpleLangParser.Times, SimpleLangParser.Divide -> {
                // check that both operands in arithmetic expressions are of type INT
                if (operand1Type != SimpleTypes.INT || operand2Type != SimpleTypes.INT) {
                    throw new TypeException().arithmeticError();
                }
                yield SimpleTypes.INT;
            }
            case SimpleLangParser.And, SimpleLangParser.Or, SimpleLangParser.Xor -> {
                // check that both operands in boolean expressions are of type BOOL
                if (operand1Type != SimpleTypes.BOOL || operand2Type != SimpleTypes.BOOL) {
                    throw new TypeException().logicalError();
                }
                yield SimpleTypes.BOOL;
            }
            default -> {
                throw new RuntimeException("Shouldn't be here - wrong binary operator.");
            }
        };
    }

    @Override
    public SimpleTypes visitFuncExpr(SimpleLangParser.FuncExprContext ctx) {
        String functionIdentifier = ctx.Idfr().getText();
        // check if function exists
        if (!vars.containsKey(functionIdentifier)) {
            throw new TypeException().undefinedFuncError();
        }
        currentMethod = functionIdentifier;
        vars.get(currentMethod).clear();
        return visit(funcs.get(functionIdentifier));
    }

    @Override
    public SimpleTypes visitBlockExpr(SimpleLangParser.BlockExprContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public SimpleTypes visitIfExpr(SimpleLangParser.IfExprContext ctx) {
        SimpleTypes conditionType = visit(ctx.exp());
        SimpleTypes branch1Type = visit(ctx.block(0));
        SimpleTypes branch2Type = visit(ctx.block(1));

        // check condition is of type bool
        if (!conditionType.equals(SimpleTypes.BOOL)) {
            throw new TypeException().conditionError();
        }
        // check if the 'then' branch and 'else' branch have matching types
        if (!branch1Type.equals(branch2Type)) {
            throw new TypeException().branchMismatchError();
        }
        return branch1Type;
    }

    @Override
    public SimpleTypes visitWhileExpr(SimpleLangParser.WhileExprContext ctx) {
        // check condition is of type bool
        if (!visit(ctx.exp()).equals(SimpleTypes.BOOL)) {
            throw new TypeException().conditionError();
        }
        // visit while loop body
        visit(ctx.block());
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitRepeatExpr(SimpleLangParser.RepeatExprContext ctx) {
        // check condition is of type bool
        if (!visit(ctx.exp()).equals(SimpleTypes.BOOL)) {
            throw new TypeException().conditionError();
        }
        // visit repeat loop body
        visit(ctx.block());
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitPrintExpr(SimpleLangParser.PrintExprContext ctx) {
        // make sure expression is an int, space, or newline.
        SimpleTypes type = visit(ctx.exp());
        if (!type.equals(SimpleTypes.INT) && !ctx.exp().getText().equals("newline") && !ctx.exp().getText().equals("space")) {
            throw new TypeException().printError();
        }
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitSpaceExpr(SimpleLangParser.SpaceExprContext ctx) {
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitNewlineExpr(SimpleLangParser.NewlineExprContext ctx) {
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitSkipExpr(SimpleLangParser.SkipExprContext ctx) {
        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitArgs(SimpleLangParser.ArgsContext ctx) {
        // make sure the right number of arguments are being passed to a function
        if (ctx.exp().size() == params.get(currentMethod).size()) {
            throw new TypeException().argumentNumberError();
        }
        // check each argument is of the right type
        for (int i = 0; i < ctx.exp().size(); ++i) {
            if (!visit(ctx.exp(i)).equals(params.get(currentMethod).keySet().toArray()[i])) {
                throw new TypeException().argumentNumberError();
            }
        }

        return SimpleTypes.UNIT;
    }

    @Override
    public SimpleTypes visitEqBinop(SimpleLangParser.EqBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitLessBinop(SimpleLangParser.LessBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitGreaterBinop(SimpleLangParser.GreaterBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitLessEqBinop(SimpleLangParser.LessEqBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitGreaterEqBinop(SimpleLangParser.GreaterEqBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitPlusBinop(SimpleLangParser.PlusBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitMinusBinop(SimpleLangParser.MinusBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitTimesBinop(SimpleLangParser.TimesBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitDivideBinop(SimpleLangParser.DivideBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitAndBinop(SimpleLangParser.AndBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitOrBinop(SimpleLangParser.OrBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitXorBinop(SimpleLangParser.XorBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public SimpleTypes visitType(SimpleLangParser.TypeContext ctx) {
        if (ctx.getText().equals("int")) {
            return SimpleTypes.INT;
        } else if (ctx.getText().equals("bool")) {
            return SimpleTypes.BOOL;
        } else {
            return SimpleTypes.UNIT;
        }
    }
}
