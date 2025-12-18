package epfl.risd.bip.solidity;

import java.util.HashMap;
import java.util.Map;

/**
 * Класс для маппинга Solidity конструкций в BIP состояния
 * Соответствует требованиям из статьи и стандартным именам состояний
 */
public class BIPTemplate {
    
    // Маппинг Solidity конструкций в префиксы состояний BIP
    private static final Map<String, String> THEOREM_OF_TRANSFORMATION = new HashMap<>();
    
    // Маппинг математических операторов
    private static final Map<String, String> MATH_OPERATORS = new HashMap<>();
    
    // Список математических операторов для поиска
    private static final String[] MATH_OPERATORS_LIST = {
        "+", "-", "/", "*", "+=", "-=", "/=", "*=", "++", "--"
    };
    
    // Список ключевых слов для поиска в теле функции
    private static final String[] THEOREM_LIST = {
        "tx.origin", "selfdestruct", "delegatecall", "this.balance", 
        "if(", "for(", "require(", "while(", "elseif", 
        ".transfer(", ".call", ".send(", "else{"
    };
    
    // Счетчики для различных конструкций
    private int[] statesCounterArray = new int[10];
    
    static {
        // Инициализация маппинга заголовков функций
        THEOREM_OF_TRANSFORMATION.put("fallback", "function_");
        THEOREM_OF_TRANSFORMATION.put("receive", "function_");
        THEOREM_OF_TRANSFORMATION.put("function", "function_");
        THEOREM_OF_TRANSFORMATION.put("public", "public_");
        THEOREM_OF_TRANSFORMATION.put("external", "external_");
        THEOREM_OF_TRANSFORMATION.put("internal", "internal_");
        THEOREM_OF_TRANSFORMATION.put("private", "private_");
        THEOREM_OF_TRANSFORMATION.put("non_payable", "nonpayable_");
        THEOREM_OF_TRANSFORMATION.put("payable", "payable_");
        
        // Инициализация маппинга конструкций в теле функции
        // Имена соответствуют CTL спецификации (NuS префикс добавляется при генерации SMV)
        THEOREM_OF_TRANSFORMATION.put("tx.origin", "txorigin");
        THEOREM_OF_TRANSFORMATION.put("selfdestruct", "selfdestruct");
        THEOREM_OF_TRANSFORMATION.put("delegatecall", "delegatecall");
        THEOREM_OF_TRANSFORMATION.put("this.balance", "this.balance");
        THEOREM_OF_TRANSFORMATION.put("if(", "ifcondition");
        THEOREM_OF_TRANSFORMATION.put("elseif", "elseifcondition");
        THEOREM_OF_TRANSFORMATION.put("else{", "else");
        THEOREM_OF_TRANSFORMATION.put("while(", "whileloop");
        THEOREM_OF_TRANSFORMATION.put("for(", "forloop");
        THEOREM_OF_TRANSFORMATION.put("require(", "requirecondition");
        THEOREM_OF_TRANSFORMATION.put("assert(", "assertcondition");
        THEOREM_OF_TRANSFORMATION.put(".transfer(", "sending_Ether_transfer");
        THEOREM_OF_TRANSFORMATION.put(".call", "sending_Ether_call");
        THEOREM_OF_TRANSFORMATION.put(".send(", "address_sending_ether_send");
        THEOREM_OF_TRANSFORMATION.put("Invoke", "Invoke");
        
        // Инициализация маппинга математических операторов
        // Имена соответствуют CTL спецификации
        MATH_OPERATORS.put("+", "addition");
        MATH_OPERATORS.put("-", "subtraction");
        MATH_OPERATORS.put("/", "division");
        MATH_OPERATORS.put("*", "multiplication");
        MATH_OPERATORS.put("+=", "addition");
        MATH_OPERATORS.put("-=", "subtraction");
        MATH_OPERATORS.put("/=", "division");
        MATH_OPERATORS.put("*=", "multiplication");
        MATH_OPERATORS.put("++", "addition");
        MATH_OPERATORS.put("--", "subtraction");
    }
    
    private String contractName;
    private int transitionCounter = 0;
    private String[] transitionNames = {
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", 
        "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", 
        "U", "V", "W", "X", "Y", "Z"
    };
    
    public BIPTemplate() {
        // Инициализация счетчиков
        for (int i = 0; i < statesCounterArray.length; i++) {
            statesCounterArray[i] = 0;
        }
    }
    
    public void setContractName(String name) {
        this.contractName = name;
    }
    
    public String getContractName() {
        return contractName;
    }
    
    public String getTransformation(String key) {
        return THEOREM_OF_TRANSFORMATION.get(key);
    }
    
    public boolean containsTransformation(String key) {
        return THEOREM_OF_TRANSFORMATION.containsKey(key);
    }
    
    public String getMathOperator(String operator) {
        return MATH_OPERATORS.get(operator);
    }
    
    public boolean containsMathOperator(String operator) {
        return MATH_OPERATORS.containsKey(operator);
    }
    
    public String[] getMathOperatorsList() {
        return MATH_OPERATORS_LIST.clone();
    }
    
    public String[] getTheoremList() {
        return THEOREM_LIST.clone();
    }
    
    public int getStateCounter(int index) {
        if (index >= 0 && index < statesCounterArray.length) {
            return statesCounterArray[index];
        }
        return 0;
    }
    
    public void incrementStateCounter(int index) {
        if (index >= 0 && index < statesCounterArray.length) {
            statesCounterArray[index]++;
        }
    }
    
    public String getCurrentTransitionName() {
        if (transitionCounter < transitionNames.length) {
            return transitionNames[transitionCounter];
        }
        // Если закончились буквы, используем комбинации
        int firstIndex = transitionCounter / transitionNames.length;
        int secondIndex = transitionCounter % transitionNames.length;
        return transitionNames[firstIndex] + transitionNames[secondIndex];
    }
    
    public void incrementTransitionCounter() {
        transitionCounter++;
    }
    
    public void resetTransitionCounter() {
        transitionCounter = 0;
    }
    
    /**
     * Получить индекс в массиве счетчиков для конкретной конструкции
     */
    public int getCounterIndex(String theorem) {
        for (int i = 0; i < THEOREM_LIST.length; i++) {
            if (THEOREM_LIST[i].equals(theorem)) {
                // Маппинг: if(->4, for(->5, require(->6, while(->7, elseif->8
                if (theorem.equals("if(")) return 4;
                if (theorem.equals("for(")) return 5;
                if (theorem.equals("require(")) return 6;
                if (theorem.equals("while(")) return 7;
                if (theorem.equals("elseif")) return 8;
            }
        }
        return 9; // По умолчанию для других конструкций
    }
}

