package src.core;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import src.model.ProcessControlBlock;
import src.model.ProcessState;

public class OperationalSystemSimulator {
    private int systemClock;
    private CPU cpu;
    private Scheduler scheduler;
    private List<ProcessControlBlock> allProcesses;
    private ProcessControlBlock runningProcess;
    private Scanner userInputScanner;

    public OperationalSystemSimulator() {
        this.systemClock = 0;
        this.cpu = new CPU();
        this.scheduler = new Scheduler();
        this.runningProcess = null;
        this.userInputScanner = new Scanner(System.in);
    }

    public void initializeWithProcesses(List<ProcessControlBlock> processes) {
        this.allProcesses = processes;
    }

    public void runSimulation() {
        if (allProcesses == null || allProcesses.isEmpty()) {
            System.err.println("Erro: Nenhum processo foi configurado. A simulacao nao pode ser executada.");
            return;
        }

        System.out.println("--- Iniciando a Simulacao do Kernel ---");

        while (true) {
            System.out.println("\n--- Tempo de Sistema: " + systemClock + " ---");

            admitNewProcesses();
            updateBlockedProcesses();

            if (scheduler.needsPreemption(runningProcess)) {
                System.out.println(
                        "PREEMPCAO: Processo de tempo real chegou. Preemptando PID " + runningProcess.getPid());
                scheduler.addProcess(runningProcess);
                runningProcess = null;
            }

            if (runningProcess == null) {
                runningProcess = scheduler.getNextProcess();
                if (runningProcess != null) {
                    runningProcess.setState(ProcessState.RUNNING);
                    System.out.println(
                            "Escalonador selecionou o processo " + runningProcess.getPid() + " para executar.");
                }
            }

            if (runningProcess != null) {
                System.out.println("CPU executando instrucao do processo " + runningProcess.getPid() +
                        " (PC=" + runningProcess.getProgramCounter() +
                        ", ACC=" + runningProcess.getAccumulator() + ")");

                String cpuSignal = cpu.execute(runningProcess);

                if (cpuSignal != null) {
                    handleSyscall(cpuSignal.replace("SYSCALL_", ""));
                }

                if (runningProcess != null && runningProcess.isRealTime()) {
                    runningProcess.setRemainingQuantum(runningProcess.getRemainingQuantum() - 1);
                    if (runningProcess.getRemainingQuantum() <= 0) {
                        System.out.println("Quantum do processo " + runningProcess.getPid() + " expirou.");
                        runningProcess.resetQuantum();
                        scheduler.addProcess(runningProcess);
                        runningProcess = null;
                    }
                }

            } else {
                System.out.println("CPU ociosa.");
            }

            printSystemState();
            systemClock++;

            boolean allTerminated = allProcesses.stream().allMatch(p -> p.getState() == ProcessState.TERMINATED);
            if (allTerminated && allProcesses.size() > 0) {
                System.out.println("\nTodos os processos terminaram.");
                break;
            }
            if (systemClock > 100) {
                System.out.println("\nSimulacao parada por limite de tempo.");
                break;
            }
        }
        userInputScanner.close();
        System.out.println("--- Fim da Simulacao ---");
    }

    private void handleSyscall(String index) {
        if (runningProcess == null)
            return;

        System.out.println("Processo " + runningProcess.getPid() + " fez uma SYSCALL " + index);
        switch (index) {
            case "0":
                runningProcess.setState(ProcessState.TERMINATED);
                System.out.println("Processo " + runningProcess.getPid() + " terminado.");
                runningProcess = null;
                break;
            case "1":
                System.out.println(
                        "SAIDA DO PROCESSO " + runningProcess.getPid() + ": " + runningProcess.getAccumulator());
                blockRunningProcess();
                break;
            case "2":
                System.out.print("ENTRADA PARA O PROCESSO " + runningProcess.getPid() + ": Digite um numero inteiro: ");
                try {
                    int input = userInputScanner.nextInt();
                    runningProcess.setAccumulator(input);
                } catch (Exception e) {
                    System.out.println("Entrada invalida. Assumindo valor 0.");
                    runningProcess.setAccumulator(0);
                }
                blockRunningProcess();
                break;
        }
    }

    private void blockRunningProcess() {
        if (runningProcess == null)
            return;
        runningProcess.setState(ProcessState.BLOCKED);
        Random random = new Random();
        final int blockTime = 3 + random.nextInt(3);
        runningProcess.setBlockedTimeRemaining(blockTime);
        System.out
                .println("Processo " + runningProcess.getPid() + " bloqueado por " + blockTime + " unidades de tempo.");
        runningProcess = null;
    }

    private void admitNewProcesses() {
        for (ProcessControlBlock pcb : allProcesses) {
            if (pcb.getState() == ProcessState.NEW && pcb.getArrivalTime() <= systemClock) {
                System.out.println("Processo " + pcb.getPid() + " admitido no sistema.");
                scheduler.addProcess(pcb);
            }
        }
    }

    private void updateBlockedProcesses() {
        for (ProcessControlBlock pcb : allProcesses) {
            if (pcb.getState() == ProcessState.BLOCKED) {
                pcb.decrementBlockedTime();
                if (pcb.getBlockedTimeRemaining() == 0) {
                    System.out.println("Processo " + pcb.getPid() + " desbloqueado.");
                    scheduler.addProcess(pcb);
                }
            }
        }
    }

    private void printSystemState() {
        System.out.print("Estado dos processos: ");
        for (ProcessControlBlock pcb : allProcesses) {
            System.out.print("PID " + pcb.getPid() + ": " + pcb.getState() + " | ");
        }
        System.out.println();
    }

    public void cleanup() {
        if (userInputScanner != null) {
            userInputScanner.close();
        }
    }
}