package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class InfixNode implements Node {

    private Node leftOperand;
    private OperatorNode operator;
    private Node rightOperand;
    private SourceLocation sourceLocation;
    
    public InfixNode(Node leftOperand, 
                     OperatorNode operator,
                     Node rightOperand) {
        super();
        this.leftOperand = leftOperand;
        this.operator = operator;
        this.rightOperand = rightOperand;
    }
    
    public Node getLeftOperand() {
        return leftOperand;
    }

    public OperatorNode getOperator() {
        return operator;
    }

    public Node getRightOperand() {
        return rightOperand;
    }

    @Override
    public List<Node> astChildren() {
        return List.of(leftOperand, operator, rightOperand);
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
        return Objects.hash(leftOperand, operator, rightOperand, sourceLocation);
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
        InfixNode other = (InfixNode) obj;
        return Objects.equals(leftOperand, other.leftOperand) 
                && Objects.equals(operator, other.operator)
                && Objects.equals(rightOperand, other.rightOperand)
                && Objects.equals(sourceLocation, other.sourceLocation);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [leftOperand=");
        builder.append(leftOperand);
        builder.append(", operator=");
        builder.append(operator);
        builder.append(", rightOperand=");
        builder.append(rightOperand);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}
