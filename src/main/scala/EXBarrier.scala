package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class EXBarrier extends MultiIOModule {
    val io = IO(new Bundle {
      val PCIn = Input(UInt(32.W))
      val dataIn = Input(UInt(32.W)) // operand 2
      val aluResultIn = Input(UInt(32.W)) // aluResult
      val controlSignalsIn = Input(new ControlSignals)
      val registerRdIn = Input(UInt(5.W))
      val jumpIn = Input(Bool())

      val freeze = Input(Bool())

      val PCOut = Output(UInt(32.W))
      val dataOut = Output(UInt(32.W))
      val aluResultOut = Output(UInt(32.W))
      val controlSignalsOut = Output(new ControlSignals)
      val registerRdOut = Output(UInt(5.W))
      val jumpOut = Output(Bool())
    })

    val PCReg = RegInit(UInt(32.W), 0.U)
    val dataInReg = RegInit(0.U(32.W))
    val aluResultReg = RegInit(0.U(32.W))
    val controlSignalsReg = RegInit(0.U.asTypeOf(new ControlSignals))
    val registerRdInReg = RegInit(0.U(5.W))
    val jumpReg = RegInit(Bool(), false.B)


    PCReg := io.PCIn
    dataInReg := io.dataIn
    aluResultReg := io.aluResultIn
    controlSignalsReg := io.controlSignalsIn
    registerRdInReg := io.registerRdIn
    jumpReg := io.jumpIn
    
    /* 
    Upon freeze, the instruction in EX must be flushed. Thus, in the next cycle, when it is in MEM (EXBarrier), we wipe the control signals
     */
    when(io.freeze) { 
      controlSignalsReg := ControlSignals.nop
    }

    io.PCOut := PCReg
    io.dataOut := dataInReg
    io.aluResultOut := aluResultReg
    io.controlSignalsOut := controlSignalsReg
    io.registerRdOut := registerRdInReg
    io.jumpOut := jumpReg
}