package cfg;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Stack;
import java.util.List;
import java.util.Set;

public class CFG {

	private List<ArcoCFG> arcos = new ArrayList<>();

	private int idActual = 0;
	private NodoCFG nodoAnterior = null;
	private NodoCFG nodoActual = null;

	// NODOS QUE DEBEN CONVERGER AL SIGUIENTE NODO REAL
	private Set<NodoCFG> pendientes = new LinkedHashSet<>();
	// Pila
	private Stack<List<NodoCFG>> pilaPendientes = new Stack<>();

	// Al crear un CFG se crea el nodo Start
	public CFG() {
		nodoAnterior = new NodoCFG(idActual, "Start");
	}

	// CREAR NODO
	public void crearNodo(Object objeto) {
		idActual++;
		nodoActual = new NodoCFG(idActual, quitarComillas(objeto.toString()));

		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				if (n != null) {
					arcos.add(new ArcoCFG(n, nodoActual));
				}
			}
			pendientes.clear();
		} else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoActual));
		}

		nodoAnterior = nodoActual;
	}

	// crear nodo IF
	public void crearNodoIf(Object condicion) {
		idActual++;
		nodoActual = new NodoCFG(idActual, "IF (" + quitarComillas(condicion.toString()) + ")");

		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				arcos.add(new ArcoCFG(n, nodoActual));
			}
			pendientes.clear();
		} else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoActual));
		}

		nodoAnterior = nodoActual;
	}

	// Nodo While
	public void crearNodoWhile(Object condicion) {
		idActual++;
		nodoActual = new NodoCFG(idActual, "WHILE (" + quitarComillas(condicion.toString()) + ")");

		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				arcos.add(new ArcoCFG(n, nodoActual));
			}
			pendientes.clear();
		} else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoActual));
		}

		nodoAnterior = nodoActual;
	}

	// crera nod do while
	public void crearNodoDoWhile(Object condicion) {
		idActual++;
		nodoActual = new NodoCFG(idActual, "DO-WHILE (" + quitarComillas(condicion.toString()) + ")");

		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				arcos.add(new ArcoCFG(n, nodoActual));
			}
			pendientes.clear();
		} else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoActual));
		}

		nodoAnterior = nodoActual;
	}

// nodo for
	public void crearNodoFor(Object condicion) {
		idActual++;
		nodoActual = new NodoCFG(idActual, "FOR (" + quitarComillas(condicion.toString()) + ")");

		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				arcos.add(new ArcoCFG(n, nodoActual));
			}
			pendientes.clear();
		} else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoActual));
		}

		nodoAnterior = nodoActual;
	}

	public void crearNodoSwitch(Object exp) {
		idActual++;
		nodoActual = new NodoCFG(idActual, "SWITCH (" + quitarComillas(exp.toString()) + ")");

		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				arcos.add(new ArcoCFG(n, nodoActual));
			}
			pendientes.clear();
		} else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoActual));
		}

		nodoAnterior = nodoActual;
	}

	// AÑADIR NODO FINAL

	// public void añadirNodoFinal() {
	// if (nodoAnterior == null) return;

	// idActual++;
	// NodoCFG nodoFinal = new NodoCFG(idActual, "Stop");
	// arcos.add(new ArcoCFG(nodoAnterior, nodoFinal));
	// }
	public void añadirNodoFinal() {

		idActual++;
		NodoCFG nodoFinal = new NodoCFG(idActual, "Stop");

		// Si hay pendientes, todos van al Stop
		if (!pendientes.isEmpty()) {
			for (NodoCFG n : pendientes) {
				arcos.add(new ArcoCFG(n, nodoFinal));
			}
			pendientes.clear();
		}
		// Si no hay pendientes, usar el nodo anterior
		else if (nodoAnterior != null) {
			arcos.add(new ArcoCFG(nodoAnterior, nodoFinal));
		}
	}

	// GESTIÓN DE IF

	public void añadirPendiente(NodoCFG nodo) {
		pendientes.add(nodo); // duplicados ignorados
	}

	public void setNodoAnterior(NodoCFG nodo) {
		this.nodoAnterior = nodo;
	}

	public NodoCFG getNodoActual() {
		return nodoActual;
	}

	public NodoCFG getNodoAnterior() {
		return nodoAnterior;
	}

	// UTILIDADES

	private String quitarComillas(String texto) {
		return texto.replace("\"", "\\\"");
	}

	// GRAFO DOT

	public String obtenerGrafo() {
		String dotInfo = "";
		for (ArcoCFG arco : arcos) {
			dotInfo += arco.imprimir();
		}
		return dotInfo;
	}

	public void imprimirGrafo() {
		System.out.println("\nARCOS del CFG:");
		for (ArcoCFG arco : arcos) {
			System.out.println("ARCO: " + arco.imprimir());
		}
		System.out.println("\nCFG completo:");
		System.out.println(obtenerGrafo());
	}

	// public void añadirArcoCFG(NodoCFG origen, NodoCFG destino) {
	// arcos.add(new ArcoCFG(origen, destino));
	// }
	public void añadirArcoCFG(NodoCFG origen, NodoCFG destino) {
		if (origen == null || destino == null) {
			return; // evita NullPointerException
		}
		arcos.add(new ArcoCFG(origen, destino));
	}

	// Pila pendientes
	public void guardarPendientes() {
		pilaPendientes.push(new ArrayList<>(pendientes));
		pendientes.clear();
	}

	public void restaurarPendientes() {
		List<NodoCFG> externos = pilaPendientes.pop();
		pendientes.addAll(externos);
	}

	// pila de while
	private Stack<NodoCFG> pilaWhile = new Stack<>();

	public void pushWhile(NodoCFG w) {
		pilaWhile.push(w);
	}

	public void popWhile() {
		pilaWhile.pop();
	}

	public NodoCFG getWhileActual() {
		return pilaWhile.isEmpty() ? null : pilaWhile.peek();
	}

	private int nivelWhile = 0;

	public void entrarWhile() {
		nivelWhile++;
	}

	public void salirWhile() {
		nivelWhile--;
	}

	public boolean estaDentroDeWhile() {
		return nivelWhile > 0;
	}

	public void limpiarPendientes() {
		pendientes.clear();
	}

	public Set<NodoCFG> getPendientes() {
		return new LinkedHashSet<>(pendientes);
	}

}
