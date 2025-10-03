main:
  beq x28, x29, .exit
  addi x28, x28, 10
  addi x29, x29, 11
  done

.exit:
  addi x31, x31, 6
  addi x31, x31, 7
  done

.L2: 
  addi x31, x31, 8
  j .exit
  done

