package FiveStage
import chisel3._
import chisel3.experimental.MultiIOModule

class InstructionFetch extends MultiIOModule {

  // Don't touch
  val testHarness = IO(
    new Bundle {
      val IMEMsetup = Input(new IMEMsetupSignals)
      val PC        = Output(UInt())
    }
  )


  /**
    * TODO: Add input signals for handling events such as jumps

    * TODO: Add output signal for the instruction. 
    * The instruction is of type Bundle, which means that you must
    * use the same syntax used in the testHarness for IMEM setup signals
    * further up.
    */
  val io = IO(
    new Bundle {
      val PCIn = Input(UInt(32.W))
      val jump = Input(Bool()) // branch or jump
      val stall = Input(Bool()) // from ID upon recv branch instr.

      val PC = Output(UInt())
      val instructionOut = Output(new Instruction)
    })

  val IMEM = Module(new IMEM)
  val PC   = RegInit(UInt(32.W), 0.U)


  /**
    * Setup. You should not change this code
    */
  IMEM.testHarness.setupSignals := testHarness.IMEMsetup
  testHarness.PC := IMEM.testHarness.requestedAddress

  /**
    * TODO: Your code here.
    * 
    * You should expand on or rewrite the code below.
    */
  IMEM.io.instructionAddress := PC

  PC := PC + 4.U
  io.PC := PC

  val stallCounter = RegInit(UInt(1.W), 0.U)

 /* if prev instr. or prevprev instr. was branch / jump, stall */
 /*
   when (io.stall) { // 
     stallCounter := stallCounter + 1.U
   } otherwise {
     stallCounter := 0.U
   }
   when (io.stall || stallCounter === 1.U) {
     PC := PC
   }
 */
  when(io.jump) {
    PC := io.PCIn
  }


  val instruction = Wire(new Instruction)
  instruction := IMEM.io.instruction.asTypeOf(new Instruction)
  io.instructionOut := instruction


  /**
    * Setup. You should not change this code.
    */
  when(testHarness.IMEMsetup.setup) {
    PC := 0.U
    instruction := Instruction.NOP
  }
}
