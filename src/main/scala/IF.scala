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
      val freeze = Input(Bool()) // from EX stage on load-use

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

  /* 
  * Store jump/branc adr PC in case of freeze and jump simulatenously e.g load followed by a branch instr.
  * We want to freeze the PC, as well as remembering the PC we are jumping to.
  */
  // val PCStored = RegInit(UInt(32.W), 0.U)
  // PCStored := 0.U
  // printf("%d\n", PCStored)

  io.PC := PC

  // when (io.jump && io.freeze) {
  //   PC := PC
  //   PCStored := io.PCIn
  // }.elsewhen (io.freeze) {
  //   PC := PC 
  // }.elsewhen(PCStored =/= 0.U) {
  //   PC := PCStored
  // }.elsewhen(io.jump) {
  //   PC := io.PCIn
  // }.otherwise {
  //   PC := PC + 4.U
  // }
  //
  when (io.freeze) {
    PC := PC
  }.elsewhen (io.jump) {
    PC := io.PCIn
  }.otherwise {
    PC := PC + 4.U
  }

  IMEM.io.instructionAddress := PC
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
