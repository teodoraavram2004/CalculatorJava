import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class AdvancedCalculator extends JFrame {

    // JTextArea pentru afișare
    JTextArea area = new JTextArea(3, 20);

    // Butoane
    JButton digits[] = new JButton[10];
    JButton operators[] = new JButton[9];

    // Operatorii suportati + paranteze si punct zecimal
    String[] oper_values = {"+", "-", "*", "/", "(", ")", ".", "C", "="}; // --- ADĂUGAT: ( ) . = --

    public AdvancedCalculator() {
        setTitle("Calculator Extins");
        setSize(350, 500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- JTextArea ---
        area.setForeground(Color.BLACK);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(true); // --- ADĂUGAT: acum utilizatorul poate scrie expresii --
        area.setFont(new Font("Arial", Font.BOLD, 24));
        add(new JScrollPane(area), BorderLayout.NORTH);

        // --- JPanel cu GridLayout pentru aliniere butoane ---
        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 5, 5)); // --- ADĂUGAT: GridLayout pentru aspect mai clar --

        // --- Butoane cifre 0-9 ---
        for (int i = 0; i <= 9; i++) {
            digits[i] = new JButton(String.valueOf(i));
            digits[i].setFont(new Font("Arial", Font.BOLD, 20));
            buttonPanel.add(digits[i]);
            int finalI = i;
            digits[i].addActionListener(e -> area.append(String.valueOf(finalI)));
        }

        // --- Butoane operatori + C si = ---
        for (int i = 0; i < oper_values.length; i++) {
            operators[i] = new JButton(oper_values[i]);
            operators[i].setFont(new Font("Arial", Font.BOLD, 20));
            buttonPanel.add(operators[i]);

            int finalI = i;
            operators[i].addActionListener(e -> {
                String op = oper_values[finalI];
                switch (op) {
                    case "C":
                        area.setText(""); // --- ADĂUGAT: Clear text --
                        break;
                    case "=":
                        try {
                            String input = area.getText();
                            ExpressionEvaluator evaluator = new ExpressionEvaluator(input); // --- ADĂUGAT: evaluare expresie --
                            double result = evaluator.evaluate();
                            area.append(" = " + result); // --- ADĂUGAT: afișare rezultat --
                        } catch (Exception ex) {
                            area.setText("Error!");
                        }
                        break;
                    default:
                        area.append(op); // --- ADĂUGAT: permite punct și paranteze --
                        break;
                }
            });
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AdvancedCalculator calc = new AdvancedCalculator();
            calc.setVisible(true);
        });
    }
}

// --- ADĂUGAT: Clasa pentru evaluarea expresiilor cu recursivitate ---
class ExpressionEvaluator {

    private String expr;
    private int index;

    public ExpressionEvaluator(String expr) {
        this.expr = expr.replaceAll("\\s+", ""); // elimină spațiile
        this.index = 0;
    }

    // Evaluare expresie
    public double evaluate() {
        return parseExpression();
    }

    // Parsează + și -
    private double parseExpression() {
        double result = parseTerm();
        while (index < expr.length()) {
            char op = expr.charAt(index);
            if (op == '+' || op == '-') {
                index++;
                double term = parseTerm();
                result = (op == '+') ? result + term : result - term;
            } else break;
        }
        return result;
    }

    // Parsează * și /
    private double parseTerm() {
        double result = parseFactor();
        while (index < expr.length()) {
            char op = expr.charAt(index);
            if (op == '*' || op == '/') {
                index++;
                double factor = parseFactor();
                result = (op == '*') ? result * factor : result / factor;
            } else break;
        }
        return result;
    }

    // Parsează numere și paranteze
    private double parseFactor() {
        if (index < expr.length() && expr.charAt(index) == '(') {
            index++;
            double result = parseExpression();
            index++; // skip ')'
            return result;
        }

        StringBuilder sb = new StringBuilder();
        while (index < expr.length() &&
                (Character.isDigit(expr.charAt(index)) || expr.charAt(index) == '.')) {
            sb.append(expr.charAt(index++));
        }
        return Double.parseDouble(sb.toString());
    }
}