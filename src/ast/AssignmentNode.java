package ast;

/**
 * Representa: identifier := expression
 */
public class AssignmentNode {
    public String identifier;
    public ExpressionNode expression;

    public AssignmentNode(String identifier, ExpressionNode expression) {
        this.identifier = identifier;
        this.expression = expression;
    }
}
