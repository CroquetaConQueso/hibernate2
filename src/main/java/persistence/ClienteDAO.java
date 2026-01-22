package persistence;

import model.Cliente;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class ClienteDAO extends BaseDAO<Cliente> {

    public void insertar(Cliente c) {
        validar(c); 
        ejecutarTransaccion(session -> session.save(c));
    }

    public void actualizar(Cliente c) {
        validar(c);
        ejecutarTransaccion(session -> session.update(c));
    }

    public void borrarPorId(int id) {
        ejecutarTransaccion(session -> {
            Cliente c = session.get(Cliente.class, id);
            if (c != null) session.delete(c);
        });
    }

    public List<Cliente> listarTodos() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Cliente", Cliente.class).list();
        }
    }

    public List<Cliente> buscar(String texto) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Cliente where upper(nombre) like :t", Cliente.class)
                    .setParameter("t", "%" + texto.toUpperCase() + "%")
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