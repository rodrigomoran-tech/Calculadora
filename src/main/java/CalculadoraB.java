import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

interface Operacion {
    BigDecimal aplicar(BigDecimal a, BigDecimal b);
}

class MotorCalculo {
    private final Map<String, Operacion> operaciones = new HashMap<>();
    private String pantalla = "0";
    private BigDecimal acumulado = null;
    private String operador = null;
    private boolean nuevoNumero = true;

    MotorCalculo() {
        registrar("+", BigDecimal::add);
        registrar("-", BigDecimal::subtract);
        registrar("×", BigDecimal::multiply);
        registrar("÷", (a, b) -> a.divide(b, MathContext.DECIMAL64));
    }

    void registrar(String simbolo, Operacion op) {
        operaciones.put(simbolo, op);
    }

    String pantalla() {
        return pantalla;
    }

    void tecla(String t) {
        if (pantalla.equals("Error") && !t.equals("C")) limpiar();
        switch (t) {
            case "C" -> limpiar();
            case "←" -> retroceso();
            case "±" -> signo();
            case "%" -> porcentaje();
            case "." -> punto();
            case "=" -> igual();
            default -> {
                if (operaciones.containsKey(t)) elegirOperador(t);
                else digito(t);
            }
        }
    }

    private void digito(String d) {
        if (nuevoNumero || pantalla.equals("0")) {
            pantalla = d;
            nuevoNumero = false;
        } else if (pantalla.length() < 16) {
            pantalla += d;
        }
    }

    private void punto() {
        if (nuevoNumero) {
            pantalla = "0.";
            nuevoNumero = false;
        } else if (!pantalla.contains(".")) {
            pantalla += ".";
        }
    }

    private void elegirOperador(String op) {
        if (operador != null && !nuevoNumero) {
            calcular();
            if (pantalla.equals("Error")) return;
        }
        acumulado = valor();
        operador = op;
        nuevoNumero = true;
    }

    private void igual() {
        if (operador == null) return;
        calcular();
        operador = null;
        acumulado = null;
        nuevoNumero = true;
    }

    private void calcular() {
        try {
            BigDecimal r = operaciones.get(operador).aplicar(acumulado, valor());
            mostrar(r);
            acumulado = r;
        } catch (ArithmeticException e) {
            limpiar();
            pantalla = "Error";
        }
    }

    private void porcentaje() {
        BigDecimal actual = valor();
        BigDecimal r = (acumulado != null && ("+".equals(operador) || "-".equals(operador)))
                ? acumulado.multiply(actual).divide(BigDecimal.valueOf(100), MathContext.DECIMAL64)
                : actual.divide(BigDecimal.valueOf(100), MathContext.DECIMAL64);
        mostrar(r);
        nuevoNumero = false;
    }

    private void signo() {
        BigDecimal v = valor();
        if (v.signum() != 0) mostrar(v.negate());
    }

    private void retroceso() {
        if (nuevoNumero) return;
        if (pantalla.length() <= 1 || (pantalla.length() == 2 && pantalla.startsWith("-"))) {
            pantalla = "0";
            nuevoNumero = true;
        } else {
            pantalla = pantalla.substring(0, pantalla.length() - 1);
        }
    }

    private void limpiar() {
        pantalla = "0";
        acumulado = null;
        operador = null;
        nuevoNumero = true;
    }

    private BigDecimal valor() {
        try {
            return new BigDecimal(pantalla);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private void mostrar(BigDecimal v) {
        BigDecimal r = v.round(new MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros();
        pantalla = r.abs().compareTo(new BigDecimal("1E12")) >= 0 ? r.toString() : r.toPlainString();
    }
}

// SRP #2: solo la ventana y la captura de eventos
public class CalculadoraB extends JFrame {
    private final JTextField pantalla = new JTextField("0");
    private final MotorCalculo motor = new MotorCalculo();

    public CalculadoraB() {
        super("Calculadora");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        pantalla.setEditable(false);
        pantalla.setHorizontalAlignment(JTextField.RIGHT);
        pantalla.setFont(new Font("SansSerif", Font.BOLD, 32));
        pantalla.setBackground(Color.WHITE);
        pantalla.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(pantalla, BorderLayout.NORTH);

        String[] botones = {
            "C", "←", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "±", "0", ".", "="
        };
        JPanel panel = new JPanel(new GridLayout(5, 4, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 5));
        for (String texto : botones) {
            JButton b = new JButton(texto);
            b.setFont(new Font("SansSerif", Font.PLAIN, 22));
            b.setFocusable(false);
            if ("÷×-+=".contains(texto)) b.setBackground(new Color(255, 160, 50));
            else if ("C←%".contains(texto)) b.setBackground(new Color(210, 210, 210));
            else b.setBackground(new Color(240, 240, 240));
            b.addActionListener(e -> enviar(texto));
            panel.add(b);
        }
        add(panel, BorderLayout.CENTER);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char c = e.getKeyChar();
                int code = e.getKeyCode();
                if (Character.isDigit(c)) enviar(String.valueOf(c));
                else if (c == '.' || c == ',') enviar(".");
                else if (c == '*') enviar("×");
                else if (c == '/') enviar("÷");
                else if ("+-%".indexOf(c) >= 0) enviar(String.valueOf(c));
                else if (c == '=' || code == KeyEvent.VK_ENTER) enviar("=");
                else if (code == KeyEvent.VK_BACK_SPACE) enviar("←");
                else if (code == KeyEvent.VK_ESCAPE) enviar("C");
            }
        });
        setFocusable(true);
        setSize(320, 420);
        setLocationRelativeTo(null);
    }

    private void enviar(String tecla) {
        motor.tecla(tecla);
        pantalla.setText(motor.pantalla());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculadora().setVisible(true));
    }
}