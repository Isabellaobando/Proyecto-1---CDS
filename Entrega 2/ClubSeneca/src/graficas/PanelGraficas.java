package graficas;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import logica.ClubSeneca;

/*
 * Junta las 4 graficas en pestanas. La interfaz principal solo tiene que agregar este panel.
 * Cada vez que se cambia de pestana, la grafica se actualiza con los datos actuales del club
 */

public class PanelGraficas extends JPanel
{
	private JTabbedPane pestanas;

	public PanelGraficas(ClubSeneca club)
	{
		setLayout(new BorderLayout());
		pestanas = new JTabbedPane();
		pestanas.addTab("Resultados", new PanelResultados(club));
		pestanas.addTab("Estadisticas por jugador", new PanelEstadisticaJugadores(club));
		pestanas.addTab("Asistencia", new PanelAsistencia(club));
		pestanas.addTab("Productos mas vendidos", new PanelProductosVendidos(club));
		pestanas.addChangeListener(e -> actualizar());
		add(pestanas, BorderLayout.CENTER);
	}

	/*
	 * Actualiza la grafica de la pestana que se esta viendo
	 */

	public void actualizar()
	{
		PanelGrafica actual = (PanelGrafica) pestanas.getSelectedComponent();
		if (actual != null)
		{
			actual.actualizar();
		}
	}
}
