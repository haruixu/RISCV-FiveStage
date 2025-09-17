package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class EXBarrier extends MultiIOModule {
    val io = IO(new Bundle {
      val PCIn = Input(UInt(32.W))
      val dataIn = Input(UInt(32.W)) // operand 2
      val dataAddressIn = Input(UInt(32.W)) // aluResult
      val controlSignalsIn = Input(new ControlSignals)
      val registerRdIn = Input(UInt(5.W))

      val PCOut = Output(UInt(32.W))
      val dataOut = Output(UInt(32.W))
      val dataAddressOut = Output(UInt(32.W))
      val controlSignalsOut = Output(new ControlSignals)
      val registerRdOut = Output(UInt(5.W))
    })

    val PCReg = RegInit(UInt(32.W), 0.U)
    val dataInReg = RegInit(0.U(32.W))
    val dataAddressReg = RegInit(0.U(32.W))
    val controlSignalsReg = RegInit(0.U.asTypeOf(new ControlSignals))
    val registerRdInReg = RegInit(0.U(5.W))

    PCReg := io.PCIn
    dataInReg := io.dataIn
    dataAddressReg := io.dataAddressIn
    controlSignalsReg := io.controlSignalsIn
    registerRdInReg := io.registerRdIn

    io.PCOut := PCReg
    io.dataOut := dataInReg
    io.dataAddressOut := dataAddressReg
    io.controlSignalsOut := controlSignalsReg
    io.registerRdOut := registerRdInReg
}