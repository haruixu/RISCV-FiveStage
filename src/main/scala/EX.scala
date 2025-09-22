package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class Execute extends MultiIOModule {
  val io = IO(new Bundle {
      val PCIn = Input(UInt(32.W))
      val op1 = Input(UInt(32.W)) // rs1
      val op2 = Input(UInt(32.W)) // rs2
      val op1Select = Input(UInt(1.W))
      val op2Select = Input(UInt(1.W))
      val imm = Input(UInt(32.W))
      val aluOp = Input(UInt(4.W))
      val controlSignals = Input(new ControlSignals)
      val branchType = Input(UInt(3.W))

      val aluResult = Output(UInt())
      val branch = Output(Bool())
      // val branchAluResult = Output(UInt())
  })

  val branchUnit = Module(new BranchUnit).io
  val alu = Module(new ALU).io

  // secondary ALU that 
  branchUnit.op1 := io.op1
  branchUnit.op2 := io.op2
  branchUnit.branchType := io.branchType

  io.branch := (branchUnit.branch && io.controlSignals.branch) || io.controlSignals.jump
  when (io.branch) {
    // printf("%b", branchUnit.branch)
  }

  // --- ALU
  alu.op1 := io.op1
  when (io.op1Select === Op1Select.PC || io.controlSignals.branch) {
    alu.op1 := io.PCIn
  }

  alu.op2 := io.op2
  when(io.op2Select === Op2Select.imm || io.controlSignals.branch) {
    alu.op2 := io.imm // map to imm for I-type instr
  }

  alu.aluOp := io.aluOp

  // io.branchAluResult := alu.aluResult

  io.aluResult := alu.aluResult
  /* Output return address up pipeline */
  // when (io.controlSignals.jump) {
  //   io.aluResult := io.PCIn + 4.U 
  // }
}
