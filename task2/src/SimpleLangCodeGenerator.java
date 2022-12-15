import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.*;

public class SimpleLangCodeGenerator extends AbstractParseTreeVisitor<String> implements SimpleLangVisitor<String> {
    public String visit(SimpleLangParser.ProgContext tree) {
        return null;
    }

    @Override
    public String visitProg(SimpleLangParser.ProgContext ctx) {
        return null;
    }

    @Override
    public String visitDec(SimpleLangParser.DecContext ctx) {
        return null;
    }

    @Override
    public String visitVardec(SimpleLangParser.VardecContext ctx) {
        return null;
    }

    @Override
    public String visitBody(SimpleLangParser.BodyContext ctx) {
//        if (numOfArgs + ctx.localvars.size() > 22) { // x10 - x31
//            throw new RuntimeException("Too many local variables.");
//        }

//        StringBuilder sb = new StringBuilder();
//
//        sb.append("""
//                main:
//                    lw          ra, 4(sp)
//                    addi        sp, sp, 4
//                """);
//
//        int regOffset = 10;
//
//        for (int i = 0; i < numOfArgs; ++i) {
//            localVars.put(args.get(i).getText(), i + regOffset);
//            sb.append(
//                    String.format("""
//                                lw          x%2d, 4(sp)
//                                addi        sp, sp, 4
//                            """,
//                            i + regOffset));
//        }
//
//        regOffset = regOffset + numOfArgs;
//
//        sb.append("""
//                    addi        sp, sp, 4
//                """);
//
//        for (int i = 0; i < ctx.localvars.size(); ++i) {
//            localVars.put(ctx.localvars.get(i).getText(), i + regOffset);
//            sb.append(visit(ctx.localvarsexps.get(i)));
//            sb.append(
//                    String.format("""
//                                lw          x%2d, 4(sp)
//                                addi        sp, sp, 4
//                            """,
//                            i + regOffset));
//        }
//
//        for (int i = 0; i < ctx.ene.size(); ++i) {
//            sb.append(visit(ctx.ene.get(i)));
//            if (i != ctx.ene.size() - 1) {
//                if (ctx.ene.get(i) instanceof DemoLangParser.BinOpExprContext
//                        || ctx.ene.get(i) instanceof DemoLangParser.IntExprContext
//                        || ctx.ene.get(i) instanceof DemoLangParser.IdExprContext) {
//
//                    sb.append("""
//                                Discard     4
//                            """);
//
//                }
//            }
//        }
//
//        sb.append("""
//                    ret
//                """);
//
//        return sb.toString();
        return null;
    }

    @Override
    public String visitBlock(SimpleLangParser.BlockContext ctx) {
        return null;
    }

    @Override
    public String visitEne(SimpleLangParser.EneContext ctx) {
        return null;
    }

    @Override
    public String visitIdExpr(SimpleLangParser.IdExprContext ctx) {
        return null;
    }

    @Override
    public String visitIntExpr(SimpleLangParser.IntExprContext ctx) {
        return null;
    }

    @Override
    public String visitBoolExpr(SimpleLangParser.BoolExprContext ctx) {
        return null;
    }

    @Override
    public String visitAssignExpr(SimpleLangParser.AssignExprContext ctx) {
        return null;
    }

    @Override
    public String visitBinOpExpr(SimpleLangParser.BinOpExprContext ctx) {
        StringBuilder sb = new StringBuilder();

        sb.append(visit(ctx.exp(1)));
        sb.append(visit(ctx.exp(0)));

        switch (((TerminalNode) (ctx.binop().getChild(0))).getSymbol().getType()) {
            case SimpleLangParser.Less -> {
                sb.append("""
                            CompL
                        """);
            }
            case SimpleLangParser.LessEq -> {
                sb.append("""
                            CompLE
                        """);
            }
            case SimpleLangParser.Greater -> {
                sb.append("""
                            CompG
                        """);
            }
            case SimpleLangParser.GreaterEq -> {
                sb.append("""
                            CompGE
                        """);
            }
            case SimpleLangParser.Eq -> {
                sb.append("""
                            CompE
                        """);
            }
            case SimpleLangParser.Plus -> {
                sb.append("""
                            Plus
                        """);
            }
            case SimpleLangParser.Minus -> {
                sb.append("""
                            Minus
                        """);
            }
            case SimpleLangParser.Times -> {
                sb.append("""
                            Times
                        """);
            }
            case SimpleLangParser.Divide -> {
                sb.append("""
                            Divide
                        """);
            }
            case SimpleLangParser.And -> {
                sb.append("""
                            LogicalAnd
                        """);
            }
            case SimpleLangParser.Or -> {
                sb.append("""
                            LogicalOr
                        """);
            }
            case SimpleLangParser.Xor -> {
                sb.append("""
                            LogicalXor
                        """);
            }
            default -> {
                throw new RuntimeException("Shouldn't be here - wrong binary operator.");
            }
        }
        return sb.toString();
    }

    @Override
    public String visitFuncExpr(SimpleLangParser.FuncExprContext ctx) {
        return null;
    }

    @Override
    public String visitBlockExpr(SimpleLangParser.BlockExprContext ctx) {
        return null;
    }

    @Override
    public String visitIfExpr(SimpleLangParser.IfExprContext ctx) {
        return null;
    }

    @Override
    public String visitWhileExpr(SimpleLangParser.WhileExprContext ctx) {
        return null;
    }

    @Override
    public String visitRepeatExpr(SimpleLangParser.RepeatExprContext ctx) {
        return null;
    }

    @Override
    public String visitPrintExpr(SimpleLangParser.PrintExprContext ctx) {
        return null;
    }

    @Override
    public String visitSpaceExpr(SimpleLangParser.SpaceExprContext ctx) {
        return null;
    }

    @Override
    public String visitNewlineExpr(SimpleLangParser.NewlineExprContext ctx) {
        return null;
    }

    @Override
    public String visitSkipExpr(SimpleLangParser.SkipExprContext ctx) {
        return null;
    }

    @Override
    public String visitArgs(SimpleLangParser.ArgsContext ctx) {
        return null;
    }

    @Override
    public String visitEqBinop(SimpleLangParser.EqBinopContext ctx) {
        return null;
    }

    @Override
    public String visitLessBinop(SimpleLangParser.LessBinopContext ctx) {
        return null;
    }

    @Override
    public String visitGreaterBinop(SimpleLangParser.GreaterBinopContext ctx) {
        return null;
    }

    @Override
    public String visitLessEqBinop(SimpleLangParser.LessEqBinopContext ctx) {
        return null;
    }

    @Override
    public String visitGreaterEqBinop(SimpleLangParser.GreaterEqBinopContext ctx) {
        return null;
    }

    @Override
    public String visitPlusBinop(SimpleLangParser.PlusBinopContext ctx) {
        return null;
    }

    @Override
    public String visitMinusBinop(SimpleLangParser.MinusBinopContext ctx) {
        return null;
    }

    @Override
    public String visitTimesBinop(SimpleLangParser.TimesBinopContext ctx) {
        return null;
    }

    @Override
    public String visitDivideBinop(SimpleLangParser.DivideBinopContext ctx) {
        return null;
    }

    @Override
    public String visitAndBinop(SimpleLangParser.AndBinopContext ctx) {
        return null;
    }

    @Override
    public String visitOrBinop(SimpleLangParser.OrBinopContext ctx) {
        return null;
    }

    @Override
    public String visitXorBinop(SimpleLangParser.XorBinopContext ctx) {
        return null;
    }

    @Override
    public String visitType(SimpleLangParser.TypeContext ctx) {
        return null;
    }
}
