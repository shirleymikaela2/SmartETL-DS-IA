package ui;

import algoritmos.Busqueda;
import algoritmos.Ordenamiento;
import estructuras.ArbolBST;
import estructuras.Cola;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.ListaSecuencial;
import estructuras.Pila;
import estructuras.Vertice;
import etl.Extract;
import etl.Load;
import etl.Transform;
import ia.AnalizadorIA;
import ia.GeneradorFlujograma;
import model.ErrorETL;
import model.RegistroEducativo;
import model.RegistroLimpio;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Aplicación de escritorio nativa en Java Swing (Java 11+ puro, sin librerías externas)
 * para SmartETL-DS-IA.
 */
public class SmartETLApp extends JFrame {

    private static final Path CARPETA_DATA = Paths.get("data");
    private static final Path CARPETA_OUTPUT = Paths.get("output");

    // Paleta clara (inspirada en la referencia visual)
    private static final Color BG_LIGHT = new Color(244, 246, 251);
    private static final Color SURFACE_LIGHT = Color.WHITE;
    private static final Color SUBTLE_LIGHT = new Color(248, 250, 253);
    private static final Color BORDER_LIGHT = new Color(224, 230, 240);
    private static final Color TEXT_LIGHT = new Color(30, 41, 59);
    private static final Color MUTED_LIGHT = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(91, 132, 215);
    private static final Color PRIMARY_DARK = new Color(73, 114, 196);
    private static final Color SUCCESS = new Color(15, 157, 104);
    private static final Color SUCCESS_BG = new Color(236, 253, 245);
    private static final Color WARN = new Color(180, 83, 9);
    private static final Color WARN_BG = new Color(255, 251, 235);
    private static final Color DANGER = new Color(220, 76, 100);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_CARD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    // Estado del dominio
    private Cola<RegistroEducativo> colaETL;
    private Transform.ResultadoTransform resultadoETL;
    private ArbolBST<RegistroLimpio> bst;
    private Grafo<String> grafo;
    private String primerVerticeGrafo = "ZONA 3";
    private final Set<String> verticesGrafo = new LinkedHashSet<>();
    private final List<String[]> aristasGrafo = new ArrayList<>();

    // Componentes principales
    private JTabbedPane mainTabs;
    private JLabel statusFooterLabel;

    // Pestaña Datos
    private DefaultListModel<String> datasetListModel;
    private JList<String> datasetList;
    private JLabel previewMetaLabel;
    private DefaultTableModel previewTableModel;

    // Pestaña ETL
    private JComboBox<String> etlDatasetCombo;
    private JLabel kpiColaLabel, kpiLimpiosLabel, kpiErroresLabel, kpiCalidadLabel;
    private JLabel etlLogLabel;
    private JTextField limpiosFilterField;
    private DefaultTableModel limpiosTableModel;
    private JTextArea erroresFreqArea;
    private DefaultTableModel erroresTableModel;

    // Pestaña Estructuras
    private JTextField bstLimitField, bstClaveField;
    private JTextField bstInsAnioField, bstInsAmieField, bstInsNombreField, bstInsEstField;
    private JLabel bstNodosLabel, bstAlturaLabel;
    private JTextArea bstResultArea, bstInArea, bstPreArea, bstPostArea, bstMermaidArea;
    private JComboBox<String> busqTipoCombo;
    private JTextField busqValorField;
    private JTextArea busqResultArea;
    private JComboBox<String> ordenCriterioCombo;
    private JTextField ordenLimitField;
    private JTextArea ordenMetricsArea;
    private DefaultTableModel ordenTableModel;

    // Pestaña Grafo
    private JPanel grafoCheckPanel;
    private final List<JCheckBox> territorioChecks = new ArrayList<>();
    private JLabel grafoVerticesBadge, grafoAristasBadge;
    private JTextArea grafoResumenArea;
    private JTextField aristaOrigenField, aristaDestinoField;
    private JTextField conexionesFiltroField;
    private DefaultTableModel conexionesTableModel;
    private JTextField recorridoInicioField;
    private JTextArea bfsArea, dfsArea;
    private JTextField rutaDeField, rutaAField, cicloTerritorioField;
    private JTextArea rutaResultArea, cicloResultArea, grafoMermaidArea;
    private GraphCanvasPanel graphCanvas;

    // Pestaña IA
    private JTextArea iaOutputArea;
    private JTabbedPane mermaidTabs;
    private final Map<String, JTextArea> mermaidAreas = new LinkedHashMap<>();

    public SmartETLApp() {
        super("SmartETL-DS — Aplicación de Escritorio");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);

        mainTabs = new JTabbedPane();
        mainTabs.setFont(FONT_BOLD);
        mainTabs.setBackground(SURFACE_LIGHT);
        mainTabs.setBorder(new EmptyBorder(8, 14, 8, 14));

        mainTabs.addTab("  Datos  ", buildDatosTab());
        mainTabs.addTab("  ETL  ", buildEtlTab());
        mainTabs.addTab("  Estructuras  ", buildEstructurasTab());
        mainTabs.addTab("  Grafo  ", buildGrafoTab());
        mainTabs.addTab("  IA  ", buildIaTab());
        mainTabs.setSelectedIndex(3); // Abre en Grafo como la referencia

        add(mainTabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        cargarListaDatasets();
    }

    // ==================== BARRA SUPERIOR ====================

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.setBackground(SURFACE_LIGHT);
        top.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel iconBadge = new JLabel("ETL", SwingConstants.CENTER);
        iconBadge.setOpaque(true);
        iconBadge.setBackground(PRIMARY);
        iconBadge.setForeground(Color.WHITE);
        iconBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        iconBadge.setPreferredSize(new Dimension(38, 38));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("SmartETL-DS");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_LIGHT);
        JLabel pathLbl = new JLabel(Paths.get("").toAbsolutePath().toString());
        pathLbl.setFont(FONT_SMALL);
        pathLbl.setForeground(MUTED_LIGHT);
        titleBox.add(title);
        titleBox.add(pathLbl);

        left.add(iconBadge);
        left.add(titleBox);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        String apiKey = System.getenv("GEMINI_API_KEY");
        boolean geminiOk = apiKey != null && !apiKey.isBlank();
        JLabel geminiBadge = new JLabel(geminiOk ? "● Gemini · validada" : "● Gemini · modo local");
        geminiBadge.setOpaque(true);
        geminiBadge.setFont(FONT_SMALL);
        geminiBadge.setForeground(geminiOk ? SUCCESS : WARN);
        geminiBadge.setBackground(geminiOk ? SUCCESS_BG : WARN_BG);
        geminiBadge.setBorder(new CompoundBorder(
                new LineBorder(geminiOk ? new Color(167, 243, 208) : new Color(253, 230, 138), 1, true),
                new EmptyBorder(5, 11, 5, 11)
        ));

        JButton btnReporte = createSecondaryButton("Reporte");
        btnReporte.addActionListener(e -> mostrarDialogoReporte());

        right.add(geminiBadge);
        right.add(btnReporte);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(SURFACE_LIGHT);
        bar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
                new EmptyBorder(6, 18, 6, 18)
        ));
        statusFooterLabel = new JLabel("Listo. Selecciona un CSV en Datos o ejecuta el flujo ETL.");
        statusFooterLabel.setFont(FONT_SMALL);
        statusFooterLabel.setForeground(MUTED_LIGHT);
        bar.add(statusFooterLabel, BorderLayout.WEST);
        return bar;
    }

    // ==================== PESTAÑA 1: DATOS ====================

    private JPanel buildDatosTab() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(12, 6, 6, 6));

        JPanel leftCard = createCard("Datasets en data/");
        leftCard.setPreferredSize(new Dimension(320, 0));

        datasetListModel = new DefaultListModel<>();
        datasetList = new JList<>(datasetListModel);
        datasetList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        datasetList.setFont(FONT_BODY);
        JScrollPane listScroll = new JScrollPane(datasetList);
        listScroll.setBorder(new LineBorder(BORDER_LIGHT));

        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnPreview = createSecondaryButton("Ver vista previa CSV");
        btnPreview.addActionListener(e -> cargarVistaPreviaCsv());

        JButton btnRunAll = createPrimaryButton("▶ Ejecutar ETL completo (E → T → L)");
        btnRunAll.addActionListener(e -> {
            String sel = datasetList.getSelectedValue();
            if (sel != null) etlDatasetCombo.setSelectedItem(sel);
            ejecutarEtlCompleto();
            mainTabs.setSelectedIndex(1);
        });

        JButton btnRefresh = createSecondaryButton("↻ Actualizar lista de archivos");
        btnRefresh.addActionListener(e -> cargarListaDatasets());

        btnPanel.add(btnPreview);
        btnPanel.add(btnRunAll);
        btnPanel.add(btnRefresh);

        leftCard.add(listScroll, BorderLayout.CENTER);
        leftCard.add(btnPanel, BorderLayout.SOUTH);

        JPanel rightCard = createCard("Vista previa del CSV");
        previewMetaLabel = new JLabel("Selecciona un archivo en la izquierda y pulsa 'Ver vista previa CSV'.");
        previewMetaLabel.setFont(FONT_SMALL);
        previewMetaLabel.setForeground(MUTED_LIGHT);
        previewMetaLabel.setBorder(new EmptyBorder(0, 0, 8, 0));

        previewTableModel = new DefaultTableModel();
        JTable previewTable = styledTable(previewTableModel);
        previewTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(previewMetaLabel, BorderLayout.NORTH);
        centerWrap.add(new JScrollPane(previewTable), BorderLayout.CENTER);
        rightCard.add(centerWrap, BorderLayout.CENTER);

        root.add(leftCard, BorderLayout.WEST);
        root.add(rightCard, BorderLayout.CENTER);
        return root;
    }

    // ==================== PESTAÑA 2: ETL ====================

    private JPanel buildEtlTab() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(12, 6, 6, 6));

        JPanel topSection = new JPanel(new BorderLayout(10, 10));
        topSection.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiRow.setOpaque(false);
        kpiColaLabel = new JLabel("0");
        kpiLimpiosLabel = new JLabel("0");
        kpiErroresLabel = new JLabel("0");
        kpiCalidadLabel = new JLabel("0%");
        kpiRow.add(createKpiCard("Cola FIFO (Extract)", kpiColaLabel, TEXT_LIGHT));
        kpiRow.add(createKpiCard("Lista Enlazada (Limpios)", kpiLimpiosLabel, PRIMARY));
        kpiRow.add(createKpiCard("Pila LIFO (Errores)", kpiErroresLabel, DANGER));
        kpiRow.add(createKpiCard("Calidad de datos", kpiCalidadLabel, SUCCESS));

        JPanel controlCard = createCard("Pipeline ETL");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        etlDatasetCombo = new JComboBox<>();
        etlDatasetCombo.setPreferredSize(new Dimension(260, 32));
        JButton bExt = createSecondaryButton("1. Extract");
        JButton bTr = createSecondaryButton("2. Transform");
        JButton bLd = createSecondaryButton("3. Load");
        JButton bAll = createPrimaryButton("Ejecutar E → T → L");

        bExt.addActionListener(e -> ejecutarExtract());
        bTr.addActionListener(e -> ejecutarTransform());
        bLd.addActionListener(e -> ejecutarLoad());
        bAll.addActionListener(e -> ejecutarEtlCompleto());

        controls.add(etlDatasetCombo);
        controls.add(bExt);
        controls.add(bTr);
        controls.add(bLd);
        controls.add(bAll);

        etlLogLabel = new JLabel("Listo para ejecutar el flujo ETL.");
        etlLogLabel.setFont(FONT_SMALL);
        etlLogLabel.setForeground(MUTED_LIGHT);
        etlLogLabel.setBorder(new EmptyBorder(6, 4, 0, 0));

        JPanel ctrlBody = new JPanel(new BorderLayout());
        ctrlBody.setOpaque(false);
        ctrlBody.add(controls, BorderLayout.NORTH);
        ctrlBody.add(etlLogLabel, BorderLayout.SOUTH);
        controlCard.add(ctrlBody, BorderLayout.CENTER);

        topSection.add(kpiRow, BorderLayout.NORTH);
        topSection.add(controlCard, BorderLayout.CENTER);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(FONT_BODY);

        // Sub-tab limpios
        JPanel limpiosPanel = createCard(null);
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setOpaque(false);
        limpiosFilterField = new JTextField(28);
        JButton btnFilter = createPrimaryButton("Filtrar");
        btnFilter.addActionListener(e -> refrescarTablaLimpios());
        limpiosFilterField.addActionListener(e -> refrescarTablaLimpios());
        filterBar.add(new JLabel("Buscar (AMIE, institución, provincia):"));
        filterBar.add(limpiosFilterField);
        filterBar.add(btnFilter);

        limpiosTableModel = new DefaultTableModel(
                new Object[]{"Clave", "AMIE", "Institución", "Zona", "Provincia", "Cantón", "Estudiantes", "Promoción %", "Abandono %"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        limpiosPanel.add(filterBar, BorderLayout.NORTH);
        limpiosPanel.add(new JScrollPane(styledTable(limpiosTableModel)), BorderLayout.CENTER);

        // Sub-tab errores
        JPanel erroresPanel = new JPanel(new BorderLayout(10, 10));
        erroresPanel.setBackground(BG_LIGHT);
        erroresFreqArea = styledTextArea(6, 26);
        JPanel freqCard = createCard("Frecuencia por categoría");
        freqCard.setPreferredSize(new Dimension(280, 0));
        freqCard.add(new JScrollPane(erroresFreqArea), BorderLayout.CENTER);

        erroresTableModel = new DefaultTableModel(new Object[]{"Fila", "Referencia", "Categoría", "Detalle"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JPanel errTableCard = createCard("Pila de errores (LIFO — tope primero)");
        errTableCard.add(new JScrollPane(styledTable(erroresTableModel)), BorderLayout.CENTER);

        erroresPanel.add(freqCard, BorderLayout.WEST);
        erroresPanel.add(errTableCard, BorderLayout.CENTER);

        subTabs.addTab("Registros limpios (ListaEnlazada)", limpiosPanel);
        subTabs.addTab("Pila de errores (LIFO)", erroresPanel);

        root.add(topSection, BorderLayout.NORTH);
        root.add(subTabs, BorderLayout.CENTER);
        return root;
    }

    // ==================== PESTAÑA 3: ESTRUCTURAS ====================

    private JPanel buildEstructurasTab() {
        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(FONT_BODY);
        subTabs.setBorder(new EmptyBorder(10, 6, 6, 6));

        subTabs.addTab("Árbol BST", buildBstPanel());
        subTabs.addTab("Búsqueda (Secuencial vs Binaria)", buildBusquedaPanel());
        subTabs.addTab("Ordenamiento (Insertion vs Merge)", buildOrdenamientoPanel());
        return wrapInPanel(subTabs);
    }

    private JPanel buildBstPanel() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(10, 6, 6, 6));

        JPanel left = createCard("Control del Árbol BST");
        left.setPreferredSize(new Dimension(340, 0));
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JPanel limitRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        limitRow.setOpaque(false);
        bstLimitField = new JTextField("200", 8);
        JButton btnBuild = createPrimaryButton("Construir BST");
        btnBuild.addActionListener(e -> construirBst());
        limitRow.add(new JLabel("Límite:"));
        limitRow.add(bstLimitField);
        limitRow.add(btnBuild);

        JPanel statsRow = new JPanel(new GridLayout(1, 2, 8, 0));
        statsRow.setOpaque(false);
        bstNodosLabel = new JLabel("Nodos: 0");
        bstAlturaLabel = new JLabel("Altura: 0");
        bstNodosLabel.setFont(FONT_BOLD);
        bstAlturaLabel.setFont(FONT_BOLD);
        statsRow.add(bstNodosLabel);
        statsRow.add(bstAlturaLabel);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        searchRow.setOpaque(false);
        bstClaveField = new JTextField(14);
        JButton btnSearch = createPrimaryButton("Buscar");
        JButton btnDel = createSecondaryButton("Eliminar");
        btnSearch.addActionListener(e -> buscarEnBst());
        btnDel.addActionListener(e -> eliminarEnBst());
        searchRow.add(bstClaveField);
        searchRow.add(btnSearch);
        searchRow.add(btnDel);

        bstResultArea = styledTextArea(4, 24);

        JPanel insPanel = new JPanel(new GridLayout(5, 2, 6, 6));
        insPanel.setOpaque(false);
        insPanel.setBorder(BorderFactory.createTitledBorder("Insertar nodo manual"));
        bstInsAnioField = new JTextField("2024-2025");
        bstInsAmieField = new JTextField();
        bstInsNombreField = new JTextField();
        bstInsEstField = new JTextField("120");
        JButton btnIns = createSecondaryButton("Insertar en BST");
        btnIns.addActionListener(e -> insertarManualBst());
        insPanel.add(new JLabel("Año lectivo:")); insPanel.add(bstInsAnioField);
        insPanel.add(new JLabel("AMIE:")); insPanel.add(bstInsAmieField);
        insPanel.add(new JLabel("Institución:")); insPanel.add(bstInsNombreField);
        insPanel.add(new JLabel("Estudiantes:")); insPanel.add(bstInsEstField);
        insPanel.add(new JLabel("")); insPanel.add(btnIns);

        form.add(limitRow);
        form.add(Box.createVerticalStrut(6));
        form.add(statsRow);
        form.add(Box.createVerticalStrut(8));
        form.add(searchRow);
        form.add(new JScrollPane(bstResultArea));
        form.add(Box.createVerticalStrut(10));
        form.add(insPanel);
        left.add(form, BorderLayout.CENTER);

        JPanel right = createCard("Recorridos y diagrama Mermaid del BST");
        JPanel travGrid = new JPanel(new GridLayout(1, 3, 8, 0));
        travGrid.setOpaque(false);
        bstInArea = styledTextArea(10, 18);
        bstPreArea = styledTextArea(10, 18);
        bstPostArea = styledTextArea(10, 18);
        travGrid.add(wrapTitled("InOrden", new JScrollPane(bstInArea)));
        travGrid.add(wrapTitled("PreOrden", new JScrollPane(bstPreArea)));
        travGrid.add(wrapTitled("PostOrden", new JScrollPane(bstPostArea)));

        bstMermaidArea = styledTextArea(8, 40);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, travGrid, wrapTitled("Diagrama Mermaid", new JScrollPane(bstMermaidArea)));
        split.setResizeWeight(0.6);
        right.add(split, BorderLayout.CENTER);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildBusquedaPanel() {
        JPanel card = createCard("Comparativa: Búsqueda Secuencial vs Binaria / AMIE");
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);
        busqTipoCombo = new JComboBox<>(new String[]{"Por Clave Única (Secuencial vs Binaria)", "Buscar todos por código AMIE"});
        busqValorField = new JTextField(22);
        JButton btnRun = createPrimaryButton("Comparar búsqueda");
        btnRun.addActionListener(e -> ejecutarBusqueda());
        bar.add(busqTipoCombo);
        bar.add(busqValorField);
        bar.add(btnRun);

        busqResultArea = styledTextArea(16, 60);
        card.add(bar, BorderLayout.NORTH);
        card.add(new JScrollPane(busqResultArea), BorderLayout.CENTER);
        return wrapInPanel(card);
    }

    private JPanel buildOrdenamientoPanel() {
        JPanel card = createCard("Comparativa: Insertion Sort vs Merge Sort");
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);
        ordenCriterioCombo = new JComboBox<>(new String[]{
                "POR_ESTUDIANTES_DESC", "POR_TASA_ABANDONO_DESC", "POR_INSTITUCION", "POR_CLAVE"
        });
        ordenLimitField = new JTextField("300", 6);
        JButton btnRun = createPrimaryButton("Comparar ordenamiento");
        btnRun.addActionListener(e -> ejecutarOrdenamiento());
        bar.add(new JLabel("Criterio:"));
        bar.add(ordenCriterioCombo);
        bar.add(new JLabel("Límite:"));
        bar.add(ordenLimitField);
        bar.add(btnRun);

        ordenMetricsArea = styledTextArea(4, 60);
        ordenTableModel = new DefaultTableModel(new Object[]{"#", "AMIE", "Institución", "Provincia", "Estudiantes", "Abandono %"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(new JScrollPane(ordenMetricsArea), BorderLayout.NORTH);
        center.add(new JScrollPane(styledTable(ordenTableModel)), BorderLayout.CENTER);

        card.add(bar, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return wrapInPanel(card);
    }

    // ==================== PESTAÑA 4: GRAFO (MODELADA COMO LA FOTO) ====================

    private JPanel buildGrafoTab() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(12, 6, 6, 6));

        // Mitad superior: checklist izquierda + resumen derecha
        JPanel topRow = new JPanel(new BorderLayout(14, 0));
        topRow.setOpaque(false);
        topRow.setPreferredSize(new Dimension(0, 290));

        JPanel leftCard = createCard(null);
        leftCard.setPreferredSize(new Dimension(295, 0));

        grafoCheckPanel = new JPanel();
        grafoCheckPanel.setLayout(new BoxLayout(grafoCheckPanel, BoxLayout.Y_AXIS));
        grafoCheckPanel.setBackground(SUBTLE_LIGHT);
        grafoCheckPanel.add(new JLabel("  Ejecuta el ETL para listar provincias."));
        JScrollPane checkScroll = new JScrollPane(grafoCheckPanel);
        checkScroll.setBorder(new LineBorder(BORDER_LIGHT));

        JPanel btnStack = new JPanel(new GridLayout(3, 1, 0, 6));
        btnStack.setOpaque(false);
        btnStack.setBorder(new EmptyBorder(10, 0, 0, 0));
        JButton bSel = createPrimaryButton("▷ Construir seleccionados");
        JButton bAll = createSecondaryButton("↻ Construir todos");
        JButton bClr = createSecondaryButton("× Quitar selección");

        bSel.addActionListener(e -> construirGrafo(true));
        bAll.addActionListener(e -> construirGrafo(false));
        bClr.addActionListener(e -> territorioChecks.forEach(cb -> cb.setSelected(false)));

        btnStack.add(bSel);
        btnStack.add(bAll);
        btnStack.add(bClr);

        leftCard.add(checkScroll, BorderLayout.CENTER);
        leftCard.add(btnStack, BorderLayout.SOUTH);

        JPanel rightCard = createCard(null);
        JPanel topStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topStats.setOpaque(false);
        grafoVerticesBadge = new JLabel("Vértices: 0");
        grafoAristasBadge = new JLabel("Aristas: 0");
        grafoVerticesBadge.setFont(FONT_BOLD);
        grafoAristasBadge.setFont(FONT_BOLD);
        aristaOrigenField = new JTextField(10);
        aristaDestinoField = new JTextField(10);
        JButton btnAddEdge = createSecondaryButton("+ Arista manual");
        btnAddEdge.addActionListener(e -> agregarAristaManual());

        topStats.add(grafoVerticesBadge);
        topStats.add(new JLabel("·"));
        topStats.add(grafoAristasBadge);
        topStats.add(Box.createHorizontalStrut(12));
        topStats.add(new JLabel("De:"));
        topStats.add(aristaOrigenField);
        topStats.add(new JLabel("A:"));
        topStats.add(aristaDestinoField);
        topStats.add(btnAddEdge);

        grafoResumenArea = styledTextArea(10, 40);
        grafoResumenArea.setText("Selecciona provincias a la izquierda y pulsa 'Construir seleccionados' o 'Construir todos' para crear el grafo territorial (Zona -> Provincia -> Cantón -> Parroquia).");

        rightCard.add(topStats, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(grafoResumenArea), BorderLayout.CENTER);

        topRow.add(leftCard, BorderLayout.WEST);
        topRow.add(rightCard, BorderLayout.CENTER);

        // Mitad inferior: sub-pestañas Conexiones | BFS y DFS | Ruta y ciclo | Diagrama y visor
        JTabbedPane grafoSubTabs = new JTabbedPane();
        grafoSubTabs.setFont(FONT_BOLD);

        // 1) Conexiones
        JPanel conCard = createCard(null);
        JPanel conBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        conBar.setOpaque(false);
        conexionesFiltroField = new JTextField(20);
        JButton btnCon = createPrimaryButton("Consultar conexiones");
        btnCon.addActionListener(e -> refrescarConexiones());
        conBar.add(new JLabel("Filtrar vértice:"));
        conBar.add(conexionesFiltroField);
        conBar.add(btnCon);
        conexionesTableModel = new DefaultTableModel(new Object[]{"Vértice", "Grado", "Adyacentes"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        conCard.add(conBar, BorderLayout.NORTH);
        conCard.add(new JScrollPane(styledTable(conexionesTableModel)), BorderLayout.CENTER);

        // 2) BFS y DFS
        JPanel recCard = createCard(null);
        JPanel recBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        recBar.setOpaque(false);
        recorridoInicioField = new JTextField("ZONA 3", 18);
        JButton btnRec = createPrimaryButton("Ejecutar BFS y DFS");
        btnRec.addActionListener(e -> ejecutarRecorridosGrafo());
        recBar.add(new JLabel("Vértice inicial:"));
        recBar.add(recorridoInicioField);
        recBar.add(btnRec);
        bfsArea = styledTextArea(8, 30);
        dfsArea = styledTextArea(8, 30);
        JPanel recSplit = new JPanel(new GridLayout(1, 2, 10, 0));
        recSplit.setOpaque(false);
        recSplit.add(wrapTitled("BFS (Anchura)", new JScrollPane(bfsArea)));
        recSplit.add(wrapTitled("DFS (Profundidad)", new JScrollPane(dfsArea)));
        recCard.add(recBar, BorderLayout.NORTH);
        recCard.add(recSplit, BorderLayout.CENTER);

        // 3) Ruta y ciclo (2 tarjetas lado a lado idénticas a la referencia)
        JPanel rutaCicloPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        rutaCicloPanel.setBackground(BG_LIGHT);
        rutaCicloPanel.setBorder(new EmptyBorder(8, 2, 2, 2));

        JPanel rutaCard = createCard("Ruta más corta (BFS territorial)");
        JPanel rutaForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        rutaForm.setOpaque(false);
        rutaDeField = new JTextField("ZONA 3", 11);
        rutaAField = new JTextField("AMBATO", 11);
        JButton btnRuta = createPrimaryButton("Buscar ruta");
        btnRuta.addActionListener(e -> buscarRutaGrafo());
        rutaForm.add(new JLabel("De:"));
        rutaForm.add(rutaDeField);
        rutaForm.add(new JLabel("A:"));
        rutaForm.add(rutaAField);
        rutaForm.add(btnRuta);
        rutaResultArea = styledTextArea(6, 30);
        rutaResultArea.setText("Ingresa dos vértices y pulsa 'Buscar ruta'.");
        rutaCard.add(rutaForm, BorderLayout.NORTH);
        rutaCard.add(new JScrollPane(rutaResultArea), BorderLayout.CENTER);

        JPanel cicloCard = createCard("Detectar un ciclo en el grafo");
        JPanel cicloForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        cicloForm.setOpaque(false);
        cicloTerritorioField = new JTextField("TUNGURAHUA", 16);
        JButton btnCiclo = createPrimaryButton("Detectar ciclo");
        btnCiclo.addActionListener(e -> detectarCicloGrafo());
        cicloForm.add(new JLabel("Territorio:"));
        cicloForm.add(cicloTerritorioField);
        cicloForm.add(btnCiclo);
        cicloResultArea = styledTextArea(6, 30);
        cicloResultArea.setText("Pulsa 'Detectar ciclo' para comprobar si el grafo contiene ciclos.");
        cicloCard.add(cicloForm, BorderLayout.NORTH);
        cicloCard.add(new JScrollPane(cicloResultArea), BorderLayout.CENTER);

        rutaCicloPanel.add(rutaCard);
        rutaCicloPanel.add(cicloCard);

        // 4) Diagrama y visor
        JPanel visorPanel = new JPanel(new BorderLayout(8, 8));
        visorPanel.setBackground(BG_LIGHT);
        graphCanvas = new GraphCanvasPanel();
        grafoMermaidArea = styledTextArea(6, 40);
        JSplitPane visorSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                wrapTitled("Visor gráfico interactivo", graphCanvas),
                wrapTitled("Diagrama Mermaid (BFS)", new JScrollPane(grafoMermaidArea)));
        visorSplit.setResizeWeight(0.68);
        visorPanel.add(visorSplit, BorderLayout.CENTER);

        grafoSubTabs.addTab("Conexiones", conCard);
        grafoSubTabs.addTab("BFS y DFS", recCard);
        grafoSubTabs.addTab("Ruta y ciclo", rutaCicloPanel);
        grafoSubTabs.addTab("Diagrama y visor", visorPanel);
        grafoSubTabs.setSelectedIndex(2); // Abre en "Ruta y ciclo" como en la foto

        root.add(topRow, BorderLayout.NORTH);
        root.add(grafoSubTabs, BorderLayout.CENTER);
        return root;
    }

    // ==================== PESTAÑA 5: IA ====================

    private JPanel buildIaTab() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(12, 6, 6, 6));

        JPanel actions = new JPanel(new GridLayout(1, 4, 12, 0));
        actions.setOpaque(false);
        JButton bErr = createPrimaryButton("Analizar errores ETL");
        JButton bBst = createPrimaryButton("Explicar Árbol BST");
        JButton bGrafo = createPrimaryButton("Explicar Grafo");
        JButton bFlow = createSecondaryButton("Generar 7 flujogramas Mermaid");

        bErr.addActionListener(e -> ejecutarIa("errores"));
        bBst.addActionListener(e -> ejecutarIa("bst"));
        bGrafo.addActionListener(e -> ejecutarIa("grafo"));
        bFlow.addActionListener(e -> generarFlujogramas());

        actions.add(bErr);
        actions.add(bBst);
        actions.add(bGrafo);
        actions.add(bFlow);

        iaOutputArea = styledTextArea(14, 70);
        iaOutputArea.setText("Ejecuta un análisis de AnalizadorIA (usa Gemini API si GEMINI_API_KEY está configurada, o el motor local de respaldo).");

        mermaidTabs = new JTabbedPane();
        for (String key : List.of("ETL", "Cola", "Pila", "Lista", "BST", "BFS", "DFS")) {
            JTextArea area = styledTextArea(8, 50);
            mermaidAreas.put(key, area);
            mermaidTabs.addTab(key, new JScrollPane(area));
        }

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                wrapTitled("Respuesta de AnalizadorIA", new JScrollPane(iaOutputArea)),
                wrapTitled("Flujogramas Mermaid (output/diagramas/)", mermaidTabs));
        split.setResizeWeight(0.55);

        root.add(actions, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    // ==================== ACCIONES Y LÓGICA ====================

    private void cargarListaDatasets() {
        datasetListModel.clear();
        etlDatasetCombo.removeAllItems();
        if (Files.isDirectory(CARPETA_DATA)) {
            try (Stream<Path> s = Files.list(CARPETA_DATA)) {
                s.filter(Files::isRegularFile)
                 .map(p -> p.getFileName().toString())
                 .filter(n -> n.toLowerCase().endsWith(".csv"))
                 .sorted()
                 .forEach(n -> {
                     datasetListModel.addElement(n);
                     etlDatasetCombo.addItem(n);
                 });
            } catch (IOException ex) {
                mostrarError("No se pudo leer la carpeta data/: " + ex.getMessage());
            }
        }
        if (!datasetListModel.isEmpty()) {
            datasetList.setSelectedIndex(0);
        }
    }

    private void cargarVistaPreviaCsv() {
        String nombre = datasetList.getSelectedValue();
        if (nombre == null) {
            mostrarError("Selecciona un archivo CSV primero.");
            return;
        }
        Path archivo = CARPETA_DATA.resolve(nombre);
        try {
            Extract extract = new Extract();
            char sep = extract.detectarSeparador(archivo, StandardCharsets.UTF_8);
            previewTableModel.setRowCount(0);
            previewTableModel.setColumnCount(0);
            long total = 0;
            try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    total++;
                    if (total == 1) {
                        String clean = line.startsWith("\uFEFF") ? line.substring(1) : line;
                        for (String col : splitCsv(clean, sep)) previewTableModel.addColumn(col);
                    } else if (previewTableModel.getRowCount() < 25) {
                        previewTableModel.addRow(splitCsv(line, sep).toArray());
                    }
                }
            }
            previewMetaLabel.setText(nombre + " · Separador '" + sep + "' · " + Math.max(0, total - 1) + " filas totales (mostrando 25)");
            setStatus("Vista previa cargada: " + nombre);
        } catch (IOException ex) {
            mostrarError("Error al leer CSV: " + ex.getMessage());
        }
    }

    private void ejecutarExtract() {
        String archivo = (String) etlDatasetCombo.getSelectedItem();
        if (archivo == null) { mostrarError("No hay dataset seleccionado."); return; }
        setStatus("Ejecutando Extract sobre " + archivo + "...");
        new SwingWorker<Integer, Void>() {
            long t0 = System.nanoTime();
            @Override protected Integer doInBackground() throws Exception {
                Path p = CARPETA_DATA.resolve(archivo);
                Extract extract = new Extract();
                char sep = extract.detectarSeparador(p, StandardCharsets.UTF_8);
                colaETL = extract.extraerACola(p, StandardCharsets.UTF_8, sep);
                return colaETL.tamanio();
            }
            @Override protected void done() {
                try {
                    int n = get();
                    double ms = (System.nanoTime() - t0) / 1_000_000.0;
                    kpiColaLabel.setText(String.format("%,d", n));
                    etlLogLabel.setText(String.format("Extract listo: %,d registros encolados (%.2f ms).", n, ms));
                    setStatus("Extract completado.");
                } catch (Exception ex) {
                    mostrarError("Error en Extract: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void ejecutarTransform() {
        if (colaETL == null || colaETL.estaVacia()) {
            mostrarError("La cola está vacía. Ejecuta Extract primero.");
            return;
        }
        setStatus("Ejecutando Transform...");
        new SwingWorker<Transform.ResultadoTransform, Void>() {
            long t0 = System.nanoTime();
            @Override protected Transform.ResultadoTransform doInBackground() {
                return new Transform().ejecutarDesdeCola(colaETL);
            }
            @Override protected void done() {
                try {
                    resultadoETL = get();
                    double ms = (System.nanoTime() - t0) / 1_000_000.0;
                    actualizarVistaPostTransform(ms);
                } catch (Exception ex) {
                    mostrarError("Error en Transform: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void ejecutarLoad() {
        if (resultadoETL == null) {
            mostrarError("Ejecuta Transform primero.");
            return;
        }
        setStatus("Exportando resultados en output/...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                Files.createDirectories(CARPETA_OUTPUT);
                new Load().guardarTodo(resultadoETL, CARPETA_OUTPUT);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    etlLogLabel.setText("Load completado: registros_limpios.csv, errores_etl.txt y reporte_etl.txt en output/.");
                    setStatus("Archivos exportados en output/.");
                } catch (Exception ex) {
                    mostrarError("Error en Load: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void ejecutarEtlCompleto() {
        String archivo = (String) etlDatasetCombo.getSelectedItem();
        if (archivo == null) { mostrarError("Selecciona un CSV en data/."); return; }
        setStatus("Ejecutando flujo completo E -> T -> L sobre " + archivo + "...");
        new SwingWorker<Integer, Void>() {
            long t0 = System.nanoTime();
            @Override protected Integer doInBackground() throws Exception {
                Path p = CARPETA_DATA.resolve(archivo);
                Extract extract = new Extract();
                char sep = extract.detectarSeparador(p, StandardCharsets.UTF_8);
                colaETL = extract.extraerACola(p, StandardCharsets.UTF_8, sep);
                int encolados = colaETL.tamanio();
                resultadoETL = new Transform().ejecutarDesdeCola(colaETL);
                Files.createDirectories(CARPETA_OUTPUT);
                new Load().guardarTodo(resultadoETL, CARPETA_OUTPUT);
                return encolados;
            }
            @Override protected void done() {
                try {
                    int enc = get();
                    double ms = (System.nanoTime() - t0) / 1_000_000.0;
                    kpiColaLabel.setText(String.format("%,d", enc));
                    actualizarVistaPostTransform(ms);
                    etlLogLabel.setText(String.format("Flujo E->T->L completo sobre %s (%.2f ms). Exportado en output/.", archivo, ms));
                } catch (Exception ex) {
                    mostrarError("Error en ETL completo: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void actualizarVistaPostTransform(double ms) {
        int limpios = resultadoETL.limpios.tamanio();
        int errores = resultadoETL.errores.tamanio();
        int total = limpios + errores;
        double calidad = total > 0 ? (limpios * 100.0 / total) : 0.0;

        kpiLimpiosLabel.setText(String.format("%,d", limpios));
        kpiErroresLabel.setText(String.format("%,d", errores));
        kpiCalidadLabel.setText(String.format("%.1f%%", calidad));
        etlLogLabel.setText(String.format("Transform listo: %,d limpios, %,d descartados (%.2f ms).", limpios, errores, ms));

        refrescarTablaLimpios();
        refrescarErrores();
        cargarTerritoriosGrafo();
        setStatus("Transform completado.");
    }

    private void refrescarTablaLimpios() {
        limpiosTableModel.setRowCount(0);
        if (resultadoETL == null) return;
        String filtro = limpiosFilterField.getText().trim().toLowerCase();
        int count = 0;
        for (RegistroLimpio r : resultadoETL.limpios) {
            if (!filtro.isEmpty()) {
                String texto = (r.getClaveUnica() + " " + r.getAmie() + " " + r.getNombreInstitucion() + " "
                        + r.getZona() + " " + r.getProvincia() + " " + r.getCanton()).toLowerCase();
                if (!texto.contains(filtro)) continue;
            }
            limpiosTableModel.addRow(new Object[]{
                    r.getClaveUnica(), r.getAmie(), r.getNombreInstitucion(), r.getZona(),
                    r.getProvincia(), r.getCanton(), r.getTotalEstudiantes(),
                    String.format("%.2f%%", r.getTasaPromocion()), String.format("%.2f%%", r.getTasaAbandono())
            });
            if (++count >= 250) break;
        }
    }

    private void refrescarErrores() {
        erroresTableModel.setRowCount(0);
        if (resultadoETL == null) return;
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : resultadoETL.frecuenciaErrores.entrySet()) {
            sb.append(String.format("%-24s : %d%n", e.getKey(), e.getValue()));
        }
        erroresFreqArea.setText(sb.length() > 0 ? sb.toString() : "Sin errores registrados.");

        List<ErrorETL> copia = snapshotPila(resultadoETL.errores);
        int max = Math.min(copia.size(), 250);
        for (int i = 0; i < max; i++) {
            ErrorETL e = copia.get(i);
            erroresTableModel.addRow(new Object[]{e.getNumeroFila(), e.getClaveReferencia(), e.getCategoria(), e.getDetalle()});
        }
    }

    // ==================== BST / BÚSQUEDA / ORDENAMIENTO ====================

    private void construirBst() {
        if (resultadoETL == null || resultadoETL.limpios.estaVacia()) {
            mostrarError("Ejecuta Transform primero.");
            return;
        }
        int limite = parseInt(bstLimitField.getText(), 200);
        long t0 = System.nanoTime();
        bst = new ArbolBST<>(Ordenamiento.POR_CLAVE);
        int count = 0;
        for (RegistroLimpio r : resultadoETL.limpios) {
            if (limite > 0 && count >= limite) break;
            if (bst.insertar(r)) count++;
        }
        double ms = (System.nanoTime() - t0) / 1_000_000.0;
        refrescarVistaBst(String.format("BST construido con %d nodos y altura %d (%.2f ms).", bst.contarNodos(), bst.altura(), ms));
    }

    private void buscarEnBst() {
        if (bst == null || bst.estaVacio()) { mostrarError("Construye el BST primero."); return; }
        RegistroLimpio ref = crearReferenciaPorClave(bstClaveField.getText().trim());
        if (ref == null) { mostrarError("Ingresa una clave o AMIE."); return; }
        ArbolBST.ResultadoBusquedaBST<RegistroLimpio> r = bst.buscarConMetricas(ref);
        if (r.encontrado != null) {
            bstResultArea.setText(String.format("ENCONTRADO: %s (%s)\nComparaciones: %d · Tiempo: %.4f ms",
                    r.encontrado.getNombreInstitucion(), r.encontrado.getClaveUnica(), r.comparaciones, r.tiempoMs));
        } else {
            bstResultArea.setText(String.format("NO ENCONTRADO.\nComparaciones: %d · Tiempo: %.4f ms", r.comparaciones, r.tiempoMs));
        }
    }

    private void eliminarEnBst() {
        if (bst == null || bst.estaVacio()) { mostrarError("Construye el BST primero."); return; }
        String clave = bstClaveField.getText().trim();
        RegistroLimpio ref = crearReferenciaPorClave(clave);
        boolean ok = ref != null && bst.eliminar(ref);
        refrescarVistaBst(ok ? "Nodo eliminado: " + clave : "No se encontró el nodo: " + clave);
    }

    private void insertarManualBst() {
        if (bst == null) bst = new ArbolBST<>(Ordenamiento.POR_CLAVE);
        String amie = bstInsAmieField.getText().trim();
        if (amie.isEmpty()) { mostrarError("El código AMIE es obligatorio."); return; }
        int est = parseInt(bstInsEstField.getText(), 100);
        RegistroLimpio nuevo = new RegistroLimpio(
                bstInsAnioField.getText().trim(), "ZONA 3", "TUNGURAHUA", "AMBATO", "ATOCHA",
                bstInsNombreField.getText().trim().isEmpty() ? "INSTITUCION MANUAL" : bstInsNombreField.getText().trim(),
                amie, "FISCAL", "URBANA", "SIERRA", est, (int) (est * 0.95), (int) (est * 0.03), (int) (est * 0.02)
        );
        boolean ok = bst.insertar(nuevo);
        refrescarVistaBst(ok ? "Insertado: " + nuevo.getClaveUnica() : "La clave ya existía en el BST.");
    }

    private void refrescarVistaBst(String mensaje) {
        bstNodosLabel.setText("Nodos: " + bst.contarNodos());
        bstAlturaLabel.setText("Altura: " + bst.altura());
        bstResultArea.setText(mensaje);
        bstInArea.setText(formatearListaRegistros(bst.inOrden(), 40));
        bstPreArea.setText(formatearListaRegistros(bst.preOrden(), 40));
        bstPostArea.setText(formatearListaRegistros(bst.postOrden(), 40));
        bstMermaidArea.setText(GeneradorFlujograma.generarBST(bst));
    }

    private void ejecutarBusqueda() {
        if (resultadoETL == null || resultadoETL.limpios.estaVacia()) { mostrarError("Ejecuta Transform primero."); return; }
        String val = busqValorField.getText().trim();
        if (val.isEmpty()) { mostrarError("Ingresa un valor a buscar."); return; }

        if (busqTipoCombo.getSelectedIndex() == 1) {
            long t0 = System.nanoTime();
            ListaEnlazada<RegistroLimpio> hallados = Busqueda.buscarTodosPorAmie(resultadoETL.limpios, val);
            double ms = (System.nanoTime() - t0) / 1_000_000.0;
            StringBuilder sb = new StringBuilder(String.format("Coincidencias para AMIE '%s': %d (%.3f ms)\n\n", val, hallados.tamanio(), ms));
            for (RegistroLimpio r : hallados) {
                sb.append("• ").append(r.getClaveUnica()).append(" — ").append(r.getNombreInstitucion())
                  .append(" (").append(r.getProvincia()).append(", ").append(r.getTotalEstudiantes()).append(" est.)\n");
            }
            busqResultArea.setText(sb.toString());
        } else {
            Busqueda.ResultadoBusqueda sec = Busqueda.secuencialPorClave(resultadoETL.limpios, val);
            ListaSecuencial<RegistroLimpio> seq = Ordenamiento.aListaSecuencial(resultadoETL.limpios, resultadoETL.limpios.tamanio());
            Ordenamiento.mergeSort(seq, Ordenamiento.POR_CLAVE);
            Busqueda.ResultadoBusqueda bin = Busqueda.binariaPorClave(seq, val);

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Búsqueda Secuencial O(n)   -> Encontrado: %s | Comparaciones: %d | Tiempo: %.4f ms%n",
                    sec.encontrado != null ? "SÍ" : "NO", sec.comparaciones, sec.tiempoMs));
            sb.append(String.format("Búsqueda Binaria O(log n)  -> Encontrado: %s | Comparaciones: %d | Tiempo: %.4f ms%n",
                    bin.encontrado != null ? "SÍ" : "NO", bin.comparaciones, bin.tiempoMs));
            if (sec.encontrado != null) {
                RegistroLimpio r = sec.encontrado;
                sb.append("\nRegistro encontrado:\n")
                  .append("  Institución : ").append(r.getNombreInstitucion()).append("\n")
                  .append("  Ubicación   : ").append(r.getZona()).append(" / ").append(r.getProvincia()).append(" / ").append(r.getCanton()).append("\n")
                  .append("  Estudiantes : ").append(r.getTotalEstudiantes()).append(" (Abandono: ").append(String.format("%.2f%%", r.getTasaAbandono())).append(")\n");
            }
            busqResultArea.setText(sb.toString());
        }
    }

    private void ejecutarOrdenamiento() {
        if (resultadoETL == null || resultadoETL.limpios.estaVacia()) { mostrarError("Ejecuta Transform primero."); return; }
        String crit = (String) ordenCriterioCombo.getSelectedItem();
        int limite = Math.min(5000, Math.max(5, parseInt(ordenLimitField.getText(), 300)));
        Comparator<RegistroLimpio> comp = resolverComparador(crit);

        ListaSecuencial<RegistroLimpio> c1 = Ordenamiento.aListaSecuencial(resultadoETL.limpios, limite);
        ListaSecuencial<RegistroLimpio> c2 = Ordenamiento.aListaSecuencial(resultadoETL.limpios, limite);
        Ordenamiento.MetricasOrden mIns = Ordenamiento.insertionSort(c1, comp);
        Ordenamiento.MetricasOrden mMerge = Ordenamiento.mergeSort(c2, comp);

        ordenMetricsArea.setText(String.format(
                "%-15s | Elementos: %d | Comparaciones: %,d | Tiempo: %.3f ms%n" +
                "%-15s | Elementos: %d | Comparaciones: %,d | Tiempo: %.3f ms",
                mIns.algoritmo, mIns.elementos, mIns.comparaciones, mIns.tiempoMs,
                mMerge.algoritmo, mMerge.elementos, mMerge.comparaciones, mMerge.tiempoMs
        ));

        ordenTableModel.setRowCount(0);
        int max = Math.min(50, c2.tamanio());
        for (int i = 0; i < max; i++) {
            RegistroLimpio r = c2.obtener(i);
            ordenTableModel.addRow(new Object[]{
                    i + 1, r.getAmie(), r.getNombreInstitucion(), r.getProvincia(),
                    r.getTotalEstudiantes(), String.format("%.2f%%", r.getTasaAbandono())
            });
        }
    }

    // ==================== GRAFO TERRITORIAL ====================

    private void cargarTerritoriosGrafo() {
        grafoCheckPanel.removeAll();
        territorioChecks.clear();
        if (resultadoETL == null) return;
        Set<String> provincias = new TreeSet<>();
        for (RegistroLimpio r : resultadoETL.limpios) {
            if (r.getProvincia() != null && !r.getProvincia().isBlank()) provincias.add(r.getProvincia().trim());
        }
        for (String p : provincias) {
            JCheckBox cb = new JCheckBox(p);
            cb.setOpaque(false);
            cb.setFont(FONT_BODY);
            cb.setBorder(new EmptyBorder(4, 8, 4, 8));
            territorioChecks.add(cb);
            grafoCheckPanel.add(cb);
        }
        grafoCheckPanel.revalidate();
        grafoCheckPanel.repaint();
    }

    private void construirGrafo(boolean soloSeleccionados) {
        if (resultadoETL == null || resultadoETL.limpios.estaVacia()) {
            mostrarError("Ejecuta el ETL primero para construir el grafo.");
            return;
        }
        Set<String> filtro = new LinkedHashSet<>();
        if (soloSeleccionados) {
            for (JCheckBox cb : territorioChecks) {
                if (cb.isSelected()) filtro.add(cb.getText().trim().toUpperCase());
            }
            if (filtro.isEmpty()) {
                mostrarError("Marca al menos una provincia o usa 'Construir todos'.");
                return;
            }
        }

        grafo = new Grafo<>();
        verticesGrafo.clear();
        aristasGrafo.clear();
        primerVerticeGrafo = null;

        Set<String> aristasUnicas = new LinkedHashSet<>();
        Map<String, Set<String>> cantPorProv = new LinkedHashMap<>();
        Map<String, Set<String>> parrPorProv = new LinkedHashMap<>();
        Map<String, Integer> regPorProv = new LinkedHashMap<>();

        for (RegistroLimpio r : resultadoETL.limpios) {
            String z = clean(r.getZona(), "SIN ZONA");
            String p = clean(r.getProvincia(), "SIN PROVINCIA");
            String c = clean(r.getCanton(), "SIN CANTON");
            String pa = clean(r.getParroquia(), "SIN PARROQUIA");
            if (!filtro.isEmpty() && !filtro.contains(p.toUpperCase()) && !filtro.contains(z.toUpperCase())) continue;

            if (primerVerticeGrafo == null) primerVerticeGrafo = z;
            addEdgeTracked(z, p, aristasUnicas);
            addEdgeTracked(p, c, aristasUnicas);
            addEdgeTracked(c, pa, aristasUnicas);

            cantPorProv.computeIfAbsent(p, k -> new LinkedHashSet<>()).add(c);
            parrPorProv.computeIfAbsent(p, k -> new LinkedHashSet<>()).add(pa);
            regPorProv.merge(p, 1, Integer::sum);
        }
        if (primerVerticeGrafo == null) primerVerticeGrafo = "ZONA 3";

        StringBuilder sb = new StringBuilder();
        for (String p : cantPorProv.keySet()) {
            sb.append(String.format("%s: %d cantones · %d parroquias · %d registros%n",
                    p, cantPorProv.get(p).size(), parrPorProv.get(p).size(), regPorProv.getOrDefault(p, 0)));
        }
        grafoResumenArea.setText(sb.length() > 0 ? sb.toString() : "Sin nodos coincidentes.");
        grafoVerticesBadge.setText("Vértices: " + grafo.contarVertices());
        grafoAristasBadge.setText("Aristas: " + grafo.contarAristas());

        recorridoInicioField.setText(primerVerticeGrafo);
        rutaDeField.setText(primerVerticeGrafo);
        List<String> nodosList = new ArrayList<>(verticesGrafo);
        if (nodosList.size() > 2) rutaAField.setText(nodosList.get(Math.min(2, nodosList.size() - 1)));

        grafoMermaidArea.setText(GeneradorFlujograma.generarBFS(grafo, primerVerticeGrafo));
        graphCanvas.setGraphData(nodosList, aristasGrafo);
        refrescarConexiones();
        setStatus("Grafo territorial construido (" + grafo.contarVertices() + " vértices, " + grafo.contarAristas() + " aristas).");
    }

    private void agregarAristaManual() {
        if (grafo == null) grafo = new Grafo<>();
        String o = aristaOrigenField.getText().trim();
        String d = aristaDestinoField.getText().trim();
        if (o.isEmpty()) { mostrarError("Indica al menos el vértice origen."); return; }
        grafo.agregarVertice(o);
        verticesGrafo.add(o);
        if (!d.isEmpty()) {
            grafo.agregarVertice(d);
            verticesGrafo.add(d);
            grafo.agregarArista(o, d);
            aristasGrafo.add(new String[]{o, d});
        }
        grafoVerticesBadge.setText("Vértices: " + grafo.contarVertices());
        grafoAristasBadge.setText("Aristas: " + grafo.contarAristas());
        graphCanvas.setGraphData(new ArrayList<>(verticesGrafo), aristasGrafo);
        refrescarConexiones();
        setStatus("Arista agregada: " + o + (d.isEmpty() ? "" : " -> " + d));
    }

    private void refrescarConexiones() {
        conexionesTableModel.setRowCount(0);
        if (grafo == null) return;
        String filtro = conexionesFiltroField.getText().trim().toLowerCase();
        int count = 0;
        for (String vName : verticesGrafo) {
            if (!filtro.isEmpty() && !vName.toLowerCase().contains(filtro)) continue;
            Vertice<String> v = grafo.buscarVertice(vName);
            if (v == null) continue;
            List<String> ady = new ArrayList<>();
            for (Vertice<String> dest : v.adyacentes) ady.add(dest.dato);
            conexionesTableModel.addRow(new Object[]{v.dato, ady.size(), String.join(", ", ady)});
            if (++count >= 200) break;
        }
    }

    private void ejecutarRecorridosGrafo() {
        if (grafo == null || grafo.contarVertices() == 0) { mostrarError("Construye el grafo primero."); return; }
        String ini = recorridoInicioField.getText().trim();
        if (grafo.buscarVertice(ini) == null) { mostrarError("El vértice '" + ini + "' no existe en el grafo."); return; }

        long t0 = System.nanoTime();
        ListaEnlazada<String> bfs = grafo.bfs(ini);
        double bfsMs = (System.nanoTime() - t0) / 1_000_000.0;

        long t1 = System.nanoTime();
        ListaEnlazada<String> dfs = grafo.dfs(ini);
        double dfsMs = (System.nanoTime() - t1) / 1_000_000.0;

        bfsArea.setText(String.format("Total: %d nodos (%.3f ms)\n\n%s", bfs.tamanio(), bfsMs, unirLista(bfs, 200)));
        dfsArea.setText(String.format("Total: %d nodos (%.3f ms)\n\n%s", dfs.tamanio(), dfsMs, unirLista(dfs, 200)));
    }

    private void buscarRutaGrafo() {
        if (grafo == null || grafo.contarVertices() == 0) { mostrarError("Construye el grafo primero."); return; }
        String de = rutaDeField.getText().trim();
        String a = rutaAField.getText().trim();
        if (de.isEmpty() || a.isEmpty()) { mostrarError("Ingresa los vértices De y A."); return; }
        boolean existe = grafo.existeRuta(de, a);
        ListaEnlazada<String> ruta = grafo.buscarRutaBFS(de, a);
        if (existe && !ruta.estaVacia()) {
            List<String> pasos = new ArrayList<>();
            for (String s : ruta) pasos.add(s);
            rutaResultArea.setText("Ruta más corta (" + Math.max(0, pasos.size() - 1) + " saltos):\n\n" + String.join("  →  ", pasos));
        } else {
            rutaResultArea.setText("No existe una ruta dirigida desde '" + de + "' hasta '" + a + "'.");
        }
    }

    private void detectarCicloGrafo() {
        if (grafo == null || grafo.contarVertices() == 0) { mostrarError("Construye el grafo primero."); return; }
        boolean tiene = grafo.tieneCiclos();
        String terr = cicloTerritorioField.getText().trim();
        cicloResultArea.setText((tiene ? "CICLO DETECTADO" : "SIN CICLOS DETECTADOS")
                + "\nContexto: " + (terr.isEmpty() ? "Grafo completo" : terr)
                + "\n" + (tiene
                ? "Se encontró al menos un ciclo en las aristas actuales."
                : "La estructura territorial es acíclica (Zona -> Provincia -> Cantón -> Parroquia)."));
    }

    // ==================== IA Y REPORTE ====================

    private void ejecutarIa(String modo) {
        iaOutputArea.setText("Consultando AnalizadorIA...");
        setStatus("Ejecutando análisis IA (" + modo + ")...");
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() {
                switch (modo) {
                    case "errores":
                        if (resultadoETL == null) throw new IllegalStateException("Ejecuta Transform primero.");
                        return AnalizadorIA.analizarErroresETL(resultadoETL);
                    case "bst":
                        if (bst == null || bst.estaVacio()) throw new IllegalStateException("Construye el BST primero.");
                        return AnalizadorIA.explicarBST(bst);
                    default:
                        if (grafo == null || grafo.contarVertices() == 0) throw new IllegalStateException("Construye el Grafo primero.");
                        return AnalizadorIA.explicarGrafo(grafo);
                }
            }
            @Override protected void done() {
                try {
                    iaOutputArea.setText(get());
                    iaOutputArea.setCaretPosition(0);
                    setStatus("Análisis IA completado.");
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    iaOutputArea.setText("Aviso: " + msg);
                    mostrarError(msg);
                }
            }
        }.execute();
    }

    private void generarFlujogramas() {
        try {
            Path dir = CARPETA_OUTPUT.resolve("diagramas");
            Files.createDirectories(dir);
            if (resultadoETL != null && bst != null && grafo != null) {
                GeneradorFlujograma.generarTodos(resultadoETL, bst, grafo, primerVerticeGrafo, dir);
            }
            mermaidAreas.get("ETL").setText(resultadoETL != null ? GeneradorFlujograma.generarETL(resultadoETL) : "Ejecuta ETL primero.");
            mermaidAreas.get("Cola").setText(GeneradorFlujograma.generarCola());
            mermaidAreas.get("Pila").setText(GeneradorFlujograma.generarPila());
            mermaidAreas.get("Lista").setText(GeneradorFlujograma.generarLista());
            mermaidAreas.get("BST").setText(bst != null ? GeneradorFlujograma.generarBST(bst) : "Construye el BST primero.");
            mermaidAreas.get("BFS").setText(grafo != null ? GeneradorFlujograma.generarBFS(grafo, primerVerticeGrafo) : "Construye el Grafo primero.");
            mermaidAreas.get("DFS").setText(grafo != null ? GeneradorFlujograma.generarDFS(grafo, primerVerticeGrafo) : "Construye el Grafo primero.");
            setStatus("Flujogramas Mermaid generados en output/diagramas/.");
        } catch (IOException ex) {
            mostrarError("Error al generar flujogramas: " + ex.getMessage());
        }
    }

    private void mostrarDialogoReporte() {
        try {
            Path rep = CARPETA_OUTPUT.resolve("reporte_etl.txt");
            if (!Files.exists(rep) && resultadoETL != null) {
                Files.createDirectories(CARPETA_OUTPUT);
                new Load().guardarReporte(resultadoETL, rep);
            }
            if (!Files.exists(rep)) {
                mostrarError("Aún no existe output/reporte_etl.txt. Ejecuta el ETL primero.");
                return;
            }
            String contenido = Files.readString(rep, StandardCharsets.UTF_8);
            JDialog dlg = new JDialog(this, "Reporte ETL — output/reporte_etl.txt", true);
            dlg.setSize(720, 520);
            dlg.setLocationRelativeTo(this);
            JTextArea area = styledTextArea(24, 70);
            area.setText(contenido);
            area.setCaretPosition(0);

            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnSave = createPrimaryButton("Guardar copia...");
            btnSave.addActionListener(ev -> {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(Paths.get("reporte_etl.txt").toFile());
                if (fc.showSaveDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    try {
                        Files.writeString(fc.getSelectedFile().toPath(), contenido, StandardCharsets.UTF_8);
                    } catch (IOException ioEx) {
                        mostrarError(ioEx.getMessage());
                    }
                }
            });
            JButton btnClose = createSecondaryButton("Cerrar");
            btnClose.addActionListener(ev -> dlg.dispose());
            south.add(btnSave);
            south.add(btnClose);

            dlg.add(new JScrollPane(area), BorderLayout.CENTER);
            dlg.add(south, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (IOException ex) {
            mostrarError("No se pudo abrir el reporte: " + ex.getMessage());
        }
    }

    // ==================== VISOR GRÁFICO 2D DEL GRAFO ====================

    private static class GraphCanvasPanel extends JPanel {
        private List<String> nodos = new ArrayList<>();
        private List<String[]> aristas = new ArrayList<>();

        GraphCanvasPanel() {
            setBackground(SUBTLE_LIGHT);
        }

        void setGraphData(List<String> nodos, List<String[]> aristas) {
            this.nodos = nodos != null ? new ArrayList<>(nodos) : new ArrayList<>();
            this.aristas = aristas != null ? new ArrayList<>(aristas) : new ArrayList<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int max = Math.min(nodos.size(), 42);
            if (max == 0) {
                g2.setColor(MUTED_LIGHT);
                g2.setFont(FONT_BODY);
                g2.drawString("Construye el grafo para visualizar sus vértices y aristas aquí.", 24, getHeight() / 2);
                g2.dispose();
                return;
            }

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            double rx1 = Math.max(80, getWidth() * 0.22);
            double ry1 = Math.max(55, getHeight() * 0.22);
            double rx2 = Math.max(140, getWidth() * 0.40);
            double ry2 = Math.max(95, getHeight() * 0.40);

            Map<String, int[]> pos = new LinkedHashMap<>();
            List<String> subset = nodos.subList(0, max);
            for (int i = 0; i < max; i++) {
                int x, y;
                if (i == 0) {
                    x = cx; y = cy;
                } else if (i < 10) {
                    double ang = (2 * Math.PI * (i - 1)) / Math.min(9, max - 1) - Math.PI / 2;
                    x = (int) (cx + rx1 * Math.cos(ang));
                    y = (int) (cy + ry1 * Math.sin(ang));
                } else {
                    double ang = (2 * Math.PI * (i - 10)) / Math.max(1, max - 10) - Math.PI / 2;
                    x = (int) (cx + rx2 * Math.cos(ang));
                    y = (int) (cy + ry2 * Math.sin(ang));
                }
                pos.put(subset.get(i), new int[]{x, y});
            }

            g2.setColor(new Color(148, 163, 184, 150));
            for (String[] e : aristas) {
                int[] a = pos.get(e[0]);
                int[] b = pos.get(e[1]);
                if (a != null && b != null) g2.drawLine(a[0], a[1], b[0], b[1]);
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i < max; i++) {
                String name = subset.get(i);
                int[] p = pos.get(name);
                int r = (i == 0) ? 10 : 7;
                g2.setColor(i == 0 ? PRIMARY_DARK : PRIMARY);
                g2.fillOval(p[0] - r, p[1] - r, r * 2, r * 2);
                g2.setColor(Color.WHITE);
                g2.drawOval(p[0] - r, p[1] - r, r * 2, r * 2);

                String label = name.length() > 14 ? name.substring(0, 13) + "…" : name;
                g2.setColor(TEXT_LIGHT);
                g2.drawString(label, p[0] - (label.length() * 3), p[1] + r + 13);
            }
            g2.dispose();
        }
    }

    // ==================== HELPERS DE UI Y DATOS ====================

    private JPanel createCard(String title) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(SURFACE_LIGHT);
        p.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));
        if (title != null && !title.isBlank()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(FONT_CARD);
            lbl.setForeground(TEXT_LIGHT);
            p.add(lbl, BorderLayout.NORTH);
        }
        return p;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(SURFACE_LIGHT);
        p.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));
        JLabel l = new JLabel(label);
        l.setFont(FONT_SMALL);
        l.setForeground(MUTED_LIGHT);
        valueLabel.setFont(FONT_KPI);
        valueLabel.setForeground(accent);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(valueLabel);
        return p;
    }

    private JButton createPrimaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_BOLD);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton createSecondaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(SURFACE_LIGHT);
        b.setForeground(TEXT_LIGHT);
        b.setFont(FONT_BODY);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(7, 13, 7, 13)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(FONT_BODY);
        t.setRowHeight(24);
        t.getTableHeader().setFont(FONT_BOLD);
        t.setGridColor(BORDER_LIGHT);
        return t;
    }

    private JTextArea styledTextArea(int rows, int cols) {
        JTextArea a = new JTextArea(rows, cols);
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(FONT_MONO);
        a.setBackground(SUBTLE_LIGHT);
        a.setForeground(TEXT_LIGHT);
        a.setBorder(new EmptyBorder(8, 10, 8, 10));
        return a;
    }

    private JPanel wrapTitled(String title, Component comp) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(FONT_BOLD);
        l.setForeground(MUTED_LIGHT);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel wrapInPanel(Component c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_LIGHT);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void addEdgeTracked(String o, String d, Set<String> seen) {
        grafo.agregarVertice(o);
        grafo.agregarVertice(d);
        verticesGrafo.add(o);
        verticesGrafo.add(d);
        if (seen.add(o + "->" + d)) {
            grafo.agregarArista(o, d);
            aristasGrafo.add(new String[]{o, d});
        }
    }

    private List<ErrorETL> snapshotPila(Pila<ErrorETL> pila) {
        List<ErrorETL> temp = new ArrayList<>();
        while (!pila.estaVacia()) temp.add(pila.desapilar());
        for (int i = temp.size() - 1; i >= 0; i--) pila.apilar(temp.get(i));
        return temp;
    }

    private RegistroLimpio crearReferenciaPorClave(String clave) {
        if (clave == null || clave.isBlank()) return null;
        if (resultadoETL != null) {
            for (RegistroLimpio r : resultadoETL.limpios) {
                if (r.getClaveUnica().equalsIgnoreCase(clave) || r.getAmie().equalsIgnoreCase(clave)) return r;
            }
        }
        String anio = "";
        String amie = clave;
        if (clave.contains("|")) {
            String[] p = clave.split("\\|", 2);
            if (p[0].matches("\\d{4}.*")) { anio = p[0].trim(); amie = p[1].trim(); }
            else { amie = p[0].trim(); anio = p[1].trim(); }
        }
        return new RegistroLimpio(anio, "", "", "", "", "", amie, "", "", "", 0, 0, 0, 0);
    }

    private Comparator<RegistroLimpio> resolverComparador(String c) {
        if ("POR_CLAVE".equals(c)) return Ordenamiento.POR_CLAVE;
        if ("POR_TASA_ABANDONO_DESC".equals(c)) return Ordenamiento.POR_TASA_ABANDONO_DESC;
        if ("POR_INSTITUCION".equals(c)) return Ordenamiento.POR_INSTITUCION;
        return Ordenamiento.POR_ESTUDIANTES_DESC;
    }

    private String formatearListaRegistros(ListaEnlazada<RegistroLimpio> lista, int max) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (RegistroLimpio r : lista) {
            sb.append(++i).append(". ").append(r.getClaveUnica()).append(" (").append(r.getNombreInstitucion()).append(")\n");
            if (i >= max) break;
        }
        return sb.toString();
    }

    private String unirLista(ListaEnlazada<String> lista, int max) {
        List<String> out = new ArrayList<>();
        for (String s : lista) {
            out.add(s);
            if (out.size() >= max) break;
        }
        return String.join(" → ", out);
    }

    private List<String> splitCsv(String line, char sep) {
        List<String> cols = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') inQ = !inQ;
            else if (c == sep && !inQ) { cols.add(sb.toString().trim()); sb.setLength(0); }
            else sb.append(c);
        }
        cols.add(sb.toString().trim());
        return cols;
    }

    private String clean(String s, String def) { return (s == null || s.isBlank()) ? def : s.trim(); }
    private int parseInt(String s, int def) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; } }
    private void setStatus(String msg) { statusFooterLabel.setText(msg); }
    private void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "SmartETL-DS", JOptionPane.WARNING_MESSAGE); }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new SmartETLApp().setVisible(true));
    }
}
