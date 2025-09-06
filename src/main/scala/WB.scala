package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

// might not need...
class WriteBack extends MultiIOModule { 
    val io = IO(new Bundle {
        val aluResult = Input(UInt(32.W))
        val controlSignals = Input(new ControlSignals)

        val writeBackData = Output(UInt(32.W))
    })

    io.writeBackData := io.aluResult
}