package rs.ac.bg.etf.pp1;

import rs.ac.bg.etf.pp1.ast.*;

import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Stack;



public class ArgumentsCounter extends VisitorAdaptor {

    
    List<Struct> list_arguments = new ArrayList<>();
    
    Stack<List<Struct>> stack_listArguments = new Stack<>();
    
    @Override
    public void visit(ActPar actPar) {
        
        stack_listArguments.peek().add(actPar.getExpr().struct);
        // list_arguments.add(actPar.getExpr().struct);
    }
    
    @Override
    public void visit(ActParHelper actParHelper) {
        stack_listArguments.push(new ArrayList<>());
    }
    
    @Override
    public void visit(ActParList_repete actParList_repete) {
        list_arguments = stack_listArguments.pop();
    }
    
    @Override
    public void visit(ActParList_eps actParList_eps) {
        list_arguments = stack_listArguments.pop();
    }
}
