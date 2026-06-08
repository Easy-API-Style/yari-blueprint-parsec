package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class SignatureNode implements Node {

    private List<Node> parameters;
    private SourceLocation sourceLocation;
    
    public SignatureNode(List<Node> parameters) {
        super();
        this.parameters = parameters;
    }
    
    public List<Node> getParameters() {
        return parameters;
    }

    @Override
    public List<Node> astChildren() {
        return Node.childrenAttributes(parameters);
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
        return Objects.hash(parameters, sourceLocation);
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
        SignatureNode other = (SignatureNode) obj;
        return Objects.equals(parameters, other.parameters) 
                && Objects.equals(sourceLocation, other.sourceLocation);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [parameters=");
        builder.append(parameters);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}