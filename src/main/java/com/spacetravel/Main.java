package com.spacetravel;

import com.spacetravel.entity.Client;
import com.spacetravel.entity.Planet;
import com.spacetravel.entity.Ticket;
import com.spacetravel.service.ClientCrudService;
import com.spacetravel.service.PlanetCrudService;
import com.spacetravel.service.TicketCrudService;
import com.spacetravel.util.FlywayUtil;
import com.spacetravel.util.HibernateUtil;

import java.time.LocalDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        FlywayUtil.migrate();

        testClientCrud();
        testPlanetCrud();
        testTicketCrud();
        testTicketValidation();
        testDeleteClientWithTickets();

        HibernateUtil.shutdown();
    }

    // ─── Client ──────────────────────────────────────────────────────────────

    private static void testClientCrud() {
        System.out.println("\n========== Client CRUD ==========");
        ClientCrudService service = new ClientCrudService();

        // Create
        Client client = service.save(new Client("New Astronaut"));
        System.out.println("Created : " + client);

        // Read by id
        Client found = service.findById(client.getId());
        System.out.println("Found   : " + found);

        // Read all
        List<Client> all = service.findAll();
        System.out.println("Total clients in DB: " + all.size());

        // Update
        found.setName("Senior Astronaut");
        Client updated = service.update(found);
        System.out.println("Updated : " + updated);

        // Delete
        service.deleteById(updated.getId());
        System.out.println("Deleted id=" + updated.getId()
                + ", now findById returns: " + service.findById(updated.getId()));
    }

    // ─── Planet ───────────────────────────────────────────────────────────────

    private static void testPlanetCrud() {
        System.out.println("\n========== Planet CRUD ==========");
        PlanetCrudService service = new PlanetCrudService();

        // Create
        Planet planet = service.save(new Planet("PLUTO", "Pluto"));
        System.out.println("Created : " + planet);

        // Read by id
        Planet found = service.findById("PLUTO");
        System.out.println("Found   : " + found);

        // Read all
        List<Planet> all = service.findAll();
        System.out.println("Total planets in DB: " + all.size());

        // Update
        found.setName("Pluto (dwarf planet)");
        Planet updated = service.update(found);
        System.out.println("Updated : " + updated);

        // Delete
        service.deleteById("PLUTO");
        System.out.println("Deleted PLUTO, now findById returns: " + service.findById("PLUTO"));
    }

    // ─── Ticket ───────────────────────────────────────────────────────────────

    private static void testTicketCrud() {
        System.out.println("\n========== Ticket CRUD ==========");
        ClientCrudService clientService = new ClientCrudService();
        PlanetCrudService planetService = new PlanetCrudService();
        TicketCrudService ticketService = new TicketCrudService();

        Client client       = clientService.findById(1L);
        Planet earth        = planetService.findById("EARTH");
        Planet mars         = planetService.findById("MARS");

        // Create
        Ticket ticket = ticketService.save(new Ticket(client, earth, mars));
        System.out.println("Created : " + ticket);

        // Read by id
        Ticket found = ticketService.findById(ticket.getId());
        System.out.println("Found   : " + found);

        // Read all
        List<Ticket> all = ticketService.findAll();
        System.out.println("Total tickets in DB: " + all.size());

        // Update (change destination)
        Planet venus = planetService.findById("VENUS");
        found.setToPlanet(venus);
        Ticket updated = ticketService.update(found);
        System.out.println("Updated : " + updated);

        // Delete
        ticketService.deleteById(updated.getId());
        System.out.println("Deleted id=" + updated.getId()
                + ", now findById returns: " + ticketService.findById(updated.getId()));
    }

    // ─── Validation ───────────────────────────────────────────────────────────

    private static void testTicketValidation() {
        System.out.println("\n========== Ticket Validation ==========");
        TicketCrudService ticketService  = new TicketCrudService();
        PlanetCrudService planetService  = new PlanetCrudService();
        ClientCrudService clientService  = new ClientCrudService();

        // null client
        try {
            Ticket t = new Ticket();
            t.setCreatedAt(LocalDateTime.now());
            t.setFromPlanet(planetService.findById("EARTH"));
            t.setToPlanet(planetService.findById("MARS"));
            ticketService.save(t);
            System.out.println("ERROR: null client was accepted");
        } catch (IllegalArgumentException e) {
            System.out.println("OK — null client rejected: " + e.getMessage());
        }

        // null fromPlanet
        try {
            Ticket t = new Ticket();
            t.setCreatedAt(LocalDateTime.now());
            t.setClient(clientService.findById(1L));
            t.setToPlanet(planetService.findById("MARS"));
            ticketService.save(t);
            System.out.println("ERROR: null fromPlanet was accepted");
        } catch (IllegalArgumentException e) {
            System.out.println("OK — null fromPlanet rejected: " + e.getMessage());
        }

        // null toPlanet
        try {
            Ticket t = new Ticket();
            t.setCreatedAt(LocalDateTime.now());
            t.setClient(clientService.findById(1L));
            t.setFromPlanet(planetService.findById("EARTH"));
            ticketService.save(t);
            System.out.println("ERROR: null toPlanet was accepted");
        } catch (IllegalArgumentException e) {
            System.out.println("OK — null toPlanet rejected: " + e.getMessage());
        }

        // non-existent client
        try {
            Client ghost = new Client("Ghost");
            ghost.setId(999L);
            Ticket t = new Ticket(ghost, planetService.findById("EARTH"), planetService.findById("MARS"));
            ticketService.save(t);
            System.out.println("ERROR: non-existent client was accepted");
        } catch (IllegalArgumentException e) {
            System.out.println("OK — non-existent client rejected: " + e.getMessage());
        }

        // non-existent planet
        try {
            Planet ghost = new Planet("XPLANET", "Ghost planet");
            Ticket t = new Ticket(clientService.findById(1L), ghost, planetService.findById("MARS"));
            ticketService.save(t);
            System.out.println("ERROR: non-existent planet was accepted");
        } catch (IllegalArgumentException e) {
            System.out.println("OK — non-existent planet rejected: " + e.getMessage());
        }
    }

    // ─── FK protection ────────────────────────────────────────────────────────

    private static void testDeleteClientWithTickets() {
        System.out.println("\n========== Delete Client With Tickets ==========");
        ClientCrudService service = new ClientCrudService();

        // client id=1 has tickets from V2 migration
        try {
            service.deleteById(1L);
            System.out.println("ERROR: deletion of client with tickets was allowed");
        } catch (IllegalStateException e) {
            System.out.println("OK — rejected with clear message: " + e.getMessage());
        }
    }
}
