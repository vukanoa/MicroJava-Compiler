// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class VarDeclListRepete_repete extends VarDeclListRepete {

    private VarDeclListRepete VarDeclListRepete;
    private VarDeclList VarDeclList;

    public VarDeclListRepete_repete (VarDeclListRepete VarDeclListRepete, VarDeclList VarDeclList) {
        this.VarDeclListRepete=VarDeclListRepete;
        if(VarDeclListRepete!=null) VarDeclListRepete.setParent(this);
        this.VarDeclList=VarDeclList;
        if(VarDeclList!=null) VarDeclList.setParent(this);
    }

    public VarDeclListRepete getVarDeclListRepete() {
        return VarDeclListRepete;
    }

    public void setVarDeclListRepete(VarDeclListRepete VarDeclListRepete) {
        this.VarDeclListRepete=VarDeclListRepete;
    }

    public VarDeclList getVarDeclList() {
        return VarDeclList;
    }

    public void setVarDeclList(VarDeclList VarDeclList) {
        this.VarDeclList=VarDeclList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarDeclListRepete!=null) VarDeclListRepete.accept(visitor);
        if(VarDeclList!=null) VarDeclList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarDeclListRepete!=null) VarDeclListRepete.traverseTopDown(visitor);
        if(VarDeclList!=null) VarDeclList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarDeclListRepete!=null) VarDeclListRepete.traverseBottomUp(visitor);
        if(VarDeclList!=null) VarDeclList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarDeclListRepete_repete(\n");

        if(VarDeclListRepete!=null)
            buffer.append(VarDeclListRepete.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDeclList!=null)
            buffer.append(VarDeclList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarDeclListRepete_repete]");
        return buffer.toString();
    }
}
