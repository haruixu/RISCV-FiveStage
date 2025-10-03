package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class MEMBarrier extends MultiIOModule {
    val io = IO(new Bundle {
        val aluResultIn = Input(UInt(32.W))
        val controlSignalsIn = Input(new ControlSignals)
        val registerRdIn = Input(UInt(5.W))
        val memValue = Input(UInt(32.W)) // read/write address

        val writeEnable = Output(Bool())
        val controlSignalsOut = Output(new ControlSignals)
        val aluResultOut = Output(UInt(32.W)) // todo: rename
        val registerRdOut = Output(UInt(5.W))
    })

    val aluResultReg = RegInit(UInt(32.W), 0.U)
    val controlSignalsReg = RegInit(0.U.asTypeOf(new ControlSignals))
    val registerRdReg = RegInit(UInt(5.W), 0.U)

    aluResultReg := io.aluResultIn
    controlSignalsReg := io.controlSignalsIn
    registerRdReg := io.registerRdIn

    io.writeEnable := controlSignalsReg.regWrite
    io.registerRdOut := registerRdReg
    io.controlSignalsOut := controlSignalsReg
    when (controlSignalsReg.memRead || controlSignalsReg.memWrite) {
        io.aluResultOut := io.memValue // forward the mem address to make up for the delay?
    } .otherwise {
        io.aluResultOut := aluResultReg
    }

    // printf("mem: %b, alu: %d, memVal: %d, res: %d\n", io.controlSignals.memRead, io.aluResultIn, io.memValue, io.aluResultOut)
    // printf("%b\n", io.controlSignals.regWrite)
}