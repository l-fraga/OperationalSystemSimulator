package src.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bloco de Controle de Processo (PCB).
 * Armazena todo o contexto de um processo, incluindo seu estado,
 * registradores (PC, ACC), prioridade, e informações de escalonamento.
 * Também armazena o código e os dados do próprio processo.
 */
public class ProcessControlBlock {
    private static int nextPid = 0;

    private int pid;
    private ProcessState state;

    private int programCounter;
    private int accumulator;

    private int priority;
    private int arrivalTime;
    private int quantum;
    private int remainingQuantum;
    private boolean isRealTime;

    private int executionTime;

    private int blockedTimeRemaining;

    private List<Instruction> code;
    private Map<String, Integer> data;
    private Map<String, Integer> labels;

    public ProcessControlBlock(Program program, boolean isRealTime, int arrivalTime, int priority, int quantum,
            int executionTime) {
        this.pid = nextPid++;
        this.state = ProcessState.NEW;
        this.isRealTime = isRealTime;
        this.arrivalTime = arrivalTime;
        this.priority = priority;
        this.quantum = quantum;
        this.remainingQuantum = quantum;

        this.programCounter = 0;
        this.accumulator = 0;
        this.executionTime = executionTime;
        this.blockedTimeRemaining = 0;

        this.code = program.getInstructions();
        this.labels = program.getLabels();
        this.data = new HashMap<>(program.getInitialData());
    }

    public int getPid() {
        return pid;
    }

    public ProcessState getState() {
        return state;
    }

    public void setState(ProcessState state) {
        this.state = state;
    }

    public int getProgramCounter() {
        return programCounter;
    }

    public void setProgramCounter(int pc) {
        this.programCounter = pc;
    }

    public int getAccumulator() {
        return accumulator;
    }

    public void setAccumulator(int acc) {
        this.accumulator = acc;
    }

    public int getQuantum() {
        return quantum;
    }

    public int getRemainingQuantum() {
        return remainingQuantum;
    }

    public void setRemainingQuantum(int rq) {
        this.remainingQuantum = rq;
    }

    public void resetQuantum() {
        this.remainingQuantum = this.quantum;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public boolean isRealTime() {
        return isRealTime;
    }

    public int getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(int executionTime) {
        this.executionTime = executionTime;
    }

    public int getBlockedTimeRemaining() {
        return blockedTimeRemaining;
    }

    public void setBlockedTimeRemaining(int time) {
        this.blockedTimeRemaining = time;
    }

    public void decrementBlockedTime() {
        if (this.blockedTimeRemaining > 0)
            this.blockedTimeRemaining--;
    }

    public int getPriority() {
        return priority;
    }

    public List<Instruction> getCode() {
        return code;
    }

    public Map<String, Integer> getData() {
        return data;
    }

    public Map<String, Integer> getLabels() {
        return labels;
    }

    @Override
    public String toString() {
        return "PID=" + pid + ", State=" + state + ", PC=" + programCounter + ", ACC=" + accumulator;
    }
}