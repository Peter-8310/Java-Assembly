package Components;

import InstructionSet.ArithmeticOperator;
import Instructions.Instruction;
import Misc.Flag;
import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.*;

/**
 * Performs arithmetic and bitwise operations on two 32-bit integer (Java intergers) operands.
 * <p>
 * The Arithmetic logic unit (ALU) is a combinational component: changing either operand or the operator immediately recomputes the output and updates the status flags.
 */
public class ArithmeticLogicUnit {
    private int a;
    private int b;
    private int out;
    private boolean zeroFlag;
    private boolean carryFlag;
    private boolean negativeFlag;
    private boolean overflowFlag;
    private ArithmeticOperator operator;
    
    private JFrame frame;
    private JPanel canvas;
    private Instruction currentInstruction;

    /**
     * Creates an ALU initialized to add zero plus zero.
     * The initial output is zero and the zero flag is set.
     */
    public ArithmeticLogicUnit() {
        a = 0;
        b = 0;
        out = 0;
        operator = ArithmeticOperator.ADD;
        zeroFlag = true;
        carryFlag = false;
        negativeFlag = false;
        overflowFlag = false;
    }

    /**
     * Computes the output from the current operands and operator.
     *
     * @return the computed 32-bit result
     * @throws ArithmeticException if the operator is {@code DIV} or {@code MOD}
     *         and operand B is zero
     */
    private int compute() {
        if (operator == null) return 0;

        int val = switch (operator) {
            case ADD -> a + b;
            case SUB -> a - b;
            case MUL -> a * b;
            case DIV -> { 
                if (b == 0){
                    throw new ArithmeticException("Arithmetic fault: division by 0");
                }
                yield a / b;
            }
            case MOD -> {
                if (b == 0){
                    throw new ArithmeticException("Arithmetic fault: modulo division by 0");
                }
                yield a % b;
            }
            case AND -> a & b;
            case OR -> a | b;
            case NAND -> ~(a & b);
            case NOR -> ~(a | b);
            case XOR -> a ^ b;
            case RSHIFT -> a >>> b;
            case LSHIFT -> a << b;
        };

        setFlags(val);
        
        return val;
    }

    /**
     * Updates the ZERO, NEGATIVE, CARRY, and OVERFLOW flags for a computed
     * result.
     *
     * @param val the computed 32-bit result
     */
    private void setFlags(int val) {
        // 0x80000000 is (1 << 31), isolating the 32-bit sign bit
        // 0xFFFFFFFF is the unsigned -1 (0b11111111111111111111111111111111) as a long to avoid integer overflow
        zeroFlag = (val == 0);
        negativeFlag = ((val & 0x80000000) != 0);

        switch (operator) {
            case ADD -> {
                overflowFlag = ((~(a ^ b) & (a ^ val) & 0x80000000) != 0);
                long unsignedSum = (a & 0xFFFFFFFFL) + (b & 0xFFFFFFFFL);
                carryFlag = (unsignedSum >>> 32) != 0;
            }
            case SUB -> {
                overflowFlag = (((a ^ b) & (a ^ val) & 0x80000000) != 0);
                carryFlag = Integer.compareUnsigned(a, b) < 0;
            }
            case MUL -> {
                long prod = (long) a * (long) b;
                overflowFlag = ((int) prod != prod);
                carryFlag = false;
            }
            case DIV -> {
                carryFlag = false;
                overflowFlag = (a == Integer.MIN_VALUE && b == -1);
            }
            default -> {
                carryFlag = false;
                overflowFlag = false;
            }
        }
    }

    /**
     * Returns the result of the most recent computation.
     *
     * @return the current 32-bit ALU output
     */
    public int getOutput() {
        return out;
    }

    /**
     * Returns the state of a status flag produced by the most recent
     * computation.
     *
     * @param flag the status flag to return
     * @return {@code true} if the requested flag is set; {@code false}
     *         otherwise
     * @throws NullPointerException if {@code flag} is {@code null}
     */
    public boolean getFlag(Flag flag) {
        return switch (flag) {
            case ZERO -> zeroFlag;
            case CARRY -> carryFlag;
            case NEGATIVE -> negativeFlag;
            case OVERFLOW -> overflowFlag;
        };
    }

    /**
     * Sets operand A and immediately recomputes the ALU output and flags.
     *
     * @param val the new value for operand A
     * @throws ArithmeticException if the current operator is {@code DIV} or
     *         {@code MOD} and operand B is zero
     */
    public void setA(int val) {
        a = val;
        out = compute();
    }

    /**
     * Sets operand B and immediately recomputes the ALU output and flags.
     *
     * @param val the new value for operand B
     * @throws ArithmeticException if the operator is {@code DIV} or
     *         {@code MOD} and {@code val} is zero
     */
    public void setB(int val) {
        b = val;
        out = compute();
    }

    /**
     * Sets the operation and immediately recomputes the ALU output and flags.
     *
     * @param op the arithmetic or bitwise operation to perform
     * @throws ArithmeticException if {@code op} is {@code DIV} or
     *         {@code MOD} and operand B is zero
     */
    public void setOperator(ArithmeticOperator op) {
        this.operator = op;
        out = compute();
    }

    public void GraphicalUserInterface() {
        createGraphicalUserInterface(null);
    }

    public void GraphicalUserInterface(Runnable stepAction) {
        createGraphicalUserInterface(stepAction);
    }

    private void createGraphicalUserInterface(Runnable stepAction) {
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("Arithmetic Logic Unit");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 600);

            canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Left-to-right ALU shape with a flat vertical inner notch tip
                    Path2D.Double alu = new Path2D.Double();
                    alu.moveTo(400, 110);
                    alu.lineTo(400, 220);
                    alu.lineTo(455, 235);
                    alu.lineTo(455, 280);
                    alu.lineTo(400, 300);
                    alu.lineTo(400, 390);
                    alu.lineTo(600, 330);
                    alu.lineTo(600, 170); 
                    alu.closePath();

                    // Fill & outline ALU
                    g2d.setColor(new Color(70, 130, 180));
                    g2d.fill(alu);
                    g2d.setColor(Color.BLACK);
                    g2d.setStroke(new BasicStroke(3f));
                    g2d.draw(alu);

                    // Draw horizontal input/output wires
                    g2d.drawLine(320, 155, 400, 155);
                    g2d.drawLine(320, 345, 400, 345);
                    g2d.drawLine(600, 250, 680, 250);
                    g2d.drawLine(500, 140, 500, 90);
                    g2d.drawLine(500, 360, 500, 410);

                    // Draw live operand & output values
                    g2d.setFont(new Font("Monospaced", Font.BOLD, 16));
                    g2d.drawString("A = " + a, 210, 160);
                    g2d.drawString("B = " + b, 210, 350);
                    g2d.drawString("OUT = " + out, 695, 255);
                    g2d.drawString("Current instruction: " + currentInstruction, 10, 10);

                    // Draw active operator inside the ALU body
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
                    g2d.drawString("ALU", 485, 257);

                    // Draw status flags above the ALU
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.setFont(new Font("Monospaced", Font.ITALIC|Font.BOLD, 14));
                    g2d.drawString("Flags: Zero=" + (zeroFlag ? 1 : 0)
                            + " Carry=" + (carryFlag ? 1 : 0)
                            + " Negative=" + (negativeFlag ? 1 : 0)
                            + " oVerflow=" + (overflowFlag ? 1 : 0), 350, 78);
                    g2d.drawString("Operator: " + (operator != null ? operator.toString() : "NONE"), 435, 430);
                }
            };

            JPanel content = new JPanel(new BorderLayout());
            content.add(canvas, BorderLayout.CENTER);
            if (stepAction != null) {
                JButton stepButton = new JButton("Step");
                stepButton.addActionListener(event -> stepAction.run());
                JPanel controls = new JPanel();
                controls.add(stepButton);
                content.add(controls, BorderLayout.SOUTH);
            }
            frame.setContentPane(content);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public void setInstruction(Instruction instruction){
        currentInstruction = instruction;
    }

    //Call this on clock cycle 
    public void refreshGui() {
        if (canvas != null) {
            SwingUtilities.invokeLater(canvas::repaint);
        }
    }
}
