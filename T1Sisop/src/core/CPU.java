package src.core;

import java.util.Random;

import src.model.Instruction;
import src.model.ProcessControlBlock;

public class CPU {

    public String execute(ProcessControlBlock pcb) {
        int pc = pcb.getProgramCounter();

        if (pc < 0 || pc >= pcb.getCode().size()) {
            System.err.println("Erro no PID " + pcb.getPid() + ": Program Counter (PC=" + pc + ") fora dos limites!");
            return "SYSCALL_0"; // Força o término do processo por segurança
        }

        Instruction instruction = pcb.getCode().get(pc);
        String mnemonic = instruction.getMnemonic().toUpperCase();
        String operand = instruction.getOperand();

        int currentAcc = pcb.getAccumulator();
        int nextPc = pc + 1;

        switch (mnemonic) {
            case "ADD":
                currentAcc += getValue(operand, pcb);
                break;
            case "SUB":
                currentAcc -= getValue(operand, pcb);
                break;
            case "MULT":
                currentAcc *= getValue(operand, pcb);
                break;
            case "DIV":
                int divisor = getValue(operand, pcb);
                if (divisor == 0) {
                    System.err.println("Erro no PID " + pcb.getPid() + ": Divisao por zero!");
                    return "SYSCALL_0";
                }
                currentAcc /= divisor;
                break;

            case "LOAD":
                currentAcc = getValue(operand, pcb);
                break;
            case "STORE":
                pcb.getData().put(operand, currentAcc);
                break;

            case "BRANY":
                nextPc = pcb.getLabels().get(operand);
                break;
            case "BRPOS":
                if (currentAcc > 0)
                    nextPc = pcb.getLabels().get(operand);
                break;
            case "BRZERO":
                if (currentAcc == 0)
                    nextPc = pcb.getLabels().get(operand);
                break;
            case "BRNEG":
                if (currentAcc < 0)
                    nextPc = pcb.getLabels().get(operand);
                break;

            case "SYSCALL":

                try {
                    Random random = new Random();
                    final int sleepTime = 3 + random.nextInt(3);
                    System.out.println("Executando SYSCALL " + operand + " - aguardando " + sleepTime + " segundos...");
                    Thread.sleep(sleepTime * 1000);
                } catch (InterruptedException e) {
                    System.err.println("Sleep da SYSCALL foi interrompido: " + e.getMessage());
                    Thread.currentThread().interrupt();
                }
                pcb.setAccumulator(currentAcc);
                pcb.setProgramCounter(nextPc);
                return "SYSCALL_" + operand; // Sinaliza ao Kernel

            default:
                System.err.println("Instrucao desconhecida: " + mnemonic);
                break;
        }

        pcb.setAccumulator(currentAcc);
        pcb.setProgramCounter(nextPc);

        return null;
    }

    private int getValue(String operand, ProcessControlBlock pcb) {
        if (operand == null) {
            return 0;
        }
        if (operand.startsWith("#")) {
            return Integer.parseInt(operand.substring(1));
        } else {
            return pcb.getData().getOrDefault(operand, 0);
        }
    }
}