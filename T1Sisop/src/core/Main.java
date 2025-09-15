package src.core;

import java.util.List;

import src.model.ProcessControlBlock;

/**
 * Classe principal executável do simulador de kernel.
 * Responsável por orquestrar a configuração e execução da simulação.
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("=== SIMULADOR DE SISTEMA OPERACIONAL ===");
        
        System.out.println("Configuracao dos processos");
        ProcessSetupManager manager = new ProcessSetupManager();
        List<ProcessControlBlock> processes = manager.setupSimulation();

        System.out.println("\nExecucao da simulacao");
        OperationalSystemSimulator kernel = new OperationalSystemSimulator();
        kernel.initializeWithProcesses(processes);
        kernel.runSimulation();

        System.out.println("\nFinalizacao");
        kernel.cleanup();
        manager.cleanup();
        
        System.out.println("=== SIMULACAO CONCLUIDA ===");
    }
}
