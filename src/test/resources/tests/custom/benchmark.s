main: 
    addi x1, x1, 1
    addi x2, x2, 1
    beq x1, x2, .jump
    addi x1, x1, 1
    addi x2, x2, 1

.jump:
    addi x1, x1, 10
    addi x2, x2, 10
    done
