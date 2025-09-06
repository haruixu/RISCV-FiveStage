package FiveStage
import chisel3._
import chisel3.util.{ BitPat, MuxLookup }
import chisel3.experimental.MultiIOModule


class InstructionDecode extends MultiIOModule {

  // Don't touch the test harness
  val testHarness = IO(
    new Bundle {
      val registerSetup = Input(new RegisterSetupSignals)
      val registerPeek  = Output(UInt(32.W))

      val testUpdates   = Output(new RegisterUpdates)
    })


  val io = IO(
    new Bundle {
      /**
        * TODO: Your code here.
        */
       val instructionIn = Input(new Instruction)
       val PCIn = Input(UInt())

       val writeEnable = Input(Bool())
       val writeBackData = Input(UInt(32.W))
       val writeAddress = Input(UInt(5.W))

       val readData1    = Output(UInt(32.W))
       val readData2    = Output(UInt(32.W))
       val ALUop = Output(UInt(4.W))
       val op1Select = Output(UInt(1.W)) // selects the type of op1 (reg, pc)
       val op2Select = Output(UInt(1.W)) // selects the type of op1 (reg, imm)
       val imm = Output(UInt(32.W))
       val controlSignals = Output(new ControlSignals)
       val registerRd = Output(UInt(5.W))
    }
  )

  val registers = Module(new Registers)
  val decoder   = Module(new Decoder).io


  /**
    * Setup. You should not change this code
    */
  registers.testHarness.setup := testHarness.registerSetup
  testHarness.registerPeek    := registers.io.readData1
  testHarness.testUpdates     := registers.testHarness.testUpdates


  /**
    * TODO: Your code here.
    */
  registers.io.readAddress1 := io.instructionIn.registerRs1
  registers.io.readAddress2 := io.instructionIn.registerRs2 // is actual value if imediate
  registers.io.writeEnable  := io.writeEnable
  registers.io.writeAddress := io.writeAddress
  registers.io.writeData    := io.writeBackData

  decoder.instruction := io.instructionIn

  io.readData1 := registers.io.readData1
  io.readData2 := registers.io.readData2
  io.ALUop := decoder.ALUop
  io.registerRd := io.instructionIn.registerRd
  // printf("op1: %d - op2: %d, aluOp: %d\n", io.op1, io.op2, io.ALUop)

  io.op1Select := decoder.op1Select
  io.op2Select := decoder.op2Select
  // printf("op1select: %d - op2select: %d \n", io.op1Select, io.op2Select)
  // printf("rd1: %d - rd2: %d, imm: %d\n", registers.io.readAddress1, registers.io.readAddress2, io.imm)

  // Multiplex immeidate type
  io.imm := MuxLookup(decoder.immType, 0.S(32.W), Array(
    ImmFormat.ITYPE -> io.instructionIn.immediateIType,
    ImmFormat.STYPE -> io.instructionIn.immediateSType,
    )).asUInt()

  io.controlSignals := decoder.controlSignals
}
