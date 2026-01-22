package persistence;

import model.Vehiculo;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class VehiculoDAO extends BaseDAO<Vehiculo> {

    public void insertar(Vehiculo v) {
        validar(v);
        ejecutarTransaccion(s -> s.save(v));
    }

    public void actualizar(Vehiculo v) {
        validar(v);
        ejecutarTransaccion(s -> s.update(v));
    }

    public void borrarPorId(int id) {
        ejecutarTransaccion(s -> {
            Vehiculo v = s.get(Vehiculo.class, id);
            if (v != null) s.delete(v);
        });
    }

    public List<Vehiculo> listarTodos() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Vehiculo", Vehiculo.class).list();
        }
    }

    public List<Vehiculo> buscar(String t) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Vehiculo where upper(matricula) like :q or upper(marcaModelo) like :q", Vehiculo.class)
                    .setParameter("q", "%" + t.toUpperCase() + "%")
                    .list();
        }
    }

    private void ejecutarTransaccion(java.util.function.Consumer<Session> accion) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();
            accion.accept(s);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}