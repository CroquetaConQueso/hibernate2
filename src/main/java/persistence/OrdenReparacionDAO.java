package persistence;

import model.OrdenReparacion;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class OrdenReparacionDAO extends BaseDAO<OrdenReparacion> {

    public void insertar(OrdenReparacion o) {
        validar(o);
        ejecutarTransaccion(s -> s.save(o));
    }

    public void actualizar(OrdenReparacion o) {
        validar(o);
        ejecutarTransaccion(s -> s.update(o));
    }

    public void borrarPorId(int id) {
        ejecutarTransaccion(s -> {
            OrdenReparacion o = s.get(OrdenReparacion.class, id);
            if (o != null) s.delete(o);
        });
    }

    public List<OrdenReparacion> listarTodos() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from OrdenReparacion", OrdenReparacion.class).list();
        }
    }

    public List<OrdenReparacion> buscar(String t) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from OrdenReparacion where upper(descripcion) like :q or upper(estado) like :q", OrdenReparacion.class)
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