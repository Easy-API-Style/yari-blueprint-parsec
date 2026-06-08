package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class PrefixNode implements Node {

    private OperatorNode operator;
    private Node operand;
    private SourceLocation sourceLocation;
    
    public PrefixNode(OperatorNode operator,
                      Node operand) {
        super();
        this.operator = operator;
        this.operand = operand;
    }
    
    public OperatorNode getOperator() {
        return operator;
    }

    public Node getOperand() {
        return operand;
    }

    @Override
    public List<Node> astChildren() {
        return List.of(operator, operand);
    }

    @Override
    public SourceLocation getSourceLocation() {
        return sourceLocation;
    }
    
    @Override
    public void setSourceLocation(SourceLocation sourceLocation) {
        this.sourceLocation = sourceLocation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(operator, operand, sourceLocation);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        PrefixNode other = (PrefixNode) obj;
        return Objects.equals(operator, other.operator)
                && Objects.equals(operand, other.operand)
                && Objects.equals(sourceLocation, other.sourceLocation);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [operator=");
        builder.append(operator);
        builder.append(", operand=");
        builder.append(operand);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}
