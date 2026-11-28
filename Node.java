public abstract class Node {
    String name;
    
    Node(String name) {
        this.name = name;
    }

    // used for getting the next command line
    String getName() {
        return name;
    }

    // returns the location of the next command
    int execute (int instructionCounter) {
        return instructionCounter + 1;
    }
}
