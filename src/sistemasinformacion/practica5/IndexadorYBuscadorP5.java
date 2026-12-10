package sistemasinformacion.practica5;

import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.Term;
import org.apache.lucene.document.TextField;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.Field;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.es.SpanishAnalyzer;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.MMapDirectory;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.io.BufferedReader;

/**
 * Clase de ejemplo de un indexador y buscador usando Lucene
 * 
 * @author sisinf
 *
 */
public class IndexadorYBuscadorP5 {

	/**
	 * Analizar utilizado por el indexador / buscador
	 */
	private Analyzer analizador;

	private final static String INDEXDIR = "./ficheros/indice";

	/**
	 * Constructor parametrizado
	 * 
	 */
	public IndexadorYBuscadorP5() {
		analizador = new SpanishAnalyzer();
	}

	/**
	 * Añade un fichero al índice
	 * 
	 * @param indice Indice que estamos construyendo
	 * @param path   ruta del fichero a indexar
	 * @throws IOException
	 */
	private void anhadirFichero(IndexWriter indice, String path) throws IOException {
		InputStream inputStream = new FileInputStream(path);
		BufferedReader inputStreamReader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));

		Document doc = new Document();
		doc.add(new TextField("contenido", inputStreamReader));
		doc.add(new StringField("path", path, Field.Store.YES));
		indice.updateDocument(new Term("path", path), doc);
	}

	/**
	 * Indexa los ficheros incluidos en "ficherosAIndexar"
	 * 
	 * @return un índice (Directory) en memoria, con los índices de los ficheros
	 * @throws IOException
	 */
	public Directory crearIndiceEnUnDirectorio(Collection<String> ficherosAIndexar) throws IOException {
		IndexWriter indice = null;
		Directory directorioAlmacenarIndice = new MMapDirectory(Paths.get(INDEXDIR));

		IndexWriterConfig configuracionIndice = new IndexWriterConfig(analizador);
		configuracionIndice.setOpenMode(IndexWriterConfig.OpenMode.CREATE);

		indice = new IndexWriter(directorioAlmacenarIndice, configuracionIndice);

		for (String fichero : ficherosAIndexar) {
			anhadirFichero(indice, fichero);
		}

		indice.close();
		return directorioAlmacenarIndice;
	}

	public void indexarDocumento(Directory directorioDelIndice, String path) throws IOException {
		IndexWriter indice = new IndexWriter(directorioDelIndice, new IndexWriterConfig(analizador));
		anhadirFichero(indice, path);
		indice.close();
	}

	/**
	 * Busca la palabra indicada en queryAsString en el directorioDelIndice.
	 * 
	 * @param directorioDelIndice
	 * @param hitsPorPagina
	 * @param queryAsString
	 * @throws IOException
	 */
	public void buscarQueryEnIndice(Directory directorioDelIndice, int hitsPorPagina, String queryAsString)
			throws IOException {

		DirectoryReader directoryReader = DirectoryReader.open(directorioDelIndice);
		IndexSearcher buscador = new IndexSearcher(directoryReader);

		QueryParser queryParser = new QueryParser("contenido", analizador);
		Query query = null;
		try {
			query = queryParser.parse(queryAsString);
			TopDocs resultado = buscador.search(query, 10);
			ScoreDoc[] hits = resultado.scoreDocs;
			
			System.out.println("\nBuscando " + queryAsString + ": Encontrados " + resultado.totalHits + " hits.");
			int i = 0;
			for (ScoreDoc hit : hits) {
				int docId = hit.doc;
				Document doc = buscador.doc(docId);
				
				System.out.println((++i) + ". " + doc.get("path") + "\t" + hit.score);
			}
			
			Set<Term> terminos = new HashSet<Term>();
			buscador.createNormalizedWeight(query, false).extractTerms(terminos);
			for (Term term : terminos) {
				System.out.println(term.text() + ": aparece en " + directoryReader.docFreq(term)
						+ " documentos, frecuencia total " + directoryReader.totalTermFreq(term));
			}
			

		} catch (ParseException e) {
			throw new IOException(e);
		}
	}

}
