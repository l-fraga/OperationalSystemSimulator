package src.model;
import java.util.List;
import java.util.Map;

public class Program {
    private List<Instruction> instructions;
    private Map<String, Integer> initialData;
    private Map<String, Integer> labels;

    public Program(List<Instruction> instructions, Map<String, Integer> initialData, Map<String, Integer> labels) {
        this.instructions = instructions;
        this.initialData = initialData;
        this.labels = labels;
    }

    public List<Instruction> getInstructions() {
        return instructions;
    }

    public Map<String, Integer> getInitialData() {
        return initialData;
    }

    public Map<String, Integer> getLabels() {
        return labels;
    }
}