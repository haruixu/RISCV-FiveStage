
package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class IDBarrier extends MultiIOModule {
    val io =  IO(new Bundle {
      // val instructionIn = Input(new Instruction)
      val PCIn = Input(UInt(32.W))
      val readData1In    = Input(UInt(32.W))
      val readData2In = Input(UInt(32.W))
      val op1SelectIn = Input(UInt(1.W))
      val op2SelectIn = Input(UInt(1.W))
      val ALUopIn = Input(UInt(4.W))
      val immIn = Input(UInt(32.W))
      val controlSignalsIn = Input(new ControlSignals)
      val registerRdIn = Input(UInt(5.W))
      val branchTypeIn = Input(UInt(3.W))

      // val instructionOut = Output(new Instruction)
      val PCOut = Output(UInt(32.W))
      val readData1Out    = Output(UInt(32.W))
      val readData2Out = Output(UInt(32.W))
      val op1SelectOut = Output(UInt(1.W))
      val op2SelectOut = Output(UInt(1.W))
      val ALUopOut = Output(UInt(4.W))
      val immOut = Output(UInt(32.W))
      val controlSignalsOut = Output(new ControlSignals)
      val registerRdOut = Output(UInt(5.W))
      val branchTypeOut = Output(UInt(3.W))
    })

    val PCReg = RegInit(UInt(32.W), 0.U)
    val readData1Reg = RegInit(UInt(32.W), 0.U)
    val readData2Reg = RegInit(UInt(32.W), 0.U)
    val op1SelectReg = RegInit(UInt(1.W), 0.U)
    val op2SelectReg = RegInit(UInt(1.W), 0.U)
    val ALUopReg = RegInit(UInt(4.W), 0.U)
    val immReg = RegInit(UInt(32.W), 0.U)
    val controlSignalsReg = RegInit(0.U.asTypeOf(new ControlSignals))
    val registerRdReg = RegInit(UInt(32.W), 0.U)
    val branchTypeReg = RegInit(UInt(3.W), 0.U)

    PCReg := io.PCIn
    readData1Reg := io.readData1In
    readData2Reg := io.readData2In
    op1SelectReg := io.op1SelectIn
    op2SelectReg := io.op2SelectIn
    ALUopReg := io.ALUopIn
    immReg := io.immIn
    controlSignalsReg := io.controlSignalsIn
    registerRdReg := io.registerRdIn
    branchTypeReg := io.branchTypeIn

    io.PCOut := PCReg
    io.readData1Out := readData1Reg
    io.readData2Out := readData2Reg
    io.op1SelectOut := op1SelectReg
    io.op2SelectOut := op2SelectReg
    io.ALUopOut:= ALUopReg
    io.immOut := immReg
    io.controlSignalsOut := controlSignalsReg
    io.registerRdOut := registerRdReg
    io.branchTypeOut := branchTypeReg
}