package graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.function.Function;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import analisis.AnalisisClub;
import logica.ClubSeneca;

/*
 * Base de todos los paneles de graficas: arriba van los filtros y en el centro la grafica.
 * Cada panel hijo arma su grafica en crearGrafica() con los datos de AnalisisClub
 */

public abstract class PanelGrafica extends JPanel
{
	protected ClubSeneca club;
	protected AnalisisClub analisis;
	protected JPanel panelFiltros;
	private ChartPanel panelGrafica;

	public PanelGrafica(ClubSeneca club)
	{
		this.club = club;
		this.analisis = new AnalisisClub(club);
		setLayout(new BorderLayout());
		panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		add(panelFiltros, BorderLayout.NORTH);
		panelGrafica = new ChartPanel(null);
		add(panelGrafica, BorderLayout.CENTER);
	}

	/*
	 * Vuelve a cargar los filtros con los datos actuales del club y redibuja la grafica.
	 * Hay que llamarlo cuando cambian los datos (por ejemplo, al abrir la pestana)
	 */

	public abstract void actualizar();

	// Construye la grafica con los filtros seleccionados

	protected abstract JFreeChart crearGrafica();

	protected void redibujar()
	{
		JFreeChart grafica = crearGrafica();
		grafica.getPlot().setBackgroundPaint(Color.WHITE);
		panelGrafica.setChart(grafica);
	}

	/*
	 * Hace que un JComboBox de objetos del dominio muestre el texto que se le indique (por ejemplo, el nombre)
	 */

	protected static <T> void mostrarComo(JComboBox<T> combo, Function<T, String> texto)
	{
		combo.setRenderer(new DefaultListCellRenderer()
		{
			@Override
			@SuppressWarnings("unchecked")
			public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
					boolean seleccionado, boolean foco)
			{
				String mostrar = (valor == null) ? "" : texto.apply((T) valor);
				return super.getListCellRendererComponent(lista, mostrar, indice, seleccionado, foco);
			}
		});
	}
}
