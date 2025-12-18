package epfl.risd.bip.solidity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Класс для представления BIP модели
 */
public class BIPModel {
    private String modelName;
    private List<BIPContract> contracts;
    private Set<String> allStates;
    private List<BIPTransition> allTransitions;
    private List<String> allPorts;
    private List<String> allConnectors;
    
    public BIPModel(String modelName) {
        this.modelName = modelName;
        this.contracts = new ArrayList<>();
        this.allStates = new LinkedHashSet<>();
        this.allTransitions = new ArrayList<>();
        this.allPorts = new ArrayList<>();
        this.allConnectors = new ArrayList<>();
    }
    
    public void addContract(BIPContract contract) {
        contracts.add(contract);
        allStates.addAll(contract.getStates());
        allTransitions.addAll(contract.getTransitions());
        allPorts.addAll(contract.getPorts());
        allConnectors.addAll(contract.getConnectors());
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public List<BIPContract> getContracts() {
        return contracts;
    }
    
    public Set<String> getAllStates() {
        return allStates;
    }
    
    public List<BIPTransition> getAllTransitions() {
        return allTransitions;
    }
    
    public List<String> getAllPorts() {
        return allPorts;
    }
    
    public List<String> getAllConnectors() {
        return allConnectors;
    }
}

