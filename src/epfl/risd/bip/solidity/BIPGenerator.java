package epfl.risd.bip.solidity;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Класс для генерации BIP файла из модели
 */
public class BIPGenerator {
    
    /**
     * Генерирует BIP файл из модели
     */
    public static void generateBIPFile(BIPModel model, String outputPath) throws IOException {
        try (FileWriter writer = new FileWriter(outputPath)) {
            // Заголовок модели
            writer.write("model " + model.getModelName() + "\n");
            writer.write("\n");
            writer.write("port type syncPort\n");
            writer.write("\n");
            writer.write("connector type SINGLE(syncPort p)\n");
            writer.write("    define p\n");
            writer.write("end\n\n");
            
            // Генерация атомарных типов (контрактов)
            for (BIPContract contract : model.getContracts()) {
                generateAtomicType(writer, contract);
            }
            
        // Генерация составного типа
        generateCompoundType(writer, model);
        
        // Генерация корневого компонента
        writer.write("component " + model.getModelName() + " Root\n");
        writer.write(" end\n");
        }
    }
    
    private static void generateAtomicType(FileWriter writer, BIPContract contract) throws IOException {
        writer.write("atomic type " + contract.getContractName() + "\n");
        writer.write("\n");
        
        // Порты
        for (String port : contract.getPorts()) {
            // Заменяем ePort на syncPort
            String syncPort = port.replace("ePort", "syncPort");
            writer.write(syncPort + "\n");
        }
        
        // Состояния
        Set<String> states = contract.getStates();
        writer.write("  place " + String.join(",", states) + "\n");
        writer.write("\n");
        
        // Начальное состояние
        writer.write("initial to " + contract.getInitialState() + "\n");
        writer.write("\n");
        
        // Переходы
        for (BIPTransition transition : contract.getTransitions()) {
            // Пропускаем переходы из состояния в то же состояние
            if (transition.getFromState().equals(transition.getToState())) {
                continue;
            }
            writer.write("on " + transition.getPortName() + " from " + transition.getFromState() + 
                       " to " + transition.getToState());
            if (transition.getCondition() != null && !transition.getCondition().isEmpty()) {
                writer.write(" provided (" + transition.getCondition() + ")");
            }
            if (transition.getAction() != null && !transition.getAction().isEmpty()) {
                writer.write(" do {" + transition.getAction() + "}");
            }
            writer.write("\n");
        }
        
        writer.write("end\n\n");
    }
    
    private static void generateCompoundType(FileWriter writer, BIPModel model) throws IOException {
        writer.write("compound type " + model.getModelName() + "\n");

        for (BIPContract contract : model.getContracts()) {
            writer.write("  component " + contract.getContractName().toLowerCase() + 
                        " " + contract.getContractName() + "\n");
        }
        writer.write("\n");

        for (String connector : model.getAllConnectors()) {
            writer.write("  " + connector + "\n");
        }
        
        writer.write("end\n\n");
    }
}

