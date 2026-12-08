package io.neow3j.compiler;

import io.neow3j.script.OpCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class NeoInstructionTest {

    @Test
    public void testOpcodeWithoutOperand() {
        NeoInstruction insn = new NeoInstruction(OpCode.ASSERT, new byte[]{});
        assertThat(insn.toByteArray(), is(new byte[]{(byte) OpCode.ASSERT.getCode()}));
    }

    @Test
    public void testOpcodeWithoutOperand_operandGiven() {
        CompilerException thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(OpCode.ASSERT, new byte[]{0x01}));
        assertThat(thrown.getMessage(), stringContainsInOrder(
                asList("01", OpCode.ASSERT.name(), "doesn't take any operands")));
    }

    @Test
    public void testOpcodeWithoutOperand_operandPrefixGiven() {
        CompilerException thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(OpCode.ASSERT, new byte[]{0x01}, new byte[]{}));
        assertThat(thrown.getMessage(), stringContainsInOrder(
                asList("01", OpCode.ASSERT.name(), "doesn't take an operand prefix")));
    }

    @ParameterizedTest
    @CsvSource({"PUSHINT8, 1", "PUSHINT16, 2", "PUSHINT32, 4", "PUSHINT64, 8", "PUSHINT128, 16",
            "PUSHINT256, 32", "PUSHA, 4", "JMP, 1", "JMP_L, 4", "TRY, 2", "TRY_L, 8", "SYSCALL, 4"})
    public void testFixedSizeOperand(OpCode opcode, int size) {
        NeoInstruction insn = new NeoInstruction(opcode, new byte[size]);
        assertThat(insn.byteSize(), is(1 + size));
        assertThat(insn.toByteArray()[0], is((byte) opcode.getCode()));

        CompilerException tooShort = assertThrows(CompilerException.class,
                () -> new NeoInstruction(opcode, new byte[size - 1]));
        assertThat(tooShort.getMessage(), stringContainsInOrder(
                asList("size " + (size - 1), opcode.name(), "of size " + size)));
        CompilerException tooLong = assertThrows(CompilerException.class,
                () -> new NeoInstruction(opcode, new byte[size + 1]));
        assertThat(tooLong.getMessage(), stringContainsInOrder(
                asList("size " + (size + 1), opcode.name(), "of size " + size)));
    }

    @Test
    public void testFixedSizeOperand_operandMissing() {
        CompilerException thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(OpCode.PUSHINT8, null));
        assertThat(thrown.getMessage(), stringContainsInOrder(
                asList(OpCode.PUSHINT8.name(), "requires an operand")));
    }

    @Test
    public void testFixedSizeOperand_operandPrefixGiven() {
        // The prefix would be written into the script and shift all following bytes.
        CompilerException thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(OpCode.PUSHINT8, new byte[]{0x01}, new byte[]{0x05}));
        assertThat(thrown.getMessage(), stringContainsInOrder(
                asList("01", OpCode.PUSHINT8.name(), "doesn't take an operand prefix")));
    }

    @Test
    public void testPrefixedOperand() {
        NeoInstruction pushData1 = new NeoInstruction(OpCode.PUSHDATA1, new byte[]{0x02}, new byte[]{0x11, 0x22});
        assertThat(pushData1.toByteArray(),
                is(new byte[]{(byte) OpCode.PUSHDATA1.getCode(), 0x02, 0x11, 0x22}));

        // Prefixes are little-endian.
        NeoInstruction pushData2 = new NeoInstruction(OpCode.PUSHDATA2, new byte[]{0x02, 0x00},
                new byte[]{0x11, 0x22});
        assertThat(pushData2.toByteArray(),
                is(new byte[]{(byte) OpCode.PUSHDATA2.getCode(), 0x02, 0x00, 0x11, 0x22}));

        NeoInstruction pushData4 = new NeoInstruction(OpCode.PUSHDATA4, new byte[]{0x02, 0x00, 0x00, 0x00},
                new byte[]{0x11, 0x22});
        assertThat(pushData4.toByteArray(),
                is(new byte[]{(byte) OpCode.PUSHDATA4.getCode(), 0x02, 0x00, 0x00, 0x00, 0x11, 0x22}));
    }

    @Test
    public void testPrefixedOperand_emptyOperand() {
        NeoInstruction insn = new NeoInstruction(OpCode.PUSHDATA1, new byte[]{0x00}, new byte[]{});
        assertThat(insn.byteSize(), is(2));
    }

    @Test
    public void testPrefixedOperand_prefixReadAsUnsigned() {
        NeoInstruction insn = new NeoInstruction(OpCode.PUSHDATA1, new byte[]{(byte) 0xff}, new byte[255]);
        assertThat(insn.byteSize(), is(257));
    }

    @ParameterizedTest
    @CsvSource({"PUSHDATA1, 0, 1", "PUSHDATA1, 2, 1", "PUSHDATA2, 1, 2", "PUSHDATA2, 4, 2", "PUSHDATA4, 2, 4"})
    public void testPrefixedOperand_wrongPrefixSize(OpCode opcode, int givenPrefixSize, int requiredPrefixSize) {
        CompilerException thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(opcode, new byte[givenPrefixSize], new byte[]{}));
        assertThat(thrown.getMessage(), stringContainsInOrder(asList(opcode.name(),
                "needs an operand prefix of size " + requiredPrefixSize, "is of size " + givenPrefixSize)));
    }

    @Test
    public void testPrefixedOperand_operandSizeDoesNotMatchPrefix() {
        CompilerException thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(OpCode.PUSHDATA1, new byte[]{0x03}, new byte[]{0x11, 0x22}));
        assertThat(thrown.getMessage(), stringContainsInOrder(asList("operand size of 3", "was 2 bytes long")));

        // A big-endian prefix is read as 0x0300 = 768.
        thrown = assertThrows(CompilerException.class,
                () -> new NeoInstruction(OpCode.PUSHDATA2, new byte[]{0x00, 0x03}, new byte[]{0x11, 0x22, 0x33}));
        assertThat(thrown.getMessage(), stringContainsInOrder(asList("operand size of 768", "was 3 bytes long")));
    }

    @Test
    public void testSetOperand() {
        NeoInstruction insn = new NeoInstruction(OpCode.JMP);
        insn.setOperand(new byte[]{0x05});
        assertThat(insn.getOperand(), is(new byte[]{0x05}));

        CompilerException thrown = assertThrows(CompilerException.class,
                () -> insn.setOperand(new byte[]{0x05, 0x00}));
        assertThat(thrown.getMessage(), stringContainsInOrder(asList("size 2", OpCode.JMP.name(), "of size 1")));
        assertThat(insn.getOperand(), is(new byte[]{0x05}));
    }

    @Test
    public void testSetOperandWithPrefix() {
        NeoInstruction insn = new NeoInstruction(OpCode.PUSHDATA1, new byte[]{0x00}, new byte[]{});
        insn.setOperand(new byte[]{0x01}, new byte[]{0x11});
        assertThat(insn.toByteArray(), is(new byte[]{(byte) OpCode.PUSHDATA1.getCode(), 0x01, 0x11}));

        assertThrows(CompilerException.class, () -> insn.setOperand(new byte[]{0x11}));
        assertThrows(CompilerException.class, () -> insn.setOperand(new byte[]{0x02}, new byte[]{0x11}));
    }

}
