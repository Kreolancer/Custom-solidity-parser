package epfl.risd.bip.solidity;

/**
 * Класс для представления перехода BIP
 */
public class BIPTransition {
    private String portName;
    private String fromState;
    private String toState;
    private String condition; // provided clause
    private String action;    // do clause
    
    public BIPTransition(String portName, String fromState, String toState) {
        this.portName = portName;
        this.fromState = fromState;
        this.toState = toState;
    }
    
    public BIPTransition(String portName, String fromState, String toState, String condition) {
        this(portName, fromState, toState);
        this.condition = condition;
    }
    
    public BIPTransition(String portName, String fromState, String toState, String condition, String action) {
        this(portName, fromState, toState, condition);
        this.action = action;
    }
    
    public String getPortName() {
        return portName;
    }
    
    public String getFromState() {
        return fromState;
    }
    
    public String getToState() {
        return toState;
    }
    
    public String getCondition() {
        return condition;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setCondition(String condition) {
        this.condition = condition;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("on ").append(portName)
          .append(" from ").append(fromState)
          .append(" to ").append(toState);
        
        if (condition != null && !condition.isEmpty()) {
            sb.append(" provided (").append(condition).append(")");
        }
        
        if (action != null && !action.isEmpty()) {
            sb.append(" do {").append(action).append("}");
        }
        
        return sb.toString();
    }
}

