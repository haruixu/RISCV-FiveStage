main:
  beq zero, zero, target
  addi x28, x28, 1
  addi x28, x28, 2
  j main
  done
target:
  addi x29, x29, 3
  addi x29, x29, 4
  done