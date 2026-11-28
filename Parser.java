import java.util.*;

public class Parser {

    private static Reader reader;
    private static Tape tape;
    private static List<Node> parsedProgram;
    private static Map<String, Integer> labels;

    String filePath = "TuringMachine.txt";

    Parser(Reader reader, Tape tape) {
        Parser.reader = reader;
        Parser.tape = tape;
        Parser.parsedProgram = parse();
    }

    Node getCommand(int instructionCounter) {
        return parsedProgram.get(instructionCounter);
    }

    String getNextCommand(int instructionCounter) {
        return parsedProgram.get(instructionCounter + 1).getName();
    }

    boolean hasCommand(int instructionCounter) {
        return instructionCounter >= 0 && instructionCounter < parsedProgram.size();
    }

    static class IF_GOTO extends Node {
        char condition;
        String locationName;

        IF_GOTO(String name, char condition, String locationName) {
            super(name);
            this.condition = condition;
            this.locationName = locationName;
        }

        
        int execute(int instructionCounter) {
            if (tape.getEntry(tape.getPointerValue()) == condition) {
                return jump(locationName);
            }
            return instructionCounter + 1;
        }
    }

    static class GOTO extends Node {
        String locationName;

        GOTO(String name, String locationName) {
            super(name);
            this.locationName = locationName;
        }

        
        int execute(int instructionCounter) {
            return jump(locationName);
        }
    }

    static class WRITE extends Node {
        char character;

        WRITE(String name, char character) {
            super(name);
            this.character = character;
        }

        
        int execute(int instructionCounter) {
            tape.writeAtHead(character);
            return instructionCounter + 1;
        }
    }

    static class LEFT extends Node {
        LEFT(String name) {
            super(name);
        }

        
        int execute(int instructionCounter) {
            tape.moveLeft();
            return instructionCounter + 1;
        }
    }

    static class RIGHT extends Node {
        RIGHT(String name) {
            super(name);
        }

        
        int execute(int instructionCounter) {
            tape.moveRight();
            return instructionCounter + 1;
        }
    }

    static class HALT extends Node {
        HALT(String name) {
            super(name);
        }

        
        int execute(int instructionCounter) {
            tape.stop();
            return instructionCounter + 1;
        }
    }

    List<Node> parseLines(List<String> lines, Map<String, Integer> labels) {
        List<Node> commands = new ArrayList<>();

        for (String rawLine : lines) {
            if (rawLine == null || rawLine.equals("\n") || rawLine.isBlank()) {
                continue;
            }

            String currentLine = rawLine.trim();

            if (currentLine.contains(":")) {
                String[] parts = currentLine.split(":\\s*", 2);
                String labelName = parts[0].trim();
                labels.put(labelName, commands.size());
                currentLine = (parts.length > 1) ? parts[1].trim() : "";

                if (currentLine.isEmpty()) {
                    continue;
                }
            }

            String[] tokens = currentLine.split(" ");
            switch (tokens[0]) {
                case "IF":
                    commands.add(new IF_GOTO(currentLine, tokens[1].charAt(0), tokens[3]));
                    break;
                case "GOTO":
                    commands.add(new GOTO(currentLine, tokens[1]));
                    break;
                case "WRITE":
                    commands.add(new WRITE(currentLine, tokens[1].charAt(0)));
                    break;
                case "RIGHT":
                    commands.add(new RIGHT(currentLine));
                    break;
                case "LEFT":
                    commands.add(new LEFT(currentLine));
                    break;
                case "HALT":
                    commands.add(new HALT(currentLine));
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported command: " + currentLine);
            }
        }

        return commands;
    }

    static int jump(String locationName) {
        String target = locationName.trim();
        Integer targetIndex = labels.get(target);

        if (targetIndex == null) {
            throw new IllegalStateException("Label: " + target + " does not exist");
        } return targetIndex;
    }

    public List<Node> parse() {
        List<String> lines = reader.read();
        labels = new HashMap<>();
        List<Node> program = parseLines(lines, labels);

        System.out.println("Successfully parsed " + program.size() + " commands from " + lines.size() + " lines");
        return program;
    }
}