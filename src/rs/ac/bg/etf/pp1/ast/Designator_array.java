// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class Designator_array extends Designator {

    private DesignatorArrayMatrixName DesignatorArrayMatrixName;
    private Expr Expr;

    public Designator_array (DesignatorArrayMatrixName DesignatorArrayMatrixName, Expr Expr) {
        this.DesignatorArrayMatrixName=DesignatorArrayMatrixName;
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.setParent(this);
        this.Expr=Expr;
        if(Expr!=null) Expr.setParent(this);
    }

    public DesignatorArrayMatrixName getDesignatorArrayMatrixName() {
        return DesignatorArrayMatrixName;
    }

    public void setDesignatorArrayMatrixName(DesignatorArrayMatrixName DesignatorArrayMatrixName) {
        this.DesignatorArrayMatrixName=DesignatorArrayMatrixName;
    }

    public Expr getExpr() {
        return Expr;
    }

    public void setExpr(Expr Expr) {
        this.Expr=Expr;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.accept(visitor);
        if(Expr!=null) Expr.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.traverseTopDown(visitor);
        if(Expr!=null) Expr.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.traverseBottomUp(visitor);
        if(Expr!=null) Expr.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Designator_array(\n");

        if(DesignatorArrayMatrixName!=null)
            buffer.append(DesignatorArrayMatrixName.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Expr!=null)
            buffer.append(Expr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Designator_array]");
        return buffer.toString();
    }
}
