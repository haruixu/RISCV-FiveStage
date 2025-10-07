
package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class IDBarrier extends MultiIOModule {
    val io =  IO(new Bundle {
      // val instructionIn = Input(new Instruction)
      val PCIn = Input(UInt(32.W))
      val rs1AdrIn = Input(UInt(5.W))
      val rs2AdrIn = Input(UInt(5.W))
      val readData1In    = Input(UInt(32.W))
      val readData2In = Input(UInt(32.W))
      val op1SelectIn = Input(UInt(1.W))
      val op2SelectIn = Input(UInt(1.W))
      val ALUopIn = Input(UInt(4.W))
      val immIn = Input(UInt(32.W))
      val controlSignalsIn = Input(new ControlSignals)
      val registerRdIn = Input(UInt(5.W))
      val branchTypeIn = Input(UInt(3.W))
      // forwarding value in case of 2 cycle delay dependency which updates reg file 1 cycle too late because writing takes 1 cycle
      val wbWriteIn = Input(Bool())
      val wbRdValIn = Input(UInt(32.W))
      val wbRdIn = Input(UInt(5.W))
      val freeze = Input(Bool())
      // mispredict
      val flush = Input(Bool())

      // val instructionOut = Output(new Instruction)
      val PCOut = Output(UInt(32.W))
      val rs1AdrOut= Output(UInt(5.W))
      val rs2AdrOut = Output(UInt(5.W))
      val readData1Out    = Output(UInt(32.W))
      val readData2Out = Output(UInt(32.W))
      val op1SelectOut = Output(UInt(1.W))
      val op2SelectOut = Output(UInt(1.W))
      val ALUopOut = Output(UInt(4.W))
      val immOut = Output(UInt(32.W))
      val controlSignalsOut = Output(new ControlSignals)
      val registerRdOut = Output(UInt(5.W))
      val branchTypeOut = Output(UInt(3.W))
      val wbWriteOut = Output(Bool())
      val wbRdValOut = Output(UInt(32.W))
      val wbRdOut = Output(UInt(5.W))
    })

    val PCReg = RegInit(UInt(32.W), 0.U)
    val rs1AdrReg = RegInit(UInt(5.W), 0.U)
    val rs2AdrReg = RegInit(UInt(5.W), 0.U)
    val readData1Reg = RegInit(UInt(32.W), 0.U)
    val readData2Reg = RegInit(UInt(32.W), 0.U)
    val op1SelectReg = RegInit(UInt(1.W), 0.U)
    val op2SelectReg = RegInit(UInt(1.W), 0.U)
    val ALUopReg = RegInit(UInt(4.W), 0.U)
    val immReg = RegInit(UInt(32.W), 0.U)
    val controlSignalsReg = RegInit(0.U.asTypeOf(new ControlSignals))
    val registerRdReg = RegInit(UInt(32.W), 0.U)
    val branchTypeReg = RegInit(UInt(3.W), 0.U)
    val wbWriteReg = RegInit(Bool(), false.B)
    val wbRdValReg = RegInit(UInt(32.W), 0.U)
    val wbRdReg = RegInit(UInt(5.W), 0.U)

    PCReg := Mux(io.freeze, PCReg, io.PCIn)
    rs1AdrReg := Mux(io.freeze, rs1AdrReg, io.rs1AdrIn)
    rs2AdrReg := Mux(io.freeze, rs2AdrReg, io.rs2AdrIn)
    readData1Reg := Mux(io.freeze, readData1Reg, io.readData1In)
    readData2Reg := Mux(io.freeze, readData2Reg, io.readData2In)
    op1SelectReg := Mux(io.freeze, op1SelectReg, io.op1SelectIn)
    op2SelectReg := Mux(io.freeze, op2SelectReg, io.op2SelectIn)
    ALUopReg := Mux(io.freeze, ALUopReg, io.ALUopIn)
    immReg := Mux(io.freeze, immReg, io.immIn)
    controlSignalsReg := Mux(io.freeze, controlSignalsReg, io.controlSignalsIn)
    registerRdReg := Mux(io.freeze, registerRdReg, io.registerRdIn)
    branchTypeReg := Mux(io.freeze, branchTypeReg, io.branchTypeIn)

    wbWriteReg := Mux(io.freeze, wbWriteReg, io.wbWriteIn)
    wbRdReg := Mux(io.freeze, wbRdReg, io.wbRdIn)
    wbRdValReg := Mux(io.freeze, wbRdValReg, io.wbRdValIn)

    io.PCOut := PCReg
    io.rs1AdrOut := rs1AdrReg
    io.rs2AdrOut := rs2AdrReg
    io.readData1Out := readData1Reg
    io.readData2Out := readData2Reg
    io.op1SelectOut := op1SelectReg
    io.op2SelectOut := op2SelectReg
    io.ALUopOut:= ALUopReg
    io.immOut := immReg
    io.controlSignalsOut := controlSignalsReg
    io.registerRdOut := registerRdReg
    io.branchTypeOut := branchTypeReg

    io.wbWriteOut := wbWriteReg
    io.wbRdOut := wbRdReg
    io.wbRdValOut := wbRdValReg


    val test = RegInit(Bool(), false.B) // simulates the instr. from if barrier 
    test := io.flush
    // val test = RegNext(io.flush) // simulates the instr. from if barrier 
    // cuz not insertion is not working. this works for branch, but not for mispredict
    // nvm, i think since i used x1 and x2 it passed, but not with x28 and x29
    when(io.flush || test) {
      controlSignalsReg := ControlSignals.nop
    }
}