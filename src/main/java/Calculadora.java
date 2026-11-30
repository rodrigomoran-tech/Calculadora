import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

public class Calculadora extends JFrame {

    private final JTextField pantalla = new JTextField("0");
    private BigDecimal acumulado = null; 
    private String operador = null;     
    private boolean nuevoNumero = true;  

    public Calculadora() {
        super("Calculadora");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Pantalla
        pantalla.setEditable(false);
        pantalla.setHorizontalAlignment(JTextField.RIGHT);
        pantalla.setFont(new Font("SansSerif", Font.BOLD, 32));
        pantalla.setBackground(Color.WHITE);
        pantalla.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(pantalla, BorderLayout.NORTH);

        // Botones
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
            if ("÷×-+=".contains(texto)) {
                b.setBackground(new Color(255, 160, 50));
            } else if (texto.equals("C") || texto.equals("←") || texto.equals("%")) {
                b.setBackground(new Color(210, 210, 210));
            } else {
                b.setBackground(new Color(240, 240, 240));
            }
            b.addActionListener(e -> procesar(texto));
            panel.add(b);
        }
        add(panel, BorderLayout.CENTER);

        // Soporte de teclado
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char c = e.getKeyChar();
                int code = e.getKeyCode();
                if (Character.isDigit(c)) procesar(String.valueOf(c));
                else if (c == '.' || c == ',') procesar(".");
                else if (c == '+') procesar("+");
                else if (c == '-') procesar("-");
                else if (c == '*') procesar("×");
                else if (c == '/') procesar("÷");
                else if (c == '%') procesar("%");
                else if (c == '=' || code == KeyEvent.VK_ENTER) procesar("=");
                else if (code == KeyEvent.VK_BACK_SPACE) procesar("←");
                else if (code == KeyEvent.VK_ESCAPE) procesar("C");
            }
        });
        setFocusable(true);

        setSize(320, 420);
        setLocationRelativeTo(null);
    }

    private void procesar(String tecla) {
        if (pantalla.getText().equals("Error") && !tecla.equals("C")) {
            limpiar();
        }

        switch (tecla) {
            case "C" -> limpiar();
            case "←" -> retroceso();
            case "±" -> cambiarSigno();
            case "%" -> porcentaje();
            case "." -> agregarPunto();
            case "+", "-", "×", "÷" -> elegirOperador(tecla);
            case "=" -> igual();
            default -> agregarDigito(tecla);
        }
    }

    private void agregarDigito(String d) {
        if (nuevoNumero || pantalla.getText().equals("0")) {
            pantalla.setText(d);
            nuevoNumero = false;
        } else if (pantalla.getText().length() < 16) {
            pantalla.setText(pantalla.getText() + d);
        }
    }

    private void agregarPunto() {
        if (nuevoNumero) {
            pantalla.setText("0.");
            nuevoNumero = false;
        } else if (!pantalla.getText().contains(".")) {
            pantalla.setText(pantalla.getText() + ".");
        }
    }

    private void elegirOperador(String op) {
        if (operador != null && !nuevoNumero) {
            calcular();
            if (pantalla.getText().equals("Error")) return;
        }
        acumulado = valorPantalla();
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
        BigDecimal b = valorPantalla();
        BigDecimal resultado;
        switch (operador) {
            case "+" -> resultado = acumulado.add(b);
            case "-" -> resultado = acumulado.subtract(b);
            case "×" -> resultado = acumulado.multiply(b);
            case "÷" -> {
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    pantalla.setText("Error");
                    acumulado = null;
                    operador = null;
                    nuevoNumero = true;
                    return;
                }
                resultado = acumulado.divide(b, MathContext.DECIMAL64);
            }
            default -> resultado = b;
        }
        mostrar(resultado);
        acumulado = resultado;
    }

    private void porcentaje() {
        BigDecimal actual = valorPantalla();
        BigDecimal resultado;
        if (acumulado != null && ("+".equals(operador) || "-".equals(operador))) {
            resultado = acumulado.multiply(actual).divide(BigDecimal.valueOf(100), MathContext.DECIMAL64);
        } else {
            resultado = actual.divide(BigDecimal.valueOf(100), MathContext.DECIMAL64);
        }
        mostrar(resultado);
        nuevoNumero = false;
    }

    private void cambiarSigno() {
        BigDecimal v = valorPantalla();
        if (v.compareTo(BigDecimal.ZERO) != 0) {
            mostrar(v.negate());
        }
    }

    private void retroceso() {
        if (nuevoNumero) return;
        String t = pantalla.getText();
        if (t.length() <= 1 || (t.length() == 2 && t.startsWith("-"))) {
            pantalla.setText("0");
            nuevoNumero = true;
        } else {
            pantalla.setText(t.substring(0, t.length() - 1));
        }
    }

    private void limpiar() {
        pantalla.setText("0");
        acumulado = null;
        operador = null;
        nuevoNumero = true;
    }

    private BigDecimal valorPantalla() {
        try {
            return new BigDecimal(pantalla.getText());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private void mostrar(BigDecimal valor) {
        BigDecimal r = valor.round(new MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros();
        String texto = r.abs().compareTo(new BigDecimal("1E12")) >= 0
                ? r.toString()   
                : r.toPlainString();
        pantalla.setText(texto);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculadora().setVisible(true));
    }
}