package src.model;
public class Instruction {
    private String mnemonic;
    private String operand;

    public Instruction(String mnemonic, String operand) {
        this.mnemonic = mnemonic;
        this.operand = operand;
    }

    public String getMnemonic() {
        return mnemonic;
    }

    public String getOperand() {
        return operand;
    }

    @Override
    public String toString() {
        return mnemonic + " " + (operand != null ? operand : "");
    }
}