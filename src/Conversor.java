import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Set;

public class Conversor {

    // Monedas disponibles (puedes editar la lista si quieres)
    private static final String[] MONEDAS = {
            "USD","EUR","ARS","PEN","COP","BRL","CLP","BOB","MXN"
    };

    private final Scanner scanner = new Scanner(System.in);
    private final ApiClient apiClient = new ApiClient();
    private final History history = new History();

    public void exibirMenu() {
        System.out.println("=== Conversor de Monedas - ONE / Alura ===");

        while (true) {
            System.out.println("\nMonedas disponibles:");
            System.out.println(String.join("  |  ", MONEDAS));
            System.out.println("\nOpciones:");
            System.out.println("1) Convertir");
            System.out.println("2) Mostrar historial");
            System.out.println("3) Salir");
            System.out.print("Elija una opción válida: ");

            int opcion;
            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("✱ Opción inválida. Ingresa 1, 2 o 3.");
                continue;
            }

            switch (opcion) {
                case 1 -> realizarConversion();
                case 2 -> mostrarHistorial();
                case 3 -> {
                    System.out.println("Gracias por usar el conversor. ¡Hasta luego!");
                    return;
                }
                default -> System.out.println("✱ Opción inválida. Intente nuevamente.");
            }
        }
    }

    private void realizarConversion() {
        System.out.print("Moneda base (ej: USD): ");
        String base = scanner.nextLine().trim().toUpperCase();

        System.out.print("Moneda destino (ej: EUR): ");
        String destino = scanner.nextLine().trim().toUpperCase();

        if (!esMonedaValida(base) || !esMonedaValida(destino)) {
            System.out.println("✱ Moneda no válida. Usa una de las mostradas en la lista.");
            return;
        }
        if (base.equals(destino)) {
            System.out.println("✱ Las monedas deben ser distintas.");
            return;
        }

        System.out.print("Monto a convertir: ");
        double monto;
        try {
            monto = Double.parseDouble(scanner.nextLine().trim());
            if (monto < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.out.println("✱ Monto inválido. Ingresa un número positivo (ej: 25.50).");
            return;
        }

        try {
            // pide la tasa (puede venir de cache)
            double tasa = apiClient.getRate(base, destino);
            double resultado = monto * tasa;

            System.out.println("\n--------------------------------");
            System.out.printf("1 %s = %.6f %s%n", base, tasa, destino);
            System.out.printf("%.2f %s = %.6f %s%n", monto, base, resultado, destino);
            System.out.println("--------------------------------");

            // guarda historial
            history.addRecord(base, destino, monto, tasa, resultado);

        } catch (Exception e) {
            System.out.println("✖ Ocurrió un error durante la conversión: " + e.getMessage());
        }
    }

    private void mostrarHistorial() {
        System.out.println("\n--- Historial de conversiones ---");
        if (history.isEmpty()) {
            System.out.println("No hay conversiones registradas aún.");
            return;
        }
        int i = 1;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (ConversionRecord r : history.getAll()) {
            System.out.printf("%d) [%s] %.2f %s -> %.6f %s (resultado: %.6f) %n",
                    i++,
                    r.getTimestamp().format(fmt),
                    r.getAmount(), r.getBase(),
                    r.getRate(), r.getTarget(),
                    r.getResult()
            );
        }
    }

    private boolean esMonedaValida(String codigo) {
        return Arrays.stream(MONEDAS).anyMatch(c -> c.equalsIgnoreCase(codigo));
    }
}
