package analisis;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import cafeteria.Local;
import cafeteria.Producto;
import cafeteria.Venta;
import competencias.EncuentroTorneo;
import competencias.ParticipacionEnPartido;
import competencias.Partido;
import competencias.Torneo;
import competencias.TorneoCompetitivo;
import competencias.TorneoRecreativo;
import deportes.Baloncesto;
import deportes.DeporteGrupal;
import deportes.Futbol;
import entrenamientos.SesionEntrenamiento;
import equipos.Equipo;
import equipos.InscripcionEquipo;
import estadistica.Estadisticas;
import estadistica.EstadisticasBaloncesto;
import estadistica.EstadisticasFutbol;
import estadistica.EstadisticasVoleibol;
import logica.ClubSeneca;
import usuarios.Jugador;

/*
 * Calcula los datos que muestran las graficas. No sabe nada de Swing ni de JFreeChart:
 * solo recibe objetos del dominio y devuelve mapas con los valores a graficar
 */

public class AnalisisClub
{
	public static final String VICTORIAS = "Victorias";
	public static final String DERROTAS = "Derrotas";
	public static final String EMPATES = "Empates";

	private ClubSeneca club;

	public AnalisisClub(ClubSeneca club)
	{
		this.club = club;
	}

	// ================= Grafica de pastel: resultados =================

	/*
	 * Cuenta victorias, derrotas y empates de un equipo en sus partidos finalizados
	 */

	public Map<String, Integer> resultadosEquipo(Equipo equipo)
	{
		Map<String, Integer> resultados = nuevoMapaResultados();
		if (equipo == null)
		{
			return resultados;
		}
		for (Partido partido : equipo.getProximosPartido())
		{
			if (!"Finalizado".equals(partido.getEstado()))
			{
				continue;
			}
			int aFavor;
			int enContra;
			if (partido.getEquipoLocal() == equipo)
			{
				aFavor = partido.getMarcadorLocal();
				enContra = partido.getMarcadorVisitante();
			}
			else if (partido.getEquipoVisitante() == equipo)
			{
				aFavor = partido.getMarcadorVisitante();
				enContra = partido.getMarcadorLocal();
			}
			else
			{
				continue;
			}
			sumarResultado(resultados, aFavor, enContra);
		}
		return resultados;
	}

	/*
	 * Cuenta victorias y derrotas de un jugador en los encuentros de los torneos (solo o en pareja).
	 * En los torneos no hay empates: siempre hay un ganador.
	 * tipoTorneo filtra por "Recreativo" o "Competitivo"; si es null se cuentan todos
	 */

	public Map<String, Integer> resultadosJugador(Jugador jugador)
	{
		return resultadosJugador(jugador, null);
	}

	public Map<String, Integer> resultadosJugador(Jugador jugador, String tipoTorneo)
	{
		Map<String, Integer> resultados = nuevoMapaResultados();
		if (jugador == null)
		{
			return resultados;
		}
		for (Torneo torneo : club.getTorneos())
		{
			if ("Recreativo".equals(tipoTorneo) && !(torneo instanceof TorneoRecreativo))
			{
				continue;
			}
			if ("Competitivo".equals(tipoTorneo) && !(torneo instanceof TorneoCompetitivo))
			{
				continue;
			}
			for (EncuentroTorneo encuentro : torneo.getEncuentros())
			{
				if (encuentro.getGanador() == null)
				{
					continue;
				}
				if (encuentro.getGanador().getIntegrantes().contains(jugador))
				{
					resultados.put(VICTORIAS, resultados.get(VICTORIAS) + 1);
				}
				else if (encuentro.getPerdedor().getIntegrantes().contains(jugador))
				{
					resultados.put(DERROTAS, resultados.get(DERROTAS) + 1);
				}
			}
		}
		return resultados;
	}

	// ================= Grafica de barras: estadistica por jugador =================

	/*
	 * Suma la estadistica principal de cada jugador de un equipo en todos sus partidos:
	 * goles en futbol, puntos en baloncesto, saques en voleibol
	 */

	public Map<String, Integer> estadisticaPorJugador(Equipo equipo)
	{
		Map<String, Integer> totales = new LinkedHashMap<>();
		if (equipo == null)
		{
			return totales;
		}
		for (InscripcionEquipo inscripcion : equipo.consultarJugadores())
		{
			totales.put(inscripcion.getJugador().getNombre(), 0);
		}
		for (Partido partido : equipo.getProximosPartido())
		{
			for (ParticipacionEnPartido participacion : partido.getParticipaciones())
			{
				Jugador jugador = participacion.getJugador();
				if (equipo.consultarJugador(jugador.getCodigoSocio()) == null)
				{
					continue;
				}
				int valor = valorEstadistica(participacion.consultarEstadisticas());
				totales.put(jugador.getNombre(), totales.getOrDefault(jugador.getNombre(), 0) + valor);
			}
		}
		return totales;
	}

	/*
	 * Nombre de la estadistica que se grafica segun el deporte del equipo
	 */

	public String nombreEstadistica(Equipo equipo)
	{
		if (equipo == null)
		{
			return "Estadistica";
		}
		DeporteGrupal deporte = equipo.getDeporte();
		if (deporte instanceof Futbol)
		{
			return "Goles";
		}
		if (deporte instanceof Baloncesto)
		{
			return "Puntos";
		}
		return "Saques";
	}

	private int valorEstadistica(Estadisticas estadisticas)
	{
		if (estadisticas instanceof EstadisticasFutbol)
		{
			return ((EstadisticasFutbol) estadisticas).getGoles();
		}
		if (estadisticas instanceof EstadisticasBaloncesto)
		{
			return ((EstadisticasBaloncesto) estadisticas).getPuntos();
		}
		if (estadisticas instanceof EstadisticasVoleibol)
		{
			return ((EstadisticasVoleibol) estadisticas).getSaques();
		}
		return 0;
	}

	// ================= Grafica de lineas: asistencia por semana =================

	/*
	 * Porcentaje de asistencia de los jugadores de un equipo a los entrenamientos, semana por semana.
	 * Solo cuenta las sesiones donde hay jugadores del equipo convocados.
	 * La llave es el lunes de cada semana (yyyy-MM-dd), en orden
	 */

	public Map<String, Double> asistenciaPorSemana(Equipo equipo)
	{
		Map<String, int[]> conteo = new TreeMap<>();
		if (equipo != null)
		{
			for (SesionEntrenamiento sesion : club.getSesionesEntrenamiento())
			{
				String semana = lunesDeLaSemana(sesion.getFecha());
				if (semana == null)
				{
					continue;
				}
				for (Jugador jugador : sesion.consultarConvocados())
				{
					if (equipo.consultarJugador(jugador.getCodigoSocio()) == null)
					{
						continue;
					}
					int[] valores = conteo.computeIfAbsent(semana, k -> new int[2]);
					valores[1]++;
					if ("Presente".equals(sesion.consultarAsistencia(jugador)))
					{
						valores[0]++;
					}
				}
			}
		}
		Map<String, Double> porcentajes = new LinkedHashMap<>();
		for (Map.Entry<String, int[]> entrada : conteo.entrySet())
		{
			int presentes = entrada.getValue()[0];
			int convocados = entrada.getValue()[1];
			porcentajes.put(entrada.getKey(), presentes * 100.0 / convocados);
		}
		return porcentajes;
	}

	private String lunesDeLaSemana(String fecha)
	{
		SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
		formato.setLenient(false);
		try
		{
			Calendar calendario = Calendar.getInstance();
			calendario.setFirstDayOfWeek(Calendar.MONDAY);
			calendario.setTime(formato.parse(fecha));
			calendario.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			return formato.format(calendario.getTime());
		}
		catch (ParseException | NullPointerException e)
		{
			return null;
		}
	}

	// ================= Grafica extra: productos mas vendidos =================

	/*
	 * Unidades vendidas de cada producto entre dos fechas (incluidas), de mayor a menor.
	 * Si nombreLocal es null se cuentan todos los locales. maximo limita cuantos productos se devuelven
	 */

	public Map<String, Integer> productosMasVendidos(String nombreLocal, Date desde, Date hasta, int maximo)
	{
		Map<String, Integer> unidades = new LinkedHashMap<>();
		for (Local local : club.getLocales())
		{
			if (nombreLocal != null && !local.getNombre().equals(nombreLocal))
			{
				continue;
			}
			for (Venta venta : local.getVentas())
			{
				if (!estaEnRango(venta.getFecha(), desde, hasta))
				{
					continue;
				}
				for (Producto producto : venta.getProductos())
				{
					unidades.put(producto.getNombre(), unidades.getOrDefault(producto.getNombre(), 0) + 1);
				}
			}
		}
		List<Map.Entry<String, Integer>> ordenados = new ArrayList<>(unidades.entrySet());
		ordenados.sort((a, b) -> b.getValue() - a.getValue());
		Map<String, Integer> resultado = new LinkedHashMap<>();
		for (int i = 0; i < ordenados.size() && i < maximo; i++)
		{
			resultado.put(ordenados.get(i).getKey(), ordenados.get(i).getValue());
		}
		return resultado;
	}

	private boolean estaEnRango(Date fecha, Date desde, Date hasta)
	{
		if (fecha == null)
		{
			return false;
		}
		if (desde != null && fecha.before(inicioDelDia(desde)))
		{
			return false;
		}
		if (hasta != null && !fecha.before(finDelDia(hasta)))
		{
			return false;
		}
		return true;
	}

	private Date inicioDelDia(Date fecha)
	{
		Calendar c = Calendar.getInstance();
		c.setTime(fecha);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		return c.getTime();
	}

	private Date finDelDia(Date fecha)
	{
		Calendar c = Calendar.getInstance();
		c.setTime(inicioDelDia(fecha));
		c.add(Calendar.DAY_OF_MONTH, 1);
		return c.getTime();
	}

	// ================= Auxiliares =================

	private Map<String, Integer> nuevoMapaResultados()
	{
		Map<String, Integer> resultados = new LinkedHashMap<>();
		resultados.put(VICTORIAS, 0);
		resultados.put(DERROTAS, 0);
		resultados.put(EMPATES, 0);
		return resultados;
	}

	private void sumarResultado(Map<String, Integer> resultados, int aFavor, int enContra)
	{
		if (aFavor > enContra)
		{
			resultados.put(VICTORIAS, resultados.get(VICTORIAS) + 1);
		}
		else if (aFavor < enContra)
		{
			resultados.put(DERROTAS, resultados.get(DERROTAS) + 1);
		}
		else
		{
			resultados.put(EMPATES, resultados.get(EMPATES) + 1);
		}
	}
}
