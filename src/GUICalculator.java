import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GUICalculator extends JFrame {

    // ── UI Components
    private JTextField txtDisplay;
    private JButton btnClear, btnPercent, btnDivide;
    private JButton btn7, btn8, btn9, btnMultiply;
    private JButton btn4, btn5, btn6, btnSubtract;
    private JButton btn1, btn2, btn3, btnAdd;
    private JButton btn0, btnDecimal, btnEquals;

    // ── Calculator State
    private final CalculatorEngine engine;
    private double firstOperand    = 0;
    private String currentOperator = "";
    private boolean newInput       = true;

    public GUICalculator() {
        engine = new CalculatorEngine();
        initComponents();
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(new Color(50, 50, 50));

        // ── Display
        txtDisplay = new JTextField("0");
        txtDisplay.setHorizontalAlignment(JTextField.RIGHT);
        txtDisplay.setEditable(false);
        txtDisplay.setFont(new Font("SansSerif", Font.PLAIN, 52));
        txtDisplay.setBackground(new Color(253, 253, 253));
        txtDisplay.setForeground(Color.BLACK);
        txtDisplay.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 16));
        txtDisplay.setPreferredSize(new Dimension(480, 110));
        add(txtDisplay, BorderLayout.NORTH);

        // ── Button Grid
        JPanel pnlButtons = new JPanel(new GridLayout(5, 4, 8, 8));
        pnlButtons.setBackground(new Color(50, 50, 50));
        pnlButtons.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Row 1
        btnClear   = createButton("C",  new Color(230, 10, 10, 255), Color.BLACK);
        JLabel spacer = new JLabel();
        spacer.setOpaque(false);
        btnPercent = createButton("%",  new Color(165, 165, 165), Color.BLACK);
        btnDivide  = createButton("÷",  new Color(255, 159, 10),  Color.WHITE);

        // Row 2
        btn7        = createButton("7", new Color(82, 82, 82), Color.WHITE);
        btn8        = createButton("8", new Color(82, 82, 82), Color.WHITE);
        btn9        = createButton("9", new Color(82, 82, 82), Color.WHITE);
        btnMultiply = createButton("×", new Color(255, 159, 10), Color.WHITE);

        // Row 3
        btn4        = createButton("4", new Color(82, 82, 82), Color.WHITE);
        btn5        = createButton("5", new Color(82, 82, 82), Color.WHITE);
        btn6        = createButton("6", new Color(82, 82, 82), Color.WHITE);
        btnSubtract = createButton("−", new Color(255, 159, 10), Color.WHITE);

        // Row 4
        btn1   = createButton("1", new Color(82, 82, 82), Color.WHITE);
        btn2   = createButton("2", new Color(82, 82, 82), Color.WHITE);
        btn3   = createButton("3", new Color(82, 82, 82), Color.WHITE);
        btnAdd = createButton("+", new Color(255, 159, 10), Color.WHITE);

        // Row 5
        btn0       = createButton("0", new Color(82, 82, 82), Color.WHITE);
        btnDecimal = createButton(".", new Color(82, 82, 82), Color.WHITE);
        btnEquals  = createButton("=", new Color(255, 159, 10), Color.WHITE);

        // Wide "0" panel
        JPanel pnlZero = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(82, 82, 82));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        pnlZero.setOpaque(false);
        btn0.setHorizontalAlignment(SwingConstants.LEFT);
        btn0.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        pnlZero.add(btn0, BorderLayout.CENTER);

        // Row 1
        pnlButtons.add(btnClear);
        pnlButtons.add(spacer);
        pnlButtons.add(btnPercent);
        pnlButtons.add(btnDivide);

        // Rows 2–4
        for (JButton b : new JButton[]{
                btn7, btn8, btn9, btnMultiply,
                btn4, btn5, btn6, btnSubtract,
                btn1, btn2, btn3, btnAdd}) {
            pnlButtons.add(b);
        }

        // Row 5
        pnlButtons.add(pnlZero);
        pnlButtons.add(btnDecimal);
        pnlButtons.add(btnEquals);

        add(pnlButtons, BorderLayout.CENTER);
        attachListeners();
    }

    private JButton createButton(String label, Color bg, Color fg) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.PLAIN, 32));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(115, 100));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Color hover = bg.brighter();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); btn.repaint(); }
            @Override public void mouseExited (MouseEvent e) { btn.setBackground(bg);    btn.repaint(); }
        });
        return btn;
    }

    private void attachListeners() {
        ActionListener digitListener = e -> handleDigit(((JButton) e.getSource()).getText().trim());
        for (JButton b : new JButton[]{btn0,btn1,btn2,btn3,btn4,btn5,btn6,btn7,btn8,btn9}) {
            b.addActionListener(digitListener);
        }

        btnDecimal.addActionListener (e -> handleDecimal());
        btnAdd.addActionListener     (e -> handleOperator("+"));
        btnSubtract.addActionListener(e -> handleOperator("−"));
        btnMultiply.addActionListener(e -> handleOperator("×"));
        btnDivide.addActionListener  (e -> handleOperator("÷"));
        btnEquals.addActionListener  (e -> handleEquals());
        btnClear.addActionListener   (e -> handleClear());

        btnPercent.addActionListener(e -> {
            double val = Double.parseDouble(txtDisplay.getText());
            txtDisplay.setText(engine.formatResult(val / 100.0));
        });
    }

    private void handleDigit(String digit) {
        if (newInput) {
            txtDisplay.setText(digit.equals("0") ? "0" : digit);
            newInput = false;
        } else {
            String current = txtDisplay.getText();
            if (current.equals("0")) {
                txtDisplay.setText(digit);
            } else {
                if (current.replace("-","").replace(".","").length() < 9) {
                    txtDisplay.setText(current + digit);
                }
            }
        }
        btnClear.setText("C");
    }

    private void handleDecimal() {
        if (newInput) { txtDisplay.setText("0."); newInput = false; }
        else if (!txtDisplay.getText().contains(".")) {
            txtDisplay.setText(txtDisplay.getText() + ".");
        }
    }

    private void handleOperator(String op) {
        firstOperand    = Double.parseDouble(txtDisplay.getText());
        currentOperator = op;
        newInput        = true;
        btnClear.setText("C");
    }

    private void handleEquals() {
        if (currentOperator.isEmpty()) return;
        double second = Double.parseDouble(txtDisplay.getText());
        double result;
        try {
            switch (currentOperator) {
                case "+"  -> result = engine.add(firstOperand, second);
                case "−"  -> result = engine.subtract(firstOperand, second);
                case "×"  -> result = engine.multiply(firstOperand, second);
                case "÷"  -> result = engine.divide(firstOperand, second);
                default   -> result = second;
            }
            txtDisplay.setText(engine.formatResult(result));
        } catch (ArithmeticException ex) {
            txtDisplay.setText("Error");
        }
        currentOperator = "";
        newInput = true;
        btnClear.setText("AC");
    }

    private void handleClear() {
        engine.clear();
        txtDisplay.setText("0");
        firstOperand    = 0;
        currentOperator = "";
        newInput        = true;
        btnClear.setText("AC");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GUICalculator::new);
    }
}