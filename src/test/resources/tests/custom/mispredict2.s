main:
  beq x28, x29, .L2
  addi x28, x28, 10
  addi x29, x29, 11
  done

.exit:
  addi x31, x31, 5
  addi x31, x31, 5
  done

.L2: 
  j .exit
  addi x0, x0, 0
  addi x0, x0, 0
  done

