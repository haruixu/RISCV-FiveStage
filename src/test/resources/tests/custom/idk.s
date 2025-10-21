main:
addi x31, x31, 1
blez x31, .finish
bnez x31, .finish
addi x31, x31, 16
addi x31, x31, 32

.finish:
addi x31, x31, 1
addi x31, x31, 1
addi x31, x31, 1
done
