package src.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import src.model.Instruction;
import src.model.Program;

/**
 * Responsável por ler arquivos de programa e carregá-los em uma estrutura de
 * dados.
 * Ele parseia as seções .code e .data, trata labels e comentários.
 */
public class Loader {

    public static Program loadProgramFromFile(String filePath) throws IOException {
        List<Instruction> instructions = new ArrayList<>();
        Map<String, Integer> initialData = new HashMap<>();
        Map<String, Integer> labels = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean inCodeSection = false;
            boolean inDataSection = false;
            int instructionAddress = 0;

            while ((line = reader.readLine()) != null) {
                line = line.split("#")[0].trim();
                if (line.isEmpty())
                    continue;

                if (line.equalsIgnoreCase(".code")) {
                    inCodeSection = true;
                    inDataSection = false;
                    continue;
                } else if (line.equalsIgnoreCase(".data")) {
                    inDataSection = true;
                    inCodeSection = false;
                    continue;
                } else if (line.equalsIgnoreCase(".endcode") || line.equalsIgnoreCase(".enddata")) {
                    inCodeSection = false;
                    inDataSection = false;
                    continue;
                }

                if (inCodeSection) {
                    if (line.contains(":")) {
                        String label = line.substring(0, line.indexOf(":")).trim();
                        labels.put(label, instructionAddress);
                        line = line.substring(line.indexOf(":") + 1).trim();
                        if (line.isEmpty())
                            continue;
                    }

                    String[] parts = line.split("\\s+", 2);
                    String mnemonic = parts[0];
                    String operand = parts.length > 1 ? parts[1].trim() : null;
                    instructions.add(new Instruction(mnemonic, operand));
                    instructionAddress++;
                } else if (inDataSection) {
                    String[] parts = line.split("\\s+", 2);
                    String varName = parts[0];
                    int varValue = Integer.parseInt(parts[1].trim());
                    initialData.put(varName, varValue);
                }
            }
        }
        return new Program(instructions, initialData, labels);
    }
}