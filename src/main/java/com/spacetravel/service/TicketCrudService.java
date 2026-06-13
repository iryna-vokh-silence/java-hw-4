package com.spacetravel.service;

import com.spacetravel.entity.Client;
import com.spacetravel.entity.Planet;
import com.spacetravel.entity.Ticket;
import com.spacetravel.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class TicketCrudService {

    public Ticket save(Ticket ticket) {
        validateNotNull(ticket);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Client client = session.get(Client.class, ticket.getClient().getId());
            if (client == null) {
                throw new IllegalArgumentException(
                        "Client with id=" + ticket.getClient().getId() + " does not exist");
            }

            Planet fromPlanet = session.get(Planet.class, ticket.getFromPlanet().getId());
            if (fromPlanet == null) {
                throw new IllegalArgumentException(
                        "Planet with id='" + ticket.getFromPlanet().getId() + "' does not exist");
            }

            Planet toPlanet = session.get(Planet.class, ticket.getToPlanet().getId());
            if (toPlanet == null) {
                throw new IllegalArgumentException(
                        "Planet with id='" + ticket.getToPlanet().getId() + "' does not exist");
            }

            ticket.setClient(client);
            ticket.setFromPlanet(fromPlanet);
            ticket.setToPlanet(toPlanet);

            Transaction tx = session.beginTransaction();
            session.persist(ticket);
            tx.commit();
            return ticket;
        }
    }

    public Ticket findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Ticket.class, id);
        }
    }

    public List<Ticket> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Ticket", Ticket.class).list();
        }
    }

    public Ticket update(Ticket ticket) {
        validateNotNull(ticket);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Ticket merged = session.merge(ticket);
            tx.commit();
            return merged;
        }
    }

    public void delete(Ticket ticket) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Ticket managed = session.contains(ticket) ? ticket : session.merge(ticket);
            session.remove(managed);
            tx.commit();
        }
    }

    public void deleteById(Long id) {
        Ticket ticket = findById(id);
        if (ticket != null) {
            delete(ticket);
        }
    }

    private void validateNotNull(Ticket ticket) {
        if (ticket.getClient() == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }
        if (ticket.getFromPlanet() == null) {
            throw new IllegalArgumentException("From-planet cannot be null");
        }
        if (ticket.getToPlanet() == null) {
            throw new IllegalArgumentException("To-planet cannot be null");
        }
    }
}
