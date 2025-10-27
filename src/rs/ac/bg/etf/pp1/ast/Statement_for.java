// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class Statement_for extends Statement {

    private ForNonTerminal ForNonTerminal;
    private DesignatorStatementBeforeList DesignatorStatementBeforeList;
    private Semi Semi;
    private CondFactOption CondFactOption;
    private DesignatorStatementAfterList DesignatorStatementAfterList;
    private Rparen Rparen;
    private Statement Statement;

    public Statement_for (ForNonTerminal ForNonTerminal, DesignatorStatementBeforeList DesignatorStatementBeforeList, Semi Semi, CondFactOption CondFactOption, DesignatorStatementAfterList DesignatorStatementAfterList, Rparen Rparen, Statement Statement) {
        this.ForNonTerminal=ForNonTerminal;
        if(ForNonTerminal!=null) ForNonTerminal.setParent(this);
        this.DesignatorStatementBeforeList=DesignatorStatementBeforeList;
        if(DesignatorStatementBeforeList!=null) DesignatorStatementBeforeList.setParent(this);
        this.Semi=Semi;
        if(Semi!=null) Semi.setParent(this);
        this.CondFactOption=CondFactOption;
        if(CondFactOption!=null) CondFactOption.setParent(this);
        this.DesignatorStatementAfterList=DesignatorStatementAfterList;
        if(DesignatorStatementAfterList!=null) DesignatorStatementAfterList.setParent(this);
        this.Rparen=Rparen;
        if(Rparen!=null) Rparen.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
    }

    public ForNonTerminal getForNonTerminal() {
        return ForNonTerminal;
    }

    public void setForNonTerminal(ForNonTerminal ForNonTerminal) {
        this.ForNonTerminal=ForNonTerminal;
    }

    public DesignatorStatementBeforeList getDesignatorStatementBeforeList() {
        return DesignatorStatementBeforeList;
    }

    public void setDesignatorStatementBeforeList(DesignatorStatementBeforeList DesignatorStatementBeforeList) {
        this.DesignatorStatementBeforeList=DesignatorStatementBeforeList;
    }

    public Semi getSemi() {
        return Semi;
    }

    public void setSemi(Semi Semi) {
        this.Semi=Semi;
    }

    public CondFactOption getCondFactOption() {
        return CondFactOption;
    }

    public void setCondFactOption(CondFactOption CondFactOption) {
        this.CondFactOption=CondFactOption;
    }

    public DesignatorStatementAfterList getDesignatorStatementAfterList() {
        return DesignatorStatementAfterList;
    }

    public void setDesignatorStatementAfterList(DesignatorStatementAfterList DesignatorStatementAfterList) {
        this.DesignatorStatementAfterList=DesignatorStatementAfterList;
    }

    public Rparen getRparen() {
        return Rparen;
    }

    public void setRparen(Rparen Rparen) {
        this.Rparen=Rparen;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ForNonTerminal!=null) ForNonTerminal.accept(visitor);
        if(DesignatorStatementBeforeList!=null) DesignatorStatementBeforeList.accept(visitor);
        if(Semi!=null) Semi.accept(visitor);
        if(CondFactOption!=null) CondFactOption.accept(visitor);
        if(DesignatorStatementAfterList!=null) DesignatorStatementAfterList.accept(visitor);
        if(Rparen!=null) Rparen.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ForNonTerminal!=null) ForNonTerminal.traverseTopDown(visitor);
        if(DesignatorStatementBeforeList!=null) DesignatorStatementBeforeList.traverseTopDown(visitor);
        if(Semi!=null) Semi.traverseTopDown(visitor);
        if(CondFactOption!=null) CondFactOption.traverseTopDown(visitor);
        if(DesignatorStatementAfterList!=null) DesignatorStatementAfterList.traverseTopDown(visitor);
        if(Rparen!=null) Rparen.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ForNonTerminal!=null) ForNonTerminal.traverseBottomUp(visitor);
        if(DesignatorStatementBeforeList!=null) DesignatorStatementBeforeList.traverseBottomUp(visitor);
        if(Semi!=null) Semi.traverseBottomUp(visitor);
        if(CondFactOption!=null) CondFactOption.traverseBottomUp(visitor);
        if(DesignatorStatementAfterList!=null) DesignatorStatementAfterList.traverseBottomUp(visitor);
        if(Rparen!=null) Rparen.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Statement_for(\n");

        if(ForNonTerminal!=null)
            buffer.append(ForNonTerminal.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementBeforeList!=null)
            buffer.append(DesignatorStatementBeforeList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Semi!=null)
            buffer.append(Semi.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CondFactOption!=null)
            buffer.append(CondFactOption.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementAfterList!=null)
            buffer.append(DesignatorStatementAfterList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Rparen!=null)
            buffer.append(Rparen.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Statement_for]");
        return buffer.toString();
    }
}
