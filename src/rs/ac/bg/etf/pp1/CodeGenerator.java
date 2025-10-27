package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

    
    private int mainPC;
    private boolean matrixElement_charType = false;
    
    // For fixups
    private Stack<Integer> stack__forGoOverIncrement  = new Stack<>();
    
    private Stack<List<Integer>> stack__jumpsFromBreak    = new Stack<>();
    private Stack<List<Integer>> stack__jumpsFromContinue = new Stack<>();
    
    
    
    // Beginning addresses
    private Stack<Integer> stack__forBeginAdr  = new Stack<>();
    private Stack<Integer> stack__forCondBeginAdr  = new Stack<>();
    private Stack<Integer> stack__forIncrementBeginAdr  = new Stack<>();
    
    
    // Complicated Designator
    Obj obj__in_complicated_rightmost_Designator;
    int index_of_rightmost_array = 0;
    
    
    
    
    public int getMainPC() {
        return this.mainPC;
    }
    
    
    private void makeDefaultUniverseMethods() // "ord", "chr" & "len"
    {
        Obj ord_method = Tab.find("ord");
        Obj chr_method = Tab.find("chr");
        
        ord_method.setAdr(Code.pc);
        chr_method.setAdr(Code.pc);
        
        Code.put(Code.enter);  // enter
        Code.put(1);           // b1
        Code.put(1);           // b2
        Code.put(Code.load_n);
        Code.put(Code.exit);
        Code.put(Code.return_);
        
        
        
        Obj len_method = Tab.find("len");
        len_method.setAdr(Code.pc);
        
        Code.put(Code.enter);  // enter
        Code.put(1);           // b1
        Code.put(1);           // b2
        Code.put(Code.load_n);
        Code.put(Code.arraylength);
        Code.put(Code.exit);
        Code.put(Code.return_);
    }
    
    
    
    CodeGenerator() {
        this.makeDefaultUniverseMethods();
    }
    
    
    
    
    // ******************************************************************************
    // ************************************ METHODS *********************************
    // ******************************************************************************
    
    @Override
    public void visit(MethodName methodName) {
        
        methodName.obj.setAdr(Code.pc);
        
        if (methodName.getI1().equalsIgnoreCase("main")) {
            this.mainPC = Code.pc;
        }
        
        Code.put(Code.enter);                              // enter
        Code.put(methodName.obj.getLevel());               // b1
        Code.put(methodName.obj.getLocalSymbols().size()); // b2
    }
    
    
    @Override
    public void visit(MethodDecl methodDecl) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }
    

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    // ***************************************************************************
    // ******************************* FACTOR_ONLY *******************************
    // ***************************************************************************
    
    
    @Override
    public void visit(FactorOnly_des_actparlist factorOnly_des_actparlist) { // This is a call of function on the RIGHT side
        
        // ...getDesignator().obj is a Obj node of kind Obj.Meth and "adr" field is an address at which the first instr of that method begins.
        int offset = factorOnly_des_actparlist.getDesignator().obj.getAdr() - Code.pc;
        
        Code.put(Code.call);
        Code.put2(offset);
    }
    
    
    @Override
    public void visit(FactorOnly_num factorOnly_num) {
        Code.loadConst(factorOnly_num.getN1()); // val on ExprStack
    }
    
    @Override
    public void visit(FactorOnly_char factorOnly_char) {
        Code.loadConst(factorOnly_char.getC1());
    }
    
    @Override
    public void visit(FactorOnly_bool factorOnly_bool) {
        Code.loadConst(factorOnly_bool.getB1());
    }
    
    @Override
    public void visit(FactorOnly_new_array factorOnly_new_array) {
        
        Code.put(Code.newarray);
        
        if (factorOnly_new_array.getType().struct == Tab.charType) { // Ovaj Strukturni cvor je tipa Array, a onda od njega .getType()
            Code.put(0);
        }
        else {
            Code.put(1);
        }
    }
    
    
    @Override
    public void visit(FactorOnly_new_matrix factorOnly_new_matrix) {

        // Expr1 and Expr2 are on the ExprStack already and they represent
        //
        // | M  N
        //      ^
        //      |
        //      |
        //      sp
        
        
        
        Obj COLS = Tab.insert(Obj.Var, "COLS", Tab.intType);
        COLS.setLevel(1); // Local variable

        
        Code.store(COLS); // Now we have N dimension stores on the ProcStack in variable COLS

        
        Obj ROWS = Tab.insert(Obj.Var,  "ROWS", Tab.intType);
        ROWS.setLevel(1); // Local variable
        
        Code.put(Code.dup); // We need this to create an initial array of M elements in which we are going to store addresses of "smaller"(inner) arrays
       
        Code.store(ROWS); // Now we have M dimension stored on the ProcStack in variable ROWS

        
        Code.put(Code.newarray);
        Code.put(1); // Initially we ALWAYS create an "int" array since we must store addresses in those cells

        // The address of the INITIAL(outer) array that should hold the addresses of other inner arrays
        Obj initial_adr = Tab.insert(Obj.Var, "initial_adr", Tab.intType); // "intType" because we will store the address in it
        initial_adr.setLevel(1); // Local Variable
        

        Code.store(initial_adr); // Store from ExprStack to ProcStack in variable "initial_adr" the adr of this initial array
        
        Obj curr_idx = Tab.insert(Obj.Var, "curr_idx", Tab.intType); // It must be "intType" because indexing is ALWAYS with integers
        curr_idx.setLevel(1);

        Code.loadConst(0);    // We want to start storing in the inital array from index 0, hence this const_0
        Code.store(curr_idx); // Store it in ProcStack in variable "curr_idx" so that later we can manipulate with this

        int loop_start_allocate = Code.pc; // We'll me jumping here for subsequent allocation


        Code.load(ROWS);     // Load how many inner arrays do we have to allocate
        Code.load(curr_idx); // Load how many inner arrays have we allocated so far
        
        Code.putFalseJump(Code.ne, 0); // Code will be: jeq 0(2B)         // We still don't know where do we need to jump, so we'll fixup that
                                       // If we have already allocated "ROWS" inner arrays, then jump to the end of this function and load initial address

        int adr_for_fixup_skip_allocation = Code.pc - 2;

        // The stack is empty here, since we popped both values from it once the JEQ was executed.
        
        Code.load(initial_adr); // Initial address, OUTER array
        Code.load(curr_idx);    // Index of the OUTER array in which we have to store the address of the, forthcoming, inner array

        Code.load(COLS); // Load the size of the INNER array that we want to allocate (from the ProcStack, from variable COLS)
        
        // Allocation of the INNER array
        Code.put(Code.newarray);
        
        if (factorOnly_new_matrix.getType().struct == Tab.charType) { // Ovaj Strukturni cvor je tipa Array, a onda od njega .getType()
            Code.put(0); // For char array
        }
        else {
            Code.put(1); // For other arrays
        }

        // Address of the just allocated INNER array is on ExprStack. Store it in (OUTER_array_adr + OUTER_curr_idx) element
        Code.put(Code.astore);

        Code.loadConst(1);    // const_1 because we want to increment our "curr_idx" since we have pushed correct inner address to curr_idx of OUTER array
        Code.load(curr_idx);
        Code.put(Code.add);
        Code.store(curr_idx); // Now "curr_idx" is incremented

        Code.putJump(loop_start_allocate); // If you're here, ALWAYS go to the beginning of the loop and check if all the INNER arrays have been allocated

        
        Code.fixup(adr_for_fixup_skip_allocation); // If we're done - Jump here. Like a label   end:

        // At the very end, leave the initial_adr onto the ExprStack
        Code.load(initial_adr);
    }

    
    @Override
    public void visit(FactorOnly_des factorOnly_des) {
        Code.load(factorOnly_des.getDesignator().obj);
    }
    
    
    
    @Override
    public void visit(Factor factor) {
        
        if (factor.getUnary() instanceof Unary_minus) {
            Code.put(Code.neg);
        }
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    // ********************************************************************
    // ******************************* EXPR *******************************
    // ********************************************************************   
    
    
    
    
    @Override
    public void visit(AddopTermList_addop_term addopTermList_addop_term) {
        
        if (addopTermList_addop_term.getAddop() instanceof Addop_plus) {
            Code.put(Code.add); // +
        }
        else if (addopTermList_addop_term.getAddop() instanceof Addop_minus) {
            Code.put(Code.sub); // -
        }
    }
    
    
    @Override
    public void visit(MulopFactorList_mulop_factor mulopFactorList_mulop_factor) {
        
        if (mulopFactorList_mulop_factor.getMulop() instanceof Mulop_mul) {
            Code.put(Code.mul); // *
        }
        else if (mulopFactorList_mulop_factor.getMulop() instanceof Mulop_div) {
            Code.put(Code.div); // /
        }
        else if (mulopFactorList_mulop_factor.getMulop() instanceof Mulop_mod) {
            Code.put(Code.rem); // %
        }
    }
    
   
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    // **************************************************************************************
    // ******************************* DESIGNATOR STATEMENTS  *******************************
    // **************************************************************************************
    
    
    @Override
    public void visit(DesignatorStatement_assign designatorStatement_assign) {
        
        if (designatorStatement_assign.getParent() instanceof DesignatorStatementAfterList
                ||
            designatorStatement_assign.getParent() instanceof DesignatorStatementAfterMore)
        {
            Code.putJump(0); // Once we get to the body of current "for loop", we'll fixup this relative address
            stack__forGoOverIncrement.push(Code.pc - 2);
            
            stack__forIncrementBeginAdr.push(Code.pc);
        }
        
        // --------------------
        
        
        Code.store(designatorStatement_assign.getDesignator().obj);
    }
    
    
    @Override
    public void visit(DesignatorStatement_parens designatorStatement_parens) { // This is a call of function on the LEFT side
        
        if (designatorStatement_parens.getParent() instanceof DesignatorStatementAfterList
            ||
            designatorStatement_parens.getParent() instanceof DesignatorStatementAfterMore)
        {
            Code.putJump(0); // Once we get to the body of current "for loop", we'll fixup this relative address
            stack__forGoOverIncrement.push(Code.pc - 2);
            
            stack__forIncrementBeginAdr.push(Code.pc); // Remember beginning address of this "increment" part
        }
        
        // --------------------
        
        
        // ...getDesignator().obj is a Obj node of kind Obj.Meth and "adr" field is a address at which the first instr of that method begins.
        int offset = designatorStatement_parens.getDesignator().obj.getAdr() - Code.pc;
        
        Code.put(Code.call);
        Code.put2(offset);
        
        if (designatorStatement_parens.getDesignator().obj.getType() != Tab.noType) { // If it's NOT void type, then POP to clear the ExprStack
            Code.put(Code.pop);
        }
    }
    

    @Override
    public void visit(DesignatorStatement_increment designatorStatement_increment) {

        if (designatorStatement_increment.getParent() instanceof DesignatorStatementAfterList
                ||
            designatorStatement_increment.getParent() instanceof DesignatorStatementAfterMore)
        {
            Code.putJump(0); // Once we get to the body of current "for loop", we'll fixup this relative address
            stack__forGoOverIncrement.push(Code.pc - 2);
            
            
            stack__forIncrementBeginAdr.push(Code.pc);
        }
        
        // --------------------
        
        if (designatorStatement_increment.getDesignator().obj.getKind() == Obj.Elem) {
            Code.put(Code.dup2); // So that "store" instruction also has a valid ExprStack before the execution of it.
        }
             
        Code.load(designatorStatement_increment.getDesignator().obj);
        Code.loadConst(1); // It's an "int" type 100%
        
        Code.put(Code.add);
        Code.store(designatorStatement_increment.getDesignator().obj);
    }
    
    @Override
    public void visit(DesignatorStatement_decrement designatorStatement_decrement) {
        
        if (designatorStatement_decrement.getParent() instanceof DesignatorStatementAfterList
                ||
            designatorStatement_decrement.getParent() instanceof DesignatorStatementAfterMore)
        {
            Code.putJump(0); // Once we get to the body of current "for loop", we'll fixup this relative address
            stack__forGoOverIncrement.push(Code.pc - 2);
            
            stack__forIncrementBeginAdr.push(Code.pc);
        }
        
        // --------------------
        
        if (designatorStatement_decrement.getDesignator().obj.getKind() == Obj.Elem) {
            Code.put(Code.dup2); // So that "store" instruction also has a valid ExprStack before the execution of it.
        }
        
        Code.load(designatorStatement_decrement.getDesignator().obj);
        Code.loadConst(1); // It's an "int" type 100%
        
        Code.put(Code.sub);
        Code.store(designatorStatement_decrement.getDesignator().obj);
    } 
    
    
    @Override
    public void visit(DesignatorStatementAfter_eps designatorStatementAfter_eps) {
        Code.putJump(0); // Once we get to the body of current "for loop", we'll fixup this relative address
        stack__forGoOverIncrement.push(Code.pc - 2);
        
        stack__forIncrementBeginAdr.push(Code.pc);
    }
    

    
    
    // ***************************************************************************
    // ******************************* STATEMENTS  *******************************
    // ***************************************************************************
    
    
    
    @Override
    public void visit(Statement_print_one statement_print_one) {
        Code.loadConst(0); // width should be 0, in print_one, on ExprStack
        
        if (statement_print_one.getExpr().struct == Tab.charType) {            
            Code.put(Code.bprint); // Print char types
        }
        else {
            Code.put(Code.print);  // Print non-char types
        }
    }
    
    @Override
    public void visit(Statement_print_two statement_print_two) {
        Code.loadConst(statement_print_two.getN2()); // width on ExprStack
        
        if (statement_print_two.getExpr().struct == Tab.charType) {            
            Code.put(Code.bprint); // Print char types
        }
        else {
            Code.put(Code.print);  // Print non-char types
        }
    }
    
    
    @Override
    public void visit(Statement_return_one statement_return_one) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    @Override
    public void visit(Statement_return_two statement_return_two) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }
    
    
    
    @Override
    public void visit(Statement_read statement_read) {
        
        if (statement_read.getDesignator().obj.getType().equals(Tab.charType)) { // If we're reading a variable of type "char"
            Code.put(Code.bread);
        }
        else {
            Code.put(Code.read);
        }
        
        Code.store(statement_read.getDesignator().obj); // TOD Have we prepared the ExprStack for this "store"? Yes, val is on Exprstack after "read".
    }

    

    
    // **************************************************************************
    // ******************************* DESIGNATOR *******************************
    // **************************************************************************
    
    @Override
    public void visit(DesignatorArrayMatrixName designatorArrayMatrixName) {
        
//        if (designatorArrayMatrixName.getParent().getClass() == Designator_array.class) { // Dosao iz Designator_array-a (Elementa array-a)
//            Code.load(designatorArrayMatrixName.obj); // Ucitava adresu niza na ExprStack, nezavisno da li je element sa leve ili desne strane
//        }
        
        Code.load(designatorArrayMatrixName.obj); // Ucitava adresu niza na ExprStack, nezavisno da li je element sa leve ili desne strane
        
        // Ako je niz:
        //     ucitava Expr
        // Ako je matrica:
        //     ucitava Expr pa se radi aload, pa onda ponovo ucitava Expr
        
        // U OBA slucaja, na kraju na ExprStack-u imamo: | adr index
        //                                                       ^
        //                                                       |
        //                                                       sp
        
        
//      if (designatorArrayMatrixName.getParent().getClass() == Designator_matrix.class) { // Dosao iz Designator_matrix-a (Elementa matrice)
//          if (designatorArrayMatrixName.obj.getType().getElemType().getElemType() == Tab.charType) {
//              matrixElement_charType = true;
//          }
//      }
    }
    
    @Override
    public void visit(RBracket rBracket) {
        
//        if (matrixElement_charType) {
//            Code.put(Code.baload);
//        }
//        else {            
//            Code.put(Code.aload); // TOD: Kako za baload? Kako da znam da li je matrica tipa char?
//        }
//        
//        matrixElement_charType = false; // TOD napravi test
        
        
        Code.put(Code.aload); // Uvek treba da radi aload jer ovde ucitava niz INT-ova koji sadrze ADRESE. Tako da je ovde UVEK aload.
    }
    
    

    
    
    
    
    // *************************************************************************
    // ******************************* CONDITION ******************************* // Jumps
    // *************************************************************************
    

    
    
    private int getRelOp(Relop relop) {
        
        if (relop instanceof Relop_equal) {
            return Code.eq;
        }
        else if (relop instanceof Relop_notequal) {
            return Code.ne;
        }
        else if (relop instanceof Relop_gt) {
            return Code.gt;
        }
        else if (relop instanceof Relop_ge) {
            return Code.ge;
        }
        else if (relop instanceof Relop_lt) {
            return Code.lt;
        }
        else if (relop instanceof Relop_le) {
            return Code.le;
        }
        
        return 0; // This will never happen
    }
    
    
    
    private Stack<Stack<Integer>> stack___stack__go_over_CondFact = new Stack<>();
    
    private Stack<Integer> stack__currentnly_inside = new Stack<>(); // 0 => For, 1 => If

    // OLD code %%%%%%
    private Stack<Integer> stack__go_over_CondFact  = new Stack<>(); // Don't check remaining "&& operands"
    private Stack<Integer> stack__go_over_CondFact_for  = new Stack<>(); // Don't check remaining "&& operands"
    
    
    private Stack<Integer> stack__go_over_Condition = new Stack<>(); // Don't check the rest of the Condition
    private Stack<Integer> go_over_Then = new Stack<>();
    private Stack<Integer> go_over_Else = new Stack<>();
    
    
    
    @Override
    public void visit(If ifNonTerminal) {
        stack__currentnly_inside.add(1); // 1 => Represents "if"
    }
    
    @Override
    public void visit(RParenOfIf rParenOfIf) {
        stack__currentnly_inside.pop();
    }
    
    
    
    @Override
    public void visit(CondFact_expr condFact_expr) {
        
        // 1 ==> true
        // 0 ==> false
        
        // We are going to load const_0 and then if two elements on the top of the Expr stack, i.e. 0 we just loaded and previous boolean Expr value,
        // are EQUAL, then that means that the previous boolean Expr value was FALSE(0), which means that we have to jump since the condition was FALSE
        
        // Example:
        // if (false == 0) // Remember that false is indeed 0
        //     ...
        // else
        //     ...
        
        // So, if it's the case that the condition is FALSE, then we must jump.
        // Condition is FALSE if two elements on the stack are EQUAL
        
        // However when we are creating FalseJump, we have to create inverse of that
        // So since we want to jump when the two elements on ExprStack are EQUAL, we must generate (jcc + Code.eq) code.
        // Since FalseJump's first parameter is an INVERSE operation of what we want to be generated (i.e. (jcc + Code.eq)) we must
        // give it Code.ne
        
        Code.loadConst(0);
        
        /*----- FIXUP ----*/
        Code.putFalseJump(Code.ne, 0); //  We don't know where is the next "OR operand", that's why we are placing 0
        
        // My weird for-if construction
        if (stack__currentnly_inside.peek() == 0) // If I'm inside FOR loop
        {
            stack__go_over_CondFact_for.push(Code.pc - 2);
        }
        else if (stack__currentnly_inside.peek() == 1) // if I'm inside IF
        {
            stack__go_over_CondFact.push(Code.pc - 2); // CondFact is ONE operand of "&&" // OLD code
        }
        
        // OLD code %%%%%%
        // stack__go_over_CondFact.push(Code.pc - 2); // CondFact is ONE operand of "&&" // OLD code
        
        // NEW ####
//        stack___stack__go_over_CondFact.push(new Stack<Integer>());
//        stack___stack__go_over_CondFact.peek().push(Code.pc - 2);
        
        
        // If we didn't use the jump in Runtime, then the code below will execute
    }
    
    
    
    @Override
    public void visit(CondFact_expr_relop_expr condFact_expr_relop_expr) {
        
        /*----- FIXUP ----*/
        Code.putFalseJump(getRelOp(condFact_expr_relop_expr.getRelop()), 0); // False "threads" will use this jump
        
        
        // My weird for-if construction
        if (stack__currentnly_inside.peek() == 0) // If I'm inside FOR loop
        {
            stack__go_over_CondFact_for.push(Code.pc - 2);
        }
        else if (stack__currentnly_inside.peek() == 1) // if I'm inside IF
        {
            stack__go_over_CondFact.push(Code.pc - 2); // CondFact is ONE operand of "&&" // OLD code
        }
        
        // OLD code %%%%%%
        // stack__go_over_CondFact.push(Code.pc - 2); // CondFact is ONE operand of "&&" // OLD code
        
        // NEW ####
//        stack___stack__go_over_CondFact.push(new Stack<Integer>());
//        stack___stack__go_over_CondFact.peek().push(Code.pc - 2);
        
        // If we didn't use the jump in Runtime, then the code below will execute
    }
    
    
    // CondTerm is ONE operand of "||"
    @Override
    public void visit(CondTerm condTerm) {
        // If we are executing this code(this jump, to be precise), that means that ONE whole "OR operand" has been TRUE, therefore we should
        // make these "threads" jump the rest of the Condition straight to "then" part
        
        Code.putJump(0); // However, we still do NOT know where are we jumping
        stack__go_over_Condition.push(Code.pc - 2); // patchAddress for fixup once we get to THEN part
        
        
        /*----- FIXUP ----*/
        // Here will FALSE CondFacts jump in (doskok) (We remembered them in stack__go_over_CondFact once they were FALSE at some point in "&&")
        
        
        // My weird for-if construction
        if (stack__currentnly_inside.peek() == 0) // If I'm inside FOR loop
        {
            while ( ! stack__go_over_CondFact_for.empty()) {
                Code.fixup(stack__go_over_CondFact_for.pop());
            }
        }
        else if (stack__currentnly_inside.peek() == 1) // if I'm inside IF
        {
            while ( ! stack__go_over_CondFact.empty()) {
                Code.fixup(stack__go_over_CondFact.pop());
            }
        }
        
        
        
        // OLD code %%%%%% was a single stack
        // while ( ! stack__go_over_CondFact.empty()) {
        //     Code.fixup(stack__go_over_CondFact.pop());
        // }
        
        // NEW ####
//        while ( ! stack___stack__go_over_CondFact.peek().empty() ) {
//            Code.fixup(stack___stack__go_over_CondFact.peek().pop());
//        }
//        
//        stack___stack__go_over_CondFact.pop();
        
        // Here "threads" that were FALSE in CondFacts will continue in hopes of fulfilling one OR operand and jumping out to THEN
    }
    
    
    @Override
    public void visit(Condition condition) {
        // FALSE "threads" that came to this point represent that there is NO "OR operand" that was true, i.e. ALL were false, therefore
        // therefore jump OUT to ELSE statement
        
        Code.putJump(0); // This will be a jump to ELSE, but we still don't know where is the address for that ELSE statement, so we put 0
        go_over_Then.push(Code.pc - 2); // PatchAddress for fixup once we get to ELSE part
        
        
        /*----- FIXUP ----*/
        // Here we are going to fixup all the "threads" that jumped to then THEN statement because one whole "OR operand" was TRUE
        while ( ! stack__go_over_Condition.empty()) {
            Code.fixup(stack__go_over_Condition.pop());
        }
        
        // Here "threads" that were TRUE in one whole "OR operand" will continue, but we will have to get them OUT once we get to ELSE part
    }
    
    
    @Override
    public void visit(ElseOption_eps elseOption_eps) {
        // Here we only have to make "thread" that went OVER Then, to "jump in"(doskok) here.
        
        /*----- FIXUP ----*/
        Code.fixup(go_over_Then.pop());
        
        
        // And from here onwards "all" of the "threads" are aligned and the code below will unquestionably be executed
    }
    
    
    // We HAD to do it in this ElseNonTerminal because if we did it in ElseOption_else, then
    // We would've done it AFTER all the Statements were generated, thus messing our PC register
    // That's why we have to do it here. BEFORE all the code of the statements is generated.
    @Override
    public void visit(Else else_nonterminal) {
        // Here we must, firstly, make the "thread" that were executing Then statements jump OUT of this ELSE part
        Code.putJump(0);
        go_over_Else.push(Code.pc - 2);
        
        
        /*----- FIXUP ----*/
        Code.fixup(go_over_Then.pop());
    }
    
    
    @Override
    public void visit(ElseOption_else elseOption_else) {
        // Here is the "thread" that is executing the ELSE statement
        
        
        /*----- FIXUP ----*/
        Code.fixup(go_over_Else.pop());
        
        
       // And from here onwards "all" of the "threads" are aligned and the code below will unquestionably be executed
    }
    
    
    

    
    // $$$$$$$$$$$$$$$
    // $$$$$ FOR $$$$$
    // $$$$$$$$$$$$$$$
    
    @Override
    public void visit(ForNonTerminal forNonTerminal) {
        stack__forBeginAdr.push(Code.pc);
        
        stack__jumpsFromBreak.add(new ArrayList<Integer>());
        stack__jumpsFromContinue.add(new ArrayList<Integer>());
        stack__currentnly_inside.add(0);
    }
    
    
    @Override
    public void visit(Semi semi) {
        stack__forCondBeginAdr.push(Code.pc);
    }
    
    @Override
    public void visit(Rparen rparen) { // Rparen <==> ')' from the "for loop"
        
        // If we are executing this part of code, it means we are incrementing therefore,
        // we must jump to checking condfact of the "for loop" again since we're done incrementing after body of "for loop"
        Code.putJump(stack__forCondBeginAdr.pop()); // TOD: Maybe peek()?
        
        
        /*----- FIXUP ----*/ // The ones that jumped here from the beginning of "increment designator statement"
        // Only one thread can jump here
        Code.fixup(stack__forGoOverIncrement.pop());
        
    }

    
    @Override
    public void visit(Statement_for statement_for) {
        Code.putJump(stack__forIncrementBeginAdr.pop());
        
        
        // This is AFTER THE FOR loop
        /*----- FIXUP ----*/ // "Thread" that will jump here jumped because the condFact was FALSE, so it went OVER the entire Body of For
        
        
        // My weird for-if construction
        if (stack__currentnly_inside.peek() == 0) // If I'm inside FOR loop
        {
            Code.fixup(stack__go_over_CondFact_for.pop());
        }
        
        // OLD code %%%%%%
        // Code.fixup(stack__go_over_CondFact.pop()); // This is empty because If statement "eats" it out.
        
        // NEW ####
//        Code.fixup(stack___stack__go_over_CondFact.peek().pop());
//        stack___stack__go_over_CondFact.pop();
        
        
        // Break & Continue
        while ( ! stack__jumpsFromBreak.peek().isEmpty()) {
            Code.fixup(stack__jumpsFromBreak.peek().remove(0)); // It would be more efficient to use remove(size-1)
        }
        
        stack__jumpsFromBreak.pop();
        
        
        
        stack__currentnly_inside.pop();
    }
    
    
    // Break & Continue
    
    @Override
    public void visit(Statement_break statement_break) {
        Code.putJump(0);
        stack__jumpsFromBreak.peek().add(Code.pc - 2);
    }
    
    
    @Override
    public void visit(Statement_continue statement_continue) {
        Code.putJump(stack__forIncrementBeginAdr.peek());
    }
    
    
    
    
    
    
    // $$$$$$$$$$$$$$$$$$$$$$$
    // $$$$$ COMPLICATED $$$$$
    // $$$$$$$$$$$$$$$$$$$$$$$
    
    // LBracketDesignatorComplicatedStart
    @Override
    public void visit(LBracketDesignatorComplicatedStart lLBracketDesignatorComplicatedStart) {
        
        index_of_rightmost_array = 0; // Initially it's 0
        
        // This is Obj node of the rightmost array in this complicated thing
        obj__in_complicated_rightmost_Designator = ((DesignatorStatement_complicated) lLBracketDesignatorComplicatedStart.getParent()).getDesignator1().obj;
        
    }
    
    @Override
    public void visit(DesignatorOption_eps designatorOption_eps) {
        // We're incrementing index so that we can start assigning from that index in rightmost array
        index_of_rightmost_array++; // This means that left of COMMA is EMPTY, i.e. <empty>,
    }
    
    @Override
    public void visit(DesignatorOption_des designatorOption_des) {
        Code.load(obj__in_complicated_rightmost_Designator); // This will put address of rightmost array on the ExprStack in runtime
        Code.loadConst(index_of_rightmost_array);
        Code.put(Code.dup);
        
        index_of_rightmost_array++; // I'm doing it here just in case
        
        // Check if index_of_rightmost_array is "greater than or equals" to the length of the array itself
        Code.load(obj__in_complicated_rightmost_Designator); // This will put address of rightmost array on the ExprStack in runtime
        Code.put(Code.arraylength);
        
        // After "arraylength" is executed, we'll have "arr_len" on ExprStack
        // This is why we dup-ed the loadConst(index_of_right_mostarray) instruction. Now 2 values on the top of the ExprStack are: | idx arr_len
        
        // If it's TRUE that idx is "greater than or equals" to arr_len, we should say - "Hey it's a runtime error!" (we create with inverse Code)
        Code.putFalseJump(Code.ge, 0);     // It's always relative 5
        int checkup_runtime = Code.pc - 2; // TODo: fixup
        
        
        Code.put(Code.trap);
        Code.put(1);         // Arg for "trap" instruction 
        
        // ### Fixup ###
        Code.fixup(checkup_runtime);
        
        if (obj__in_complicated_rightmost_Designator.getType().getElemType() == Tab.charType) {            
            Code.put(Code.baload); // TODO --------- obavezno! ---------: It can be "baload" too
        }
        else {            
            Code.put(Code.aload); // TODO --------- obavezno! ---------: It can be "baload" too
        }
        
        
        
        if (designatorOption_des.getDesignator().obj.getKind() == Obj.Elem) { // If it's an element from array, store in that(use adr, idx, val on ExprStack)
            if (designatorOption_des.getDesignator().obj.getType().getElemType() == Tab.charType) {
                Code.put(Code.bastore); // TODO --------- obavezno! ---------: It can be "bastore" too                
            }
            else {
                Code.put(Code.astore); // TODO --------- obavezno! ---------: It can be "bastore" too
            }
            
        }
        else
        {
            // This will put R[index_of_rightmost_array] to one of the variables on the left side of '*'
            Code.store(designatorOption_des.getDesignator().obj); // Then store an Obj node(i.e. it's a variable(local or global))
        }
    }
    
    
    @Override
    public void visit(DesignatorStatement_complicated designatorStatement_complicated) {
        
        
//      // *** idx of MID_arr ***
//      Obj obj__index_of_mid_array = Tab.insert(Obj.Var, "name_index_of_mid_array", new Struct(Struct.Int));
//      obj__index_of_mid_array.setLevel(1); // To make sure it's a local variable for current function
//      obj__index_of_mid_array.setAdr(9);
//      Code.loadConst(77);                   // In mid_array we should begin putting in it from index 0
//      Code.store(obj__index_of_mid_array); // Store in the local variable of the ProcStack
        
        
        
        
        // Notation for this function:
        // In example:
        // [left_arr[4], left_arr[7], left_arr[1], * mid_arr] = right_arr
        
        // I'll use this:
        // [L[4], L[7], L[1], * M] = R

        // *** idx of MID_arr ***
        Obj obj__index_of_mid_array = Tab.insert(Obj.Var, "name_index_of_mid_array", new Struct(Struct.Int));
        obj__index_of_mid_array.setLevel(1); // To make sure it's a local variable for current function
        obj__index_of_mid_array.setAdr(8);
        Code.loadConst(0);                   // In mid_array we should begin putting in it from index 0
        Code.store(obj__index_of_mid_array); // Store in the local variable of the ProcStack
        
        // *** idx of RIGHTMOST_arr ***
        Obj obj__index_of_right_array = Tab.insert(Obj.Var, "name_index_of_right_array", new Struct(Struct.Int));
        obj__index_of_right_array.setLevel(1);
        obj__index_of_right_array.setAdr(9);
        Code.loadConst(index_of_rightmost_array);
        Code.store(obj__index_of_right_array); // Store in the local variable of the ProcStack
        
        
        // *** length of MID_arr ***
        Obj obj__length_of_mid_array = Tab.insert(Obj.Var, "name_length_of_mid_array", new Struct(Struct.Int));
        obj__length_of_mid_array.setLevel(1);
        obj__length_of_mid_array.setAdr(10);
        Code.load(designatorStatement_complicated.getDesignator().obj); // Address of mid_arr
        Code.put(Code.arraylength);
        Code.store(obj__length_of_mid_array); // Store in the local variable of the ProcStack
        
        // *** length of RIGHTMOST_arr ***
        Obj obj__length_of_right_array = Tab.insert(Obj.Var, "name_length_of_right_array", new Struct(Struct.Int));
        obj__length_of_right_array.setLevel(1);
        obj__length_of_right_array.setAdr(11);
        Code.load(designatorStatement_complicated.getDesignator1().obj); // Address of right_arr
        Code.put(Code.arraylength);
        Code.store(obj__length_of_right_array); // Store in the local variable of the ProcStack
        
        // ----------------------------------------------------------------------------------------------------------------
        
        // #####
        Code.load(obj__index_of_right_array);  // In runtime put index  of right_arr on ExprStack
        Code.load(obj__length_of_right_array); // In runtime put length of right_arr on ExprStack
        Code.putFalseJump(Code.ge, 0); 
        int it_is_okay_we_can_transfer_more = Code.pc - 2; // PatchAddress for fixup.
        
        Code.put(Code.trap);
        Code.put(1);
        // #####
        
        int checkup_for_runtime_error = Code.pc;
        Code.fixup(it_is_okay_we_can_transfer_more); // ###
        
        Code.load(obj__index_of_right_array);  // In runtime put index  of right_arr on ExprStack
        Code.load(obj__length_of_right_array); // In runtime put length of right_arr on ExprStack
        Code.putFalseJump(Code.lt, 0); // If we use this jump, that means we have transfered all of the elements from right_arr
        int we_are_done = Code.pc - 2; // PatchAddress for fixup.
        
        // If we are in this part of the code, that means we're NOT done transfering elements from the right_arr, i.e. there are more to be transfered
        // However if we no longer have SPACE in mid_r where we could put this new element from the right_arr, then it's a RUNTIME error! 
        Code.load(obj__index_of_mid_array);   // In runtime put index  of mid_arr on ExprStack
        Code.load(obj__length_of_mid_array);  // In runtime put length of mid_arr on ExprStack
        Code.putFalseJump(Code.ge, 0);
        int go_over_runtime_error = Code.pc - 2;
        
        // So if index for right_arr is OUT OF BOUNDS, but index for mid_arr is NOT, then it's a runtime error!
        Code.put(Code.trap);
        Code.put(1);
        
        // We're in this part of code ONLY if index for right_arr is okay && we are NOT finished filling mid_arr
        Code.fixup(go_over_runtime_error);
        Code.load(designatorStatement_complicated.getDesignator().obj); // In runtime load Address of mid_arr on ExprStack
        Code.load(obj__index_of_mid_array);                             // In runtime load index   of mid_arr on ExprStack
        
        Code.load(designatorStatement_complicated.getDesignator1().obj); // In runtime load Address of right_arr on ExprStack
        Code.load(obj__index_of_right_array);                            // In runtime load index   of right_arr on ExprStack
        
        if (designatorStatement_complicated.getDesignator1().obj.getType().getElemType() == Tab.charType) {
            Code.put(Code.baload);  // TODO --------- obavezno! ---------: It can be "baload" too.  Now we have element value R[idx_of_right] na ExprStack            
        }
        else {            
            Code.put(Code.aload);  // TODO --------- obavezno! ---------: It can be "baload" too.  Now we have element value R[idx_of_right] na ExprStack
        }
        
        
        if (designatorStatement_complicated.getDesignator().obj.getType().getElemType() == Tab.charType) {
            Code.put(Code.bastore); // TODO -- obavezno! --: It can be "bastore" too. Now we have put element value R[idx_of_right] to M[idx_of_mid]            
        }
        else {
            Code.put(Code.astore); // TODO -- obavezno! --: It can be "bastore" too. Now we have put element value R[idx_of_right] to M[idx_of_mid]
        }
        
        
        // index_of_mid_array++
        Code.load(obj__index_of_mid_array);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.store(obj__index_of_mid_array);
        
        // index_of_right_array++
        Code.load(obj__index_of_right_array);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.store(obj__index_of_right_array);
        
        Code.putJump(checkup_for_runtime_error);
        
        // ### Fixup ###
        Code.fixup(we_are_done);
    }
    
    
}
