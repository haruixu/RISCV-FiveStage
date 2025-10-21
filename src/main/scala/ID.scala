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
       val PCIn = Input(UInt(32.W))

       val writeEnable = Input(Bool())
       val writeBackData = Input(UInt(32.W))
       val writeAddress = Input(UInt(5.W))

       // from EX
       val EXBarrierWrite = Input(Bool())
       val EXBarrierRdVal = Input(UInt(32.W))
       val EXBarrierRd = Input(UInt(5.W))
       val EXBarrierLoad = Input(Bool())

       // from MEM
       val MEMBarrierWrite = Input(Bool())
       val MEMBarrierRdVal = Input(UInt(32.W))
       val MEMBarrierRd = Input(UInt(5.W))
       //from ID(WB) that has yet to written to register file
       val WBwrite = Input(Bool())
       val WBRdVal = Input(UInt(32.W))
       val WBRd = Input(UInt(5.W))

       // from IDBarrier (prev instr. in EX stage)
       val isIDBarrierLoad = Input(Bool())
       val IDBarrierRd = Input(UInt(5.W))

       /* 
        * forward values from EX. For situations like:
	* lw	a5,0(a5)
        * andi	a4,a5,1 
	* bnez	a4,.L14
        * For fast branch handling, a4 won't be ready in time in the EXBarrier, so we must foward directly from EX
        */
       val EXWrite = Input(Bool())
       val EXRdVal = Input(UInt(32.W))

       val rs1Adr = Output(UInt(5.W))
       val rs2Adr = Output(UInt(5.W))
       val readData1    = Output(UInt(32.W))
       val readData2    = Output(UInt(32.W))
       val ALUop = Output(UInt(4.W))
       val op1Select = Output(UInt(1.W)) // selects the type of op1 (reg, pc)
       val op2Select = Output(UInt(1.W)) // selects the type of op1 (reg, imm)
       val imm = Output(UInt(32.W))
       val controlSignals = Output(new ControlSignals)
       val registerRd = Output(UInt(5.W))
       val branchType = Output(UInt(3.W))
       val branchPC = Output(UInt(32.W)) // branch address
       val branch = Output(Bool())
       val mispredict = Output(Bool())
       val freeze = Output(Bool())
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

  io.rs1Adr := registers.io.readAddress1
  io.rs2Adr := registers.io.readAddress2
  io.readData1 := registers.io.readData1
  io.readData2 := registers.io.readData2
  io.ALUop := decoder.ALUop
  io.registerRd := io.instructionIn.registerRd
  // printf("op1: %d - op2: %d, aluOp: %d\n", io.readData1, io.readData2, io.ALUop)

  io.op1Select := decoder.op1Select
  io.op2Select := decoder.op2Select
  // printf("op1select: %d - op2select: %d \n", io.op1Select, io.op2Select)
  // printf("rd1: %d - rd2: %d, imm: %d\n", registers.io.readAddress1, registers.io.readAddress2, io.imm)

  // Multiplex immeidate type + sign extend (copy signed bit over to keep sign, cuz we operate with ints)
  io.imm := MuxLookup(decoder.immType, 0.S(32.W), Array(
    ImmFormat.ITYPE -> io.instructionIn.immediateIType,
    ImmFormat.STYPE -> io.instructionIn.immediateSType,
    ImmFormat.BTYPE -> io.instructionIn.immediateBType,
    ImmFormat.UTYPE -> io.instructionIn.immediateUType,
    ImmFormat.JTYPE -> io.instructionIn.immediateJType,
    ImmFormat.SHAMT -> io.instructionIn.immediateZType,
    ImmFormat.DC    -> 0.S
  )).asUInt()

  io.branchType := decoder.branchType

  io.controlSignals := decoder.controlSignals

  /* BEQ and BNE instruction evaluations inside ID stage to reduce branch penalty from 2 to 1 cycles */
  val alu = Module(new ALU).io
  val fu = Module(new ForwardingUnit).io

  alu.op1 := io.PCIn
  alu.op2 := io.imm
  alu.aluOp := ALUOps.ADD

  io.branchPC := alu.aluResult
  io.branch := false.B
  io.mispredict := false.B

  fu.rs1 := 0.U
  fu.rs2 := 0.U
  // Only really care about forwarding if id has a branch instruction
  when (io.controlSignals.branch) {
    fu.rs1 := io.rs1Adr
    fu.rs2 := io.rs2Adr
  }
  fu.op1 := io.readData1
  fu.op2 := io.readData2
  fu.EXBarrierWrite := io.EXBarrierWrite
  fu.EXBarrierRdVal := io.EXBarrierRdVal
  fu.EXBarrierRd:= io.EXBarrierRd
  fu.isEXBarrierLoad := io.EXBarrierLoad
  fu.MEMBarrierWrite := io.MEMBarrierWrite
  fu.MEMBarrierRdVal := io.MEMBarrierRdVal
  fu.MEMBarrierRd:= io.MEMBarrierRd
  fu.IDBarrierWrite := io.WBwrite
  fu.IDBarrierRd := io.WBRd
  fu.IDBarrierRdVal := io.WBRdVal
  fu.isIDBarrierLoad := io.isIDBarrierLoad
  fu.EX := io.IDBarrierRd

  val op1 = Wire(UInt(32.W))
  val op2 = Wire(UInt(32.W))

  op1 := fu.forwardValA
  op2 := fu.forwardValB

  /* Lazy implementation of forwarding from EX. Could have been inside the forwarding Uint */
  when(io.rs1Adr === io.IDBarrierRd && io.IDBarrierRd =/= 0.U && io.EXWrite) {
    op1 := io.EXRdVal
  }
  when(io.rs2Adr === io.IDBarrierRd && io.IDBarrierRd =/= 0.U && io.EXWrite) {
    op2 := io.EXRdVal
  }

  val isEqual = Wire(Bool())
  val isBeq = Wire(Bool())
  val isBne = Wire(Bool())
  isEqual := op1 === op2
  isBeq := io.branchType === branchType.beq 
  isBne := io.branchType === branchType.neq

  io.branch := io.controlSignals.branch && ((isBeq && isEqual) || (isBne && !isEqual))
  when (io.branch && !fu.freeze) {
    io.mispredict := true.B
  }

  io.freeze := fu.freeze && (isBne || isBeq) /* Only freeze if the instruction is a eq/neq branch, otherwise we won't do any calcs*/
}
