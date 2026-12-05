package graficas;

import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import equipos.Equipo;
import logica.ClubSeneca;
import usuarios.Jugador;

/*
 * Grafica de pastel: victorias, derrotas y empates de un equipo, o de un jugador en los torneos
 * de disciplinas individuales. Filtros: equipo o jugador, y tipo de torneo (para jugadores)
 */

public class PanelResultados extends PanelGrafica
{
	private static final String EQUIPO = "Equipo";
	private static final String JUGADOR = "Jugador";

	private JComboBox<String> comboTipo;
	private JComboBox<Equipo> comboEquipo;
	private JComboBox<Jugador> comboJugador;
	private JComboBox<String> comboTorneo;
	private JLabel etiquetaTorneo;

	public PanelResultados(ClubSeneca club)
	{
		super(club);
		comboTipo = new JComboBox<>(new String[] { EQUIPO, JUGADOR });
		comboEquipo = new JComboBox<>();
		comboJugador = new JComboBox<>();
		comboTorneo = new JComboBox<>(new String[] { "Todos", "Recreativo", "Competitivo" });
		etiquetaTorneo = new JLabel("Tipo de torneo:");
		mostrarComo(comboEquipo, Equipo::getNombre);
		mostrarComo(comboJugador, Jugador::getNombre);

		panelFiltros.add(new JLabel("Ver resultados de:"));
		panelFiltros.add(comboTipo);
		panelFiltros.add(comboEquipo);
		panelFiltros.add(comboJugador);
		panelFiltros.add(etiquetaTorneo);
		panelFiltros.add(comboTorneo);

		comboTipo.addActionListener(e -> cambiarTipo());
		comboEquipo.addActionListener(e -> redibujar());
		comboJugador.addActionListener(e -> redibujar());
		comboTorneo.addActionListener(e -> redibujar());
		actualizar();
	}

	@Override
	public void actualizar()
	{
		Object equipoActual = comboEquipo.getSelectedItem();
		Object jugadorActual = comboJugador.getSelectedItem();
		comboEquipo.removeAllItems();
		for (Equipo equipo : club.getEquipos())
		{
			comboEquipo.addItem(equipo);
		}
		comboJugador.removeAllItems();
		for (Jugador jugador : club.getJugadores())
		{
			comboJugador.addItem(jugador);
		}
		if (equipoActual != null)
		{
			comboEquipo.setSelectedItem(equipoActual);
		}
		if (jugadorActual != null)
		{
			comboJugador.setSelectedItem(jugadorActual);
		}
		cambiarTipo();
	}

	private void cambiarTipo()
	{
		boolean esEquipo = EQUIPO.equals(comboTipo.getSelectedItem());
		comboEquipo.setVisible(esEquipo);
		comboJugador.setVisible(!esEquipo);
		etiquetaTorneo.setVisible(!esEquipo);
		comboTorneo.setVisible(!esEquipo);
		redibujar();
	}

	@Override
	protected JFreeChart crearGrafica()
	{
		Map<String, Integer> resultados;
		String titulo;
		if (EQUIPO.equals(comboTipo.getSelectedItem()))
		{
			Equipo equipo = (Equipo) comboEquipo.getSelectedItem();
			resultados = analisis.resultadosEquipo(equipo);
			titulo = "Resultados de " + (equipo == null ? "-" : equipo.getNombre());
		}
		else
		{
			Jugador jugador = (Jugador) comboJugador.getSelectedItem();
			String tipoTorneo = (String) comboTorneo.getSelectedItem();
			resultados = analisis.resultadosJugador(jugador, "Todos".equals(tipoTorneo) ? null : tipoTorneo);
			titulo = "Resultados de " + (jugador == null ? "-" : jugador.getNombre()) + " en torneos";
		}

		DefaultPieDataset<String> datos = new DefaultPieDataset<>();
		for (Map.Entry<String, Integer> entrada : resultados.entrySet())
		{
			if (entrada.getValue() > 0)
			{
				datos.setValue(entrada.getKey(), entrada.getValue());
			}
		}
		JFreeChart grafica = ChartFactory.createPieChart(titulo, datos, true, true, false);
		@SuppressWarnings("unchecked")
		PiePlot<String> plot = (PiePlot<String>) grafica.getPlot();
		plot.setNoDataMessage("No hay partidos finalizados para mostrar");
		plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
		return grafica;
	}
}
