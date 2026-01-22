package persistence;

import model.Cliente;
import model.OrdenReparacion;
import model.Vehiculo;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.io.File;

public class HibernateUtil {

    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration cfg = new Configuration();

            // 1. Cargar el archivo de configuración desde la ruta física
            File cfgFile = new File("src/main/java/hibernate.cfg.xml");
            if (!cfgFile.exists()) {
                throw new RuntimeException("No se encuentra hibernate.cfg.xml en: " + cfgFile.getAbsolutePath());
            }
            cfg.configure(cfgFile);

            // 2. Cargar el mapeo XML (HBM) de Vehículo (Requisito 1b)
            File hbmVehiculo = new File("src/main/java/model/Vehiculo.hbm.xml");
            if (!hbmVehiculo.exists()) {
                throw new RuntimeException("No se encuentra Vehiculo.hbm.xml en: " + hbmVehiculo.getAbsolutePath());
            }
            cfg.addFile(hbmVehiculo);

            // 3. Registrar las clases anotadas (JPA)
            cfg.addAnnotatedClass(Cliente.class);
            cfg.addAnnotatedClass(OrdenReparacion.class);

            return cfg.buildSessionFactory();
        } catch (Exception ex) {
            System.err.println("Error creando SessionFactory: " + ex.getMessage());
            // Mostramos la causa real para el feedback en consola
            if (ex.getCause() != null) System.err.println("Causa: " + ex.getCause());
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}