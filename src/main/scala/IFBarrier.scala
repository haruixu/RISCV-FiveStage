package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class IFBarrier extends MultiIOModule {
    val io =  IO(new Bundle {
        val instructionIn = Input(new Instruction)
        val PCIn = Input(UInt())

        // load-instr forwarding
        val freeze = Input(Bool())
        // mispredict
        val flush = Input(Bool())

        val instructionOut = Output(new Instruction)
        val PCOut = Output(UInt())
    })

    val PCRegister = RegInit(0.U(32.W))

    val instructionReg = RegInit(0.U.asTypeOf(new Instruction))
    val prevInstruction = RegNext(io.instructionIn)
    val prevIssuedFreeze = RegInit(false.B)

    PCRegister := Mux(io.freeze, PCRegister, io.PCIn)

    /* 
    Since instructions are not usually stored in the barrier, we save the previous instruction in a "stall" regster
    the reg value is used the cycle after the freeze
    we dont use it during the freeze, because this would basically "skip" the instruction we want to save in ID
    in other words, we would use the ex instruction, and then suddenly jump to the if instruction, hence erasing the id instr.
     */
    instructionReg := io.instructionIn

    prevIssuedFreeze := false.B
    when (io.freeze) {
        prevIssuedFreeze := true.B
    }


    io.PCOut := PCRegister
    io.instructionOut := Mux(prevIssuedFreeze, instructionReg, io.instructionIn)

    /* Need to delay by one cycle, since the instruction fetched is delayed by one cycle, meaning that instrOut is for the prev instruction. Recall this is why we delay the PC in this barrier*/
    val prevInstrFlush = RegNext(io.flush)
    when(prevInstrFlush) {
        io.instructionOut := Instruction.NOP
    }
}


