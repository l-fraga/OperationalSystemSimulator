# 🖥️ Simulador de Sistema Operacional - T1 Sistemas Operacionais

## 📋 Descrição

Este projeto implementa um **simulador completo de kernel de sistema operacional** que demonstra conceitos fundamentais de sistemas operacionais, incluindo escalonamento de processos, gerenciamento de estados, chamadas de sistema e execução de instruções.

## 🏗️ Arquitetura do Sistema

### **Componentes Principais:**

- **`Main.java`** - Ponto de entrada e orquestração da aplicação
- **`ProcessSetupManager.java`** - Configuração interativa dos processos
- **`OperationalSystemSimulator.java`** - Motor de execução do kernel
- **`Scheduler.java`** - Algoritmos de escalonamento (RR + FCFS)
- **`CPU.java`** - Simulação da unidade de processamento
- **`ProcessControlBlock.java`** - Bloco de controle de processo (PCB)

### **Algoritmos Implementados:**

#### 🔄 **Escalonamento Multinível:**
- **Fila Tempo Real:** Round Robin (RR) com prioridades (0=alta, 1=baixa)
- **Fila Melhor Esforço:** First Come First Served (FCFS)
- **Preempção:** Processos tempo real preemptam processos melhor esforço

#### ⚡ **Gerenciamento de Estados:**
- **NEW** → **READY** → **RUNNING** → **BLOCKED** → **TERMINATED**
- **Context switching** preserva PC, ACC e dados do processo
- **Quantum configurável** para processos tempo real

#### 🔧 **Instruções Assembly Suportadas:**

| Instrução | Descrição | Exemplo |
|-----------|-----------|---------|
| `LOAD var` | Carrega variável no acumulador | `LOAD a` |
| `STORE var` | Armazena acumulador na variável | `STORE b` |
| `ADD #n/var` | Soma valor ou variável ao ACC | `ADD #5` ou `ADD x` |
| `SUB #n/var` | Subtrai valor ou variável do ACC | `SUB #2` |
| `MULT #n/var` | Multiplica ACC por valor/variável | `MULT a` |
| `DIV #n/var` | Divide ACC por valor/variável | `DIV #3` |
| `BRANY label` | Salta incondicionalmente | `BRANY loop` |
| `BRZERO label` | Salta se ACC = 0 | `BRZERO fim` |
| `BRPOS label` | Salta se ACC > 0 | `BRPOS positivo` |
| `BRNEG label` | Salta se ACC < 0 | `BRNEG negativo` |
| `SYSCALL n` | Chamada de sistema | `SYSCALL 0/1/2` |

#### 📞 **Chamadas de Sistema:**
- **`SYSCALL 0`** - Terminar processo
- **`SYSCALL 1`** - Imprimir valor do acumulador
- **`SYSCALL 2`** - Ler entrada do usuário
- **Bloqueio I/O:** 3-5 segundos aleatórios para simular operações

## 🚀 Como Executar

### **📋 Pré-requisitos:**
- **Java 8+** instalado
- **Terminal/Prompt** de comando
- **Arquivos de programa** (prog1.txt, prog2.txt, prog3.txt) na pasta `src/`

### **⚡ Execução Rápida:**

```bash
# 1. Navegar para o diretório do projeto
cd C:\Users\I748104\Desktop\T1Sisop

# 2. Compilar o projeto
javac -cp . src\core\*.java src\model\*.java src\utils\*.java

# 3. Executar o simulador
java -cp . src.core.Main
```

### **🎮 Processo de Configuração:**

O simulador guiará você através da configuração interativa de cada processo:

```
=== Configuracao da Simulacao ===
Carregando programas...

--- Configuracao do Processo 1 (src/prog1.txt) ---
O processo 1 e de tempo real? (s/n): s
Tempo de chegada: 0
Prioridade (0=alta, 1=baixa): 0
Quantum: 3

--- Configuracao do Processo 2 (src/prog2.txt) ---
O processo 2 e de tempo real? (s/n): n
Tempo de chegada: 2
Prioridade (0=alta, 1=baixa): 1
Tempo de execucao estimado: 10

=== Resumo da Configuracao ===
Processo 1: Tempo Real | Chegada: 0 | Prioridade: 0 | Quantum: 3 | Tempo Exec: N/A
Processo 2: Melhor Esforco | Chegada: 2 | Prioridade: 1 | Quantum: N/A | Tempo Exec: 10
```

### **📊 Acompanhando a Simulação:**

```
--- Iniciando a Simulacao do Kernel ---

--- Tempo de Sistema: 0 ---
Processo 0 admitido no sistema.
Escalonador selecionou o processo 0 para executar.
CPU executando instrucao do processo 0 (PC=0, ACC=0)
Estado dos processos: PID 0: RUNNING | PID 1: NEW | PID 2: NEW |

--- Tempo de Sistema: 2 ---
Processo 1 admitido no sistema.
Processo tempo real chegou. Preemptando PID 0
Escalonador selecionou o processo 1 para executar.
ENTRADA PARA O PROCESSO 1: Digite um numero inteiro: 5
Processo 1 bloqueado por 4 unidades de tempo.
```

## 📝 Como Criar Novos Programas

### **📁 Estrutura de um arquivo prog.txt:**

```assembly
# Exemplo: prog4.txt
# Programa que calcula o quadrado de um número

    syscall 2       # Lê número do usuário
    store numero    # Armazena na variável 'numero'
    
    load numero     # ACC = numero
    mult numero     # ACC = numero * numero
    
    syscall 1       # Imprime resultado
    syscall 0       # Termina programa

# Dados iniciais (opcional)
numero: 0
```

### **📋 Regras para Criação:**

1. **Instruções:** Uma por linha, podem ter comentários com `#`
2. **Labels:** Nome seguido de `:` (ex: `loop:`)
3. **Variáveis:** Declaradas com `nome: valor` (ex: `contador: 10`)
4. **Operandos:** `#n` para valores imediatos, `var` para variáveis
5. **Comentários:** Linhas iniciadas com `#` são ignoradas

### **🔧 Adicionando um Novo Programa:**

1. **Criar arquivo:** `src/prog4.txt` com seu código assembly
2. **Modificar:** `ProcessSetupManager.java` para incluir o novo arquivo:

```java
// Em setupSimulation():
loadAndConfigureProcess("src/prog1.txt", 1);
loadAndConfigureProcess("src/prog2.txt", 2);
loadAndConfigureProcess("src/prog3.txt", 3);
loadAndConfigureProcess("src/prog4.txt", 4); // ✓ ADICIONAR
```

## 🎯 Exemplos de Programas

### **📝 Programa Simples (Aritmética):**
```assembly
# Calcula (a + b) * 2
    load a          # ACC = 10
    add b           # ACC = 10 + 5 = 15
    mult #2         # ACC = 15 * 2 = 30
    syscall 1       # Imprime 30
    syscall 0       # Termina

a: 10
b: 5
```

### **🔄 Programa com Loop (Contador):**
```assembly
# Conta de 1 até N
    syscall 2       # Lê N
    store limite
    
    load #1         # Contador = 1
    store contador
    
loop:
    load contador   # ACC = contador
    syscall 1       # Imprime contador
    
    add #1          # contador++
    store contador
    
    sub limite      # ACC = contador - limite
    brneg loop      # Se contador < limite, volta
    
    syscall 0       # Termina

limite: 0
contador: 0
```

## 🛠️ Resolução de Problemas

### **❌ Erros Comuns:**

1. **"Cannot find symbol":**
   ```bash
   # Solução: Compilar todas as dependências
   javac -cp . src\core\*.java src\model\*.java src\utils\*.java
   ```

2. **"NoClassDefFoundError":**
   ```bash
   # Solução: Verificar classpath
   java -cp . src.core.Main
   ```

3. **"FileNotFoundException":**
   ```bash
   # Solução: Verificar se arquivos existem em src/
   dir src\prog*.txt
   ```

4. **Programa não responde:**
   - Verificar se há loops infinitos no código assembly
   - Usar `Ctrl+C` para interromper

### **🔍 Debug e Testes:**

- **Estados dos processos** são mostrados a cada ciclo
- **PC e ACC** são exibidos durante execução
- **Transições de estado** são logadas no console
- **Tempos de bloqueio** são informados

## 📊 Funcionalidades Avançadas

### **⚡ Métricas de Performance:**
- **Tempo de sistema** (systemClock) rastreia ciclos
- **Quantum restante** para processos tempo real
- **Tempo de bloqueio** para operações I/O

### **🔄 Context Switching:**
- **PC preservado** durante preempção
- **ACC mantido** entre execuções
- **Dados do processo** isolados por PCB

### **🎮 Interface Interativa:**
- **Configuração completa** de cada processo
- **Validação de entrada** com limites apropriados
- **Resumo de configuração** antes da execução

## 👥 Equipe de Desenvolvimento

Desenvolvido como parte da disciplina de **Sistemas Operacionais** - Implementação de simulador de kernel com escalonamento multinível e gerenciamento de processos.

## 📚 Referências

- **Livro:** Sistemas Operacionais - Capítulo 6 (Escalonamento de Processos)
- **Algoritmos:** Round Robin, FCFS, Filas Multinível
- **Conceitos:** PCB, Context Switching, Estados de Processo, Chamadas de Sistema

---

🎯 **Simulador completo e funcional implementando todos os conceitos fundamentais de um kernel de sistema operacional!** 🚀