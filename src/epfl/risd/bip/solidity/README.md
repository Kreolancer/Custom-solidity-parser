# Solidity-to-BIP Converter

Конвертер для преобразования Solidity смарт-контрактов в формат BIP (Behavior Interaction Process), совместимый с инструментом BIP-to-NuSMV.

## Описание

Этот конвертер анализирует Solidity код и строит конечный автомат (FSM) в формате BIP, используя стандартные имена состояний согласно требованиям проекта:

- **Функции**: `function_<name>`
- **Видимость**: `public_`, `external_`, `internal_`, `private_`
- **Отправка эфира**: `sending_ether_call`, `sending_ether_transfer`, `sending_ether_send`
- **Solidity функции**: `delegatecall_`, `selfdestruct_`, `tx.origin`, `this.balance`
- **Арифметические операции**: `addition`, `subtraction`, `division`, `multiplication`
- **Условные операции**: `ifcondition_`, `requirecondition_`, `assertcondition_`
- **Циклы**: `forloop_`, `whileloop_`, `loopcondition_`, `loopincrement_`

## Структура проекта

```
src/main/java/epfl/risd/bip/solidity/
├── BIPTemplate.java          - Маппинг Solidity конструкций в BIP состояния
├── BIPState.java             - Представление состояния BIP
├── BIPTransition.java        - Представление перехода BIP
├── BIPModel.java             - Модель BIP (содержит контракты)
├── BIPContract.java          - Контракт в BIP модели
├── SolidityParser.java       - Парсер Solidity кода
├── FunctionProcessor.java    - Обработчик функций контракта
├── BIPGenerator.java         - Генератор BIP файла
└── SolidityToBIPConverter.java - Главный класс конвертера
```

## Использование

### Компиляция

```bash
cd bip-to-nuxmv-new
./gradlew build
```

### Запуск

```bash
java -cp build/libs/bip-to-nuxmv-new-1.0-SNAPSHOT.jar epfl.risd.bip.solidity.SolidityToBIPConverter <input.sol> <output.bip>
```

### Пример

```bash
java -cp build/libs/bip-to-nuxmv-new-1.0-SNAPSHOT.jar epfl.risd.bip.solidity.SolidityToBIPConverter test_contract.sol output.bip
```

## Поддерживаемые конструкции Solidity

### Функции
- Обычные функции (`function`)
- Fallback функции (`fallback`)
- Receive функции (`receive`)

### Модификаторы видимости
- `public`
- `external`
- `internal`
- `private`
- `payable`

### Условные операторы
- `if` / `else if` / `else`
- `require()`
- `assert()`

### Циклы
- `for` циклы
- `while` циклы

### Операции с эфиром
- `.transfer()`
- `.call()`
- `.send()`

### Другие конструкции
- `delegatecall`
- `selfdestruct`
- `tx.origin`
- `this.balance`
- Арифметические операции (`+`, `-`, `*`, `/`, `+=`, `-=`, `*=`, `/=`, `++`, `--`)

## Формат выходного BIP файла

Конвертер генерирует BIP файл в старом синтаксисе BIP, совместимом с BIP-to-NuSMV:

```bip
model SolidityModel
port type ePort
connector type SINGLE(syncPort p)
  define p
end

atomic type ContractName
  export port ePort A0
  export port ePort B1
  ...
  place Invoke, function_name, public_name, ...
  initial to Invoke
  on A0 from Invoke to function_name
  on B1 from function_name to public_name
  ...
end

compound type SolidityModel
  component contractname ContractName
  connector SINGLE ContractName_A0(ContractName.A0)
  ...
end

component SolidityModel Root
end
```

## Ограничения

1. Конвертер поддерживает плоские модели (один составной тип, содержащий все атомы)
2. Поддерживаются только синхронные порты
3. Поддерживаются только переходы между одиночными состояниями
4. Арифметические операции поддерживаются, но вызовы функций не поддерживаются

## Интеграция с BIP-to-NuSMV

Сгенерированный BIP файл можно преобразовать в SMV используя существующий инструмент:

```bash
java -jar bip-to-nuxmv-new-1.0-SNAPSHOT.jar output.bip output.smv [guide.txt]
```

## Примечания

- Конвертер автоматически очищает комментарии из Solidity кода
- Имена состояний соответствуют стандартам из статьи
- Каждая функция начинается с состояния `Invoke` и возвращается в него после завершения

