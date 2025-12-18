package epfl.risd.bip.solidity;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для обработки функций Solidity и преобразования их в BIP переходы
 */
public class FunctionProcessor {
    
    private BIPTemplate template;
    private BIPContract contract;
    private String functionName;
    private String currentState = "invoke";  // Начальное состояние в нижнем регистре
    private int transitionCounter = 0;
    
    // Стеки для отслеживания вложенных конструкций
    private Stack<Integer> ifConditionStack = new Stack<>();
    private Stack<Integer> elseIfConditionStack = new Stack<>();
    private Stack<Integer> whileConditionStack = new Stack<>();
    private Stack<String> forLoopStack = new Stack<>();
    private int elseCounter = 0;
    private String lastIfCondition = "";
    private int lastIfConditionNum = 0;
    
    public FunctionProcessor(BIPTemplate template, BIPContract contract) {
        this.template = template;
        this.contract = contract;
        this.currentState = "invoke";
    }
    
    /**
     * Обрабатывает заголовок функции
     */
    public void processFunctionHeader(String functionType, String header) {
        // Извлекаем имя функции
        extractFunctionName(header, functionType);
        
        // Обрабатываем модификаторы видимости и другие ключевые слова
        processHeaderModifiers(header, functionType);
    }
    
    /**
     * Обрабатывает тело функции
     */
    public void processFunctionBody(String body) {
        body = body.replaceAll("\\s+", " "); // Нормализуем пробелы
        
        int index = 0;
        String currentString = "";
        int semicolonCounter = 0;
        
        while (index < body.length()) {
            char currentChar = body.charAt(index);
            currentString += currentChar;
            
            semicolonCounter = updateBraceCounter(index, body, semicolonCounter);
            
            // Проверяем наличие ключевых слов
            for (String theorem : template.getTheoremList()) {
                if (currentString.contains(theorem)) {
                    processTheorem(theorem, body, index);
                    currentString = "";
                    break;
                }
            }
            
            // Обработка точки с запятой
            if (currentChar == ';') {
                processSemicolon(currentString);
                currentString = "";
            }
            
            // Конец функции
            if (semicolonCounter == 0 && currentChar == '}') {
                processEndOfFunction(body, index);
                break;
            }
            
            index++;
        }
        
        // Добавляем переход обратно в invoke
        if (!currentState.equals("invoke")) {
            addTransition("invoke");
        }
    }
    
    private void extractFunctionName(String header, String functionType) {
        if ("fallback".equals(functionType)) {
            functionName = "fallback";
        } else if ("receive".equals(functionType)) {
            functionName = "receive";
        } else {
            // Извлекаем имя функции из заголовка
            Pattern pattern = Pattern.compile("function\\s+(\\w+)");
            Matcher matcher = pattern.matcher(header);
            if (matcher.find()) {
                functionName = matcher.group(1);
            } else {
                functionName = "unknown";
            }
        }
    }
    
    private void processHeaderModifiers(String header, String functionType) {
        String stateName = "";
        
        // Обрабатываем тип функции (function_name для CTL)
        if (template.containsTransformation(functionType)) {
            stateName = "function_" + functionName;  // Соответствует NuSfunction_name в CTL
            addStateAndTransition(stateName);
        }
        
        // Обрабатываем модификаторы видимости
        if (header.contains("public")) {
            stateName = "public";  // Соответствует NuSpublic в CTL
            addStateAndTransition(stateName);
        } else if (header.contains("external")) {
            stateName = "external";  // Соответствует NuSexternal в CTL
            addStateAndTransition(stateName);
        } else if (header.contains("internal")) {
            stateName = "internal";
            addStateAndTransition(stateName);
        } else if (header.contains("private")) {
            stateName = "private";
            addStateAndTransition(stateName);
        }
        
        // Обрабатываем payable
        if (header.contains("payable")) {
            stateName = "payable";  // Соответствует NuSpayable в CTL
            addStateAndTransition(stateName);
        }
        
        // Обрабатываем fallback и receive функции
        if ("fallback".equals(functionType)) {
            stateName = "function_fallback";  // Сначала function_fallback
            addStateAndTransition(stateName);
            stateName = "fallback_Function";  // Соответствует NuSfallback_Function в CTL
            addState(stateName);
        } else if ("receive".equals(functionType)) {
            stateName = "function_receive";  // Сначала function_receive
            addStateAndTransition(stateName);
            stateName = "receive_Function";  // Соответствует NuSreceive_Function в CTL
            addState(stateName);
        }
    }
    
    private void processTheorem(String theorem, String body, int index) {
        switch (theorem) {
            case "if(":
                processIfStatement(body, index);
                break;
            case "elseif":
                processElseIfStatement(body, index);
                break;
            case "else{":
                processElseStatement();
                break;
            case "for(":
                processForLoop(body, index);
                break;
            case "while(":
                processWhileLoop(body, index);
                break;
            case "require(":
            case "assert(":
                processRequireAssert(theorem, body, index);
                break;
            case ".transfer(":
            case ".call":
            case ".send(":
                processEtherOperation(theorem);
                break;
            default:
                processOtherTheorem(theorem);
                break;
        }
    }
    
    private void processIfStatement(String body, int index) {
        int counter = template.getStateCounter(4);
        template.incrementStateCounter(4);
        
        String condition = extractCondition(body, index);
        String ifState = "ifcondition_" + counter;
        String satisfiedState = "ifcondition_satisfied_" + counter;
        String notSatisfiedState = "ifcondition_not_satisfied_" + counter;
        
        addStateAndTransition(ifState);
        addState(satisfiedState);
        addState(notSatisfiedState);
        
        // Переход с условием
        currentState = ifState;
        addTransitionFromState(ifState, satisfiedState, condition, null);
        addTransitionFromState(ifState, notSatisfiedState, "!(" + condition + ")", null);
        
        currentState = satisfiedState;
        ifConditionStack.push(counter);
        lastIfCondition = notSatisfiedState;
        lastIfConditionNum = counter;
    }
    
    private void processElseIfStatement(String body, int index) {
        // Удаляем последний переход (из предыдущего if/elseif)
        if (!contract.getTransitions().isEmpty()) {
            contract.getTransitions().remove(contract.getTransitions().size() - 1);
        }
        
        int counter = template.getStateCounter(8);
        template.incrementStateCounter(8);
        
        String condition = extractCondition(body, index);
        String elseIfState = "elseifcondition_" + counter;
        String satisfiedState = "elseifcondition_satisfied_" + counter;
        String notSatisfiedState = "elseifcondition_not_satisfied_" + counter;
        
        currentState = lastIfCondition;
        addStateAndTransition(elseIfState);
        addState(satisfiedState);
        addState(notSatisfiedState);
        
        currentState = elseIfState;
        addTransitionFromState(elseIfState, satisfiedState, condition, null);
        addTransitionFromState(elseIfState, notSatisfiedState, "!(" + condition + ")", null);
        
        currentState = satisfiedState;
        elseIfConditionStack.push(counter);
        lastIfCondition = notSatisfiedState;
    }
    
    private void processElseStatement() {
        // Удаляем последний переход
        if (!contract.getTransitions().isEmpty()) {
            contract.getTransitions().remove(contract.getTransitions().size() - 1);
        }
        
        currentState = lastIfCondition;
        elseCounter++;
    }
    
    private void processForLoop(String body, int index) {
        int counter = template.getStateCounter(5);
        template.incrementStateCounter(5);
        
        String loopCondition = extractForLoopCondition(body, index);
        String[] conditions = loopCondition.split(";");
        
        String loopState = "loop_" + counter;  // Соответствует NuSloop в CTL
        String loopConditionState = "loopcondition_" + counter;  // Соответствует NuSloopcondition в CTL
        String satisfiedState = "loopcondition_satisfied_" + counter;
        String notSatisfiedState = "loopcondition_not_satisfied_" + counter;
        String incrementState = "loopincrement_" + counter;
        
        addStateAndTransition(loopState);
        addState(loopConditionState);
        addState(satisfiedState);
        addState(notSatisfiedState);
        addState(incrementState);
        
        // Переход к условию цикла
        currentState = loopState;
        addTransition(loopConditionState);
        currentState = loopConditionState;
        
        // Условие цикла
        if (conditions.length > 1) {
            String loopCond = conditions[1].trim();
            addTransitionFromState(loopConditionState, satisfiedState, loopCond, null);
            addTransitionFromState(loopConditionState, notSatisfiedState, "!(" + loopCond + ")", null);
        }
        
        // Инкремент
        if (conditions.length > 2) {
            String incrementAction = conditions[2].trim();
            addTransitionFromState(satisfiedState, incrementState, null, incrementAction);
            addTransitionFromState(incrementState, loopConditionState, null, null); // Обратно к условию
        }
        
        currentState = satisfiedState;
        forLoopStack.push(loopState + ":" + notSatisfiedState + ":" + incrementState);
    }
    
    private void processWhileLoop(String body, int index) {
        int counter = template.getStateCounter(7);
        template.incrementStateCounter(7);
        
        String condition = extractCondition(body, index);
        String whileState = "whileloop_" + counter;
        String loopConditionState = "whileloopcondition_" + counter;
        String satisfiedState = "whileloopcondition_satisfied_" + counter;
        String notSatisfiedState = "whileloopcondition_not_satisfied_" + counter;
        
        addStateAndTransition(whileState);
        addState(loopConditionState);
        addState(satisfiedState);
        addState(notSatisfiedState);
        
        currentState = whileState;
        addTransition(loopConditionState);
        currentState = loopConditionState;
        addTransitionFromState(loopConditionState, satisfiedState, condition, null);
        addTransitionFromState(loopConditionState, notSatisfiedState, "!(" + condition + ")", null);
        
        currentState = satisfiedState;
        whileConditionStack.push(counter);
    }
    
    private void processRequireAssert(String theorem, String body, int index) {
        int counter = template.getStateCounter(6);
        template.incrementStateCounter(6);
        
        String condition = extractCondition(body, index);
        String stateName = template.getTransformation(theorem) + "_" + counter;
        String satisfiedState = "condition_" + counter;
        String notSatisfiedState = "notsatisfied_condition_" + counter;
        
        addStateAndTransition(stateName);
        addState(satisfiedState);
        addState(notSatisfiedState);
        
        currentState = stateName;
        addTransitionFromState(stateName, satisfiedState, condition, null);
        addTransitionFromState(stateName, notSatisfiedState, "!(" + condition + ")", null);
        
        currentState = satisfiedState;
    }
    
    private void processEtherOperation(String theorem) {
        String stateName = template.getTransformation(theorem);
        addStateAndTransition(stateName);
    }
    
    private void processOtherTheorem(String theorem) {
        if (template.containsTransformation(theorem)) {
            int counter = template.getStateCounter(template.getCounterIndex(theorem));
            template.incrementStateCounter(template.getCounterIndex(theorem));
            String stateName = template.getTransformation(theorem) + counter;
            addStateAndTransition(stateName);
        }
    }
    
    private void processSemicolon(String currentString) {
        // Пропускаем пустые строки и только пробелы
        if (currentString.trim().isEmpty() || currentString.trim().equals(";")) {
            return;
        }
        
        // Проверяем на математические операции
        String mathOp = findMathOperation(currentString);
        if (mathOp != null) {
            String stateName = mathOp;
            // Не создаем переход из состояния в то же состояние
            if (!currentState.equals(stateName)) {
                addStateAndTransition(stateName);
            }
        } else {
            // Обычное состояние создаем только если есть реальное содержимое
            String trimmed = currentString.trim();
            if (!trimmed.isEmpty() && !trimmed.equals(";")) {
                int counter = template.getStateCounter(9);
                template.incrementStateCounter(9);
                String stateName = "state_" + counter + "_" + functionName + "Function";
                if (!currentState.equals(stateName)) {
                    addStateAndTransition(stateName);
                }
            }
        }
    }
    
    private void processEndOfFunction(String body, int index) {
        // Обработка закрытия циклов и условий
        processClosingBraces(body, index);
    }
    
    private void processClosingBraces(String body, int index) {
        // Находим соответствующую открывающую скобку
        int braceCount = 1;
        int startIndex = index - 1;
        
        while (startIndex >= 0 && braceCount > 0) {
            if (body.charAt(startIndex) == '}') {
                braceCount++;
            } else if (body.charAt(startIndex) == '{') {
                braceCount--;
            }
            startIndex--;
        }
        
        // Ищем ключевое слово перед этой скобкой
        String beforeBrace = body.substring(Math.max(0, startIndex - 20), startIndex + 1);
        
        if (beforeBrace.contains("for(")) {
            closeForLoop();
        } else if (beforeBrace.contains("if(")) {
            closeIfStatement();
        } else if (beforeBrace.contains("elseif")) {
            closeElseIfStatement();
        } else if (beforeBrace.contains("else{")) {
            closeElseStatement();
        } else if (beforeBrace.contains("while(")) {
            closeWhileLoop();
        }
    }
    
    private void closeForLoop() {
        if (!forLoopStack.isEmpty()) {
            String[] parts = forLoopStack.pop().split(":");
            String loopState = parts[0];
            String notSatisfiedState = parts[1];
            String incrementState = parts[2];
            // Выход из цикла (из not_satisfied в invoke или следующее состояние)
            addTransitionFromState(notSatisfiedState, "invoke", null, null);
            // Обратно к началу цикла (из конца тела цикла к инкременту)
            addTransitionFromState(currentState, incrementState, null, null);
        }
    }
    
    private void closeIfStatement() {
        if (!ifConditionStack.isEmpty()) {
            int counter = ifConditionStack.pop();
            String closeState = "ifcondition_close_" + counter;
            addState(closeState);
            addTransition(closeState);
            addTransition(closeState, null, null); // Из not_satisfied
            lastIfCondition = "ifcondition_not_satisfied_" + counter;
            lastIfConditionNum = counter;
        }
    }
    
    private void closeElseIfStatement() {
        if (!elseIfConditionStack.isEmpty()) {
            int counter = elseIfConditionStack.pop();
            String closeState = "ifcondition_close_" + lastIfConditionNum;
            addState(closeState);
            addTransition(closeState);
            lastIfCondition = "elseifcondition_not_satisfied_" + counter;
        }
    }
    
    private void closeElseStatement() {
        if (elseCounter > 0) {
            String closeState = "ifcondition_close_" + lastIfConditionNum;
            addState(closeState);
            currentState = lastIfCondition;
            addTransition(closeState);
            elseCounter--;
        }
    }
    
    private void closeWhileLoop() {
        if (!whileConditionStack.isEmpty()) {
            int counter = whileConditionStack.pop();
            String notSatisfiedState = "whileloopcondition_not_satisfied_" + counter;
            String loopState = "whileloop_" + counter;
            // Обратно к началу цикла (из конца тела цикла к началу)
            addTransitionFromState(currentState, loopState, null, null);
            // Выход из цикла (из not_satisfied в invoke или следующее состояние)
            addTransitionFromState(notSatisfiedState, "invoke", null, null);
        }
    }
    
    private String extractCondition(String body, int index) {
        int start = body.indexOf('(', index);
        if (start == -1) return "";
        
        int depth = 0;
        int end = start;
        for (int i = start; i < body.length(); i++) {
            if (body.charAt(i) == '(') depth++;
            if (body.charAt(i) == ')') {
                depth--;
                if (depth == 0) {
                    end = i;
                    break;
                }
            }
        }
        
        String condition = body.substring(start + 1, end).trim();
        
        // Удаляем сообщения об ошибках из require/assert (все после запятой)
        if (condition.contains(",")) {
            int commaIndex = condition.indexOf(',');
            condition = condition.substring(0, commaIndex).trim();
        }
        
        // Удаляем кавычки и лишние пробелы
        condition = condition.replaceAll("\"[^\"]*\"", "").trim();
        condition = condition.replaceAll("'[^']*'", "").trim();
        
        return condition;
    }
    
    private String extractForLoopCondition(String body, int index) {
        return extractCondition(body, index);
    }
    
    private String findMathOperation(String str) {
        for (String op : template.getMathOperatorsList()) {
            if (str.contains(op) && template.containsMathOperator(op)) {
                return template.getMathOperator(op);
            }
        }
        return null;
    }
    
    private int updateBraceCounter(int index, String body, int counter) {
        if (index < body.length()) {
            if (body.charAt(index) == '{') {
                counter++;
            } else if (body.charAt(index) == '}') {
                counter--;
            }
        }
        return counter;
    }
    
    private void addStateAndTransition(String stateName) {
        // Не добавляем переход, если состояние уже текущее
        if (!currentState.equals(stateName)) {
            addState(stateName);
            addTransition(stateName);
        } else {
            addState(stateName);
        }
    }
    
    private void addState(String stateName) {
        contract.addState(stateName);
        currentState = stateName;
    }
    
    private void addTransition(String toState) {
        addTransition(toState, null, null);
    }
    
    private void addTransition(String toState, String condition) {
        addTransition(toState, condition, null);
    }
    
    private void addTransition(String toState, String condition, String action) {
        template.incrementTransitionCounter();
        String portName = template.getCurrentTransitionName() + transitionCounter;
        BIPTransition transition = new BIPTransition(portName, currentState, toState, condition, action);
        contract.addTransition(transition);
        currentState = toState;
    }
    
    private void addTransitionFromState(String fromState, String toState, String condition, String action) {
        template.incrementTransitionCounter();
        String portName = template.getCurrentTransitionName() + transitionCounter;
        BIPTransition transition = new BIPTransition(portName, fromState, toState, condition, action);
        contract.addTransition(transition);
    }
}

