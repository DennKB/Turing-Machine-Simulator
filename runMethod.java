import java.util.Scanner;

public class runMethod {

	Tape tape;
	Parser parser;

	runMethod(Tape tape, Parser parser) {
		this.tape = tape;
		this.parser = parser;
	}

	// count for how many commands have been executed
	int executionCounter = 0;

	public void sequential(Scanner input) {
		int instructionCounter = 0;
		System.out.print("\nEnter to Proceed | R to Reset | S to Stop\n");

		for (executionCounter = 0 ; executionCounter < 10000 && tape.getStatus() ; executionCounter++) {
			if (!parser.hasCommand(instructionCounter)) { //checks if there are commands at the current address (not yet end of tape)
				throw new RuntimeException("Reached End of Commands without HALT");
			}

			// gets the current command to be executed
			Node currentCommand = parser.getCommand(instructionCounter);
			// prints the current status
			tape.printCurrentState(currentCommand.getName());

			do {
				String choice = input.nextLine();
				if (choice.equalsIgnoreCase("r")) { // reset execution counts
					executionCounter = 0;
					instructionCounter = 0;
					break;
				} else if (choice.equalsIgnoreCase("s")) { // stop command executions
					tape.stop();
					break;
				} else if (choice != null && !choice.isEmpty()) { // invalid choice
					System.out.print("Invalid Choice");
				} else { // empty choice (proceed)
					// executes the next command if user proceeds
					instructionCounter = currentCommand.execute(instructionCounter);
					break;
				}
			} while (true);
		}
	}

	// directly prints final tape state
	public void endResult() {
		int instructionCounter = 0;
		// stops when either too many commands are executed (time out) or when the turing machine has executed HALT
		for (executionCounter = 0 ; executionCounter < 10000 && tape.getStatus() ; executionCounter++) {
			Node currentCommand = parser.getCommand(instructionCounter);
			instructionCounter = currentCommand.execute(instructionCounter);
		}
	}

	// getters
	public int getExecutionCounter() {
		return executionCounter;
	}
	public int getPointerValue() {
		return tape.getPointerValue();
	}
}
