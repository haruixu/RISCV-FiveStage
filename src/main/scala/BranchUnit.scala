package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule
import chisel3.util.MuxLookup
import FiveStage.branchType._

class BranchUnit extends MultiIOModule {
  val io = IO(new Bundle {
      val op1 = Input(UInt(32.W))
      val op2 = Input(UInt(32.W))
      val branchType = Input(UInt(3.W))

      val branch = Output(Bool())
  })

  val branchOpMap = Array(
    // beq  -> (io.op1 === io.op2),
    // neq  -> (io.op1 =/= io.op2),
    gte  -> (io.op1.asSInt() >= io.op2.asSInt()),
    lt   -> (io.op1.asSInt() < io.op2.asSInt()),
    gteu -> (io.op1 >= io.op2),
    ltu  -> (io.op1 < io.op2)
    )

  // MuxLookup API: https://github.com/freechipsproject/chisel3/wiki/Muxes-and-Input-Selection#muxlookup
  io.branch := MuxLookup(io.branchType, 0.U(1.W), branchOpMap)
}
