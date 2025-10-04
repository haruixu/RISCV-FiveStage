main: 
    addi x29, x29, 4
    lw x28, 0(x0)
    beq x28, x29, .exit
    addi x30, x30, 1
    addi x30, x30, 2
    done

.exit: 
    addi x30, x30, 5
    addi x30, x30, 10
    done

#memset 0x0, 4