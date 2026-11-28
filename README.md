# Source Files Overview
1. Main.java: runs the simulated Turing Machine
2. Reader.java: reads file and checks whether syntax formats are met
3. Parser.java: parses the list of commands into Node objects
4. runMethod.java: sequential or directly return end result
5. Tape.java: simulates the "Infinite Tape" and holds the tape head value
6. Node.java: holds the blueprint for the different objects for each commands
7. TuringMachine.txt: holds the commands for the simulated Turing Machine
8. SampleCodes.txt: sample commands to be replaced in the main read file (TuringMachine.txt)

# Information about the Code
1. Tape is limited to 200 characters / entries (Tape.infTape)
2. Instruction execution is limited to 10000 steps (runMethod.executionCounter)
3. Asks for the Starting Orientation of the Tape before selecting an Execution Method, use spaces to separate entries and press enter to finalize the input

# AI Use
1. Created most of Reader.java - Patterns and Validators 
2. Debugging consultations
3. Generated some of the sample code in SampleCodes.txt
