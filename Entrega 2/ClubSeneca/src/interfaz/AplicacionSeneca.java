package interfaz;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import logica.ClubSeneca;
import persistencia.PersistenciaClubSeneca;
import usuarios.*;

/** Punto de entrada gráfico de Club Deportivo Séneca. */
public final class AplicacionSeneca {
    private static final Path ARCHIVO_DATOS = Path.of("datos", "club-seneca.dat");
    private AplicacionSeneca() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            configurarUI();
            ClubSeneca club = cargarClub();
            new VentanaLogin(club).setVisible(true);
        });
    }

    private static void configurarUI() {
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("SansSerif", Font.BOLD, 12));
    }

    private static ClubSeneca cargarClub() {
        if (Files.exists(ARCHIVO_DATOS)) {
            try { return PersistenciaClubSeneca.cargar(ARCHIVO_DATOS); }
            catch (IOException | ClassNotFoundException | RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                    "No se pudo cargar la información guardada. Se iniciará un club vacío.\n" + ex.getMessage(),
                    "Aviso de persistencia", JOptionPane.WARNING_MESSAGE);
            }
        }
        return new ClubSeneca();
    }

    static void guardar(ClubSeneca club) {
        try { PersistenciaClubSeneca.guardar(club, ARCHIVO_DATOS); }
        catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo guardar la información:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static Usuario autenticar(ClubSeneca club, String login, String password) {
        for (EmpleadoClub empleado : club.getEmpleados())
            if (empleado.validarCredenciales(login, password)) return empleado;
        for (Jugador jugador : club.getJugadores())
            if (jugador.validarCredenciales(login, password)) return jugador;
        return null;
    }

    static boolean tieneAdministrador(ClubSeneca club) {
        return club.getEmpleados().stream().anyMatch(Administrador.class::isInstance);
    }

    static void crearAdministradorInicial(ClubSeneca club, Component parent) {
        JTextField id = campo(), nombre = campo(), email = campo(), login = campo(), telefono = campo(), fecha = campo(), edad = campo(), codigo = campo();
        JPasswordField password = new JPasswordField(18);
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(12, 12, 12, 12));
        agregar(form, "Identificación", id); agregar(form, "Nombre", nombre); agregar(form, "Correo", email);
        agregar(form, "Usuario", login); agregar(form, "Contraseña", password); agregar(form, "Teléfono", telefono);
        agregar(form, "Nacimiento (yyyy-MM-dd)", fecha); agregar(form, "Edad", edad); agregar(form, "Código empleado", codigo);
        int result = JOptionPane.showConfirmDialog(parent, form, "Configuración inicial · Administrador", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            Date nacimiento = new SimpleDateFormat("yyyy-MM-dd").parse(fecha.getText().trim());
            Administrador admin = new Administrador(Integer.parseInt(id.getText().trim()), nombre.getText().trim(),
                email.getText().trim(), login.getText().trim(), new String(password.getPassword()), telefono.getText().trim(),
                nacimiento, Integer.parseInt(edad.getText().trim()), codigo.getText().trim());
            if (login.getText().isBlank() || new String(password.getPassword()).isBlank()) throw new IllegalArgumentException("Usuario y contraseña son obligatorios.");
            club.agregarEmpleado(admin);
            guardar(club);
            JOptionPane.showMessageDialog(parent, "Administrador creado. Ya puedes iniciar sesión.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "No se pudo crear el administrador. Revisa los datos y usa la fecha yyyy-MM-dd.\n" + ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JTextField campo() { return new JTextField(18); }
    private static void agregar(JPanel p, String label, JComponent c) { p.add(new JLabel(label)); p.add(c); }
}

final class Paleta {
    static final Color NAVY = new Color(20, 43, 69);
    static final Color NAVY_LIGHT = new Color(31, 61, 91);
    static final Color ORANGE = new Color(243, 107, 50);
    static final Color ORANGE_PALE = new Color(255, 239, 231);
    static final Color BG = new Color(244, 246, 249);
    static final Color WHITE = Color.WHITE;
    static final Color INK = new Color(31, 42, 55);
    static final Color MUTED = new Color(119, 130, 144);
    static final Color LINE = new Color(229, 233, 239);
    static final Color SKY = new Color(72, 157, 205);
    private Paleta() { }
}

final class UIClub {
    private UIClub() { }
    static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", style, size)); l.setForeground(color); return l;
    }
    static JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text); b.setFont(new Font("SansSerif", Font.BOLD, 12)); b.setForeground(fg); b.setBackground(bg);
        b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 16, 10, 16)); return b;
    }
    static JPanel card() {
        JPanel p = new JPanel(); p.setBackground(Paleta.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Paleta.LINE), new EmptyBorder(18, 18, 18, 18)));
        return p;
    }
    static JPanel dot(Color color, int size) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) { super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(color); g2.fillOval(0, 0, size, size); g2.dispose(); }
        };
        p.setOpaque(false); p.setPreferredSize(new Dimension(size, size)); p.setMinimumSize(new Dimension(size, size)); return p;
    }
}

final class VentanaLogin extends JFrame {
    private final ClubSeneca club;
    private final JTextField usuario = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    VentanaLogin(ClubSeneca club) {
        this.club = club;
        setTitle("Club Deportivo Séneca · Acceso"); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620); setMinimumSize(new Dimension(760, 540)); setLocationRelativeTo(null);
        if (!AplicacionSeneca.tieneAdministrador(club)) {
            JOptionPane.showMessageDialog(this, "Aún no existe un administrador. Registra la cuenta inicial para comenzar.", "Configuración del club", JOptionPane.INFORMATION_MESSAGE);
            AplicacionSeneca.crearAdministradorInicial(club, this);
        }
        construir();
    }

    private void construir() {
        JPanel root = new JPanel(new GridLayout(1, 2)); root.setBackground(Paleta.WHITE);
        JPanel hero = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Paleta.NAVY_LIGHT, getWidth(), getHeight(), Paleta.NAVY); g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(243,107,50,35)); g2.fill(new Ellipse2D.Double(getWidth()-190, 35, 260, 260));
                g2.setColor(new Color(255,255,255,18)); g2.fill(new Ellipse2D.Double(getWidth()-270, 260, 330, 330));
                g2.setColor(Paleta.ORANGE); g2.fillRoundRect(42, getHeight()-86, 58, 5, 5, 5); g2.dispose();
            }
        };
        hero.setOpaque(false); hero.setBorder(new EmptyBorder(42, 42, 42, 42)); hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        JLabel brand = UIClub.label("SÉNECA  /  CLUB DEPORTIVO", 16, Font.BOLD, Color.WHITE);
        JLabel eyebrow = UIClub.label("DISCIPLINA · EQUIPO · SUPERACIÓN", 10, Font.BOLD, new Color(255,190,158));
        JLabel title = UIClub.label("<html>El deporte<br>nos une.</html>", 43, Font.BOLD, Color.WHITE);
        JLabel sub = UIClub.label("Gestiona tu actividad deportiva,\nconecta con tu equipo y alcanza\nnuevas metas.", 15, Font.PLAIN, new Color(222,232,242));
        hero.add(brand); hero.add(Box.createVerticalGlue()); hero.add(eyebrow); hero.add(Box.createVerticalStrut(14)); hero.add(title); hero.add(Box.createVerticalStrut(20)); hero.add(sub); hero.add(Box.createVerticalGlue());
        JLabel foot = UIClub.label("CLUB DEPORTIVO SÉNECA  ·  PLATAFORMA DE GESTIÓN", 9, Font.BOLD, new Color(185,200,216)); hero.add(foot);

        JPanel form = new JPanel(); form.setBackground(Paleta.WHITE); form.setBorder(new EmptyBorder(58, 52, 48, 52)); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel tag = UIClub.label("BIENVENIDO DE NUEVO", 10, Font.BOLD, Paleta.ORANGE);
        JLabel heading = UIClub.label("Iniciar sesión", 30, Font.BOLD, Paleta.NAVY);
        JLabel intro = UIClub.label("Ingresa con las credenciales de tu cuenta.", 13, Font.PLAIN, Paleta.MUTED);
        form.add(Box.createVerticalGlue()); form.add(tag); form.add(Box.createVerticalStrut(10)); form.add(heading); form.add(Box.createVerticalStrut(8)); form.add(intro); form.add(Box.createVerticalStrut(38));
        form.add(UIClub.label("USUARIO", 10, Font.BOLD, Paleta.INK)); form.add(Box.createVerticalStrut(8)); estilizarCampo(usuario); form.add(usuario); form.add(Box.createVerticalStrut(22));
        form.add(UIClub.label("CONTRASEÑA", 10, Font.BOLD, Paleta.INK)); form.add(Box.createVerticalStrut(8)); estilizarCampo(password); form.add(password); form.add(Box.createVerticalStrut(28));
        JButton entrar = UIClub.button("INGRESAR  →", Paleta.ORANGE, Color.WHITE); entrar.setAlignmentX(Component.LEFT_ALIGNMENT); entrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); form.add(entrar);
        form.add(Box.createVerticalGlue());
        entrar.addActionListener(e -> ingresar()); password.addActionListener(e -> ingresar());
        root.add(hero); root.add(form); setContentPane(root);
    }

    private void estilizarCampo(JComponent c) { c.setFont(new Font("SansSerif", Font.PLAIN, 14)); c.setForeground(Paleta.INK); c.setBackground(new Color(248,249,251)); c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Paleta.LINE), new EmptyBorder(11, 12, 11, 12))); c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44)); c.setAlignmentX(Component.LEFT_ALIGNMENT); }

    private void ingresar() {
        Usuario autenticado = AplicacionSeneca.autenticar(club, usuario.getText().trim(), new String(password.getPassword()));
        if (autenticado == null) {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "No fue posible ingresar", JOptionPane.ERROR_MESSAGE);
            password.setText(""); return;
        }
        AplicacionSeneca.guardar(club); new VentanaPrincipal(club, autenticado).setVisible(true); dispose();
    }
}

final class VentanaPrincipal extends JFrame {
    private final ClubSeneca club;
    private final Usuario usuario;
    private final JPanel contenido = new JPanel(new BorderLayout());
    private final JLabel titulo = new JLabel("INICIO");
    private final java.util.Map<String, JButton> botonesNav = new java.util.LinkedHashMap<>();

    VentanaPrincipal(ClubSeneca club, Usuario usuario) {
        this.club = club; this.usuario = usuario;
        setTitle("Club Deportivo Séneca"); setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 820); setMinimumSize(new Dimension(980, 680)); setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { cerrarSesion(); } });
        construir(); mostrarInicio();
    }

    private void construir() {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(Paleta.BG);
        JPanel top = new JPanel(new BorderLayout(18, 0)); top.setBackground(Paleta.NAVY); top.setBorder(new EmptyBorder(13, 25, 13, 22));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); brand.setOpaque(false);
        JLabel logo = UIClub.label("SÉNECA", 22, Font.BOLD, Color.WHITE); JLabel slash = UIClub.label("  /  ", 17, Font.PLAIN, new Color(137,158,180)); JLabel clubLabel = UIClub.label("CLUB DEPORTIVO", 10, Font.BOLD, new Color(195,208,222));
        brand.add(logo); brand.add(slash); brand.add(clubLabel);
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0)); nav.setOpaque(false);
        for (String item : opcionesRol()) {
            JButton b = new JButton(item); b.setFont(new Font("SansSerif", Font.BOLD, 11)); b.setForeground(new Color(226,234,242)); b.setBackground(Paleta.NAVY); b.setBorder(new EmptyBorder(10, 10, 10, 10)); b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> mostrarModulo(item)); botonesNav.put(item, b); nav.add(b);
        }
        JButton salir = UIClub.button("↪  Salir", new Color(255,255,255,22), Color.WHITE); salir.addActionListener(e -> cerrarSesion());
        top.add(brand, BorderLayout.WEST); top.add(nav, BorderLayout.CENTER); top.add(salir, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout()); header.setOpaque(false); header.setBorder(new EmptyBorder(25, 34, 8, 34));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24)); titulo.setForeground(Paleta.NAVY);
        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0)); userBox.setOpaque(false);
        JLabel avatar = UIClub.label(iniciales(usuario.getNombre()), 12, Font.BOLD, Color.WHITE); avatar.setHorizontalAlignment(SwingConstants.CENTER); avatar.setOpaque(true); avatar.setBackground(Paleta.ORANGE); avatar.setPreferredSize(new Dimension(34,34));
        JPanel userText = new JPanel(); userText.setOpaque(false); userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS)); userText.add(UIClub.label(usuario.getNombre(), 12, Font.BOLD, Paleta.INK)); userText.add(UIClub.label(rol(), 10, Font.PLAIN, Paleta.MUTED));
        userBox.add(avatar); userBox.add(userText); header.add(titulo, BorderLayout.WEST); header.add(userBox, BorderLayout.EAST);
        contenido.setOpaque(false); contenido.setBorder(new EmptyBorder(14, 34, 30, 34));
        JPanel body = new JPanel(new BorderLayout()); body.setOpaque(false); body.add(header, BorderLayout.NORTH); body.add(contenido, BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH); root.add(body, BorderLayout.CENTER); setContentPane(root);
    }

    private String iniciales(String nombre) { if (nombre == null || nombre.isBlank()) return "S"; String[] p = nombre.trim().split("\\s+"); return p.length > 1 ? (p[0].substring(0,1) + p[p.length-1].substring(0,1)).toUpperCase() : p[0].substring(0,1).toUpperCase(); }

    private java.util.List<String> opcionesRol() {
        if (usuario instanceof Administrador) return java.util.List.of("Inicio", "Jugadores", "Equipos", "Deportes", "Entrenamientos", "Instalaciones", "Cafetería", "Competencias", "Estadísticas");
        if (usuario instanceof Entrenador) return java.util.List.of("Inicio", "Entrenamientos", "Jugadores", "Cafetería");
        if (usuario instanceof Fisioterapeuta) return java.util.List.of("Inicio", "Jugadores", "Cafetería");
        if (usuario instanceof Jugador) return java.util.List.of("Inicio", "Mis deportes", "Mis equipos", "Entrenamientos", "Instalaciones", "Cafetería");
        return java.util.List.of("Inicio", "Cafetería");
    }

    private String rol() {
        if (usuario instanceof Administrador) return "Administrador";
        if (usuario instanceof Entrenador) return "Entrenador";
        if (usuario instanceof Fisioterapeuta) return "Fisioterapeuta";
        if (usuario instanceof Jugador) return "Jugador";
        return "Empleado";
    }

    private void seleccionarNav(String seleccionado) {
        botonesNav.forEach((nombre, boton) -> { boolean activo = nombre.equals(seleccionado); boton.setBackground(activo ? Paleta.ORANGE : Paleta.NAVY); boton.setForeground(Color.WHITE); });
    }

    private void mostrarInicio() {
        seleccionarNav("Inicio"); titulo.setText("PANEL GENERAL"); contenido.removeAll();
        JPanel panel = new JPanel(new BorderLayout(0, 20)); panel.setOpaque(false);
        JPanel hero = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Paleta.NAVY_LIGHT, getWidth(), getHeight(), Paleta.NAVY)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(243,107,50,45)); g2.fill(new Ellipse2D.Double(getWidth()-210, -95, 290, 290));
                g2.setColor(new Color(255,255,255,18)); g2.fill(new Ellipse2D.Double(getWidth()-320, 90, 270, 270));
                g2.setColor(Paleta.ORANGE); g2.fillRoundRect(30, getHeight()-24, 74, 5, 5, 5); g2.dispose();
            }
        };
        hero.setOpaque(false); hero.setBorder(new EmptyBorder(28, 34, 30, 34)); hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        JLabel eyebrow = UIClub.label("CLUB DEPORTIVO SÉNECA", 10, Font.BOLD, new Color(255,190,158));
        JLabel h = UIClub.label("El deporte nos une.", 34, Font.BOLD, Color.WHITE);
        JLabel p = UIClub.label("Gestiona tu actividad deportiva y descubre todo lo que ofrece Séneca.", 14, Font.PLAIN, new Color(224,234,244));
        JLabel welcome = UIClub.label("¡Hola, " + primerNombre(usuario.getNombre()) + "!", 12, Font.BOLD, Color.WHITE);
        hero.add(eyebrow); hero.add(Box.createVerticalStrut(9)); hero.add(h); hero.add(Box.createVerticalStrut(8)); hero.add(p); hero.add(Box.createVerticalStrut(16)); hero.add(welcome);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 14)); stats.setOpaque(false);
        tarjeta(stats, "JUGADORES", String.valueOf(club.getJugadores().size()), "Usuarios deportivos", "♙", Paleta.ORANGE);
        tarjeta(stats, "EQUIPOS", String.valueOf(club.getEquipos().size()), "Equipos registrados", "⚑", Paleta.SKY);
        tarjeta(stats, "INSTALACIONES", String.valueOf(club.getInstalaciones().size()), "Espacios deportivos", "⌂", new Color(67,155,120));
        tarjeta(stats, "COMPETENCIAS", String.valueOf(club.getTorneos().size()), "Torneos registrados", "★", new Color(146,111,190));

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0)); lower.setOpaque(false);
        JPanel quick = UIClub.card(); quick.setLayout(new BoxLayout(quick, BoxLayout.Y_AXIS));
        quick.add(UIClub.label("ACCESOS RÁPIDOS", 11, Font.BOLD, Paleta.MUTED)); quick.add(Box.createVerticalStrut(13));
        java.util.List<String> accesos = new java.util.ArrayList<>(opcionesRol());
        accesos.remove("Inicio");
        for (int i = 0; i < Math.min(3, accesos.size()); i++) {
            String acceso = accesos.get(i);
            String detalle = switch (acceso) {
                case "Jugadores", "Mis deportes", "Mis equipos" -> "Consulta tu información deportiva";
                case "Entrenamientos" -> "Revisa las sesiones de entrenamiento";
                case "Instalaciones" -> "Consulta los espacios deportivos";
                case "Cafetería" -> "Consulta los servicios de cafetería";
                default -> "Accede a la información del módulo";
            };
            quick.add(quickRow(acceso, detalle, "→", () -> mostrarModulo(acceso)));
            if (i < Math.min(3, accesos.size()) - 1) quick.add(new JSeparator());
        }
        JPanel summary = UIClub.card(); summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.add(UIClub.label("TU ESPACIO DE GESTIÓN", 11, Font.BOLD, Paleta.MUTED)); summary.add(Box.createVerticalStrut(13));
        summary.add(UIClub.label("Todo el club, en un solo lugar.", 18, Font.BOLD, Paleta.NAVY)); summary.add(Box.createVerticalStrut(8));
        summary.add(UIClub.label("Utiliza la navegación superior para acceder a los módulos habilitados para tu perfil.", 12, Font.PLAIN, Paleta.MUTED)); summary.add(Box.createVerticalGlue());
        JLabel date = UIClub.label(new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy").format(new Date()), 11, Font.BOLD, Paleta.ORANGE); summary.add(date);
        lower.add(quick); lower.add(summary);
        JPanel center = new JPanel(new BorderLayout(0, 17)); center.setOpaque(false); center.add(stats, BorderLayout.NORTH); center.add(lower, BorderLayout.CENTER);
        panel.add(hero, BorderLayout.NORTH); panel.add(center, BorderLayout.CENTER); contenido.add(panel);
        contenido.revalidate(); contenido.repaint();
    }

    private String primerNombre(String nombre) { return nombre == null || nombre.isBlank() ? "bienvenido" : nombre.trim().split("\\s+")[0]; }

    private JPanel quickRow(String name, String description, String arrow, Runnable action) {
        JPanel row = new JPanel(new BorderLayout(12, 0)); row.setOpaque(false); row.setBorder(new EmptyBorder(10, 0, 10, 0));
        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS)); text.add(UIClub.label(name, 13, Font.BOLD, Paleta.INK)); text.add(Box.createVerticalStrut(3)); text.add(UIClub.label(description, 10, Font.PLAIN, Paleta.MUTED));
        JButton b = UIClub.button(arrow, Paleta.ORANGE_PALE, Paleta.ORANGE); b.addActionListener(e -> action.run()); row.add(text, BorderLayout.CENTER); row.add(b, BorderLayout.EAST); return row;
    }

    private void tarjeta(JPanel parent, String label, String value, String desc, String symbol, Color accent) {
        JPanel card = UIClub.card(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); JLabel icon = UIClub.label(symbol, 21, Font.BOLD, accent); top.add(UIClub.label(label, 10, Font.BOLD, Paleta.MUTED), BorderLayout.WEST); top.add(icon, BorderLayout.EAST);
        JLabel v = UIClub.label(value, 31, Font.BOLD, Paleta.NAVY); JLabel d = UIClub.label(desc, 10, Font.PLAIN, Paleta.MUTED);
        card.add(top); card.add(Box.createVerticalStrut(13)); card.add(v); card.add(Box.createVerticalStrut(4)); card.add(d); parent.add(card);
    }

    private void mostrarModulo(String modulo) {
        if (!opcionesRol().contains(modulo)) return;
        if (modulo.equals("Inicio")) { mostrarInicio(); return; }
        seleccionarNav(modulo); titulo.setText(modulo.toUpperCase()); contenido.removeAll();
        JPanel wrap = new JPanel(new BorderLayout(0, 18)); wrap.setOpaque(false);
        JPanel banner = new JPanel(new BorderLayout(15, 0)); banner.setBackground(Paleta.NAVY); banner.setBorder(new EmptyBorder(22, 26, 22, 26));
        JLabel h = UIClub.label(modulo, 24, Font.BOLD, Color.WHITE);
        JLabel eyebrow = UIClub.label("GESTIÓN DEPORTIVA  /  SÉNECA", 9, Font.BOLD, new Color(255,190,158));
        JPanel titles = new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS)); titles.add(eyebrow); titles.add(Box.createVerticalStrut(7)); titles.add(h);
        JLabel accent = UIClub.label("●", 22, Font.BOLD, Paleta.ORANGE); banner.add(titles, BorderLayout.WEST); banner.add(accent, BorderLayout.EAST);
        if (modulo.equals("Estadísticas")) {
            // Las graficas (paquete graficas) se muestran debajo del banner, con los datos actuales del club
            wrap.add(banner, BorderLayout.NORTH); wrap.add(new graficas.PanelGraficas(club), BorderLayout.CENTER); contenido.add(wrap);
            contenido.revalidate(); contenido.repaint();
            return;
        }
        JPanel card = UIClub.card(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        String descripcion = switch (modulo) {
            case "Jugadores" -> "Jugadores registrados en el club: " + club.getJugadores().size();
            case "Equipos" -> "Equipos registrados en el club: " + club.getEquipos().size();
            case "Deportes" -> "Deportes individuales registrados: " + club.getDeportesIndividuales().size();
            case "Entrenamientos" -> "Sesiones de entrenamiento registradas: " + club.getSesionesEntrenamiento().size();
            case "Instalaciones" -> "Instalaciones registradas: " + club.getInstalaciones().size();
            case "Cafetería" -> "Locales registrados: " + club.getLocales().size();
            case "Competencias" -> "Torneos registrados: " + club.getTorneos().size();
            case "Estadísticas" -> "Sección reservada para las visualizaciones estadísticas del proyecto.";
            default -> "Consulta de información asociada a tu cuenta.";
        };
        card.add(UIClub.label("RESUMEN DEL MÓDULO", 10, Font.BOLD, Paleta.ORANGE)); card.add(Box.createVerticalStrut(12));
        card.add(UIClub.label(descripcion, 19, Font.BOLD, Paleta.NAVY)); card.add(Box.createVerticalStrut(10));
        JTextArea note = new JTextArea("La interfaz de este módulo está preparada para conectarse con las operaciones existentes del sistema. No se muestran registros ficticios ni acciones que todavía no estén conectadas a la lógica del club.");
        note.setWrapStyleWord(true); note.setLineWrap(true); note.setEditable(false); note.setOpaque(false); note.setFont(new Font("SansSerif", Font.PLAIN, 12)); note.setForeground(Paleta.MUTED); note.setRows(3); note.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(note); card.add(Box.createVerticalStrut(16));
        JLabel status = UIClub.label("MÓDULO DISPONIBLE · DATOS DEL CLUB", 9, Font.BOLD, new Color(67,155,120)); card.add(status);
        wrap.add(banner, BorderLayout.NORTH); wrap.add(card, BorderLayout.CENTER); contenido.add(wrap);
        contenido.revalidate(); contenido.repaint();
    }

    private void cerrarSesion() {
        AplicacionSeneca.guardar(club); dispose(); new VentanaLogin(club).setVisible(true);
    }
}
