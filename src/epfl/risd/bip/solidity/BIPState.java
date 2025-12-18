package epfl.risd.bip.solidity;

/**
 * Класс для представления состояния BIP
 */
public class BIPState {
    private String name;
    private StateType type;
    
    public enum StateType {
        FUNCTION,
        VISIBILITY,
        CONDITION,
        LOOP,
        OPERATION,
        ETHER_OPERATION,
        OTHER
    }
    
    public BIPState(String name, StateType type) {
        this.name = name;
        this.type = type;
    }
    
    public String getName() {
        return name;
    }
    
    public StateType getType() {
        return type;
    }
    
    @Override
    public String toString() {
        return name;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BIPState bipState = (BIPState) obj;
        return name != null ? name.equals(bipState.name) : bipState.name == null;
    }
    
    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}

