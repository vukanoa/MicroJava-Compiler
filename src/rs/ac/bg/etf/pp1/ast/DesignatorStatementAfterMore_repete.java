// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class DesignatorStatementAfterMore_repete extends DesignatorStatementAfterMore {

    private DesignatorStatement DesignatorStatement;
    private DesignatorStatementAfterMore DesignatorStatementAfterMore;

    public DesignatorStatementAfterMore_repete (DesignatorStatement DesignatorStatement, DesignatorStatementAfterMore DesignatorStatementAfterMore) {
        this.DesignatorStatement=DesignatorStatement;
        if(DesignatorStatement!=null) DesignatorStatement.setParent(this);
        this.DesignatorStatementAfterMore=DesignatorStatementAfterMore;
        if(DesignatorStatementAfterMore!=null) DesignatorStatementAfterMore.setParent(this);
    }

    public DesignatorStatement getDesignatorStatement() {
        return DesignatorStatement;
    }

    public void setDesignatorStatement(DesignatorStatement DesignatorStatement) {
        this.DesignatorStatement=DesignatorStatement;
    }

    public DesignatorStatementAfterMore getDesignatorStatementAfterMore() {
        return DesignatorStatementAfterMore;
    }

    public void setDesignatorStatementAfterMore(DesignatorStatementAfterMore DesignatorStatementAfterMore) {
        this.DesignatorStatementAfterMore=DesignatorStatementAfterMore;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(DesignatorStatement!=null) DesignatorStatement.accept(visitor);
        if(DesignatorStatementAfterMore!=null) DesignatorStatementAfterMore.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(DesignatorStatement!=null) DesignatorStatement.traverseTopDown(visitor);
        if(DesignatorStatementAfterMore!=null) DesignatorStatementAfterMore.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(DesignatorStatement!=null) DesignatorStatement.traverseBottomUp(visitor);
        if(DesignatorStatementAfterMore!=null) DesignatorStatementAfterMore.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("DesignatorStatementAfterMore_repete(\n");

        if(DesignatorStatement!=null)
            buffer.append(DesignatorStatement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementAfterMore!=null)
            buffer.append(DesignatorStatementAfterMore.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [DesignatorStatementAfterMore_repete]");
        return buffer.toString();
    }
}
