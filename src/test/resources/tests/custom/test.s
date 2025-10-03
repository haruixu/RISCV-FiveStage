main:
  addi x28, x28, 10
  addi x29, x29, 11
  beq x28, x29, .L2
  done

.exit:
  addi x31, x31, 5
  done

.L2: 
  j .exit
  done

