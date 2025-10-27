// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class MethodDecl implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private MethodRet MethodRet;
    private MethodName MethodName;
    private FormParList FormParList;
    private VarDeclListRepete VarDeclListRepete;
    private StatementList StatementList;

    public MethodDecl (MethodRet MethodRet, MethodName MethodName, FormParList FormParList, VarDeclListRepete VarDeclListRepete, StatementList StatementList) {
        this.MethodRet=MethodRet;
        if(MethodRet!=null) MethodRet.setParent(this);
        this.MethodName=MethodName;
        if(MethodName!=null) MethodName.setParent(this);
        this.FormParList=FormParList;
        if(FormParList!=null) FormParList.setParent(this);
        this.VarDeclListRepete=VarDeclListRepete;
        if(VarDeclListRepete!=null) VarDeclListRepete.setParent(this);
        this.StatementList=StatementList;
        if(StatementList!=null) StatementList.setParent(this);
    }

    public MethodRet getMethodRet() {
        return MethodRet;
    }

    public void setMethodRet(MethodRet MethodRet) {
        this.MethodRet=MethodRet;
    }

    public MethodName getMethodName() {
        return MethodName;
    }

    public void setMethodName(MethodName MethodName) {
        this.MethodName=MethodName;
    }

    public FormParList getFormParList() {
        return FormParList;
    }

    public void setFormParList(FormParList FormParList) {
        this.FormParList=FormParList;
    }

    public VarDeclListRepete getVarDeclListRepete() {
        return VarDeclListRepete;
    }

    public void setVarDeclListRepete(VarDeclListRepete VarDeclListRepete) {
        this.VarDeclListRepete=VarDeclListRepete;
    }

    public StatementList getStatementList() {
        return StatementList;
    }

    public void setStatementList(StatementList StatementList) {
        this.StatementList=StatementList;
    }

    public SyntaxNode getParent() {
        return parent;
    }

    public void setParent(SyntaxNode parent) {
        this.parent=parent;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line=line;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(MethodRet!=null) MethodRet.accept(visitor);
        if(MethodName!=null) MethodName.accept(visitor);
        if(FormParList!=null) FormParList.accept(visitor);
        if(VarDeclListRepete!=null) VarDeclListRepete.accept(visitor);
        if(StatementList!=null) StatementList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(MethodRet!=null) MethodRet.traverseTopDown(visitor);
        if(MethodName!=null) MethodName.traverseTopDown(visitor);
        if(FormParList!=null) FormParList.traverseTopDown(visitor);
        if(VarDeclListRepete!=null) VarDeclListRepete.traverseTopDown(visitor);
        if(StatementList!=null) StatementList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(MethodRet!=null) MethodRet.traverseBottomUp(visitor);
        if(MethodName!=null) MethodName.traverseBottomUp(visitor);
        if(FormParList!=null) FormParList.traverseBottomUp(visitor);
        if(VarDeclListRepete!=null) VarDeclListRepete.traverseBottomUp(visitor);
        if(StatementList!=null) StatementList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MethodDecl(\n");

        if(MethodRet!=null)
            buffer.append(MethodRet.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(MethodName!=null)
            buffer.append(MethodName.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(FormParList!=null)
            buffer.append(FormParList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDeclListRepete!=null)
            buffer.append(VarDeclListRepete.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(StatementList!=null)
            buffer.append(StatementList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MethodDecl]");
        return buffer.toString();
    }
}
