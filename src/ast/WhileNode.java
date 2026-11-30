package ast;

/**
 * Representa: WHILE expression DO statement
 */
public class WhileNode {
    public ExpressionNode condition;
    public Object bodyStatement;

    public WhileNode(ExpressionNode condition, Object bodyStatement) {
        this.condition = condition;
        this.bodyStatement = bodyStatement;
    }
}
