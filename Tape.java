public class Tape {
	private static char[] infTape; // only one true tape
	private static int tapeHead; // only one true pointer
	private boolean running = true;

	public Tape() {
		infTape = new char[200];
		tapeHead = 0;
	}

	// getters
	public int getEntry(int pos) {
		return infTape[pos];
	}
	public int getPointerValue() {
		return tapeHead;
	}
	public boolean getStatus() {
		return running;
	}
	public static char[] getTape() {
		return infTape;
	}

	// initializes the initial tape state
	public void initializeTape(String input) {
		char[] start = input.replaceAll("\\s+", "").toCharArray();
		//System.out.println(start); //Debugging
		
		int temp;
		int last = 0;

		for (temp = 0; temp < start.length ; temp++) {
			infTape[temp] = start[temp];
			last = temp + 1;
		}

		for (int x = last ; x < infTape.length ; x++) {
			infTape[x] = '_';
		}
	}
	// reset the state of the tape to when it was initialized
	public void resetTape() {
		infTape = new char[200];
		tapeHead = 0;
	}

	// prints every value of the tape until the true end (what follows are all blanks ('_'))
	public void printCurrentState(String nextCommand) {
		int counter;
		for (counter = 0 ; counter < infTape.length ; counter++) {
			if (infTape[counter] != '_' || (infTape[counter + 1] != '_' && infTape[counter + 2] != '_')) {
				System.out.print(infTape[counter] + " | ");
			} else {
				System.out.println(infTape[counter + 1] + " | ");
				break;
			}
		}
		System.out.println("Tape Head is at Node #" + (tapeHead + 1) + "\nNext Command: " + nextCommand);
	}

	// prints the final tape state, pointer position and amount of commands executed
	public void printEndState(char[] tape, int pointerValue, int executionsCounter) {
		System.out.println("\nFinal Tape Status: ");
		for (int x = 0 ; x < tape.length ; x++) {
			System.out.print(tape[x] + " | ");
		}

		System.out.println("\n\n=== Simulated Turing System Has Finished Execution ===\n");
		System.out.println("Final Tape Head Position: Node " + (pointerValue + 1));
		System.out.println("Operations Done: " + executionsCounter + " Commands Executed");
	}

	public void moveRight() { //RIGHT
		tapeHead++;
	}

	public void moveLeft() { //LEFT
		tapeHead--;
	}
	
	public void writeAtHead(char x) { //WRITE
		infTape[tapeHead] = x;
	}

	public void stop() { //HALT
		running = false;
	}
}
