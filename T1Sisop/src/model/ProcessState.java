package src.model;
public enum ProcessState {
    NEW,
    READY,
    RUNNING,
    BLOCKED, // WAITING
    TERMINATED
}