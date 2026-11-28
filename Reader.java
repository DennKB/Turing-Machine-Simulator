import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Reader {
    private String filePath;

    private static final String LABEL_NAME = "[A-Za-z_][A-Za-z0-9_]*";

    // Optional leading label prefix requiring at least one space after ':', e.g., "scan: IF _ GOTO append"
    private static final String LABEL_PREFIX = "(?:(" + LABEL_NAME + "):\\s+)?";

    // Matches: [label: ]IF <single non-whitespace char> GOTO <label>
    private static final Pattern IF_GOTO_PATTERN =
            Pattern.compile("^" + LABEL_PREFIX + "IF\\s+\\S\\s+GOTO\\s+(" + LABEL_NAME + ")$");

    // Matches: [label: ]GOTO <label>
    private static final Pattern GOTO_PATTERN =
            Pattern.compile("^" + LABEL_PREFIX + "GOTO\\s+(" + LABEL_NAME + ")$");

    // Matches: [label: ]WRITE <single non-whitespace char>
    private static final Pattern WRITE_PATTERN =
            Pattern.compile("^" + LABEL_PREFIX + "WRITE\\s+\\S$");

    // Matches: [label: ]RIGHT | LEFT | HALT
    private static final Pattern OTHER_COMMANDS =
            Pattern.compile("^" + LABEL_PREFIX + "(RIGHT|LEFT|HALT)$");

    public Reader(String filePath) {
        this.filePath = filePath;
    }

    public List<String> read() {
        List<String> lines = new ArrayList<>();
        Set<String> definedLabels = new HashSet<>();
        Set<String> referencedLabels = new HashSet<>();
        StringBuilder currentStmt = new StringBuilder();
        int lineNumber = 1;

        try (BufferedReader reader = new BufferedReader(
                new FileReader(filePath, StandardCharsets.UTF_8))) {

            int charCode;
            while ((charCode = reader.read()) != -1) {
                char ch = (char) charCode;

                if (ch == '\r') {
                    continue;
                }

                if (ch == '\n') {
                    String stmt = currentStmt.toString().trim().replaceAll("\\s+", " ");
                    if (!stmt.isEmpty()) {
                        validateAndRecord(stmt, lineNumber, definedLabels, referencedLabels);
                        lines.add(stmt);
                    }
                    lines.add("\n");
                    currentStmt.setLength(0);
                    lineNumber++;
                    continue;
                }

                if (ch == ' ') {
                    // Spaces are not added directly to lines; keep single spacing inside currentStmt
                    if (currentStmt.length() > 0 && currentStmt.charAt(currentStmt.length() - 1) != ' ') {
                        currentStmt.append(' ');
                    }
                    continue;
                }

                currentStmt.append(ch);
            }

            // Handle trailing statement if the file doesn't end with '\n'
            String remaining = currentStmt.toString().trim().replaceAll("\\s+", " ");
            if (!remaining.isEmpty()) {
                validateAndRecord(remaining, lineNumber, definedLabels, referencedLabels);
                lines.add(remaining);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        // Verify every GOTO / IF ... GOTO target exists as a defined label
        for (String target : referencedLabels) {
            if (!definedLabels.contains(target)) {
                throw new IllegalArgumentException(
                        "Undefined label referenced in GOTO: \"" + target + "\""
                );
            }
        }

        return lines;
    }

    public boolean isValidInstruction(String instruction) {
        if (instruction == null) {
            return false;
        }
        String normalized = instruction.trim().replaceAll("\\s+", " ");
        return IF_GOTO_PATTERN.matcher(normalized).matches()
                || GOTO_PATTERN.matcher(normalized).matches()
                || WRITE_PATTERN.matcher(normalized).matches()
                || OTHER_COMMANDS.matcher(normalized).matches();
    }

    private void validateAndRecord(
            String stmt,
            int lineNumber,
            Set<String> definedLabels,
            Set<String> referencedLabels
    ) {
        if (!isValidInstruction(stmt)) {
            throw new IllegalArgumentException(
                    "Invalid format at line " + lineNumber + ": \"" + stmt + "\""
            );
        }

        Matcher ifGotoMatcher = IF_GOTO_PATTERN.matcher(stmt);
        if (ifGotoMatcher.matches()) {
            recordPrefixLabel(ifGotoMatcher.group(1), definedLabels);
            referencedLabels.add(ifGotoMatcher.group(2));
            return;
        }

        Matcher gotoMatcher = GOTO_PATTERN.matcher(stmt);
        if (gotoMatcher.matches()) {
            recordPrefixLabel(gotoMatcher.group(1), definedLabels);
            referencedLabels.add(gotoMatcher.group(2));
            return;
        }

        Matcher writeMatcher = WRITE_PATTERN.matcher(stmt);
        if (writeMatcher.matches()) {
            recordPrefixLabel(writeMatcher.group(1), definedLabels);
            return;
        }

        Matcher otherMatcher = OTHER_COMMANDS.matcher(stmt);
        if (otherMatcher.matches()) {
            recordPrefixLabel(otherMatcher.group(1), definedLabels);
        }
    }

    private void recordPrefixLabel(String prefixLabel, Set<String> definedLabels) {
        if (prefixLabel != null) {
            definedLabels.add(prefixLabel);
        }
    }
}