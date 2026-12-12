package eyaculand;

import javax.swing.JOptionPane;
import java.lang.reflect.Method;

/** Punto de entrada compilado para Java 8: avisa con claridad si la version de Java es muy vieja. */
public final class Arranque {
    private Arranque() {}

    public static void main(String[] args) throws Exception {
        int mayor = mayor(System.getProperty("java.specification.version", "8"));
        if (mayor < 17) {
            String msg = "Eyaculand necesita Java 17 o mas nuevo, y tu Java es el " + mayor + ".\n\n"
                    + "Instala Java 21 (gratis) desde https://adoptium.net y vuelve a abrir este archivo.";
            System.err.println(msg);
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null, msg, "Eyaculand - Java muy antiguo", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(1);
            return;
        }
        Method m = Class.forName("eyaculand.Installer").getMethod("main", String[].class);
        m.invoke(null, (Object) args);
    }

    private static int mayor(String v) {
        try {
            if (v.startsWith("1.")) v = v.substring(2);
            int i = v.indexOf('.');
            return Integer.parseInt(i < 0 ? v : v.substring(0, i));
        } catch (NumberFormatException e) {
            return 8;
        }
    }
}
