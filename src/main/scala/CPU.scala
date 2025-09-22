package FiveStage

import chisel3._
import chisel3.core.Input
import chisel3.experimental.MultiIOModule
import chisel3.experimental._


class CPU extends MultiIOModule {

  val testHarness = IO(
    new Bundle {
      val setupSignals = Input(new SetupSignals)
      val testReadouts = Output(new TestReadouts)
      val regUpdates   = Output(new RegisterUpdates)
      val memUpdates   = Output(new MemUpdates)
      val currentPC    = Output(UInt(32.W))
    }
  )

  /**
    You need to create the classes for these yourself
    */
  val IFBarrier  = Module(new IFBarrier).io // IFID
  val IDBarrier  = Module(new IDBarrier).io // IDEX
  val EXBarrier  = Module(new EXBarrier).io // EXMEM
  val MEMBarrier = Module(new MEMBarrier).io // MEMWB

  val ID  = Module(new InstructionDecode)
  val IF  = Module(new InstructionFetch)
  val EX  = Module(new Execute)
  val MEM = Module(new MemoryFetch)
  // val WB  = Module(new WriteBack)


  /**
    * Setup. You should not change this code
    */
  IF.testHarness.IMEMsetup     := testHarness.setupSignals.IMEMsignals
  ID.testHarness.registerSetup := testHarness.setupSignals.registerSignals
  MEM.testHarness.DMEMsetup    := testHarness.setupSignals.DMEMsignals

  testHarness.testReadouts.registerRead := ID.testHarness.registerPeek
  testHarness.testReadouts.DMEMread     := MEM.testHarness.DMEMpeek

  /**
    spying stuff
    */
  testHarness.regUpdates := ID.testHarness.testUpdates
  testHarness.memUpdates := MEM.testHarness.testUpdates
  testHarness.currentPC  := IF.testHarness.PC


  /**
    TODO: Your code here
    */
   IF.io.PCIn := EXBarrier.PCOut
   IF.io.jump := EXBarrier.jumpOut
   IF.io.stall := ID.io.stall

   IFBarrier.instructionIn  := IF.io.instructionOut
   IFBarrier.PCIn  := IF.io.PC

   ID.io.instructionIn := IFBarrier.instructionOut

   // --- loop back to start
   ID.io.writeEnable := MEMBarrier.writeEnable
   ID.io.writeBackData := MEMBarrier.aluResultOut
   ID.io.writeAddress := MEMBarrier.registerRdOut
   // ---

   IDBarrier.PCIn := IFBarrier.PCOut
   IDBarrier.readData1In := ID.io.readData1
   IDBarrier.readData2In := ID.io.readData2
   IDBarrier.op1SelectIn := ID.io.op1Select
   IDBarrier.op2SelectIn := ID.io.op2Select
   IDBarrier.ALUopIn := ID.io.ALUop
   IDBarrier.immIn := ID.io.imm
   IDBarrier.controlSignalsIn := ID.io.controlSignals
   IDBarrier.registerRdIn := ID.io.registerRd
   IDBarrier.branchTypeIn := ID.io.branchType
  //  IDBarrier.instructionIn := IFBarrier.instructionOut

   EX.io.PCIn := IDBarrier.PCOut
   EX.io.op1 := IDBarrier.readData1Out
   EX.io.op2 := IDBarrier.readData2Out
   EX.io.op1Select := IDBarrier.op1SelectOut
   EX.io.op2Select := IDBarrier.op2SelectOut
   EX.io.aluOp := IDBarrier.ALUopOut
   EX.io.imm := IDBarrier.immOut
   EX.io.controlSignals := IDBarrier.controlSignalsOut
   EX.io.branchType := IDBarrier.branchTypeOut

   EXBarrier.PCIn := EX.io.branchAluResult
   EXBarrier.dataIn := IDBarrier.readData2Out
   EXBarrier.dataAddressIn := EX.io.aluResult
   EXBarrier.controlSignalsIn := IDBarrier.controlSignalsOut
   EXBarrier.registerRdIn := IDBarrier.registerRdOut
   EXBarrier.jumpIn := EX.io.branch

   MEM.io.dataAddress := EXBarrier.dataAddressOut
   MEM.io.dataIn := EXBarrier.dataOut
   MEM.io.controlSignals := EXBarrier.controlSignalsOut

   MEMBarrier.controlSignalsIn := EXBarrier.controlSignalsOut
   MEMBarrier.aluResultIn := EXBarrier.dataAddressOut
   MEMBarrier.registerRdIn := EXBarrier.registerRdOut
   MEMBarrier.memValue := MEM.io.dataOut

  //  WB.io.controlSignals := MEMBarrier.controlSignalsOut
  //  WB.io.aluResult := MEMBarrier.aluResultOut
}
