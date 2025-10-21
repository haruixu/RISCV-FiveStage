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

    /* 
    Since instructions are not usually stored in the barrier, we save the previous instruction in a "stall" regster
    the reg value is used the cycle after the freeze
    we dont use it during the freeze, because this would basically "skip" the instruction we want to save in ID
    in other words, we would use the ex instruction, and then suddenly jump to the if instruction, hence erasing the id instr.
     */
    val prevInstruction = RegNext(io.instructionIn)
    val prevPrevInstruction = RegNext(prevInstruction)

    PCRegister := Mux(io.freeze, PCRegister, io.PCIn)

    val freezeCounter = RegInit(0.U(2.W))

    freezeCounter := 0.U
    when (io.freeze) {
        freezeCounter := freezeCounter + 1.U
    }

    /* 
    For the extension, since we risk stalling two cycles for load-use hazards, we need to keep track on the stall count.
    This also means having to store the two prior instructions, as opposed to the prev for the pre-extension cpu.
    */
    io.PCOut := PCRegister
    when(freezeCounter === 1.U)  {
        io.instructionOut := prevInstruction
    }.elsewhen(freezeCounter === 2.U) {
        io.instructionOut := prevPrevInstruction
    }.otherwise {
        io.instructionOut := io.instructionIn
    }

    /* Need to delay by one cycle, since the instruction fetched is delayed by one cycle, meaning that instrOut is for the prev instruction. Recall this is why we delay the PC in this barrier*/
    val prevInstrFlush = RegNext(io.flush)
    when(prevInstrFlush) {
        io.instructionOut := Instruction.NOP
    }
}


