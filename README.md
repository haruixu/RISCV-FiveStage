# 5-stage CPU
This project is a classic 5-stage pipeline in Chisel for a 32-bit RISC-V processor using the RV32I ISA. A classic pipeline features the fetch, decode, execute, memory and writeback stages. I have added support for data and control hazards as well as added additional branch support for faster branch handling.

# Added faster branch handling

For my extension I essentially had to do three main things: 

1. Load followed by dependent beq/bne one cycle later. Here we need to stall for two cycles before the value from MEM becomes ready
2. Load followed by dependent beq/bne two cycles later. Here we stall for one cycle before the value from MEM becomes ready
3. Forwarding from EX. Say we have the following instruction sequence: 
```
addi x1, x1, 1
beq x1, x1, .function
```
Normally, the value generated in x1 would be forwarded to the beq instruction from the EXMEM-barrier pipeline register, however, since the evaulation is done one cycle earlier, we can't delay it and need to forward it directly from EX as soon as the result is ready. I therefore needed to extend my forwarding implementation to solve this issue.

Running the tests doesn't seem to give a performance boost. I suspect the benefit from fast branch evaluation is getting counterweighed by the fact that we need to stall more for load-use hazards. I therefore added a test under you can run without load-use hazards to insepct the performance gain. For me, the regular 5-stage pipeline uses 7 cycles while the extension uses 6 cycles (I counted the cycles in gtkwave).
