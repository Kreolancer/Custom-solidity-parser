package epfl.risd.bip.solidity;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для парсинга Solidity кода
 */
public class SolidityParser {
    
    /**
     * Удаляет комментарии из Solidity кода
     */
    public static String clearComments(String code) {
        // Удаление многострочных комментариев /* ... */
        code = code.replaceAll("/\\*[\\s\\S]*?\\*/", "");
        
        // Удаление однострочных комментариев // ...
        code = code.replaceAll("//.*", "");
        
        return code;
    }
    
    /**
     * Извлекает имена контрактов из Solidity кода
     */
    public static List<String> extractContractNames(String code) {
        List<String> contractNames = new ArrayList<>();
        Pattern pattern = Pattern.compile("contract\\s+(\\w+)");
        Matcher matcher = pattern.matcher(code);
        
        while (matcher.find()) {
            contractNames.add(matcher.group(1));
        }
        
        return contractNames;
    }
    
    /**
     * Разделяет код на отдельные контракты
     */
    public static List<ContractCode> separateContracts(String code) {
        List<ContractCode> contracts = new ArrayList<>();
        code = clearComments(code);
        
        // Находим все контракты
        Pattern contractPattern = Pattern.compile("contract\\s+(\\w+)\\s*\\{([^}]*\\{[^}]*\\}[^}]*)*\\}");
        Matcher contractMatcher = contractPattern.matcher(code);
        
        // Альтернативный подход: разделение по ключевому слову "contract"
        String[] parts = code.split("contract");
        
        for (int i = 1; i < parts.length; i++) {
            String contractPart = "contract" + parts[i];
            
            // Извлекаем имя контракта
            Pattern namePattern = Pattern.compile("contract\\s+(\\w+)");
            Matcher nameMatcher = namePattern.matcher(contractPart);
            
            if (nameMatcher.find()) {
                String contractName = nameMatcher.group(1);
                
                // Находим тело контракта (между первой { и соответствующей })
                int braceCount = 0;
                int startIndex = contractPart.indexOf('{');
                int endIndex = startIndex;
                
                if (startIndex != -1) {
                    for (int j = startIndex; j < contractPart.length(); j++) {
                        if (contractPart.charAt(j) == '{') {
                            braceCount++;
                        } else if (contractPart.charAt(j) == '}') {
                            braceCount--;
                            if (braceCount == 0) {
                                endIndex = j;
                                break;
                            }
                        }
                    }
                    
                    String contractBody = contractPart.substring(startIndex + 1, endIndex);
                    contracts.add(new ContractCode(contractName, contractBody));
                }
            }
        }
        
        return contracts;
    }
    
    /**
     * Разделяет тело контракта на функции
     */
    public static List<FunctionCode> separateFunctions(String contractBody) {
        List<FunctionCode> functions = new ArrayList<>();
        
        // Заменяем ключевые слова для разделения (также обрабатываем опечатки)
        String modified = contractBody
            .replace("funtion", "#function")  // Исправляем опечатку
            .replace("function", "#function")
            .replace("fallback", "#fallback")
            .replace("receive", "#receive");
        
        String[] parts = modified.split("#");
        
        for (int i = 1; i < parts.length; i++) {
            String functionPart = parts[i];
            
            // Определяем тип функции
            String functionType = "function";
            if (functionPart.startsWith("fallback")) {
                functionType = "fallback";
            } else if (functionPart.startsWith("receive")) {
                functionType = "receive";
            }
            
            // Находим тело функции
            int braceCount = 0;
            int startIndex = functionPart.indexOf('{');
            int endIndex = startIndex;
            
            if (startIndex != -1) {
                for (int j = startIndex; j < functionPart.length(); j++) {
                    if (functionPart.charAt(j) == '{') {
                        braceCount++;
                    } else if (functionPart.charAt(j) == '}') {
                        braceCount--;
                        if (braceCount == 0) {
                            endIndex = j;
                            break;
                        }
                    }
                }
                
                String functionHeader = functionPart.substring(0, startIndex).trim();
                String functionBody = functionPart.substring(startIndex + 1, endIndex);
                
                functions.add(new FunctionCode(functionType, functionHeader, functionBody));
            }
        }
        
        return functions;
    }
    
    /**
     * Вспомогательный класс для хранения кода контракта
     */
    public static class ContractCode {
        private String name;
        private String body;
        
        public ContractCode(String name, String body) {
            this.name = name;
            this.body = body;
        }
        
        public String getName() {
            return name;
        }
        
        public String getBody() {
            return body;
        }
    }
    
    /**
     * Вспомогательный класс для хранения кода функции
     */
    public static class FunctionCode {
        private String type;
        private String header;
        private String body;
        
        public FunctionCode(String type, String header, String body) {
            this.type = type;
            this.header = header;
            this.body = body;
        }
        
        public String getType() {
            return type;
        }
        
        public String getHeader() {
            return header;
        }
        
        public String getBody() {
            return body;
        }
    }
}

