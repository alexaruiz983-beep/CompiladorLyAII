package ast;

/**
 * Representa: PROGRAM identifier ; block .
 */
public class ProgramNode {
    public String identifier;
    public BlockNode block;

    public ProgramNode(String identifier, BlockNode block) {
        this.identifier = identifier;
        this.block = block;
    }
}
