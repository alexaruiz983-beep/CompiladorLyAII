package ast;

/**
 * Representa una expresión:
 * - Valor simple (identificador, número o booleano): value != null
 * - Operación binaria (aritmética, lógica o relacional): left, operator, right
 */
public class ExpressionNode {
    public String value;
    public String operator;
    public ExpressionNode left;
    public ExpressionNode right;

    public ExpressionNode(String value) {
        this.value = value;
    }

    public ExpressionNode(ExpressionNode left, String operator, ExpressionNode right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }
}
