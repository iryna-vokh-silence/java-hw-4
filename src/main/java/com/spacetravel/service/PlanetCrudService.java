package com.spacetravel.service;

import com.spacetravel.entity.Planet;
import com.spacetravel.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class PlanetCrudService {

    public Planet save(Planet planet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(planet);
            tx.commit();
            return planet;
        }
    }

    public Planet findById(String id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Planet.class, id);
        }
    }

    public List<Planet> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Planet", Planet.class).list();
        }
    }

    public Planet update(Planet planet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Planet merged = session.merge(planet);
            tx.commit();
            return merged;
        }
    }

    public void delete(Planet planet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Planet managed = session.contains(planet) ? planet : session.merge(planet);
            session.remove(managed);
            tx.commit();
        }
    }

    public void deleteById(String id) {
        Planet planet = findById(id);
        if (planet != null) {
            delete(planet);
        }
    }
}
