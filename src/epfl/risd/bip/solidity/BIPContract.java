package epfl.risd.bip.solidity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Класс для представления контракта в BIP модели
 */
public class BIPContract {
    private String contractName;
    private Set<String> states;
    private List<BIPTransition> transitions;
    private List<String> ports;
    private List<String> connectors;
    private String initialState;
    
    public BIPContract(String contractName) {
        this.contractName = contractName;
        this.states = new LinkedHashSet<>();
        this.transitions = new ArrayList<>();
        this.ports = new ArrayList<>();
        this.connectors = new ArrayList<>();
        this.initialState = "invoke";
        this.states.add(initialState);
    }
    
    public void addState(String state) {
        states.add(state);
    }
    
    public void addTransition(BIPTransition transition) {
        transitions.add(transition);

        String portName = transition.getPortName();
        String port = "export port syncPort " + portName;
        if (!ports.contains(port)) {
            ports.add(port);
        }

        String connector = "connector SINGLE " + contractName + "_" + portName + 
                          "(" + contractName + "." + portName + ")";
        if (!connectors.contains(connector)) {
            connectors.add(connector);
        }
    }
    
    public String getContractName() {
        return contractName;
    }
    
    public Set<String> getStates() {
        return states;
    }
    
    public List<BIPTransition> getTransitions() {
        return transitions;
    }
    
    public List<String> getPorts() {
        return ports;
    }
    
    public List<String> getConnectors() {
        return connectors;
    }
    
    public String getInitialState() {
        return initialState;
    }
}

