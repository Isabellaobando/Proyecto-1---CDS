package graficas;

import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import equipos.Equipo;
import logica.ClubSeneca;

/*
 * Grafica de barras: compara la estadistica principal (goles, puntos o saques segun el deporte)
 * entre los jugadores de un equipo. Filtro: equipo
 */

public class PanelEstadisticaJugadores extends PanelGrafica
{
	private JComboBox<Equipo> comboEquipo;

	public PanelEstadisticaJugadores(ClubSeneca club)
	{
		super(club);
		comboEquipo = new JComboBox<>();
		mostrarComo(comboEquipo, Equipo::getNombre);
		panelFiltros.add(new JLabel("Equipo:"));
		panelFiltros.add(comboEquipo);
		comboEquipo.addActionListener(e -> redibujar());
		actualizar();
	}

	@Override
	public void actualizar()
	{
		Object actual = comboEquipo.getSelectedItem();
		comboEquipo.removeAllItems();
		for (Equipo equipo : club.getEquipos())
		{
			comboEquipo.addItem(equipo);
		}
		if (actual != null)
		{
			comboEquipo.setSelectedItem(actual);
		}
		redibujar();
	}

	@Override
	protected JFreeChart crearGrafica()
	{
		Equipo equipo = (Equipo) comboEquipo.getSelectedItem();
		String estadistica = analisis.nombreEstadistica(equipo);
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		for (Map.Entry<String, Integer> entrada : analisis.estadisticaPorJugador(equipo).entrySet())
		{
			datos.addValue(entrada.getValue(), estadistica, entrada.getKey());
		}
		String titulo = estadistica + " por jugador - " + (equipo == null ? "-" : equipo.getNombre());
		JFreeChart grafica = ChartFactory.createBarChart(titulo, "Jugador", estadistica, datos,
				PlotOrientation.VERTICAL, false, true, false);
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setNoDataMessage("El equipo no tiene jugadores");
		((NumberAxis) plot.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		return grafica;
	}
}
