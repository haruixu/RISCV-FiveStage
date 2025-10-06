package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class Execute extends MultiIOModule {
  val io = IO(new Bundle {
      val PCIn = Input(UInt(32.W))
      val op1 = Input(UInt(32.W)) 
      val op2 = Input(UInt(32.W))
      val op1Select = Input(UInt(1.W))
      val op2Select = Input(UInt(1.W))
      val imm = Input(UInt(32.W))
      val aluOp = Input(UInt(4.W))
      val controlSignals = Input(new ControlSignals)
      val branchType = Input(UInt(3.W))

      //forwarding
      val rs1 = Input(UInt(5.W))
      val rs2 = Input(UInt(5.W))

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

      // branch mispredict
      val nextInstrAdr = Input(UInt(32.W)) // address of instruction currently in ID
      
      // outputs
      val mispredict = Output(Bool())

      val aluResult = Output(UInt())
      val branch = Output(Bool())
      val branchAluResult = Output(UInt())
      val freeze = Output(Bool())
      // val prevInstrFreeze = Output(Bool()) // Can delete: to prevent a sw bubble from storing to mem, but nop insertion fixes this
      val storeData = Output(UInt(32.W)) // store data (rs2) for store instr.
  })

  val branchUnit = Module(new BranchUnit).io
  val alu = Module(new ALU).io
  val fu = Module(new ForwardingUnit).io

  // --- BU
  branchUnit.op1 := fu.forwardValA
  branchUnit.op2 := fu.forwardValB
  branchUnit.branchType := io.branchType

  io.branch := (branchUnit.branch && io.controlSignals.branch) || io.controlSignals.jump
  when (io.branch && !fu.freeze) {
    // TODO: compare alu result with id-barrier pc
    // if different, flush if-barrier and id-barrier ??? (nop)
    // AND update program counter to new address, though this might already be done
    io.mispredict := true.B
  } .otherwise {
    io.mispredict := false.B
  }

  // --- FU
  fu.rs1 := io.rs1
  fu.rs2 := io.rs2
  fu.op1 := io.op1
  fu.op2 := io.op2
  fu.EXBarrierWrite := io.EXBarrierWrite
  fu.EXBarrierRdVal := io.EXBarrierRdVal
  fu.EXBarrierRd:= io.EXBarrierRd
  fu.isPrevInstrLoad := io.EXBarrierLoad
  fu.MEMBarrierWrite := io.MEMBarrierWrite
  fu.MEMBarrierRdVal := io.MEMBarrierRdVal
  fu.MEMBarrierRd:= io.MEMBarrierRd
  fu.IDBarrierWrite := io.WBwrite
  fu.IDBarrierRd := io.WBRd
  fu.IDBarrierRdVal := io.WBRdVal

  io.freeze := fu.freeze
  // io.prevInstrFreeze := fu.prevInstrFreeze

  // --- ALU
  alu.op1 := fu.forwardValA 
  when (io.op1Select === Op1Select.PC || io.controlSignals.branch) {
    alu.op1 := io.PCIn
  }

  alu.op2 := fu.forwardValB
  when(io.op2Select === Op2Select.imm || io.controlSignals.branch) {
    alu.op2 := io.imm // map to imm for I-type instr
  }

  alu.aluOp := io.aluOp

  io.storeData := fu.forwardValB

  io.branchAluResult := alu.aluResult

  io.aluResult := alu.aluResult

  /* Output return address up pipeline */
  // TODO: might need to forward this value
  when (io.controlSignals.jump) {
    io.aluResult := io.PCIn + 4.U 
  }
}

// TODO: try to debug padded vs nopadded and see the seuqnce for each test