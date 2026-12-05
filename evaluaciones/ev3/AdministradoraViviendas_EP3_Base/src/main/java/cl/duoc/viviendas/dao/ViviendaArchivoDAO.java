package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link ViviendaDAO} que almacena la información en archivos
 * JSON ubicados en la carpeta raíz del proyecto:
 * <ul>
 *     <li>departamentos.json: departamentos registrados.</li>
 *     <li>casas.json: casas registradas.</li>
 * </ul>
 * El identificador de cada vivienda es único entre ambos archivos.
 */
public class ViviendaArchivoDAO implements ViviendaDAO {

    private static final String ARCHIVO_DEPARTAMENTOS = "departamentos.json";
    private static final String ARCHIVO_CASAS = "casas.json";

    private static final Type TIPO_LISTA_DEPARTAMENTOS = new TypeToken<List<Departamento>>() { }.getType();
    private static final Type TIPO_LISTA_CASAS = new TypeToken<List<Casa>>() { }.getType();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public List<Vivienda> obtenerTodos() {
        List<Vivienda> todas = new ArrayList<>();
        todas.addAll(leerDepartamentos());
        todas.addAll(leerCasas());
        return todas;
    }

    @Override
    public void insertar(Vivienda vivienda) {
        vivienda.setId(siguienteId());
        if (vivienda instanceof Departamento departamento) {
            List<Departamento> departamentos = leerDepartamentos();
            departamentos.add(departamento);
            guardar(ARCHIVO_DEPARTAMENTOS, departamentos, TIPO_LISTA_DEPARTAMENTOS);
        } else if (vivienda instanceof Casa casa) {
            List<Casa> casas = leerCasas();
            casas.add(casa);
            guardar(ARCHIVO_CASAS, casas, TIPO_LISTA_CASAS);
        }
    }

    @Override
    public void actualizar(Vivienda vivienda) {
        if (vivienda instanceof Departamento departamento) {
            List<Departamento> departamentos = leerDepartamentos();
            departamentos.replaceAll(d -> d.getId() == departamento.getId() ? departamento : d);
            guardar(ARCHIVO_DEPARTAMENTOS, departamentos, TIPO_LISTA_DEPARTAMENTOS);
        } else if (vivienda instanceof Casa casa) {
            List<Casa> casas = leerCasas();
            casas.replaceAll(c -> c.getId() == casa.getId() ? casa : c);
            guardar(ARCHIVO_CASAS, casas, TIPO_LISTA_CASAS);
        }
    }

    @Override
    public void eliminar(int id) {
        List<Departamento> departamentos = leerDepartamentos();
        if (departamentos.removeIf(d -> d.getId() == id)) {
            guardar(ARCHIVO_DEPARTAMENTOS, departamentos, TIPO_LISTA_DEPARTAMENTOS);
            return;
        }
        List<Casa> casas = leerCasas();
        if (casas.removeIf(c -> c.getId() == id)) {
            guardar(ARCHIVO_CASAS, casas, TIPO_LISTA_CASAS);
        }
    }

    // ----------------------------------------------------------------------
    // Métodos auxiliares
    // ----------------------------------------------------------------------

    /** Calcula el siguiente identificador libre considerando ambos archivos. */
    private int siguienteId() {
        int mayor = 0;
        for (Vivienda v : obtenerTodos()) {
            mayor = Math.max(mayor, v.getId());
        }
        return mayor + 1;
    }

    private List<Departamento> leerDepartamentos() {
        return leer(ARCHIVO_DEPARTAMENTOS, TIPO_LISTA_DEPARTAMENTOS);
    }

    private List<Casa> leerCasas() {
        return leer(ARCHIVO_CASAS, TIPO_LISTA_CASAS);
    }

    /** Lee un archivo JSON. Si el archivo no existe, retorna una lista vacía. */
    private <T> List<T> leer(String nombreArchivo, Type tipoLista) {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }
        try (Reader lector = new FileReader(archivo)) {
            List<T> lista = gson.fromJson(lector, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException | JsonParseException e) {
            throw new PersistenciaException("No fue posible leer el archivo " + nombreArchivo + ".", e);
        }
    }

    /** Escribe la lista completa en el archivo JSON indicado. */
    private <T> void guardar(String nombreArchivo, List<T> lista, Type tipoLista) {
        try (Writer escritor = new FileWriter(nombreArchivo)) {
            gson.toJson(lista, tipoLista, escritor);
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible guardar el archivo " + nombreArchivo + ".", e);
        }
    }
}
