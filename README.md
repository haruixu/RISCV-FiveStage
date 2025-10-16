Add faster branch handling

Needed to consider several things
- stalling once: lw x1, x, beq x1 => here we only freeze one cycle, as for regular load hazard
- stalling twice: lw x1, beq x1 => here we need to freeze two cycles, since we need to wait for the value to be retrieved from mem (1. ex, 2.mem 3. ready)
- forwarding from ex: addi x1, beq x1 => here, we need to forward from ex since the value wont be reay in time in exbarrier
