// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class DesignatorStatementAfterMore_eps extends DesignatorStatementAfterMore {

    public DesignatorStatementAfterMore_eps () {
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("DesignatorStatementAfterMore_eps(\n");

        buffer.append(tab);
        buffer.append(") [DesignatorStatementAfterMore_eps]");
        return buffer.toString();
    }
}
