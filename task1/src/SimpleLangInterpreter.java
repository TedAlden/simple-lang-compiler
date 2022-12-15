import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.*;

public class SimpleLangInterpreter extends AbstractParseTreeVisitor<Integer> implements SimpleLangVisitor<Integer> {

    // Map of 'function name' to map of variables in that scope ('variable identifier' : 'value')
    private final Map<String, Map<String, Integer>> vars = new HashMap<>();

    //
    private final Map<String, Map<String, Integer>> parameters = new HashMap<>();

    // The current function/method being visited
    private String currentMethod;

    private String callingMethod;

    // The args passed via commandline
    private String[] mainArgs;

    // Map of 'function name' to the part (body) of the tree corresponding to that function
    private Map<String, SimpleLangParser.BodyContext> functions = new HashMap<>();

    private boolean runMain = false;

    public Integer visitProgram(SimpleLangParser.ProgContext ctx, String[] args) {
        mainArgs = args;

        vars.put("main", new HashMap<String, Integer>());

        Integer mainReturnValue = null;
        SimpleLangParser.DecContext main = null;

        // Loop through each method declaration in the program
        for (int i = 0; i < ctx.dec().size(); ++i) {
            if (ctx.dec(i).Idfr().getText().equals("main")) {
                // If it's the main method, wait until after the other methods have been declared.
                main = ctx.dec(i);
            } else {
                // Otherwise, visit without saving the return value...
                visit(ctx.dec(i));
            }
        }
        mainReturnValue = visit(main);
        return mainReturnValue;
    }

    @Override
    public Integer visitProg(SimpleLangParser.ProgContext ctx) {
        return null;
    }

    @Override
    public Integer visitDec(SimpleLangParser.DecContext ctx) {
        if (!functions.containsKey(ctx.Idfr().getText())) {
            functions.put(ctx.Idfr().getText(), ctx.body());
        }

        // Visit the variable declarations for the method
        currentMethod = ctx.Idfr().getText();
        visit(ctx.vardec());

        // Only visit the function body (running the function) if it's the main function, or if they main function has
        // already been run - meaning this visit is probably from a funcExpr.
        if (ctx.Idfr().getText().equals("main") || runMain == true) {
            runMain = true;

            Integer returnValue = visit(ctx.body());


            return returnValue;
        } else {
            return null;
        }
    }

    @Override
    public Integer visitVardec(SimpleLangParser.VardecContext ctx) {
        Map variables = new HashMap<String, Integer>();

        for (int i = 0; i < ctx.Idfr().size(); ++i) {
            String identifier = ctx.Idfr(i).getText();
            Integer value = null;
            if (currentMethod.equals("main")) {
                value = Integer.parseInt(mainArgs[i]);
            }

            variables.put(identifier, value);

        }
        vars.put(currentMethod, variables);
        parameters.put(currentMethod, variables);

        return null;
    }

    @Override
    public Integer visitBody(SimpleLangParser.BodyContext ctx) {
        // When visiting function body, first check for any variables created
        for (int i = 0; i < ctx.exp().size(); ++i) {
            String identifier = ctx.Idfr(i).getText();
            Integer value = visit(ctx.exp(i));
            vars.get(currentMethod).put(identifier, value);
        }


        // Then visit the rest of the function body
        Integer returnValue = visit(ctx.ene());

        return returnValue;
    }

    @Override
    public Integer visitBlock(SimpleLangParser.BlockContext ctx) {
        Integer returnValue = null;
        for (int i = 0; i < ctx.exps.size(); ++i) {
            returnValue = visit(ctx.exps.get(i));
        }
        return returnValue;
    }

    @Override
    public Integer visitEne(SimpleLangParser.EneContext ctx) {
        Integer returnValue = null;
        for (int i = 0; i < ctx.exp().size(); ++i) {
            returnValue = visit(ctx.exp(i));
        }
        // Use the last value returned within the method body to be returned by the method
        return returnValue;
    }

    @Override
    public Integer visitIdExpr(SimpleLangParser.IdExprContext ctx) {
        String identifier = ctx.Idfr().getText();
        return vars.get(currentMethod).get(identifier);
    }

    @Override
    public Integer visitIntExpr(SimpleLangParser.IntExprContext ctx) {
        return Integer.parseInt(ctx.IntLit().getText());
    }

    @Override
    public Integer visitBoolExpr(SimpleLangParser.BoolExprContext ctx) {
        if (ctx.BoolLit().getText().equals("true")) {
            return 1;
        } else if (ctx.BoolLit().getText().equals("false")) {
            return 0;
        } else {
            throw new TypeException().logicalError();
        }
    }

    @Override
    public Integer visitAssignExpr(SimpleLangParser.AssignExprContext ctx) {
        String identifier = ctx.Idfr().getText();
        Integer value = visit(ctx.exp());
        vars.get(currentMethod).put(identifier, value);
        return null;
    }

    @Override
    public Integer visitBinOpExpr(SimpleLangParser.BinOpExprContext ctx) {
        Integer operand1 = visit(ctx.exp(0));
        Integer operand2 = visit(ctx.exp(1));

        switch (((TerminalNode) (ctx.binop().getChild(0))).getSymbol().getType()) {

            case SimpleLangParser.Eq -> {
                return ((operand1 == operand2) ? 1 : 0);
            }
            case SimpleLangParser.Less -> {
                return ((operand1 < operand2) ? 1 : 0);
            }
            case SimpleLangParser.Greater -> {
                return ((operand1 > operand2) ? 1 : 0);
            }
            case SimpleLangParser.LessEq -> {
                return ((operand1 <= operand2) ? 1 : 0);
            }
            case SimpleLangParser.GreaterEq -> {
                return ((operand1 >= operand2) ? 1 : 0);
            }
            case SimpleLangParser.Plus -> {
                return operand1 + operand2;
            }
            case SimpleLangParser.Minus -> {
                return operand1 - operand2;
            }
            case SimpleLangParser.Times -> {
                return operand1 * operand2;
            }
            case SimpleLangParser.Divide -> {
                return operand1 / operand2;
            }
            case SimpleLangParser.And -> {
                return operand1 & operand2;
            }
            case SimpleLangParser.Or -> {
                return operand1 | operand2;
            }
            case SimpleLangParser.Xor -> {
                return operand1 ^ operand2;
            }
            default -> {
                throw new RuntimeException("Shouldn't be here - wrong binary operator.");
            }
        }
    }

    @Override
    public Integer visitFuncExpr(SimpleLangParser.FuncExprContext ctx) {
        // Function Expression
        // Idfr LParen args RParen



        // Load variables first then visit the function


        callingMethod = currentMethod;
        currentMethod = ctx.Idfr().getText();


        visit(ctx.args());

        // Get return value by visiting function body
        Integer returnValue = visit(functions.get(currentMethod));

        currentMethod = callingMethod;
        return returnValue;
    }

    @Override
    public Integer visitBlockExpr(SimpleLangParser.BlockExprContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public Integer visitIfExpr(SimpleLangParser.IfExprContext ctx) {
        Integer returnValue = null;
        if (visit(ctx.exp()) > 0) {
            returnValue = visit(ctx.block(0));
        } else {
            returnValue = visit(ctx.block(1));
        }
        return returnValue;
    }

    @Override
    public Integer visitWhileExpr(SimpleLangParser.WhileExprContext ctx) {
        Integer returnValue = null;
        while (visit(ctx.exp()) > 0) {
            returnValue = visit(ctx.block());
        }
        return null;
    }

    @Override
    public Integer visitRepeatExpr(SimpleLangParser.RepeatExprContext ctx) {
        do {
            visit(ctx.block());
        } while (visit(ctx.exp()) > 0);
        return null;
    }

    @Override
    public Integer visitPrintExpr(SimpleLangParser.PrintExprContext ctx) {
        // check if newline
        if (ctx.exp().getText().equals("newline")) {
            System.out.println();
        } else if (ctx.exp().getText().equals("space")) {
            System.out.print(" ");
        } else {
            System.out.print(visit(ctx.exp()));
        }
        return null;
    }

    @Override
    public Integer visitSpaceExpr(SimpleLangParser.SpaceExprContext ctx) {
        return null;
    }

    @Override
    public Integer visitNewlineExpr(SimpleLangParser.NewlineExprContext ctx) {
        return null;
    }

    @Override
    public Integer visitSkipExpr(SimpleLangParser.SkipExprContext ctx) {
        return null;
    }

    @Override
    public Integer visitArgs(SimpleLangParser.ArgsContext ctx) {
        // The parameter names for this function
        Object[] params = parameters.get(currentMethod).keySet().toArray();

        // Match each parameter name to its value once visited
        for (int i = 0; i < ctx.exp().size(); ++i) {
            String argName = params[i].toString();

            String t = currentMethod;
            currentMethod = callingMethod;
            Integer argValue = visit(ctx.exp(i));

            currentMethod = t;
//            parameters.get(currentMethod).put(params[i].toString(), visit(ctx.exp(i)));

            vars.get(currentMethod).put(argName, argValue);
        }
        return null;
    }

    @Override
    public Integer visitEqBinop(SimpleLangParser.EqBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitLessBinop(SimpleLangParser.LessBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitGreaterBinop(SimpleLangParser.GreaterBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitLessEqBinop(SimpleLangParser.LessEqBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitGreaterEqBinop(SimpleLangParser.GreaterEqBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitPlusBinop(SimpleLangParser.PlusBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitMinusBinop(SimpleLangParser.MinusBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitTimesBinop(SimpleLangParser.TimesBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitDivideBinop(SimpleLangParser.DivideBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitAndBinop(SimpleLangParser.AndBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitOrBinop(SimpleLangParser.OrBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitXorBinop(SimpleLangParser.XorBinopContext ctx) {
        throw new RuntimeException("Should not be here!");
    }

    @Override
    public Integer visitType(SimpleLangParser.TypeContext ctx) {
        throw new RuntimeException("Should not be here!");
    }
}