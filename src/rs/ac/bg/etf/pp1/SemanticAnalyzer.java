package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemanticAnalyzer extends VisitorAdaptor {

    private boolean errorDetected = false;
    Logger log = Logger.getLogger(getClass());
    
    private Obj currentProgram;
    private Struct currentType;
    private int constantValue;
    
    private Struct sem_boolType = Tab.find("bool").getType(); // Prefix "sem" denotes that it's the one from "SemanticAnalyzer" class and not from "Compiler" class
    private Struct constantType;

    private Obj mainMethod = null;
    private Obj currentMethod;
    private boolean twoMainVoidMethods;
    
    private int forLoopNestedness = 0;
    
    private boolean hasReturn;
    private boolean breakPresent = false;
    private boolean ENTERED_DesignatorOptionList_eps = false;
    private boolean between_commas_there_is_type;
    
    private boolean NEVER_BEEN_DesignatorOptionList_des = true;
    int nVars;
    

    // -----------------------------------------------------------
    // ------------------------- REPORTS -------------------------
    // -----------------------------------------------------------
    public void report_error(String message, SyntaxNode info) {
        errorDetected  = true;
        StringBuilder msg = new StringBuilder(message);
        int line = (info == null) ? 0: info.getLine();
        if (line != 0)
            msg.append (" na liniji ").append(line);
        log.error(msg.toString());
    }

    public void report_info(String message, SyntaxNode info) {
        StringBuilder msg = new StringBuilder(message); 
        int line = (info == null) ? 0: info.getLine();
        if (line != 0)
            msg.append (" na liniji ").append(line);
        log.info(msg.toString());
    }
    
    public boolean correctlyPassed() {
        return !errorDetected;
    }
    
    
    // -------------------------------------------------------------------------------------------------------------------
    
    
    // ****************************************************************************
    // *********************************** PROGRAM ********************************
    // ****************************************************************************
    
    @Override
    public void visit(ProgramName programName) {
        currentProgram = Tab.insert(Obj.Prog, programName.getI1(), Tab.noType);
        Tab.openScope();
    }
    
    @Override
    public void visit(Program program) {
        
        nVars = Tab.currentScope().getnVars();
        
        Tab.chainLocalSymbols(currentProgram);
        Tab.closeScope();
        currentProgram = null; // Cisto zbog konzistencije
        
        if (mainMethod == null) {
            report_error("U celom programu \"void main()\" metoda NE postoji!", program);
        }
    }
    
    
    
    // ******************************************************************************
    // *********************************** CONSTANTS ********************************
    // ******************************************************************************

    @Override
    public void visit(ConstDecl constDecl) {
        Obj constObj = Tab.find(constDecl.getI1());
        
        if (constObj != Tab.noObj) { // If it's not "noObj" type that indicates that it's some type, i.e. it's already used 
            report_error("[Semanticka greska: ConstDecl] Dvostruka definicija! Konstanta: " + constDecl.getI1(), constDecl);
        }
        else {
            
            if (constantType.assignableTo(currentType)) {
                constObj = Tab.insert(Obj.Con, constDecl.getI1(), currentType);
                constObj.setAdr(constantValue); // "adr" for constants is the value itself, not a sequence number                
            }
            else {
                report_error("[Semanticka greska: ConstDecl] Nekompatibilna dodela u konstantu: \"" + constDecl.getI1() + "\"", constDecl);
            }
        }
    }

    
    @Override
    public void visit(Type type) {
        Obj typeObj = Tab.find(type.getI1());
        
        if (typeObj == Tab.noObj) { // There is no "type.getI1()" in curr's scope of Obj nodes
            report_error("[Semanticka greska: Type] Tip podatka \"" + type.getI1() + "\" NE postoji!", type); // e.g. "innntt" or something else invalid
            type.struct = currentType = Tab.noType;
        }
        else if (typeObj.getKind() != Obj.Type) { // There is "type.getI1()" Obj node, but it's not of type "Obj.Type", i.e. ("int", "char", "bool")
            report_error("[Semanticka greska: Type] Tip podatka \"" + type.getI1() + "\" NIJE adekvatan! (Verovatno vec postoji, ali drugog, neodgovarajuceg tipa)", type);
            type.struct = currentType = Tab.noType;
        }
        else {
            type.struct = currentType = typeObj.getType(); // .getType() dohvata STRUKTURNI cvor! (od Objektnog "typeObj")
        }
    }
    
    @Override
    public void visit(Constant_num constant_num) {
        constantValue = constant_num.getN1();
        constantType  = Tab.intType;
    }

    @Override
    public void visit(Constant_char constant_char) {
        constantValue = constant_char.getC1();
        constantType  = Tab.charType;        
    }
    
    @Override
    public void visit(Constant_bool constant_bool) {
        constantValue = constant_bool.getB1();
        constantType  = sem_boolType;
    }
    
    
    // ******************************************************************************
    // *********************************** VARIABLES ********************************
    // ******************************************************************************
    
    @Override
    public void visit(VarDecl_ident varDecl_ident) {
        Obj variableObj = null;
        
        if (currentMethod == null) { // This means the variable is being declared in the GLOBAL Scope
            variableObj = Tab.find(varDecl_ident.getI1());
            
            if (variableObj != Tab.noObj) { // If it's not "noObj" type that indicates that it's some type, i.e. it's already used 
                report_error("[Semanticka greska: VarDecl_ident] Dvostruko deklarisana GLOBALNA promenljiva \"" + varDecl_ident.getI1() + "\"", varDecl_ident);
            }
            else {
                Tab.insert(Obj.Var, varDecl_ident.getI1(), currentType);
            }    
        }
        else {
            variableObj = Tab.currentScope().findSymbol(varDecl_ident.getI1());
            
            if (variableObj != null) { // If it's not null that indicates that it's already in use, i.e. It DOES already exist
                report_error("[Semanticka greska: VarDecl_ident] Dvostruko deklarisana LOKALNA promenljiva \"" + varDecl_ident.getI1() + "\"", varDecl_ident);
            }
            else {
                Tab.insert(Obj.Var, varDecl_ident.getI1(), currentType);
            }
        }
    }
    
    @Override
    public void visit(VarDecl_ident_array varDecl_ident_array) {
        Obj variableObj = null;
        
        if (currentMethod == null) { // This means the variable is being declared in the GLOBAL Scope
            variableObj = Tab.find(varDecl_ident_array.getI1());
            
            if (variableObj != Tab.noObj) { // If it's not "noObj" type that indicates that it's some type, i.e. it's already used 
                report_error("[Semanticka greska: VarDecl_ident_array] Dvostruko deklarisana GLOBALNA promenljiva \"" + varDecl_ident_array.getI1() + "\"", varDecl_ident_array);
            }
            else {
                Tab.insert(Obj.Var, varDecl_ident_array.getI1(), new Struct(Struct.Array, currentType));
            }    
        }
        else {
            variableObj = Tab.currentScope().findSymbol(varDecl_ident_array.getI1());
            
            if (variableObj != null) { // If it's not null that indicates that it's already in use, i.e. It DOES already exist
                report_error("[Semanticka greska: VarDecl_ident_array] Dvostruko deklarisana LOKALNA promenljiva \"" + varDecl_ident_array.getI1() + "\"", varDecl_ident_array);
            }
            else {
                Tab.insert(Obj.Var, varDecl_ident_array.getI1(), new Struct(Struct.Array, currentType));
            }
        }
    }
    
    
    /* ################# IZMENA ################# (PROVERI!!!!!!) */ 
    @Override
    public void visit(VarDecl_ident_matrix varDecl_ident_matrix) {
        Obj variableObj = null;
        
        if (currentMethod == null) { // This means the variable is being declared in the GLOBAL Scope
            variableObj = Tab.find(varDecl_ident_matrix.getI1());
            
            if (variableObj != Tab.noObj) { // If it's not "noObj" type that indicates that it's some type, i.e. it's already used 
                report_error("[Semanticka greska: VarDecl_ident_matrix] Dvostruko deklarisana GLOBALNA promenljiva \"" + varDecl_ident_matrix.getI1() + "\"", varDecl_ident_matrix);
            }
            else {
                Tab.insert(Obj.Var, varDecl_ident_matrix.getI1(), new Struct(Struct.Array, new Struct(Struct.Array, currentType)));
                // TODO: 9. Sept
                // designatorArrayMatrixName.obj.setFpPos(1);
            }    
        }
        else {
            variableObj = Tab.currentScope().findSymbol(varDecl_ident_matrix.getI1());
            
            if (variableObj != null) { // If it's not null that indicates that it's already in use, i.e. It DOES already exist
                report_error("[Semanticka greska: VarDecl_ident_matrix] Dvostruko deklarisana LOKALNA promenljiva \"" + varDecl_ident_matrix.getI1() + "\"", varDecl_ident_matrix);
            }
            else {
                Tab.insert(Obj.Var, varDecl_ident_matrix.getI1(), new Struct(Struct.Array, new Struct(Struct.Array, currentType)));
            }
        }
    }
    
    
    
    // ******************************************************************************
    // ************************************ METHODS *********************************
    // ******************************************************************************
    
    @Override
    public void visit(MethodName methodName)
    {
        // TODO za B
        Obj methodObj = Tab.find(methodName.getI1()); // Before we insert Obj node in current Scope.
        
        // Here we insert
        methodName.obj = currentMethod = Tab.insert(Obj.Meth, methodName.getI1(), currentType); // For "void" currentType will be "Tab.noType"
        
        
        if (methodName.getI1().equalsIgnoreCase("main")) // If it's a "main" method, then check if it's of "void" type and without FormPars
        {
            if (currentType != Tab.noType)  // If "main" method is NOT "void" then that's error
            { 
                report_error("Metoda \"main\" MORA biti void tipa! ", methodName);
                
                if (mainMethod != null) // If it's not null, then we already have a "void main()" method, i.e. it already exists
                {
                    report_error("... i jos je ovo DVOSTRUKA definicija \"main\" metode jer \"void main()\" vec postoji!", methodName);
                }
            }
            else if (mainMethod != null) // If it's not null, then we already have a "void main()" method, i.e. it already exists
            {
                twoMainVoidMethods = true;
                report_error("DVOSTRUKA definicija \"main\" metode!", methodName);
            }
            else {
                mainMethod = currentMethod;
            }
            

            /* TODO: Proveri da li "main" metoda ima formalne parametre */
            // TO proveravamo u "formParList_repete" node-u


        }
        else // Non "main" method
        {
            if (methodObj != Tab.noObj) // If it's not "noObj" type that indicates that it's some type(i.e. found),  i.e. it's already used
            {
                if (currentType == methodObj.getType())
                {
                    report_error("Dvostruka definicija metode \"" + methodName.getI1() + "\"", methodName);
                }
                else
                {
                    report_error("RE-definicija metode \"" + methodName.getI1() + "\" sa drugacijim povratnim tipom!", methodName);
                }
            }
        }
        
        Tab.openScope(); // Otvaramo Scope za novootvorenu metodu
    }
    
    
    @Override
    public void visit(MethodDecl methodDecl) {
        // Prelancavamo lokalne simbole, da na njih pokazuje Objektni cvor tipa Obj.Meth za tu konkretnu metodu i zatvaramo Scope
        Tab.chainLocalSymbols(currentMethod);
        Tab.closeScope();
        
        if (currentMethod.getType() != Tab.noType && ! hasReturn) // If it's NOT "void" type and we DO NOT have a "return" - Error
        {
            report_error("[Semanticka greska: MethodDecl] Ne postoji \"return\" iskaz u metodi koja NIJE \"void\", tj. koja ima povratni tip", methodDecl);
        }
        
        currentMethod = null;
        hasReturn = false;
    }
    
    @Override
    public void visit(MethodRet_type methodRet_type) {
        // Everything necessary is going to get done in "Type" node which was visited before this one
    }
    
    
    @Override
    public void visit(MethodRet_void methodRet_void) {
        currentType = Tab.noType; // VOID type
    }
    
    
    // *********************************************************************************
    // ******************************* FORMAL PARAMETERS *******************************
    // *********************************************************************************
    
    @Override
    public void visit(FormPar_ident formPar_ident) {
        Obj formParObj = null;
        
        formParObj = Tab.currentScope().findSymbol(formPar_ident.getI2()); // .getI1() is Type in this case(Check the grammar)
        
        if (formParObj != null) { // If it's NOT null that indicates that it's already in use, i.e. It DOES already exist
            report_error("Dvostruko deklarisan FORMALNI PARAMETAR \"" + formPar_ident.getI2() + "\"", formPar_ident);
        }
        else {
            formParObj = Tab.insert(Obj.Var, formPar_ident.getI2(), currentType);
            formParObj.setFpPos(1); // FpPos must be 1 for every Obj node that represents formal parameter in current method.
            
            currentMethod.setLevel(currentMethod.getLevel() + 1); // +1 formal parameter in current Method
        }
    }
    
    
    @Override
    public void visit(FormPar_ident_array formPar_ident_array) {
        Obj formParObj = null;
        
        formParObj = Tab.currentScope().findSymbol(formPar_ident_array.getI2()); // .getI1() is Type in this case(Check the grammar)
        
        if (formParObj != null) { // If it's NOT null that indicates that it's already in use, i.e. It DOES already exist
            report_error("Dvostruko deklarisan FORMALNI PARAMETAR \"" + formPar_ident_array.getI2() + "\"", formPar_ident_array);
        }
        else {
            formParObj = Tab.insert(Obj.Var, formPar_ident_array.getI2(), new Struct(Struct.Array, currentType));
            formParObj.setFpPos(1); // FpPos must be 1 for every Obj node that represents formal parameter in current method.
            
            currentMethod.setLevel(currentMethod.getLevel() + 1); // +1 formal parameter in current Method
        }
    }
    
    
    @Override
    public void visit(FormParList_repete formParList_repete) {
        if (currentMethod.getName().equalsIgnoreCase("main") && currentMethod.getLevel() > 0) {
            report_error("Metoda \"main\" NE SME da ima formalne parametre! ", formParList_repete);
            
            if (twoMainVoidMethods == false) {
                mainMethod = null;
            }
            
            return;        
        }
    }
    
    
    
    
    // *****************************************************************************************************
    // *****************************************************************************************************
    // ***********************************************        **********************************************
    // *********************************************** USLOVI **********************************************
    // ***********************************************        **********************************************
    // *****************************************************************************************************
    // *****************************************************************************************************
    
    
    // ***************************************************************************
    // ******************************* FACTOR_ONLY *******************************
    // ***************************************************************************
    
    @Override
    public void visit(FactorOnly_des factorOnly_des) {
        factorOnly_des.struct = factorOnly_des.getDesignator().obj.getType(); // obj je Objektni cvor, a Strukturni dobijamo sa .getType()
    }
    
    @Override
    public void visit(FactorOnly_des_actparlist factorOnly_des_actparlist) {
        
        if (factorOnly_des_actparlist.getDesignator().obj.getKind() != Obj.Meth) {
            report_error("[Semanticka greska: FactorOnly_des_actparlist] Pokusaj poziva necega, tj. \"" + factorOnly_des_actparlist.getDesignator().obj.getName() + "\", sto NIJE metoda", factorOnly_des_actparlist);
            factorOnly_des_actparlist.struct = Tab.noType; // Greska, ali "void" tehnicki
        }
        else {
            factorOnly_des_actparlist.struct = factorOnly_des_actparlist.getDesignator().obj.getType(); // .getType() je povratna vrednost same metode
            
            List<Struct> list_formalParameters = new ArrayList<>();
            
            for (Obj localSymbol : factorOnly_des_actparlist.getDesignator().obj.getLocalSymbols()) {
                
                // If some Obj node has a FpPos == 1, that means it's a formal parameter kind of variable
                // If some Obj node has Level == 1, that means it's a variable(or formal parameter) WITHIN the function, not in Program or Universal Scope
                if (localSymbol.getKind() == Obj.Var && localSymbol.getLevel() == 1 && localSymbol.getFpPos() == 1) {
                    list_formalParameters.add(localSymbol.getType()); // Jer je localSymbol Obj-ektni cvor, a .getType() daje STRUKTURNI cvor
                }
            }
            
            // TODO: Ovo mozes da zakomentarises, ova tri if-elsea
//            if (factorOnly_des_actparlist.getDesignator().obj.getName() == "ord")
//            {
//                list_formalParameters.add(Tab.charType);
//            }
//            else if (factorOnly_des_actparlist.getDesignator().obj.getName() == "len")
//            {
//                Struct arrayType = new Struct(Struct.Array);
//                arrayType.setElementType(Tab.noType);
//                list_formalParameters.add(arrayType);
//            }
//            else if (factorOnly_des_actparlist.getDesignator().obj.getName() == "chr")
//            {
//                list_formalParameters.add(Tab.intType);                
//            }

            ArgumentsCounter argumentsCounter = new ArgumentsCounter();
            factorOnly_des_actparlist.getActParList().traverseBottomUp(argumentsCounter);
            
            List<Struct> list_arguments = argumentsCounter.list_arguments;
            
            if (list_arguments.size() > 0) {
                // report_info("DETECT: Koriscenje formalnog ARGUMENTA funkcije: \"" + factorOnly_des_actparlist.getDesignator().obj.getName() + "\", Kind: \"" + factorOnly_des_actparlist.getDesignator().obj.getKind() + "\", ", factorOnly_des_actparlist);
                System.out.println("");
            }
            
            try {
                if (list_formalParameters.size() != list_arguments.size()) {
                    throw new Exception("Exception: Razlicit broj");
                }
                
                for (int i = 0; i < list_arguments.size(); i++) // Here we are certain that list_formalParameters.size() and list_arguments.size() are the SAME
                {
                    Struct currentFormalParameter = list_formalParameters.get(i);
                    Struct currentActualArgument  = list_arguments.get(i);
                    
                    if ( ! currentActualArgument.assignableTo(currentFormalParameter))
                    {
                        throw new Exception("Exception: Razlika u tipovima");
                    }
                }
                System.out.println("");
                // report_info("DETECT: Poziv globalne funkcije: \"" + factorOnly_des_actparlist.getDesignator().obj.getName() + "\", Kind: \"" + factorOnly_des_actparlist.getDesignator().obj.getKind() + "\", ", factorOnly_des_actparlist);
            }
            catch (Exception e) {
                String name = factorOnly_des_actparlist.getDesignator().obj.getName();
                
                System.out.println("Broj Parametara: " + list_formalParameters.size());
                System.out.println("Broj Argumenata: " + list_arguments.size());

                report_error("[" + e.getMessage() + " - Semanticka greska: FactorOnly_des_actparlist] Broj formalih parametara i stvarnih argumenata se RAZLIKUJE, pri pozivu metode: \"" + name + "\"", factorOnly_des_actparlist);
            }
            
            
        }
    }
    
    
    @Override
    public void visit(FactorOnly_num factorOnly_num)
    { 
        factorOnly_num.struct = Tab.intType;
    }
    
    @Override
    public void visit(FactorOnly_char factorOnly_char)
    { 
        factorOnly_char.struct = Tab.charType;
    }
    
    @Override
    public void visit(FactorOnly_bool factorOnly_bool)
    { 
        factorOnly_bool.struct = sem_boolType;
    }
    
    @Override
    public void visit(Factor factor)
    {
        if (factor.getUnary() instanceof Unary_minus) // Minus happened
        { 
            if (factor.getFactorOnly().struct.equals(Tab.intType))
            {
                factor.struct = Tab.intType;
            }
            else
            {
                report_error("[Semanticka greska: Factor] Pokusaj negacije vrednosti koja nije tipa \"int\",", factor);
                factor.struct = Tab.noType; // So that when we compare, it will always be a mismatch
            }
        }
        else
        {
            factor.struct = factor.getFactorOnly().struct; // If there is NO minus detected, everything specified by grammar
        }
    }
    
    @Override
    public void visit(FactorOnly_new_array factorOnly_new_array) {
        if (factorOnly_new_array.getExpr().struct != Tab.intType) {
            report_error("[Semanticka greska: FactorOnly_new_array] Izraz(Expr) kojim se specificira velicina niza NIJE \"int\" tipa,", factorOnly_new_array);
            factorOnly_new_array.struct = Tab.noType;
        }
        else {
            factorOnly_new_array.struct = new Struct(Struct.Array, currentType);
            // Za Matrix ce da bude: new Struct(Struct.Array, new Struct(Struct.Array, currentType));
        }
    }
    
    
    @Override
    public void visit(FactorOnly_new_matrix factorOnly_new_matrix) {
        
        boolean bothExprsAreIntType = true;
        
        if (factorOnly_new_matrix.getExpr().struct != Tab.intType) {
            report_error("[Semanticka greska: FactorOnly_new_matrix] Izraz(Expr. Prvi, tj. levlji) kojim se specificira velicina niza NIJE \"int\" tipa,", factorOnly_new_matrix);
            factorOnly_new_matrix.struct = Tab.noType;
            bothExprsAreIntType = false;
        }
        
        if (factorOnly_new_matrix.getExpr().struct != Tab.intType) {
            report_error("[Semanticka greska: FactorOnly_new_matrix] Izraz(Expr. Drugi, tj. desniji) kojim se specificira velicina niza NIJE \"int\" tipa,", factorOnly_new_matrix);
            factorOnly_new_matrix.struct = Tab.noType;
            
            bothExprsAreIntType = false;
        }
        
        
        if (bothExprsAreIntType == true) {
            System.out.println("\n\tAlokaaaacija matrice");
            factorOnly_new_matrix.struct = new Struct(Struct.Array, new Struct(Struct.Array, currentType));
        }
        
    }
    
    
    
    @Override
    public void visit(FactorOnly_expr factorOnly_expr) {
        factorOnly_expr.struct = factorOnly_expr.getExpr().struct;
    }
    
    // **************************************************************************
    // ******************************* DESIGNATOR *******************************
    // **************************************************************************
    
    @Override
    public void visit(Designator_variable designator_variable) {
        Obj variableObj = Tab.find(designator_variable.getI1());
        
        if (variableObj == Tab.noObj) {
            report_error("[Semanticka greska: Designator_variable] Pokusao se pristup nedefinisanoj promenljivoj: \"" + designator_variable.getI1() + "\",", designator_variable);
            designator_variable.obj = Tab.noObj;
        }
        else if (variableObj.getKind() != Obj.Var && variableObj.getKind() != Obj.Con && variableObj.getKind() != Obj.Meth) {
            report_error("[Semanticka greska: Designator_variable] Nije adekvatna promenljiva: \"" + designator_variable.getI1() + "\",", designator_variable);
            designator_variable.obj = Tab.noObj;
        }
        else {
            designator_variable.obj = variableObj;
            
            if (variableObj.getKind() == Obj.Con) {
                System.out.println("");
                // report_info("DETECT: Upotreba KONSTANTE: \"" + variableObj.getName() + "\", Kind: \"" + variableObj.getKind() + "\",", designator_variable);
            }
            // If some Obj node has Level == 1 for LOCAL variable and Level == 0 for Program or Universal Scope
            else if(variableObj.getKind() == Obj.Var && variableObj.getLevel() == 0) {
                System.out.println("");
                // report_info("DETECT: Upotreba GLOBALNE promenljive: \"" + variableObj.getName() + "\", Kind: \"" + variableObj.getKind() + "\",", designator_variable);
            }
            else if(variableObj.getKind() == Obj.Var && variableObj.getLevel() == 1) {
                System.out.println("");
                // report_info("DETECT: Upotreba LOKALNE promenljive: \"" + variableObj.getName() + "\", Kind: \"" + variableObj.getKind() + "\",", designator_variable);
            }
        }
    }
    
    @Override
    public void visit(DesignatorArrayMatrixName designatorArrayMatrixName) {
        
        if (designatorArrayMatrixName.getParent().getClass() == Designator_array.class) { // Dosao iz Designator_array-a
            
            Obj arrayObj = Tab.find(designatorArrayMatrixName.getI1());
            
            if (arrayObj == Tab.noObj) {
                report_error("[Semanticka greska(arr deo): DesignatorArrayMatrixName] Pokusao se pristup nedefinisanoj promenljivoj: \"" + designatorArrayMatrixName.getI1() + "\",", designatorArrayMatrixName);
                designatorArrayMatrixName.obj = Tab.noObj;
            }
            else if (arrayObj.getKind() != Obj.Var
                                ||
                     arrayObj.getType().getKind() != Struct.Array
                                 ||
                      (
                       arrayObj.getType().getElemType() != Tab.intType &&
                       arrayObj.getType().getElemType() != Tab.charType &&
                       arrayObj.getType().getElemType() != sem_boolType
                      )
                     )
            {
                report_error("[Semanticka greska(arr deo): DesignatorArrayMatrixName] Promenljiva: \"" + designatorArrayMatrixName.getI1() + "\" postoji, ali NIJE prost niz,", designatorArrayMatrixName);
                designatorArrayMatrixName.obj = Tab.noObj;
            }
            else {
                // Ako je to sve u redu, onda ja SIGURNO prosledjujem neki Obj-ektni cvor NIZA!
                designatorArrayMatrixName.obj = arrayObj;            
            }
            
            // System.out.println("\n\tCEEEEEEVUU: " + Designator_array.class);
        }
        else { // Dosao iz Designator_matrix-a
            
            Obj matrixObj = Tab.find(designatorArrayMatrixName.getI1());                
        
            
            if (matrixObj == Tab.noObj) {
                report_error("[Semanticka greska(matrix deo): DesignatorArrayMatrixName] Pokusao se pristup nedefinisanoj promenljivoj: \"" + designatorArrayMatrixName.getI1() + "\",", designatorArrayMatrixName);
                designatorArrayMatrixName.obj = Tab.noObj;
            }
            else if (matrixObj.getKind() != Obj.Var
                                ||
                     matrixObj.getType().getKind() != Struct.Array // TODO: Fali daa proveris da je adekvatan niz (!= arra && (!= intType && != charType ...))
                                 ||
                     matrixObj.getType().getElemType().getKind() != Struct.Array
                                ||
                      (
                       matrixObj.getType().getElemType().getElemType() != Tab.intType &&
                       matrixObj.getType().getElemType().getElemType() != Tab.charType &&
                       matrixObj.getType().getElemType().getElemType() != sem_boolType
                      )
                     )
            {
                report_error("[Semanticka greska(matrix deo): DesignatorArrayMatrixName] Promenljiva: \"" + designatorArrayMatrixName.getI1() + "\" postoji, ali [ili NIJE matrica ili NIJE matrica prostog(int, char, bool) tipa],", designatorArrayMatrixName);
                designatorArrayMatrixName.obj = Tab.noObj;
            }
            else {
                // Ako je to sve u redu, onda ja SIGURNO prosledjujem neki Obj-ektni cvor MATRICE!
                // Taj Obj-ektni cvor pokazuje na Strukturni cvor "Struct.Array", a on takodje pokazuje na drugi Strukturni cvor "Struct.Array"
                designatorArrayMatrixName.obj = matrixObj;   
                
                

            }
        }

    }
    
    
    @Override
    public void visit(Designator_array designator_array) {
        Obj arrayObj = designator_array.getDesignatorArrayMatrixName().obj;
        
        if (arrayObj == Tab.noObj) {
            designator_array.obj = Tab.noObj;
        }
        else if (designator_array.getExpr().struct != Tab.intType) {
            report_error("[Semanticka greska: Designator_array] Pokusaj indeksiranja izrazom(Expr-om) koji NIJE tipa \"int\",", designator_array);
            designator_array.obj = Tab.noObj;
        }
        else { // Vrati Obj-ektni cvor "kind"-a(gistro) "Elem". To je neki pseudo-Kind u Obj-ektnom cvoru.
            designator_array.obj = new Obj(Obj.Elem, arrayObj.getName() + "[$]", arrayObj.getType().getElemType());
            
            
            System.out.println("");
            // report_info("DETECT: Pristup elementu niza: \"" + arrayObj.getName() + "\", Kind: \"" + arrayObj.getKind() + "\",", designator_array);
        }
    }
    
    @Override
    public void visit(Designator_matrix designator_matrix) {
        Obj matrixObj = designator_matrix.getDesignatorArrayMatrixName().obj;
        
        if (matrixObj == Tab.noObj) {
            designator_matrix.obj = Tab.noObj;
        }
//        else if (designator_matrix.getExpr().struct != Tab.intType) {
//            report_error("[Semanticka greska: Designator_array] Pokusaj indeksiranja izrazom(Expr-om) koji NIJE tipa \"int\",", designator_matrix);
//            designator_matrix.obj = Tab.noObj;
//        }
        else if (designator_matrix.getExpr().struct != Tab.intType) {
            report_error("[Semanticka greska: Designator_matrix] Pokusaj indeksiranja (prvim, tj. levljim) izrazom(Expr-om) koji NIJE tipa \"int\",", designator_matrix);
            designator_matrix.obj = Tab.noObj;
        }
        else if (designator_matrix.getExpr1().struct != Tab.intType) {
            report_error("[Semanticka greska: Designator_matrix] Pokusaj indeksiranja (drugim, tj. desnijim) izrazom(Expr-om) koji NIJE tipa \"int\",", designator_matrix);
            designator_matrix.obj = Tab.noObj;
        }
        else { // Vrati Obj-ektni cvor "kind"-a(gistro) "Elem". To je neki pseudo-Kind u Obj-ektnom cvoru.
            
            // sa .getTyp() od Obj-ektnog cvora dodbijamo Strukturni cvor kind-a Array, a onda on sa elemType pokazuje na drugi Strukturni
            // cvor isto kind-a Array(ali to je drugi Strukturni cvor, nije cirkularno), a on sa svojim elemType pokazuje na (int | char | bool)
            designator_matrix.obj = new Obj(Obj.Elem, matrixObj.getName() + "[$][$]", matrixObj.getType().getElemType().getElemType());
            
            // System.out.println("\n\t[designator_matrix}Ovdee sam!");
        }
    }
    
    
    
    // ********************************************************************
    // ******************************* EXPR *******************************
    // ********************************************************************
    
    @Override
    public void visit(MulopFactorList_factor mulopFactorList_factor) {
        mulopFactorList_factor.struct = mulopFactorList_factor.getFactor().struct;
    }
    
    
    @Override
    public void visit(MulopFactorList_mulop_factor mulopFactorList_mulop_factor) {
        Struct leftFactor  = mulopFactorList_mulop_factor.getMulopFactorList().struct;
        Struct rightFactor = mulopFactorList_mulop_factor.getFactor().struct;
        
        if (leftFactor == Tab.intType && rightFactor == Tab.intType) {
            mulopFactorList_mulop_factor.struct = Tab.intType;
        }
        else {
            report_error("[Semanticka greska: MulopFactorList_mulop_factor] Pokusaj mnozenja sa tipom koji NIJE \"int\",", mulopFactorList_mulop_factor);
            mulopFactorList_mulop_factor.struct = Tab.noType;
        }
    }
    
    @Override
    public void visit(Term term) {
        term.struct = term.getMulopFactorList().struct;
    }
    
    
    
    @Override
    public void visit(AddopTermList_term addopTermList_term) {
        addopTermList_term.struct = addopTermList_term.getTerm().struct;
    }
    
    
    @Override
    public void visit(AddopTermList_addop_term addopTermList_addop_term) {
        
        Struct leftTerm  = addopTermList_addop_term.getAddopTermList().struct;
        Struct rightTerm = addopTermList_addop_term.getTerm().struct;
        
        if (leftTerm == Tab.intType && rightTerm == Tab.intType) {
            addopTermList_addop_term.struct = Tab.intType;
        }
        else {
            report_error("[Semanticka greska: AddopTermList_addop_term] Pokusaj sabiranja sa tipom koji NIJE \"int\",", addopTermList_addop_term);
            addopTermList_addop_term.struct = Tab.noType;
        }
    }
    
    
    @Override
    public void visit(Expr expr) {
        expr.struct = expr.getAddopTermList().struct;
    }
    
    
    
    // **************************************************************************************
    // ******************************* DESIGNATOR STATEMENTS  *******************************
    // **************************************************************************************
    
    
    
    @Override
    public void visit(DesignatorStatement_assign designatorStatement_assign) {
        
        // If it's not a variable or Elem(array or matrix) - Error
        if (designatorStatement_assign.getDesignator().obj.getKind() != Obj.Var &&
            designatorStatement_assign.getDesignator().obj.getKind() != Obj.Elem)
        {
            report_error("[Semanticka greska: DesignatorStatement_assign] Nemoguce je(nije takvog tipa da u nju moze biti dodeljivano) bilosta dodeliti promenljivoj \"" + designatorStatement_assign.getDesignator().obj.getName() + "\"", designatorStatement_assign);
        }
        else if ( ! designatorStatement_assign.getExpr().struct.assignableTo(designatorStatement_assign.getDesignator().obj.getType()))
        {
            report_error("[Semanticka greska: DesignatorStatement_assign] Nekompatibilna dodela u promenljivu \"" + designatorStatement_assign.getDesignator().obj.getName() + "\"", designatorStatement_assign);
        }
    }
    
    
    @Override
    public void visit(DesignatorStatement_increment designatorStatement_increment) {
        // If it's not a variable or Elem(array or matrix) - Error
        if (designatorStatement_increment.getDesignator().obj.getKind() != Obj.Var &&
            designatorStatement_increment.getDesignator().obj.getKind() != Obj.Elem)
        {
            report_error("[Semanticka greska: DesignatorStatement_increment] Nemoguce je(nije promenljiva, niz ili matrica) inkrementirati promenljivu/element \"" + designatorStatement_increment.getDesignator().obj.getName() + "\"", designatorStatement_increment);
        }
        else if (designatorStatement_increment.getDesignator().obj.getType() != Tab.intType)
        {
            report_error("[Semanticka greska: DesignatorStatement_increment] Da bi se inkrementirala promenljiva/element \"" + designatorStatement_increment.getDesignator().obj.getName() + "\", morala bi da bude tipa int,", designatorStatement_increment);
        }
    }
    
    
    @Override
    public void visit(DesignatorStatement_decrement designatorStatement_decrement) {
        
        // If it's not a variable or Elem(array or matrix) - Error
        if (designatorStatement_decrement.getDesignator().obj.getKind() != Obj.Var &&
            designatorStatement_decrement.getDesignator().obj.getKind() != Obj.Elem)
        {
            report_error("[Semanticka greska: DesignatorStatement_decrement] Nemoguce je(nije promenljiva, niz ili matrica) dekrementirati promenljivu/element \"" + designatorStatement_decrement.getDesignator().obj.getName() + "\"", designatorStatement_decrement);
        }
        else if (designatorStatement_decrement.getDesignator().obj.getType() != Tab.intType)
        {
            report_error("[Semanticka greska: DesignatorStatement_decrement] Da bi se dekrementirala promenljiva/element \"" + designatorStatement_decrement.getDesignator().obj.getName() + "\", morala bi da bude tipa int,", designatorStatement_decrement);
        }
    }
    
    
    @Override
    public void visit(DesignatorStatement_parens designatorStatement_parens) {
        
        if (designatorStatement_parens.getDesignator().obj.getKind() != Obj.Meth) {
            report_error("[Semanticka greska: DesignatorStatement_parens] Pokusaj poziva necega, tj. \"" + designatorStatement_parens.getDesignator().obj.getName() + "\", sto NIJE metoda", designatorStatement_parens);
        }
        else {
            List<Struct> list_formalParameters = new ArrayList<>();
            
            for (Obj localSymbol : designatorStatement_parens.getDesignator().obj.getLocalSymbols())
            {
                // If some Obj node has a FpPos == 1, that means it's a formal parameter kind of variable
                // If some Obj node has Level == 1, that means it's a LOCAL variable(or formal parameter) WITHIN the function, not in Program or Universal Scope
                if (localSymbol.getKind() == Obj.Var && localSymbol.getLevel() == 1 && localSymbol.getFpPos() == 1)
                {
                    list_formalParameters.add(localSymbol.getType()); // Jer je localSymbol Obj-ektni cvor, a .getType() daje STRUKTURNI cvor
                }
            }
            
            
            // Ovde kad bih, tj. sa LEVE strane, pozvao chr('a'); Pukla bi semanticka jer ce pisati da je broj formalni parametara 0, a actual 1.

            ArgumentsCounter argumentsCounter = new ArgumentsCounter();
            designatorStatement_parens.getActParList().traverseBottomUp(argumentsCounter);
            
            
            List<Struct> list_arguments = argumentsCounter.list_arguments;
            
            if (list_arguments.size() > 0) {
                System.out.println("");
                // report_info("DETECT: Koriscenje formalnog ARGUMENTA funkcije: \"" + designatorStatement_parens.getDesignator().obj.getName() + "\", Kind: \"" + designatorStatement_parens.getDesignator().obj.getKind() + "\", ", designatorStatement_parens);
            }
            
            try {
                if (list_formalParameters.size() != list_arguments.size()) {
                    throw new Exception("Exception: Razlicit broj");
                }
                
                for (int i = 0; i < list_arguments.size(); i++) // Here we are certain that:   list_formalParameters.size() == list_arguments.size()
                {
                    Struct currentFormalParameter = list_formalParameters.get(i);
                    Struct currentActualArgument  = list_arguments.get(i);
                    
                    if ( ! currentActualArgument.assignableTo(currentFormalParameter))
                    {
                        throw new Exception("Exception: Razlika u tipovima");
                    }
                }
                System.out.println("");
                // report_info("DETECT: Poziv globalne funkcije: \"" + designatorStatement_parens.getDesignator().obj.getName() + "\", Kind: \"" + designatorStatement_parens.getDesignator().obj.getKind() + "\", ", designatorStatement_parens);
            }
            catch (Exception e) {
                String name = designatorStatement_parens.getDesignator().obj.getName();
                report_error("[" + e.getMessage() + " - Semanticka greska: DesignatorStatement_parens] Broj formalih parametara i stvarnih argumenata se RAZLIKUJE, pri pozivu metode: \"" + name + "\"", designatorStatement_parens);
            }
            
//            report_error("Broj Parametara: " + list_formalParameters.size(), designatorStatement_parens);
//            report_error("Broj Argumenata: " + list_arguments.size(), designatorStatement_parens);
        }
    }
    
    
    
    @Override
    public void visit(DesignatorStatement_complicated designatorStatement_complicated) {
        
        Obj afterAssignDesignatorObj  = designatorStatement_complicated.getDesignator1().obj; // The far-right one
        Obj beforeAssignDesignatorObj = designatorStatement_complicated.getDesignator().obj;  // The one after '*', but before ']'
        

        
        // Niz je Obj-ektnog tipa Obj.Var
        // Niz-ov Obj-ektni cvor sa "type" pokazuje na Strukturni cvor tipa Struct.Array
        // taj strukturni cvor NE SME da pokazuje na nov Struct.Array, tj. ceo Designator NE SME da bude matrica, vec MORA da bude niz
        // Zato taj Struct-urni cvor Array MORA da pokazuje odmah na Strukturni cvor tipa "int", "char" ili "bool".
        if (afterAssignDesignatorObj.getKind() != Obj.Var
                ||
            afterAssignDesignatorObj.getType().getKind() != Struct.Array
                ||
            (
             afterAssignDesignatorObj.getType().getElemType() != Tab.intType &&
             afterAssignDesignatorObj.getType().getElemType() != Tab.charType &&
             afterAssignDesignatorObj.getType().getElemType() != sem_boolType
            )
           )
        {
            report_error("[Semanticka greska: DesignatorStatement_complicated] Designator \"" + afterAssignDesignatorObj.getName() + "\" nakon(desno) od znaka \"=\" MORA da bude NIZ!", designatorStatement_complicated);
        }
        else if (beforeAssignDesignatorObj.getKind() != Obj.Var
                    ||
                 beforeAssignDesignatorObj.getType().getKind() != Struct.Array
                    ||
                 (
                  beforeAssignDesignatorObj.getType().getElemType() != Tab.intType &&
                  beforeAssignDesignatorObj.getType().getElemType() != Tab.charType &&
                  beforeAssignDesignatorObj.getType().getElemType() != sem_boolType
                 )
                )
        {
            report_error("[Semanticka greska: DesignatorStatement_complicated] Designator \"" + beforeAssignDesignatorObj.getName() +" pre(levo) od znaka \"=\" MORA da bude NIZ!", designatorStatement_complicated);
        }
        else if ( ! NEVER_BEEN_DesignatorOptionList_des && between_commas_there_is_type && ! afterAssignDesignatorObj.getType().getElemType().assignableTo(designatorStatement_complicated.getDesignatorOptionList().struct))
        {
            System.out.println("\n\t\tStruct: " + designatorStatement_complicated.getDesignatorOptionList().struct.getKind());
            report_error("[Semanticka greska: DesignatorStatement_complicated (elements list)] Tip elementa niza nakon(desno) od znaka \"=\" je RAZLICIT od tipa sa leve strane znaka \"*\" u uglastim zagradama!", designatorStatement_complicated);
        }
        else if ( ! beforeAssignDesignatorObj.getType().getElemType().assignableTo(afterAssignDesignatorObj.getType().getElemType()))
        {
            report_error("[Semanticka greska: DesignatorStatement_complicated (after asterisk)] Tip elementa niza nakon(desno) od znaka \"=\" je RAZLICIT od tipa sa DESNE strane znaka \"*\" u uglastim zagradama!", designatorStatement_complicated);
        }
        
        NEVER_BEEN_DesignatorOptionList_des = true;
    }
    
    
    @Override
    public void visit(DesignatorOption_eps designatorOption_eps) {
        designatorOption_eps.struct = Tab.noType;
    }
    
    @Override
    public void visit(DesignatorOption_des designatorOption_des) {
        designatorOption_des.struct = designatorOption_des.getDesignator().obj.getType();            

    }
    
    
    @Override
    public void visit(DesignatorOptionList_eps designatorOptionList_eps) {
        designatorOptionList_eps.struct = Tab.noType;
        
        System.out.println("\n\tJEDDNOM USAO OVDE!");
        
        ENTERED_DesignatorOptionList_eps = true;
    }
    
    @Override
    public void visit(DesignatorOptionList_des designatorOptionList_des) {
        
        NEVER_BEEN_DesignatorOptionList_des = false;
        
        if (ENTERED_DesignatorOptionList_eps) { // Then this is the Lowest node in the Right-recursion
            
            System.out.println("\n\tA onda usao ovde!" + designatorOptionList_des.getDesignatorOption().struct.getKind());
            
            designatorOptionList_des.struct = designatorOptionList_des.getDesignatorOption().struct; // This ".getDesignatorOption()" can be Tab.noType if DesignatorOption was DesignatorOption_eps
            ENTERED_DesignatorOptionList_eps = false;
        }
        else {
            
            // If it is NOT void(it's specific type, it's not omitted left of the comma, only then check if the types are good
            
            // If both DesignatorOption and DesignatorOptionList are some NON-void type, then check if they are different. If they are - error
            if (designatorOptionList_des.getDesignatorOption().struct != Tab.noType     &&
                designatorOptionList_des.getDesignatorOptionList().struct != Tab.noType &&    
                designatorOptionList_des.getDesignatorOption().struct != designatorOptionList_des.getDesignatorOptionList().struct) { // check if they are different. If they are - error
                
                System.out.println("\n\tPrvi:: " + designatorOptionList_des.getDesignatorOption().struct.getKind());
                System.out.println("\n\tDrug:: " + designatorOptionList_des.getDesignatorOptionList().struct.getKind());
                
                report_error("[Semanticka greska: DesignatorOptionList_des] Designatori odvojeni zarezima, sa leve strane \"*\" u uglastim zagradama, NISU istog tipa!", designatorOptionList_des);
                designatorOptionList_des.struct = Tab.noType;
            }
            else {
                between_commas_there_is_type = true;
                
                // Pick one non-epsilon out of the two between which is ',' and set it to the current node's struct
                if (designatorOptionList_des.getDesignatorOption().struct != Tab.noType)
                    designatorOptionList_des.struct = designatorOptionList_des.getDesignatorOption().struct;
                else if (designatorOptionList_des.getDesignatorOptionList().struct != Tab.noType)
                    designatorOptionList_des.struct = designatorOptionList_des.getDesignatorOptionList().struct;
                else // Otherwise, both are empty
                {
                    designatorOptionList_des.struct = Tab.noType;
                    between_commas_there_is_type = false;
                }
            }
        }
    }
    
    
    
    
    
    
    // ***************************************************************************
    // ******************************* STATEMENTS  *******************************
    // ***************************************************************************
    
    @Override
    public void visit(Statement_read statement_read) {
        // If it's not a variable or Elem(array or matrix) - Error
        
        if (statement_read.getDesignator().obj.getKind() != Obj.Var &&
            statement_read.getDesignator().obj.getKind() != Obj.Elem)
        {
            report_error("[Semanticka greska: Statement_read] Nemoguce Read-ovati u \"" + statement_read.getDesignator().obj.getName() + "\" jer nije ni promenljiva, ni niz ni matrica", statement_read);
        }
        else if (statement_read.getDesignator().obj.getType() != Tab.intType && statement_read.getDesignator().obj.getType() != Tab.charType && statement_read.getDesignator().obj.getType() != sem_boolType)
        {
            report_error("[Semanticka greska: Statement_read] Nemoguce Read-ovati promenljivu/element koja nije \"int\", \"char\" ili \"bool\" tipa,", statement_read);
        }
    }
    
    @Override
    public void visit(Statement_print_one statement_print_one) {
        
        if (statement_print_one.getExpr().struct != Tab.intType && statement_print_one.getExpr().struct != Tab.charType && statement_print_one.getExpr().struct != sem_boolType)
        {
            report_error("[Semanticka greska: Statement_print_one] Nemoguce Print-ovati izraz(Expr) koji nije ni \"int\", ni \"char\", ni \"bool\" tipa,", statement_print_one);
        }
    }
    
    
    @Override
    public void visit(Statement_print_two statement_print_two) {
        
        if (statement_print_two.getExpr().struct != Tab.intType && statement_print_two.getExpr().struct != Tab.charType && statement_print_two.getExpr().struct != sem_boolType)
        {
            report_error("[Semanticka greska: Statement_print_one] Nemoguce Print-ovati izraz(Expr) koji nije ni \"int\", ni \"char\", ni \"bool\" tipa,", statement_print_two);
        }
    }
    
    @Override
    public void visit(Statement_return_one statement_return_one) {
        hasReturn = true;
        
        if (currentMethod.getType() != Tab.noType) {
       
            //report_error("[Semanticka greska: Statement_return_one] Povratna vrednost specificirana uz \"return\" iskaz u \"void\" metodi!", statement_return_one);
            report_error("[Semanticka greska: Statement_return_one] Iskaz \"return\" NEMA povratnu vrednost u metodi sa povratnim tipom \"" +currentMethod.getType().getKind() + "\"(pogledaj Struct klasu)" , statement_return_one);
        }
    }
    
    @Override
    public void visit(Statement_return_two statement_return_two) {
        
        //System.out.println("\n\tOvde saaam, expr: " + statement_return_two.getExpr().struct.getKind() + ", a povratni tip: " + currentMethod.getType().getKind());
        
        if (statement_return_two.getExpr().struct != currentMethod.getType()) {
            report_error("[Semanticka greska: Statement_return_two] Specificirana povratna vrednost iskaza(Expr-a) nekompatibilna sa naznacenim tipom povratne vrednosti metode,", statement_return_two);
        }
        hasReturn = true;
    }
    
    
    @Override
    public void visit(ForNonTerminal forNonTerminal) {
        forLoopNestedness++;
    }
    
    @Override
    public void visit(Statement_for statement_for) {
        
//        if ( ! breakPresent)
//            forLoopNestedness--; // Because we already "closed" this nestedness // TODO
        forLoopNestedness--; // Because we already "closed" this nestedness // TODO
    }
    
    
    @Override
    public void visit(Statement_break statement_break) {
        
        System.out.println("\n\tNestedness: " + forLoopNestedness);
        
        if (forLoopNestedness == 0) {
            report_error("[Semanticka greska: Statement_break] Naredna \"break\" napisana VAN \"for\" petlje!", statement_break);
        }
//        else {
//            breakPresent = true;
//            forLoopNestedness--;
//        }
    }
    
    @Override
    public void visit(Statement_continue statement_continue) {
        
        if (forLoopNestedness == 0) {
            report_error("[Semanticka greska: Statement_continue] Naredna \"continue\" napisana VAN \"for\" petlje!", statement_continue);
        }
    }
    
    
    
    // ***************************************************************************
    // ******************************* CONDITIONS  *******************************
    // ***************************************************************************

    @Override
    public void visit(CondFact_expr condFact_expr) {
        
        if (condFact_expr.getExpr().struct != sem_boolType) {
            report_error("[Semanticka greska: CondFact_expr] CondFact izraz(Expr) MORA biti \"bool\" tipa!", condFact_expr);
            condFact_expr.struct = Tab.noType;
        }
        else {
            condFact_expr.struct = sem_boolType;
        }
    }
    
    
    @Override
    public void visit(CondFact_expr_relop_expr condFact_expr_relop_expr) {
        Struct leftExpr = condFact_expr_relop_expr.getExpr().struct;
        Struct rightExpr = condFact_expr_relop_expr.getExpr1().struct;
        

        if ( ! leftExpr.compatibleWith(rightExpr)) {
            report_error("[Semanticka greska: CondFact_expr_relop_expr] CondFact izraz-i(Expr) NISU kompatibilni!", condFact_expr_relop_expr);
            condFact_expr_relop_expr.struct = Tab.noType;
        }
        else {
            
            if (leftExpr.isRefType() || rightExpr.isRefType())
            {
                if (condFact_expr_relop_expr.getRelop() instanceof Relop_equal ||
                    condFact_expr_relop_expr.getRelop() instanceof Relop_notequal)
                {
                    condFact_expr_relop_expr.struct = sem_boolType;
                }
                else
                {
                    report_error("[Semanticka greska: CondFact_expr_relop_expr] Promenljiva tipa niza ili matrice od relacionih(Relop) operatora sme koristiti SAMO \"==\" ili \"!=\"", condFact_expr_relop_expr);
                    condFact_expr_relop_expr.struct = Tab.noType;
                }
            }
            else // Sme se koristiti bilokoji Relop operator jer ni "levi" ni "desni" tip nisu tipa niza ili matrice.
            {
                condFact_expr_relop_expr.struct = sem_boolType;
            }

        }
    }
    
    
    
    // ***************************************************************************
    // *************************** CONDFACTS WITH AND  ***************************
    // ***************************************************************************
    
    // CondFacts with AND
    @Override
    public void visit(CondFactList_only condFactList_only) {
        condFactList_only.struct = condFactList_only.getCondFact().struct;
    }
    
    @Override
    public void visit(CondFactList_and condFactList_and) {
        Struct leftCondFact = condFactList_and.getCondFactList().struct;
        Struct rightCondFact = condFactList_and.getCondFact().struct;
        
        
        boolean bothAreBool = true;
        
        if (leftCondFact != sem_boolType) {
            report_error("[Semanticka greska: CondFactList_and] Prvi(levlji) CondFact NIJE \"bool\" tipa!", condFactList_and);
            bothAreBool = false;
        }
        
        if (rightCondFact != sem_boolType) {
            report_error("[Semanticka greska: CondFactList_and] Drugi(desniji) CondFact NIJE \"bool\" tipa!", condFactList_and);
            bothAreBool = false;
        }
        
        if (bothAreBool) {
            condFactList_and.struct = sem_boolType;
        }
        else {
            condFactList_and.struct = Tab.noType;
        }
    }
    
    @Override
    public void visit(CondTerm condTerm) {
        condTerm.struct = condTerm.getCondFactList().struct;
    }
    
    

    // **************************************************************************
    // *************************** CONDFACTS WITH OR  ***************************
    // **************************************************************************
    
    // CondFacts with OR
    @Override
    public void visit(CondTermList_only condTermList_only) {
        condTermList_only.struct = condTermList_only.getCondTerm().struct;
    }
    
    @Override
    public void visit(CondTermList_or condTermList_or) {
        Struct leftCondTerm = condTermList_or.getCondTermList().struct;
        Struct rightCondTerm = condTermList_or.getCondTerm().struct;
        
        
        boolean bothAreBool = true;
        
        if (leftCondTerm != sem_boolType) {
            report_error("[Semanticka greska: CondTermList_or] Prvi(levlji) CondTerm NIJE \"bool\" tipa!", condTermList_or);
            bothAreBool = false;
        }
        
        if (rightCondTerm != sem_boolType) {
            report_error("[Semanticka greska: CondTermList_or] Drugi(desniji) CondTerm NIJE \"bool\" tipa!", condTermList_or);
            bothAreBool = false;
        }
        
        if (bothAreBool) {
            condTermList_or.struct = sem_boolType;
        }
        else {
            condTermList_or.struct = Tab.noType;
        }
    }
    
    @Override
    public void visit(Condition condition) {
        condition.struct = condition.getCondTermList().struct;
        
        if (condition.struct != sem_boolType) {
            report_error("[Semanticka greska: Condition] Uslov(Condition) NIJE tipa \"bool\"!", condition);
        }
    }
    
    
    
    @Override
    public void visit(CondFactOption_cond_fact condFactOption_cond_fact) {
        condFactOption_cond_fact.struct = condFactOption_cond_fact.getCondFact().struct;
    }
    
    
    @Override
    public void visit(CondFactOption_eps condFactOption_eps) {
        condFactOption_eps.struct = Tab.noType;
    }
    
}
