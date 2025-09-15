package src.core;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Queue;

import src.model.ProcessControlBlock;
import src.model.ProcessState;


public class Scheduler {
    private LinkedList<ProcessControlBlock> realTimeQueue;
    private Queue<ProcessControlBlock> bestEffortQueue;

    public Scheduler() {
        this.realTimeQueue = new LinkedList<>();
        this.bestEffortQueue = new LinkedList<>();
    }

    public void addProcess(ProcessControlBlock pcb) {
        pcb.setState(ProcessState.READY);
        if (pcb.isRealTime()) {
            realTimeQueue.add(pcb);
            realTimeQueue.sort(Comparator.comparingInt(ProcessControlBlock::getPriority));
        } else {
            bestEffortQueue.add(pcb);
        }
    }

    public ProcessControlBlock getNextProcess() {
        if (!realTimeQueue.isEmpty()) {
            return realTimeQueue.poll();
        } else if (!bestEffortQueue.isEmpty()) {
            return bestEffortQueue.poll();
        }
        return null;
    }

    public boolean needsPreemption(ProcessControlBlock currentProcess) {
        if (currentProcess == null || currentProcess.isRealTime()) {
            return false;
        }
        // Se a fila de tempo real tem alguém e o processo atual é de melhor esforço,
        // preepta.
        return !realTimeQueue.isEmpty();
    }
}