
main:
  addi x28, x28, 10
  addi x29, x29, 1
  j .L2

.exit:
  addi x31, x31, 5
  addi x31, x31, 5
  done

.L2: 
  addi x29, x29, 1
  mv ra, ra
  beq x28, x29, .exit
  done