main:
    lw x1, 0(x1)
    sw x1, 4(x0)
    addi x1, x1, 1
    addi x1, x1, 2
    done

#memset 0x0, 4