package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.Token;
import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class ErrorNode implements Node {
    
    private String message;
    private List<Token> tokens;
    private SourceLocation sourceLocation;
    
    public ErrorNode(String message, 
                     List<Token> tokens, 
                     SourceLocation sourceLocation) {
        super();
        this.message = message;
        this.tokens = tokens;
        this.sourceLocation = sourceLocation;
    }
    
    public String getMessage() {
        return message;
    }

    public List<Token> getTokens() {
        return tokens;
    }

    @Override
    public List<Node> astChildren() {
        return List.of();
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
        return Objects.hash(message, sourceLocation, tokens);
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
        ErrorNode other = (ErrorNode) obj;
        return Objects.equals(message, other.message)
                && Objects.equals(sourceLocation, other.sourceLocation)
                && Objects.equals(tokens, other.tokens);
    }
    
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [message=");
        builder.append(message);
        builder.append(", tokens=");
        builder.append(tokens);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }

}