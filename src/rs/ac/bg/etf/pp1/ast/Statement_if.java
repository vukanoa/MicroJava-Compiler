// generated with ast extension for cup
// version 0.8
// 12/8/2024 3:0:30


package rs.ac.bg.etf.pp1.ast;

public class Statement_if extends Statement {

    private If If;
    private Condition Condition;
    private RParenOfIf RParenOfIf;
    private Statement Statement;
    private ElseOption ElseOption;

    public Statement_if (If If, Condition Condition, RParenOfIf RParenOfIf, Statement Statement, ElseOption ElseOption) {
        this.If=If;
        if(If!=null) If.setParent(this);
        this.Condition=Condition;
        if(Condition!=null) Condition.setParent(this);
        this.RParenOfIf=RParenOfIf;
        if(RParenOfIf!=null) RParenOfIf.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
        this.ElseOption=ElseOption;
        if(ElseOption!=null) ElseOption.setParent(this);
    }

    public If getIf() {
        return If;
    }

    public void setIf(If If) {
        this.If=If;
    }

    public Condition getCondition() {
        return Condition;
    }

    public void setCondition(Condition Condition) {
        this.Condition=Condition;
    }

    public RParenOfIf getRParenOfIf() {
        return RParenOfIf;
    }

    public void setRParenOfIf(RParenOfIf RParenOfIf) {
        this.RParenOfIf=RParenOfIf;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public ElseOption getElseOption() {
        return ElseOption;
    }

    public void setElseOption(ElseOption ElseOption) {
        this.ElseOption=ElseOption;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(If!=null) If.accept(visitor);
        if(Condition!=null) Condition.accept(visitor);
        if(RParenOfIf!=null) RParenOfIf.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
        if(ElseOption!=null) ElseOption.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(If!=null) If.traverseTopDown(visitor);
        if(Condition!=null) Condition.traverseTopDown(visitor);
        if(RParenOfIf!=null) RParenOfIf.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
        if(ElseOption!=null) ElseOption.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(If!=null) If.traverseBottomUp(visitor);
        if(Condition!=null) Condition.traverseBottomUp(visitor);
        if(RParenOfIf!=null) RParenOfIf.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        if(ElseOption!=null) ElseOption.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Statement_if(\n");

        if(If!=null)
            buffer.append(If.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Condition!=null)
            buffer.append(Condition.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(RParenOfIf!=null)
            buffer.append(RParenOfIf.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ElseOption!=null)
            buffer.append(ElseOption.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Statement_if]");
        return buffer.toString();
    }
}
