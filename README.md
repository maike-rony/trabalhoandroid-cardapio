# Projeto Final Cardápio

Aplicativo Android em Kotlin e Jetpack Compose para cadastrar pessoas, registrar despesas e dividir a conta entre os participantes.

## Dinâmica das telas

### Menu principal

É a tela inicial do aplicativo e apresenta três fluxos:

- **Cadastrar Pessoas**: abre o cadastro e a lista de participantes.
- **Lançar Despesas**: só abre quando existe pelo menos uma pessoa cadastrada. Caso contrário, exibe um alerta.
- **Ratear Conta**: mostra o resumo do rateio com os dados existentes.
- **Limpar Dados**: solicita confirmação antes de remover todas as pessoas e despesas.

### Cadastro de pessoas

Permite digitar e adicionar nomes. Os nomes são aparados, não podem ficar em branco e não podem ser repetidos, mesmo com diferenças entre maiúsculas e minúsculas. Uma pessoa que seja pagadora de uma despesa específica não pode ser excluída até que essa despesa seja removida. O botão voltar fica no topo da tela.

### Lançamento de despesas

Uma despesa possui descrição, valor e tipo:

- **Compartilhada**: o valor é dividido igualmente entre todas as pessoas cadastradas.
- **Específica**: exige a seleção de um pagador cadastrado.

Valores vazios, zero, negativos, `NaN`, infinitos e pagadores inválidos não são aceitos. As despesas lançadas aparecem na própria tela e podem ser excluídas. O acesso ao rateio fica disponível quando existe pelo menos uma despesa.

### Rateio da conta

Para cada pessoa, a tela mostra:

- valor total individual;
- parcela das despesas compartilhadas;
- despesas compartilhadas utilizadas no cálculo;
- despesas específicas atribuídas à pessoa.

O botão voltar fica no topo, junto ao título da tela.

## Persistência

Os dados são armazenados em SQLite por meio de `CardapioDatabaseHelper`:

- `todasAsPessoas`: histórico de nomes usados nas sugestões;
- `pessoaParaRatear`: participantes ativos do rateio;
- `Despesas`: despesas registradas.

A atualização do banco para a versão atual preserva pessoas e despesas existentes e remove apenas duplicidades antigas da tabela de participantes.

## Como executar

1. Abra o projeto no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Selecione um emulador ou dispositivo Android.
4. Execute a configuração `app` ou use o botão **Run**.

Pelo terminal do Windows:

```powershell
./gradlew.bat :app:assembleDebug
```

O APK de debug é gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Como executar os testes

Os comandos abaixo usam o JDK embutido no Android Studio quando `JAVA_HOME` ainda não estiver configurado:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
./gradlew.bat :app:testDebugUnitTest
```

### Cobertura JaCoCo

```powershell
./gradlew.bat :app:jacocoTestReport :app:jacocoTestCoverageVerification
```

A verificação exige 100% de cobertura nas classes puras incluídas na métrica. O relatório HTML fica em:

```text
app/build/reports/jacoco/jacocoTestReport/html/index.html
```

### Lint e build completo

```powershell
./gradlew.bat :app:lintDebug :app:assembleDebug
```

### Testes instrumentados no emulador

Com um emulador ligado ou dispositivo conectado:

```powershell
./gradlew.bat :app:connectedDebugAndroidTest
```

Os resultados ficam em `app/build/outputs/androidTest-results/connected/`.

## Organização principal

```text
app/src/main/java/com/example/projetofinalcardapio/
├── data/local/          # SQLite
├── model/               # Person e Expense
├── ui/screens/           # Telas Compose
├── ui/theme/             # Cores, tipografia e tema
└── ui/viewmodel/         # Estado, validações e cálculo do rateio
```

Os testes unitários ficam em `app/src/test`. Os testes instrumentados ficam em `app/src/androidTest`.
