package src.core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import src.model.ProcessControlBlock;
import src.model.Program;
import src.utils.Loader;

public class ProcessSetupManager {
    private Scanner scanner;
    private List<ProcessControlBlock> allProcesses;

    public ProcessSetupManager() {
        this.scanner = new Scanner(System.in);
        this.allProcesses = new ArrayList<>();
    }

    public List<ProcessControlBlock> setupSimulation() {
        try {
            System.out.println("=== Configuracao da Simulacao ===");
            System.out.println("Carregando programas...");

            loadAndConfigureProcess("src/prog1.txt", 1);
            loadAndConfigureProcess("src/prog2.txt", 2);
            loadAndConfigureProcess("src/prog3.txt", 3);

            printConfigurationSummary();
            return new ArrayList<>(allProcesses);

        } catch (IOException e) {
            System.err.println("Erro ao carregar arquivo de programa: " + e.getMessage());
            System.exit(1);
            return null;
        }
    }

    private void loadAndConfigureProcess(String filename, int processNumber) throws IOException {
        System.out.println("\n--- Configuracao do Processo " + processNumber + " (" + filename + ") ---");

        Program program = Loader.loadProgramFromFile(filename);

        boolean isRealTime = getBoolean("O processo " + processNumber + " e de tempo real? (s/n): ");
        int arrivalTime = getInt("Tempo de chegada: ", 0, 100);
        int priority = getInt("Prioridade (0=alta, 1=baixa): ", 0, 1);

        int quantum = 0;
        int executionTime = 0;

        if (isRealTime) {
            quantum = getInt("Quantum: ", 1, 20);
        } else {
            executionTime = getInt("Tempo de execucao estimado: ", 1, 100);
        }

        allProcesses.add(new ProcessControlBlock(program, isRealTime, arrivalTime, priority, quantum, executionTime));
    }

    private boolean getBoolean(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("s") || input.equals("sim") || input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("nao") || input.equals("no")) {
                return false;
            } else {
                System.out.println("Digite 's' para sim ou 'n' para nao.");
            }
        }
    }

    private int getInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();

                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("Valor deve estar entre " + min + " e " + max + ".");
                }
            } catch (Exception e) {
                System.out.println("Digite um numero inteiro valido.");
                scanner.nextLine();
            }
        }
    }

    private void printConfigurationSummary() {
        System.out.println("\n=== Resumo da Configuracao ===");
        for (int i = 0; i < allProcesses.size(); i++) {
            ProcessControlBlock pcb = allProcesses.get(i);
            String type = pcb.isRealTime() ? "Tempo Real" : "Melhor Esforco";
            String quantum = pcb.isRealTime() ? String.valueOf(pcb.getQuantum()) : "N/A";
            String execTime = !pcb.isRealTime() ? String.valueOf(pcb.getExecutionTime()) : "N/A";

            System.out.println("Processo " + (i + 1) + ": " + type +
                    " | Chegada: " + pcb.getArrivalTime() +
                    " | Prioridade: " + pcb.getPriority() +
                    " | Quantum: " + quantum +
                    " | Tempo Exec: " + execTime);
        }
        System.out.println();
    }

    public void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
