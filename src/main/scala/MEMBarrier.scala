package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class MEMBarrier extends MultiIOModule {
    val io = IO(new Bundle {
        val aluResultIn = Input(UInt(32.W))
        val controlSignals = Input(new ControlSignals)
        val registerRdIn = Input(UInt(5.W))
        val memValue = Input(UInt(32.W))

        val writeEnable = Output(Bool())
        val aluResultOut = Output(UInt(32.W)) // todo: rename
        val registerRdOut = Output(UInt(5.W))
    })

    io.writeEnable := io.controlSignals.regWrite
    io.registerRdOut := io.registerRdIn
    when (io.controlSignals.memRead || io.controlSignals.memWrite) {
        io.aluResultOut := io.memValue 
    } otherwise {
        io.aluResultOut := io.aluResultIn
    }

    // printf("mem: %b, alu: %d, memVal: %d, res: %d\n", io.controlSignals.memRead, io.aluResultIn, io.memValue, io.aluResultOut)
    // printf("%b\n", io.controlSignals.regWrite)
}