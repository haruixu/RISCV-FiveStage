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
   IF.io.PCIn := Mux(ID.io.branch, ID.io.branchPC, EX.io.branchAluResult)
   IF.io.jump := EX.io.branch || ID.io.branch
   IF.io.freeze := EX.io.freeze || ID.io.freeze // load-use hazard


   IFBarrier.instructionIn  := IF.io.instructionOut
   IFBarrier.PCIn  := IF.io.PC
   // forwarding
   IFBarrier.freeze := EX.io.freeze || ID.io.freeze
   // mispredict
   IFBarrier.flush := EX.io.mispredict || ID.io.mispredict

   ID.io.instructionIn := IFBarrier.instructionOut
   ID.io.PCIn := IFBarrier.PCOut

   // --- loop back to start
   ID.io.writeEnable := MEMBarrier.writeEnable 
   ID.io.writeBackData := MEMBarrier.aluResultOut
   ID.io.writeAddress := MEMBarrier.registerRdOut
   // ---

   // --- faster branch handling
   ID.io.EXBarrierWrite := EXBarrier.controlSignalsOut.regWrite
   ID.io.EXBarrierRdVal := EXBarrier.aluResultOut
   ID.io.EXBarrierRd := EXBarrier.registerRdOut
   ID.io.EXBarrierLoad := EXBarrier.controlSignalsOut.memRead
   ID.io.MEMBarrierWrite := MEMBarrier.controlSignalsOut.regWrite
   ID.io.MEMBarrierRdVal := MEMBarrier.aluResultOut
   ID.io.MEMBarrierRd := MEMBarrier.registerRdOut
   ID.io.isIDBarrierLoad := IDBarrier.controlSignalsOut.memRead
   ID.io.IDBarrierRd := IDBarrier.registerRdOut
   // not sure if this is necessary
   ID.io.WBwrite := IDBarrier.wbWriteOut
   ID.io.WBRdVal := IDBarrier.wbRdValOut
   ID.io.WBRd := IDBarrier.wbRdOut

   ID.io.EXWrite := IDBarrier.controlSignalsOut.regWrite
   ID.io.EXRdVal := EX.io.aluResult

   ID.io.freezeIn := EX.io.freeze
   // ---

   IDBarrier.PCIn := IFBarrier.PCOut
   IDBarrier.rs1AdrIn := ID.io.rs1Adr
   IDBarrier.rs2AdrIn := ID.io.rs2Adr
   IDBarrier.readData1In := ID.io.readData1
   IDBarrier.readData2In := ID.io.readData2
   IDBarrier.op1SelectIn := ID.io.op1Select
   IDBarrier.op2SelectIn := ID.io.op2Select
   IDBarrier.ALUopIn := ID.io.ALUop
   IDBarrier.immIn := ID.io.imm
   IDBarrier.controlSignalsIn := ID.io.controlSignals
   IDBarrier.registerRdIn := ID.io.registerRd
   IDBarrier.branchTypeIn := ID.io.branchType

   //forwarding
   IDBarrier.wbWriteIn := MEMBarrier.writeEnable
   IDBarrier.wbRdIn := MEMBarrier.registerRdOut
   IDBarrier.wbRdValIn := MEMBarrier.aluResultOut
   IDBarrier.freeze := EX.io.freeze
   EXBarrier.freeze := EX.io.freeze
   //  IDBarrier.instructionIn := IFBarrier.instructionOut // strictly testing
   // mispredict
   IDBarrier.flush := EX.io.mispredict
   
   EX.io.PCIn := IDBarrier.PCOut
   EX.io.op1 := IDBarrier.readData1Out
   EX.io.op2 := IDBarrier.readData2Out
   EX.io.op1Select := IDBarrier.op1SelectOut
   EX.io.op2Select := IDBarrier.op2SelectOut
   EX.io.aluOp := IDBarrier.ALUopOut
   EX.io.imm := IDBarrier.immOut
   EX.io.controlSignals := IDBarrier.controlSignalsOut
   EX.io.branchType := IDBarrier.branchTypeOut
   //forwarding
   EX.io.rs1 := IDBarrier.rs1AdrOut
   EX.io.rs2 := IDBarrier.rs2AdrOut
   EX.io.EXBarrierWrite := EXBarrier.controlSignalsOut.regWrite
   EX.io.EXBarrierRdVal := EXBarrier.aluResultOut
   EX.io.EXBarrierRd := EXBarrier.registerRdOut
   EX.io.EXBarrierLoad := EXBarrier.controlSignalsOut.memRead
   EX.io.MEMBarrierWrite := MEMBarrier.controlSignalsOut.regWrite
   EX.io.MEMBarrierRdVal := MEMBarrier.aluResultOut
   EX.io.MEMBarrierRd := MEMBarrier.registerRdOut
   EX.io.WBwrite := IDBarrier.wbWriteOut
   EX.io.WBRdVal := IDBarrier.wbRdValOut
   EX.io.WBRd := IDBarrier.wbRdOut
   // mispredict
   EX.io.nextInstrAdr := IFBarrier.PCOut // PC in ID

   EXBarrier.PCIn := EX.io.branchAluResult
   EXBarrier.dataIn := EX.io.storeData
   EXBarrier.aluResultIn := EX.io.aluResult
   EXBarrier.controlSignalsIn := IDBarrier.controlSignalsOut
   EXBarrier.registerRdIn := IDBarrier.registerRdOut
   EXBarrier.jumpIn := EX.io.branch

   MEM.io.dataAddress := EXBarrier.aluResultOut
   MEM.io.dataIn := EXBarrier.dataOut
   MEM.io.controlSignals := EXBarrier.controlSignalsOut
  //  MEM.io.isDelayedStore := EX.io.prevInstrFreeze

   MEMBarrier.controlSignalsIn := EXBarrier.controlSignalsOut
   MEMBarrier.aluResultIn := EXBarrier.aluResultOut
   MEMBarrier.registerRdIn := EXBarrier.registerRdOut
   MEMBarrier.memValue := MEM.io.dataOut
}
