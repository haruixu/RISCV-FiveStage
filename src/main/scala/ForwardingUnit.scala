package FiveStage

import chisel3._
import chisel3.experimental.MultiIOModule

class ForwardingUnit extends MultiIOModule {
    val io = IO(new Bundle {
        val rs1 = Input(UInt(5.W))
        val rs2 = Input(UInt(5.W))
        val op1 = Input(UInt(32.W))
        val op2 = Input(UInt(32.W))

        val EXBarrierRdVal = Input(UInt(32.W))
        val EXBarrierWrite = Input(Bool())
        val EXBarrierRd = Input(UInt(5.W))
        val MEMBarrierRdVal = Input(UInt(32.W))
        val MEMBarrierWrite = Input(Bool())
        val MEMBarrierRd = Input(UInt(5.W))
        val WBRdVal = Input(UInt(32.W)) // IDBarrier values that are to be written back
        val WBWrite = Input(Bool())
        val WBRd = Input(UInt(5.W))
        val isEXBarrierLoad = Input(Bool())
        val isIDBarrierLoad = Input(Bool())
        val IDBarrierRd = Input(UInt(5.W)) // pipeline register value from ID

        val forwardValA = Output(UInt(32.W))
        val forwardValB = Output(UInt(32.W))
        val freeze = Output(Bool())
    })

    val prevInstrFreezeReg = RegInit(Bool(), false.B)
    val forwardAReg = RegNext(io.forwardValA)
    val forwardBReg = RegNext(io.forwardValB)

    io.forwardValA := io.op1
    io.forwardValB := io.op2
    io.freeze := false.B

    prevInstrFreezeReg := io.freeze
    
    when (prevInstrFreezeReg) {
        io.forwardValA := forwardAReg
        io.forwardValB := forwardBReg
    }

    when (io.WBWrite && io.WBRd =/= 0.U && io.WBRd === io.rs1) {
        io.forwardValA := io.WBRdVal
    } 
    when (io.WBWrite && io.WBRd =/= 0.U && io.WBRd === io.rs2) {
        io.forwardValB := io.WBRdVal
    } 
    when (io.MEMBarrierWrite && io.MEMBarrierRd =/= 0.U && io.MEMBarrierRd === io.rs1) {
            io.forwardValA := io.MEMBarrierRdVal
    } 
    when (io.MEMBarrierWrite && io.MEMBarrierRd =/= 0.U && io.MEMBarrierRd === io.rs2) {
            io.forwardValB := io.MEMBarrierRdVal
    } 
    when (io.EXBarrierWrite && io.EXBarrierRd =/= 0.U && io.EXBarrierRd === io.rs1) {
        when (io.isEXBarrierLoad) {
            io.freeze := true.B
        } 
            io.forwardValA := io.EXBarrierRdVal
    }
    when (io.EXBarrierWrite && io.EXBarrierRd =/= 0.U && io.EXBarrierRd === io.rs2) {
        when (io.isEXBarrierLoad) {
            io.freeze := true.B
        } 
            io.forwardValB := io.EXBarrierRdVal
    }

    when(io.isIDBarrierLoad && io.IDBarrierRd =/= 0.U && (io.IDBarrierRd === io.rs1 || io.IDBarrierRd === io.rs2)) {
        io.freeze := true.B
    }
}
