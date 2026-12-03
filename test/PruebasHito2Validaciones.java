import estructuras.Cola;
import etl.Extract;
import etl.Transform;
import model.DatasetEducativo;
import model.ErrorETL;
import model.RegistroEducativo;
import model.RegistroMatricula;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Locale;

/** Pruebas del Hito 2 usando el esquema real MINEDUC. */
public class PruebasHito2Validaciones {

    private static DatasetEducativo base;
    private static int pasadas;

    public static void main(String[] args) throws Exception {
        base = new Extract().leerMineduc(
                Path.of("data/muestra_30_registros.csv"),
                StandardCharsets.UTF_8,
                ';'
        );

        Transform.ResultadoTransform r = transformar(
                fila(2, "1.5", "15", "0", "0"));

        verificar(
                "Un decimal no se interpreta como entero",
                categoria(r, "FORMATO_NUMERICO")
        );

        r = transformar(fila(2, "1..000", "1000", "0", "0"));

        verificar(
                "Separadores de miles repetidos se rechazan",
                categoria(r, "FORMATO_NUMERICO")
        );

        r = transformar(fila(2, "1.000", "900", "80", "20"));

        verificar(
                "Miles bien agrupados se aceptan",
                r.limpios.tamanio() == 1
                        && r.limpios.obtener(0).getTotalEstudiantes() == 1000
        );

        r = transformar(fila(2, "2147483648", "47", "0", "0"));

        verificar(
                "Un entero fuera de rango se reporta",
                categoria(r, "FORMATO_NUMERICO")
        );

        r = transformar(
                fila(2, "2147483647", "2147483647", "2147483647", "3"));

        verificar(
                "La suma no desborda silenciosamente",
                categoria(r, "INCONSISTENCIA_SUMA")
        );

        r = transformar(fila(2, "47", "48", "-1", "0"));

        verificar(
                "Contadores negativos se rechazan",
                categoria(r, "RANGO_INVALIDO")
        );

        RegistroMatricula invalida = fila(2, "ABC", "47", "0", "0");
        RegistroMatricula valida = fila(3, "47", "47", "0", "0");

        r = transformar(
                invalida,
                valida,
                fila(4, "47", "47", "0", "0")
        );

        verificar(
                "Una fila invalida no bloquea una correccion posterior",
                r.limpios.tamanio() == 1
        );

        verificar(
                "Solo una repeticion valida es duplicada",
                r.frecuenciaErrores.getOrDefault("DUPLICADO", 0) == 1
        );

        verificar(
                "Cada fila tiene un resultado",
                r.procesados == 3
                        && r.descartados == 2
                        && r.procesados == r.descartados + r.limpios.tamanio()
        );

        ErrorETL ultimo = r.errores.desapilar();

        verificar(
                "Pila conserva fila y motivo del ultimo error",
                ultimo.getNumeroFila() == 4
                        && "DUPLICADO".equals(ultimo.getCategoria())
        );

        verificar(
                "La pila devuelve luego el error anterior",
                r.errores.desapilar().getNumeroFila() == 2
        );

        r = transformar();

        verificar(
                "Cola vacia produce cero registros y errores",
                r.procesados == 0
                        && r.limpios.estaVacia()
                        && r.errores.estaVacia()
        );

        Locale anterior = Locale.getDefault();

        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            String[] valores = valoresBase();
            valores[2] = " pichincha ";
            valores[8] = "  INSTITUCION   DE PRUEBA  ";

            r = transformar(
                    new RegistroMatricula(2, base.getEsquema(), valores)
            );

            verificar(
                    "Normalizacion independiente del idioma del equipo",
                    "PICHINCHA".equals(
                            r.limpios.obtener(0).getProvincia())
            );

            verificar(
                    "Normaliza espacios del nombre",
                    "INSTITUCION DE PRUEBA".equals(
                            r.limpios.obtener(0).getNombreInstitucion())
            );
        } finally {
            Locale.setDefault(anterior);
        }

        System.out.println(
                "Pasadas: " + pasadas + " | Fallidas: 0");
    }

    private static String[] valoresBase() {
        String[] valores = new String[23];

        RegistroEducativo original =
                base.getRegistros().obtener(0);

        for (int i = 0; i < valores.length; i++) {
            valores[i] = original.getValor(i);
        }

        return valores;
    }

    private static RegistroMatricula fila(
            long numero,
            String total,
            String promovidos,
            String noPromovidos,
            String abandono) {

        String[] valores = valoresBase();

        valores[19] = total;
        valores[20] = promovidos;
        valores[21] = noPromovidos;
        valores[22] = abandono;

        return new RegistroMatricula(
                numero, base.getEsquema(), valores);
    }

    private static Transform.ResultadoTransform transformar(
            RegistroMatricula... filas) {

        Cola<RegistroEducativo> cola = new Cola<>();

        for (RegistroMatricula fila : filas) {
            cola.encolar(fila);
        }

        Transform.ResultadoTransform resultado =
                new Transform().ejecutarDesdeCola(cola);

        if (!cola.estaVacia()) {
            throw new AssertionError(
                    "Transform debe consumir la cola");
        }

        return resultado;
    }

    private static boolean categoria(
            Transform.ResultadoTransform resultado,
            String categoria) {

        return resultado.descartados == 1
                && resultado.limpios.estaVacia()
                && resultado.errores.tamanio() == 1
                && categoria.equals(
                        resultado.errores.cima().getCategoria());
    }

    private static void verificar(
            String descripcion,
            boolean condicion) {

        if (!condicion) {
            throw new AssertionError(descripcion);
        }

        pasadas++;
        System.out.println("[OK] " + descripcion);
    }
}