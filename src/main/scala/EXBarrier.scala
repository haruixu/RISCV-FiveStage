package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class EXBarrier extends MultiIOModule {
    val io = IO(new Bundle {
      val dataIn = Input(UInt(32.W))
    //   val dataAddressIn = Input(UInt(12.W))
      val controlSignalsIn = Input(new ControlSignals)
      val registerRdIn = Input(UInt(5.W))

      val dataOut = Output(UInt(32.W))
    //   val dataAddressOut = Output(UInt(12.W))
      val controlSignalsOut = Output(new ControlSignals)
      val registerRdOut = Output(UInt(5.W))
    })

    val dataInReg = RegInit(0.U(32.W))
    val controlSignalsReg = RegInit(0.U.asTypeOf(new ControlSignals))
    val registerRdInReg = RegInit(0.U(5.W))

    dataInReg := io.dataIn
    controlSignalsReg := io.controlSignalsIn
    registerRdInReg := io.registerRdIn

    io.dataOut := dataInReg
    io.controlSignalsOut := controlSignalsReg
    io.registerRdOut := registerRdInReg
}