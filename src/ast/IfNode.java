package ast;

/**
 * Representa: IF expression THEN statement ELSE statement
 */
public class IfNode {
    public ExpressionNode condition;
    public Object thenStatement;
    public Object elseStatement;

    public IfNode(ExpressionNode condition, Object thenStatement, Object elseStatement) {
        this.condition = condition;
        this.thenStatement = thenStatement;
        this.elseStatement = elseStatement;
    }
}
