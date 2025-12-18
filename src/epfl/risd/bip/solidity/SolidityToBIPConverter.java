package epfl.risd.bip.solidity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Главный класс конвертера Solidity-to-BIP
 */
public class SolidityToBIPConverter {
    
    private BIPTemplate template;
    private BIPModel model;
    
    public SolidityToBIPConverter() {
        this.template = new BIPTemplate();
        this.model = new BIPModel("SolidityModel");
    }
    
    /**
     * Конвертирует Solidity файл в BIP файл
     */
    public void convert(String inputPath, String outputPath) throws IOException {
        // Читаем Solidity файл
        String solidityCode = new String(Files.readAllBytes(Paths.get(inputPath)));
        
        // Очищаем комментарии
        solidityCode = SolidityParser.clearComments(solidityCode);
        
        // Разделяем на контракты
        List<SolidityParser.ContractCode> contracts = SolidityParser.separateContracts(solidityCode);
        
        // Обрабатываем каждый контракт
        for (SolidityParser.ContractCode contractCode : contracts) {
            processContract(contractCode);
        }
        
        // Генерируем BIP файл
        BIPGenerator.generateBIPFile(model, outputPath);
    }
    
    private void processContract(SolidityParser.ContractCode contractCode) {
        // Создаем BIP контракт
        BIPContract bipContract = new BIPContract(contractCode.getName());
        template.setContractName(contractCode.getName());
        template.resetTransitionCounter();
        
        // Разделяем на функции
        List<SolidityParser.FunctionCode> functions = 
            SolidityParser.separateFunctions(contractCode.getBody());
        
        // Обрабатываем каждую функцию
        for (SolidityParser.FunctionCode functionCode : functions) {
            FunctionProcessor processor = new FunctionProcessor(template, bipContract);
            
            // Обрабатываем заголовок функции
            processor.processFunctionHeader(functionCode.getType(), functionCode.getHeader());
            
            // Обрабатываем тело функции
            processor.processFunctionBody(functionCode.getBody());
        }
        
        // Добавляем контракт в модель
        model.addContract(bipContract);
    }
    
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java SolidityToBIPConverter <input.sol> <output.bip>");
            System.exit(1);
        }
        
        String inputPath = args[0];
        String outputPath = args[1];
        
        try {
            SolidityToBIPConverter converter = new SolidityToBIPConverter();
            converter.convert(inputPath, outputPath);
            System.out.println("Conversion completed successfully!");
            System.out.println("Output file: " + outputPath);
        } catch (IOException e) {
            System.err.println("Error during conversion: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

