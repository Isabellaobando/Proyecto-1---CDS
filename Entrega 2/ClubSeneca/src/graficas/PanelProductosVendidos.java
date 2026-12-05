package graficas;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import cafeteria.Local;
import logica.ClubSeneca;

/*
 * Grafica extra: los productos mas vendidos (en unidades) de la tienda, la cafeteria o todos los locales,
 * en un rango de fechas. Sirve para decidir que reabastecer y que productos no se venden.
 * Filtros: local, fecha desde, fecha hasta (las fechas vacias no limitan)
 */

public class PanelProductosVendidos extends PanelGrafica
{
	private static final String TODOS = "Todos los locales";
	private static final int MAXIMO_PRODUCTOS = 10;

	private JComboBox<String> comboLocal;
	private JTextField campoDesde;
	private JTextField campoHasta;

	public PanelProductosVendidos(ClubSeneca club)
	{
		super(club);
		comboLocal = new JComboBox<>();
		campoDesde = new JTextField(9);
		campoHasta = new JTextField(9);
		JButton botonAplicar = new JButton("Aplicar");

		panelFiltros.add(new JLabel("Local:"));
		panelFiltros.add(comboLocal);
		panelFiltros.add(new JLabel("Desde (yyyy-MM-dd):"));
		panelFiltros.add(campoDesde);
		panelFiltros.add(new JLabel("Hasta:"));
		panelFiltros.add(campoHasta);
		panelFiltros.add(botonAplicar);

		comboLocal.addActionListener(e -> redibujar());
		botonAplicar.addActionListener(e -> redibujar());
		actualizar();
	}

	@Override
	public void actualizar()
	{
		Object actual = comboLocal.getSelectedItem();
		comboLocal.removeAllItems();
		comboLocal.addItem(TODOS);
		for (Local local : club.getLocales())
		{
			comboLocal.addItem(local.getNombre());
		}
		if (actual != null)
		{
			comboLocal.setSelectedItem(actual);
		}
		redibujar();
	}

	@Override
	protected JFreeChart crearGrafica()
	{
		String local = (String) comboLocal.getSelectedItem();
		String filtroLocal = (local == null || TODOS.equals(local)) ? null : local;
		Date desde = leerFecha(campoDesde);
		Date hasta = leerFecha(campoHasta);

		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		Map<String, Integer> vendidos = analisis.productosMasVendidos(filtroLocal, desde, hasta, MAXIMO_PRODUCTOS);
		for (Map.Entry<String, Integer> entrada : vendidos.entrySet())
		{
			datos.addValue(entrada.getValue(), "Unidades", entrada.getKey());
		}
		String titulo = "Productos mas vendidos - " + (local == null ? TODOS : local);
		JFreeChart grafica = ChartFactory.createBarChart(titulo, "Producto", "Unidades vendidas", datos,
				PlotOrientation.HORIZONTAL, false, true, false);
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setNoDataMessage("No hay ventas en ese rango");
		((NumberAxis) plot.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		return grafica;
	}

	/*
	 * Lee una fecha del campo. Si esta vacio devuelve null (sin limite). Si esta mal escrita, avisa y la ignora
	 */

	private Date leerFecha(JTextField campo)
	{
		String texto = campo.getText().trim();
		if (texto.isEmpty())
		{
			return null;
		}
		SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
		formato.setLenient(false);
		try
		{
			return formato.parse(texto);
		}
		catch (ParseException e)
		{
			JOptionPane.showMessageDialog(this, "Fecha invalida: " + texto + ". Use el formato yyyy-MM-dd.");
			campo.setText("");
			return null;
		}
	}
}
