import java.util.Scanner;

public class Main {
	public static void main (String[] args) {
		// important object initializations

		Tape tape = new Tape();
		Reader reader = new Reader("TuringMachine.txt");
		Parser parser = new Parser(reader, tape);

		Scanner input = new Scanner(System.in);
		boolean running = true;
		String startingTape;

		// initializes how the tape should be before the turing machine code is ran
		System.out.println("\nStarting Tape Orientation: (Space to Separate Entries, Enter to Finalize Input)");
			startingTape = input.nextLine();

		//initialized here to be used when resetting tape
		runMethod runner = new runMethod(tape, parser, startingTape);

		tape.initializeTape(startingTape);
		//System.out.println(tape.getTape()); //Debugging Purposes

		// choose whether to directly input the final tape state or to go line per line
		// on the commands that are run and the current tape state
		System.out.println("Choose Running Method\n[1] Sequential\n[2] Skip to Results");
		System.out.print("Choice: ");
			int runMethod = input.nextInt();
			input.nextLine();
		
		do {
			switch (runMethod) {
				case 1: // line by line execution 	
					runner.sequential(input);
					running = false;
					break;
				case 2: // direct output of final tape state
					runner.endResult();
					running = false;
					break;
				default:
					throw new IllegalArgumentException("Invalid Run Method");
			}
		} while (running);

		input.close();

		// prints the final tape state, location of the tape head and how many commands were executed
		if (!tape.getStatus()) {
			tape.printEndState(Tape.getTape(), runner.getPointerValue(), runner.getExecutionCounter());
			System.exit(0);
		} else throw new IllegalStateException("Simulation Timed Out");
	}
}
