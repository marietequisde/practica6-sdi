package sistemasinformacion.practica5;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Scanner;

import org.apache.lucene.store.Directory;

public class Practica5 {

	private static Scanner s = new Scanner(System.in);

	private static Directory indexDirectory(IndexadorYBuscadorP5 indexadorYBuscador) throws IOException {

		System.out.print("Directorio: ");
		String path = s.nextLine();

		Collection<String> ficheros = new ArrayList<String>();
		File directorio = new File(path);
		for (String fichero : directorio.list()) {
			if (fichero.endsWith(".txt")) {
				ficheros.add(path + "/" + fichero);
			}
		}

		return indexadorYBuscador.crearIndiceEnUnDirectorio(ficheros);

	}

	private static void searchTerm(IndexadorYBuscadorP5 indexadorYBuscador, Directory directorioDelIndiceCreado)
			throws IOException {
		if (directorioDelIndiceCreado != null) {
			System.out.print("Query: ");
			String query = s.nextLine();
			indexadorYBuscador.buscarQueryEnIndice(directorioDelIndiceCreado, 1, query);			
		} else {
			System.out.println("Índice no creado.");
		}

	}

	private static void addDocument(IndexadorYBuscadorP5 indexadorYBuscador, Directory directorioDelIndiceCreado)
			throws IOException {
		if (directorioDelIndiceCreado != null) {
			System.out.print("Path: ");
			String path = s.nextLine();
			indexadorYBuscador.indexarDocumento(directorioDelIndiceCreado, path);	
		} else {
			System.out.println("Índice no creado.");
		}
	}

	public static void main(String[] args) throws IOException {
		IndexadorYBuscadorP5 indexadorYBuscador = new IndexadorYBuscadorP5();
		Directory directorioDelIndiceCreado = null;

		int seleccion = -1;
		while (seleccion != 4) {
			System.out.println("\n1. Index a directory\n" + "2. Add a document to the index (optional)\n"
					+ "3. Search term\n" + "4. Exit");
			System.out.print("Option: ");
			seleccion = Integer.parseInt(s.nextLine());
			switch (seleccion) {
			case 1:
				directorioDelIndiceCreado = indexDirectory(indexadorYBuscador);
				break;
			case 2:
				addDocument(indexadorYBuscador, directorioDelIndiceCreado);
				break;
			case 3:
				searchTerm(indexadorYBuscador, directorioDelIndiceCreado);
				break;
			case 4:
				break;
			default:
				System.out.println("Opción no válida.");
				break;
			}
		}
		s.close();
	}

}
