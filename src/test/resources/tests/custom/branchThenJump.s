main: 
    bnez x28, .exit
    li x28, 100
    j .L1
.L1: 
    addi x28, x28, 1
    addi x28, x28, 5
.exit: 
    addi x28, x28, 10
    addi x28, x28, 20
    done