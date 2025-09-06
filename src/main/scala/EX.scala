package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class Execute extends MultiIOModule {
  val io = IO(new Bundle {
      val op1 = Input(UInt(32.W))
      val op2 = Input(UInt(32.W))
      val op1Select = Input(UInt(1.W))
      val op2Select = Input(UInt(1.W))
      val imm = Input(UInt(32.W))
      val aluOp = Input(UInt(4.W))
      val controlSignals = Input(new ControlSignals) // might remove

      val aluResult = Output(UInt())
  })

  val alu = Module(new ALU).io

  alu.op1 := io.op1
  when(io.op1Select === 1.U) {
    alu.op1 := io.op1
  }

  alu.op2 := io.op2
  when(io.op2Select === 1.U) {
    alu.op2 := io.imm
  }

  alu.aluOp := io.aluOp

  // printf("%d, %d, %d\n", alu.op1, alu.op2, io.aluResult.asSInt)
  io.aluResult := alu.aluResult
}
