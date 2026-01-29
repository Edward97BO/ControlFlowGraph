package generadorCFG;

import cfg.NodoCFG;

import java.util.List;
import java.util.ArrayList;

import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.visitor.ModifierVisitor;
import com.github.javaparser.ast.visitor.Visitable;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.Statement;

import cfg.CFG;

public class Visitador extends ModifierVisitor<CFG> {
	/********************************************************/
	/********************** Atributos ***********************/
	/********************************************************/

	/********************************************************/
	/*********************** Metodos ************************/
	/********************************************************/

	// Visitador de métodos
	// Este visitador añade el nodo final al CFG
	@Override
	public Visitable visit(MethodDeclaration methodDeclaration, CFG cfg) {
		// Visitamos el método
		Visitable v = super.visit(methodDeclaration, cfg);

		// Añadimos el nodo final al CFG
		cfg.añadirNodoFinal();

		return v;
	}

	// Visitador de expresiones
	// Cada expresión encontrada genera un nodo en el CFG
	@Override
	public Visitable visit(ExpressionStmt es, CFG cfg) {
		// Creo el nodo actual
		cfg.crearNodo(es);

		return super.visit(es, cfg);
	}

	// Visitador de expresiones IF
	@Override
	public Visitable visit(IfStmt is, CFG cfg) {
		boolean dentroDeWhile = cfg.estaDentroDeWhile();

		// Aislamos pendientes solo si estamos fuera de while
		if (!dentroDeWhile) {
			cfg.guardarPendientes();
		}

		// Nodo IF
		cfg.crearNodoIf(is.getCondition());
		NodoCFG nodoIF = cfg.getNodoActual();

		// THEN
		is.getThenStmt().accept(this, cfg);
		NodoCFG finThen = cfg.getNodoActual();

		// ELSE
		if (is.hasElseBranch()) {

			// ELSE CON CONTENIDO
			if (!is.getElseStmt().get().isEmptyStmt()) {

				cfg.setNodoAnterior(nodoIF);
				is.getElseStmt().get().accept(this, cfg);
				NodoCFG finElse = cfg.getNodoActual();

				cfg.añadirPendiente(finThen);
				cfg.añadirPendiente(finElse);

			}
			// ELSE VACÍO
			else {

				// cortar enlace automático
				cfg.setNodoAnterior(null);

				// crear nodo ELSE vacío
				cfg.crearNodo("ELSE");
				NodoCFG nodoElse = cfg.getNodoActual();

				// IF false, ELSE
				cfg.añadirArcoCFG(nodoIF, nodoElse);

				// salidas
				cfg.añadirPendiente(finThen);
				cfg.añadirPendiente(nodoElse);
			}

		} else {
			// IF SIN ELSE, solo la rama true produce ejecución
			cfg.añadirPendiente(finThen);
			cfg.añadirPendiente(nodoIF);
		}

		// Restaurar pendientes externos si estamos fuera de while
		if (!dentroDeWhile) {
			cfg.restaurarPendientes();
		}

		cfg.setNodoAnterior(null);
		return is;
	}

	// Visitador de expresiones WHILE
	@Override
	public Visitable visit(WhileStmt ws, CFG cfg) {
		// Guardamos pendientes externos
		cfg.guardarPendientes();

		// Entramos a un nuevo while
		cfg.entrarWhile();

		// Nodo WHILE
		cfg.crearNodoWhile(ws.getCondition());
		NodoCFG nodoWhile = cfg.getNodoActual();

		// Guardamos referencia del while padre (si existe)
		NodoCFG whilePadre = cfg.getWhileActual();

		// Este while pasa a ser el actual
		cfg.pushWhile(nodoWhile);

		// Visitamos el cuerpo
		ws.getBody().accept(this, cfg);
		

		// TRUE, vuelve al mismo while
		for (NodoCFG n : cfg.getPendientes()) {
			cfg.añadirArcoCFG(n, nodoWhile);
		}
		cfg.limpiarPendientes();
		
		 cfg.setNodoAnterior(null);

		// FALSE
		if (whilePadre != null && whilePadre != nodoWhile) {
			// while anidado, vuelve al while exterior
			cfg.añadirArcoCFG(nodoWhile, whilePadre);
		} else {
			// while normal, sale
			cfg.añadirPendiente(nodoWhile);
		}

		cfg.popWhile();
	    cfg.salirWhile();
	    cfg.restaurarPendientes();
	    cfg.setNodoAnterior(null);
	    
	    return ws;
	}
	


	// Visitador de expresiones Do WHILE
	@Override
	public Visitable visit(DoStmt ds, CFG cfg) {
		cfg.guardarPendientes();

		// Ejecuta cuerpo primero
		ds.getBody().accept(this, cfg);
		NodoCFG finBody = cfg.getNodoActual();

		// Nodo WHILE (condición)
		cfg.crearNodoDoWhile(ds.getCondition());
		NodoCFG nodoWhile = cfg.getNodoActual();

		// True vuelve al cuerpo
		cfg.añadirArcoCFG(nodoWhile, finBody);

		// False sale
		cfg.añadirPendiente(nodoWhile);
		cfg.salirWhile();
		cfg.restaurarPendientes();
		cfg.setNodoAnterior(null);

		return ds;
	}

	// Visitador de expresiones for
	@Override
	public Visitable visit(ForStmt fs, CFG cfg) {
		cfg.guardarPendientes();

		// inicialización del FOR
		if (!fs.getInitialization().isEmpty()) {
			StringBuilder init = new StringBuilder();
			for (Expression e : fs.getInitialization()) {
				init.append(e.toString()).append(" ");
			}
			cfg.crearNodo("FOR-INIT (" + init.toString().trim() + ")");
		}

		// condición
		if (fs.getCompare().isPresent()) {
			cfg.crearNodoFor(fs.getCompare().get());
		} else {
			cfg.crearNodoFor("true");
		}

		NodoCFG nodoFor = cfg.getNodoActual();

		// cuerpo
		fs.getBody().accept(this, cfg);

		// update
		if (!fs.getUpdate().isEmpty()) {
			StringBuilder up = new StringBuilder();
			for (Expression e : fs.getUpdate()) {
				up.append(e.toString()).append(" ");
			}
			cfg.crearNodo("FOR-UPDATE (" + up.toString().trim() + ")");
		}

		NodoCFG finUpdate = cfg.getNodoActual();

		// vuelve a condición
		cfg.añadirArcoCFG(finUpdate, nodoFor);

		// salida falsa
		cfg.añadirPendiente(nodoFor);

		cfg.restaurarPendientes();
		cfg.setNodoAnterior(null);

		return fs;
	}

	@Override
	public Visitable visit(SwitchStmt ss, CFG cfg) {

		// Aislamos pendientes externos
		cfg.guardarPendientes();

		// Nodo SWITCH
		cfg.crearNodoSwitch(ss.getSelector());
		NodoCFG nodoSwitch = cfg.getNodoActual();

		// Salidas de todos los case
		List<NodoCFG> salidasSwitch = new ArrayList<>();

		// Recorremos los case
		for (SwitchEntry entry : ss.getEntries()) {

			// Cada case arranca desde el switch
			cfg.setNodoAnterior(nodoSwitch);

			for (Statement st : entry.getStatements()) {
				st.accept(this, cfg);
			}

			NodoCFG finCase = cfg.getNodoActual();
			if (finCase != null) {
				salidasSwitch.add(finCase);
			}
		}

		// Todas las ramas convergen
		for (NodoCFG n : salidasSwitch) {
			cfg.añadirPendiente(n);
		}

		// Restauramos pendientes externos
		cfg.restaurarPendientes();

		cfg.setNodoAnterior(null);
		return ss;
	}

}
