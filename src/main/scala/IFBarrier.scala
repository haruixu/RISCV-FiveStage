package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class IFBarrier extends MultiIOModule {
    val io =  IO(new Bundle {
        val instructionIn = Input(new Instruction)
        val PCIn = Input(UInt())

        val instructionOut = Output(new Instruction)
        val PCOut = Output(UInt())
    })

    io.instructionOut := io.instructionIn
    // printf("in: %d, out: %d\n", io.PCIn, io.PCOut)

    val PCRegister = RegInit(0.U(32.W))
    PCRegister := io.PCIn
    io.PCOut := PCRegister
}


