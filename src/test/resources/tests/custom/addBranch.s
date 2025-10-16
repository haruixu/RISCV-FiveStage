main: 
  addi x1, x0, 5
  beq  x1, x0, fail
  addi x2, x0, 1
  addi x2, x0, 1
  addi x2, x0, 1
  j finish
fail:
  addi x2, x0, 0
finish:
  addi x0, x0, 1
  addi x0, x0, 1
  addi x0, x0, 1
  done


