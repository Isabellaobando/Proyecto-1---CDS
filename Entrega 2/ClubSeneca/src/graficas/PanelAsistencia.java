package graficas;

import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import equipos.Equipo;
import logica.ClubSeneca;

/*
 * Grafica de lineas: porcentaje de asistencia del equipo a los entrenamientos, semana por semana.
 * Filtro: equipo
 */

public class PanelAsistencia extends PanelGrafica
{
	private JComboBox<Equipo> comboEquipo;

	public PanelAsistencia(ClubSeneca club)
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
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		for (Map.Entry<String, Double> entrada : analisis.asistenciaPorSemana(equipo).entrySet())
		{
			datos.addValue(entrada.getValue(), "Asistencia", formatoSemana(entrada.getKey()));
		}
		String titulo = "Asistencia a entrenamientos - " + (equipo == null ? "-" : equipo.getNombre());
		JFreeChart grafica = ChartFactory.createLineChart(titulo, "Semana (lunes)", "Asistencia (%)", datos,
				PlotOrientation.VERTICAL, false, true, false);
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setNoDataMessage("No hay entrenamientos con jugadores de este equipo");
		((NumberAxis) plot.getRangeAxis()).setRange(0, 100);
		((LineAndShapeRenderer) plot.getRenderer()).setDefaultShapesVisible(true);
		return grafica;
	}

	/*
	 * Convierte "2026-11-02" en "02/11" para que quepa en el eje
	 */

	private String formatoSemana(String lunes)
	{
		String[] partes = lunes.split("-");
		return partes[2] + "/" + partes[1];
	}
}
