package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule
import chisel3.util.MuxLookup
import FiveStage.ALUOps._

class ALU extends MultiIOModule {
  val io = IO(new Bundle {
      val op1 = Input(UInt(32.W))
      val op2 = Input(UInt(32.W))
      val aluOp = Input(UInt(4.W))
      val aluResult = Output(UInt())
  })

  val ALUopMap = Array(
    ADD    -> (io.op1 + io.op2),
    SUB    -> (io.op1 - io.op2),
    AND    -> (io.op1 & io.op2),
    OR    -> (io.op1 | io.op2),
    XOR    -> (io.op1 ^ io.op2),
    SLT  -> (io.op1.asSInt < io.op2.asSInt).asUInt, 
    SLTU -> (io.op1 < io.op2).asUInt,
    SLL  -> (io.op1 << io.op2(4,0)),
    SRL  -> (io.op1 >> io.op2(4,0)),
    SRA  -> (io.op1.asSInt >> io.op2(4,0)).asUInt,
    COPY_A -> io.op1,
    COPY_B -> io.op2, 
    )

  // MuxLookup API: https://github.com/freechipsproject/chisel3/wiki/Muxes-and-Input-Selection#muxlookup
  io.aluResult := MuxLookup(io.aluOp, 0.U(32.W), ALUopMap) // selects aluOp from ALUopMap, default value being 0. Result is 32 bits wide
}
