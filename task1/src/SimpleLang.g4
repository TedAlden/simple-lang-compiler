grammar SimpleLang;

prog
    : dec+
;

dec
    : type Idfr LParen vardec RParen body
;

vardec
    : (type Idfr (Comma type Idfr)*)?
;

body
    : LBrace (type Idfr Assign exp Semicolon)* ene RBrace
;

block
    : LBrace exps+=ene RBrace
;

ene
    : exp (Semicolon exp)*
;

exp
    : block                                                 #BlockExpr
    | Idfr Assign exp                                       #AssignExpr
    | LParen exp binop exp RParen                           #BinOpExpr
    | Idfr LParen args RParen                               #FuncExpr
    | If exp Then block Else block                          #IfExpr
    | While exp Do block                                    #WhileExpr
    | Repeat block Until exp                                #RepeatExpr
    | Print exp                                             #PrintExpr
    | Newline                                               #NewlineExpr
    | Skip                                                  #SkipExpr
    | IntLit                                                #IntExpr
    | BoolLit                                               #BoolExpr
    | Space                                                 #SpaceExpr
    | Idfr                                                  #IdExpr
;

args
    : (exp (Comma exp)*)?
;

binop
    : Eq              #EqBinop
    | Less            #LessBinop
    | Greater         #GreaterBinop
    | LessEq          #LessEqBinop
    | GreaterEq       #GreaterEqBinop
    | Plus            #PlusBinop
    | Minus           #MinusBinop
    | Times           #TimesBinop
    | Divide          #DivideBinop
    | And             #AndBinop
    | Or              #OrBinop
    | Xor             #XorBinop
;

type
    : Int
    | Bool
    | Unit
;

WS : [ \n\r\t]+ -> skip ;

IntLit : '0' | ('-'? [1-9][0-9]*) ;
BoolLit : 'true' | 'false' ;

Int : 'int' ;
Bool : 'bool' ;
Unit : 'unit' ;

Assign : ':=' ;

LParen : '(' ;
Comma : ',' ;
RParen : ')' ;
LBrace : '{' ;
Semicolon : ';' ;
RBrace : '}' ;

Eq : '==' ;
Less : '<' ;
Greater : '>' ;
LessEq : '<=' ;
GreaterEq : '>=' ;
Plus : '+' ;
Minus : '-' ;
Times : '*' ;
Divide : '/' ;
And : '&' ;
Or : '|' ;
Xor : '^' ;

If : 'if' ;
Then : 'then' ;
Else : 'else' ;
While : 'while' ;
Do : 'do' ;
Repeat : 'repeat' ;
Until : 'until' ;
Print : 'print' ;
Space : 'space';
Newline : 'newline' ;
Skip : 'skip' ;

Local : 'local' ;

Idfr : [a-z][A-Za-z0-9_]* ;