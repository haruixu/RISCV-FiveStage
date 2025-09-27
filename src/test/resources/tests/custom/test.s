main:
  addi x28, x28, 1
  addi x29, x29, 2 
  beq x28, x29, .L2
  done

.exit:
  addi x31, x31, 5
  done

.L2: 
  addi x4, x4, 1
  addi x5, x5, 1
  j .exit
  done

