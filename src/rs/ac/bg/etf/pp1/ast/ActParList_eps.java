// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class ActParList_eps extends ActParList {

    private ActParHelper ActParHelper;

    public ActParList_eps (ActParHelper ActParHelper) {
        this.ActParHelper=ActParHelper;
        if(ActParHelper!=null) ActParHelper.setParent(this);
    }

    public ActParHelper getActParHelper() {
        return ActParHelper;
    }

    public void setActParHelper(ActParHelper ActParHelper) {
        this.ActParHelper=ActParHelper;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ActParHelper!=null) ActParHelper.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ActParHelper!=null) ActParHelper.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ActParHelper!=null) ActParHelper.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ActParList_eps(\n");

        if(ActParHelper!=null)
            buffer.append(ActParHelper.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ActParList_eps]");
        return buffer.toString();
    }
}
