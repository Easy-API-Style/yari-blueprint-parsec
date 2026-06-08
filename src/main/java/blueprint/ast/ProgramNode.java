package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class ProgramNode implements Node {
    
    private List<Node> statements;
    private SourceLocation sourceLocation;
    
    public ProgramNode(List<Node> statements) {
        super();
        this.statements = statements;
    }
    
    public List<Node> getStatements() {
        return statements;
    }

    @Override
    public List<Node> astChildren() {
        return Node.childrenAttributes(statements);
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
        return Objects.hash(sourceLocation, statements);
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
        ProgramNode other = (ProgramNode) obj;
        return Objects.equals(sourceLocation, other.sourceLocation)
                 && Objects.equals(statements, other.statements);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [statements=");
        builder.append(statements);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}