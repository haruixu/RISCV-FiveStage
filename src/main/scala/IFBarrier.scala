package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class IFBarrier extends MultiIOModule {
    val io =  IO(new Bundle {
        val instructionIn = Input(new Instruction)
        val PCIn = Input(UInt())
        val freeze = Input(Bool())

        val instructionOut = Output(new Instruction)
        val PCOut = Output(UInt())
    })

    val PCRegister = RegInit(0.U(32.W))

    val instructionReg = RegInit(0.U.asTypeOf(new Instruction))
    val prevInstruction = RegNext(io.instructionIn)
    val prevIssuedFreeze = RegInit(false.B)

    PCRegister := Mux(io.freeze, PCRegister, io.PCIn)

    prevIssuedFreeze := false.B
    when (io.freeze) {
        prevIssuedFreeze := true.B
    }
    instructionReg := io.instructionIn

    io.PCOut := PCRegister
    // io.instructionOut := io.instructionIn
    io.instructionOut := Mux(prevIssuedFreeze, instructionReg, io.instructionIn)
}


