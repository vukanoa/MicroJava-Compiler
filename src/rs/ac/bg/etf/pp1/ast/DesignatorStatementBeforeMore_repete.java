// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class DesignatorStatementBeforeMore_repete extends DesignatorStatementBeforeMore {

    private DesignatorStatement DesignatorStatement;
    private DesignatorStatementBeforeMore DesignatorStatementBeforeMore;

    public DesignatorStatementBeforeMore_repete (DesignatorStatement DesignatorStatement, DesignatorStatementBeforeMore DesignatorStatementBeforeMore) {
        this.DesignatorStatement=DesignatorStatement;
        if(DesignatorStatement!=null) DesignatorStatement.setParent(this);
        this.DesignatorStatementBeforeMore=DesignatorStatementBeforeMore;
        if(DesignatorStatementBeforeMore!=null) DesignatorStatementBeforeMore.setParent(this);
    }

    public DesignatorStatement getDesignatorStatement() {
        return DesignatorStatement;
    }

    public void setDesignatorStatement(DesignatorStatement DesignatorStatement) {
        this.DesignatorStatement=DesignatorStatement;
    }

    public DesignatorStatementBeforeMore getDesignatorStatementBeforeMore() {
        return DesignatorStatementBeforeMore;
    }

    public void setDesignatorStatementBeforeMore(DesignatorStatementBeforeMore DesignatorStatementBeforeMore) {
        this.DesignatorStatementBeforeMore=DesignatorStatementBeforeMore;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(DesignatorStatement!=null) DesignatorStatement.accept(visitor);
        if(DesignatorStatementBeforeMore!=null) DesignatorStatementBeforeMore.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(DesignatorStatement!=null) DesignatorStatement.traverseTopDown(visitor);
        if(DesignatorStatementBeforeMore!=null) DesignatorStatementBeforeMore.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(DesignatorStatement!=null) DesignatorStatement.traverseBottomUp(visitor);
        if(DesignatorStatementBeforeMore!=null) DesignatorStatementBeforeMore.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("DesignatorStatementBeforeMore_repete(\n");

        if(DesignatorStatement!=null)
            buffer.append(DesignatorStatement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementBeforeMore!=null)
            buffer.append(DesignatorStatementBeforeMore.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [DesignatorStatementBeforeMore_repete]");
        return buffer.toString();
    }
}
