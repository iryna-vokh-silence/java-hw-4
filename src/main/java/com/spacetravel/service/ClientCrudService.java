package com.spacetravel.service;

import com.spacetravel.entity.Client;
import com.spacetravel.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

public class ClientCrudService {

    public Client save(Client client) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(client);
            tx.commit();
            return client;
        }
    }

    public Client findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Client.class, id);
        }
    }

    public List<Client> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Client", Client.class).list();
        }
    }

    public Client update(Client client) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Client merged = session.merge(client);
            tx.commit();
            return merged;
        }
    }

    public void delete(Client client) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Client managed = session.contains(client) ? client : session.merge(client);
                session.remove(managed);
                tx.commit();
            } catch (ConstraintViolationException e) {
                tx.rollback();
                throw new IllegalStateException(
                        "Cannot delete client id=" + client.getId()
                        + " because they still have tickets assigned.", e);
            }
        }
    }

    public void deleteById(Long id) {
        Client client = findById(id);
        if (client != null) {
            delete(client);
        }
    }
}
