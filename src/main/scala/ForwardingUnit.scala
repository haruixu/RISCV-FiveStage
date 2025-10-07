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
        val IDBarrierRdVal = Input(UInt(32.W))
        val IDBarrierWrite = Input(Bool())
        val IDBarrierRd = Input(UInt(5.W))
        val isPrevInstrLoad = Input(Bool())
        // val IDval = Input(UInt(32.W)) // if the value has not been written yet in decode

        val forwardValA = Output(UInt(32.W))
        val forwardValB = Output(UInt(32.W))
        val freeze = Output(Bool())
        // val prevInstrFreeze = Output(Bool()) // delayed one cycle after freeze signal
    })

    val prevInstrFreezeReg = RegInit(Bool(), false.B)
    val forwardAReg = RegNext(io.forwardValA)
    val forwardBReg = RegNext(io.forwardValB)

    io.forwardValA := io.op1
    io.forwardValB := io.op2
    io.freeze := false.B

    prevInstrFreezeReg := io.freeze
    // io.prevInstrFreeze := prevInstrFreezeReg
    
    when (prevInstrFreezeReg) {
        io.forwardValA := forwardAReg
        io.forwardValB := forwardBReg
    }

    when (io.IDBarrierWrite && io.IDBarrierRd =/= 0.U && io.IDBarrierRd === io.rs1) {
        io.forwardValA := io.IDBarrierRdVal
    } 
    when (io.IDBarrierWrite && io.IDBarrierRd =/= 0.U && io.IDBarrierRd === io.rs2) {
        io.forwardValB := io.IDBarrierRdVal
    } 
    when (io.MEMBarrierWrite && io.MEMBarrierRd =/= 0.U && io.MEMBarrierRd === io.rs1) {
            io.forwardValA := io.MEMBarrierRdVal
    } 
    when (io.MEMBarrierWrite && io.MEMBarrierRd =/= 0.U && io.MEMBarrierRd === io.rs2) {
            io.forwardValB := io.MEMBarrierRdVal
    } 
    when (io.EXBarrierWrite && io.EXBarrierRd =/= 0.U && io.EXBarrierRd === io.rs1) {
        when (io.isPrevInstrLoad) {
            io.freeze := true.B
        } 
        // when (!prevInstrFreezeReg) { // To prevent using exbarrier value when it was just loaded from mem to membarrier. however, since exbarrier is nop-ed its fine to omit this
            io.forwardValA := io.EXBarrierRdVal
        // }
    }
    when (io.EXBarrierWrite && io.EXBarrierRd =/= 0.U && io.EXBarrierRd === io.rs2) {
        when (io.isPrevInstrLoad) {
            io.freeze := true.B
        } 
        // when (!prevInstrFreezeReg) {
            io.forwardValB := io.EXBarrierRdVal
        // }
    }
}