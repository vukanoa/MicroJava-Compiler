// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class Designator_matrix extends Designator {

    private DesignatorArrayMatrixName DesignatorArrayMatrixName;
    private Expr Expr;
    private RBracket RBracket;
    private Expr Expr1;

    public Designator_matrix (DesignatorArrayMatrixName DesignatorArrayMatrixName, Expr Expr, RBracket RBracket, Expr Expr1) {
        this.DesignatorArrayMatrixName=DesignatorArrayMatrixName;
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.setParent(this);
        this.Expr=Expr;
        if(Expr!=null) Expr.setParent(this);
        this.RBracket=RBracket;
        if(RBracket!=null) RBracket.setParent(this);
        this.Expr1=Expr1;
        if(Expr1!=null) Expr1.setParent(this);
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

    public RBracket getRBracket() {
        return RBracket;
    }

    public void setRBracket(RBracket RBracket) {
        this.RBracket=RBracket;
    }

    public Expr getExpr1() {
        return Expr1;
    }

    public void setExpr1(Expr Expr1) {
        this.Expr1=Expr1;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.accept(visitor);
        if(Expr!=null) Expr.accept(visitor);
        if(RBracket!=null) RBracket.accept(visitor);
        if(Expr1!=null) Expr1.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.traverseTopDown(visitor);
        if(Expr!=null) Expr.traverseTopDown(visitor);
        if(RBracket!=null) RBracket.traverseTopDown(visitor);
        if(Expr1!=null) Expr1.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(DesignatorArrayMatrixName!=null) DesignatorArrayMatrixName.traverseBottomUp(visitor);
        if(Expr!=null) Expr.traverseBottomUp(visitor);
        if(RBracket!=null) RBracket.traverseBottomUp(visitor);
        if(Expr1!=null) Expr1.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Designator_matrix(\n");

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

        if(RBracket!=null)
            buffer.append(RBracket.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Expr1!=null)
            buffer.append(Expr1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Designator_matrix]");
        return buffer.toString();
    }
}
