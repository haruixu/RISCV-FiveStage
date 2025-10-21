main: 
    addi x28, x28, 1
    addi x29, x29, 1
    beq x28, x29, .jump
    addi x28, x28, 1
    addi x29, x29, 1

.jump:
    addi x28, x28, 10
    addi x29, x29, 10
    done
