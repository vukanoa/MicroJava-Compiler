// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class DesignatorStatement_complicated extends DesignatorStatement {

    private LBracketDesignatorComplicatedStart LBracketDesignatorComplicatedStart;
    private DesignatorOptionList DesignatorOptionList;
    private Designator Designator;
    private Designator Designator1;

    public DesignatorStatement_complicated (LBracketDesignatorComplicatedStart LBracketDesignatorComplicatedStart, DesignatorOptionList DesignatorOptionList, Designator Designator, Designator Designator1) {
        this.LBracketDesignatorComplicatedStart=LBracketDesignatorComplicatedStart;
        if(LBracketDesignatorComplicatedStart!=null) LBracketDesignatorComplicatedStart.setParent(this);
        this.DesignatorOptionList=DesignatorOptionList;
        if(DesignatorOptionList!=null) DesignatorOptionList.setParent(this);
        this.Designator=Designator;
        if(Designator!=null) Designator.setParent(this);
        this.Designator1=Designator1;
        if(Designator1!=null) Designator1.setParent(this);
    }

    public LBracketDesignatorComplicatedStart getLBracketDesignatorComplicatedStart() {
        return LBracketDesignatorComplicatedStart;
    }

    public void setLBracketDesignatorComplicatedStart(LBracketDesignatorComplicatedStart LBracketDesignatorComplicatedStart) {
        this.LBracketDesignatorComplicatedStart=LBracketDesignatorComplicatedStart;
    }

    public DesignatorOptionList getDesignatorOptionList() {
        return DesignatorOptionList;
    }

    public void setDesignatorOptionList(DesignatorOptionList DesignatorOptionList) {
        this.DesignatorOptionList=DesignatorOptionList;
    }

    public Designator getDesignator() {
        return Designator;
    }

    public void setDesignator(Designator Designator) {
        this.Designator=Designator;
    }

    public Designator getDesignator1() {
        return Designator1;
    }

    public void setDesignator1(Designator Designator1) {
        this.Designator1=Designator1;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(LBracketDesignatorComplicatedStart!=null) LBracketDesignatorComplicatedStart.accept(visitor);
        if(DesignatorOptionList!=null) DesignatorOptionList.accept(visitor);
        if(Designator!=null) Designator.accept(visitor);
        if(Designator1!=null) Designator1.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(LBracketDesignatorComplicatedStart!=null) LBracketDesignatorComplicatedStart.traverseTopDown(visitor);
        if(DesignatorOptionList!=null) DesignatorOptionList.traverseTopDown(visitor);
        if(Designator!=null) Designator.traverseTopDown(visitor);
        if(Designator1!=null) Designator1.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(LBracketDesignatorComplicatedStart!=null) LBracketDesignatorComplicatedStart.traverseBottomUp(visitor);
        if(DesignatorOptionList!=null) DesignatorOptionList.traverseBottomUp(visitor);
        if(Designator!=null) Designator.traverseBottomUp(visitor);
        if(Designator1!=null) Designator1.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("DesignatorStatement_complicated(\n");

        if(LBracketDesignatorComplicatedStart!=null)
            buffer.append(LBracketDesignatorComplicatedStart.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorOptionList!=null)
            buffer.append(DesignatorOptionList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Designator!=null)
            buffer.append(Designator.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Designator1!=null)
            buffer.append(Designator1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [DesignatorStatement_complicated]");
        return buffer.toString();
    }
}
