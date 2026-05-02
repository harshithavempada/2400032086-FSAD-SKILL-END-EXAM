package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.List;

/**
 * ClientDemo – Demonstrates Hibernate HQL Operations on the Ticket entity.
 *
 *  Operations Covered:
 *   I.  Insert records using a persistent (transient → persistent) object.
 *  II.  Update Name and Status by ID using HQL with positional parameters.
 *
 * Package : com.klef.fsad.exam
 * Database: fsadendexam
 */
public class ClientDemo {

    // ─────────────────────────────────────────────────────────────────────
    //  Shared SessionFactory  (one per application)
    // ─────────────────────────────────────────────────────────────────────
    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration()
                    .configure("hibernate.cfg.xml")   // reads src/main/resources/hibernate.cfg.xml
                    .buildSessionFactory();
        } catch (Exception ex) {
            System.err.println("SessionFactory creation failed: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    //   I.  INSERT  –  Save Ticket objects using persistent state
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Saves a single Ticket object.
     * The object starts as transient, becomes persistent inside the session,
     * and detached after the session closes.
     */
    public static void insertTicket(Ticket ticket) {
        Session     session = SESSION_FACTORY.openSession();
        Transaction tx      = null;
        try {
            tx = session.beginTransaction();

            // session.save() makes the transient object persistent
            int generatedId = (int) session.save(ticket);
            System.out.println("  ✔ Inserted Ticket with generated ID = " + generatedId);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("  ✘ Insert failed: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    /** Convenience method to insert several tickets at once. */
    public static void insertAllTickets() {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  OPERATION I  :  INSERT RECORDS");
        System.out.println("══════════════════════════════════════════════════");

        // Ticket 1
        Ticket t1 = new Ticket(
                "Network Outage",
                LocalDate.of(2025, 1, 10),
                "Open",
                "Infrastructure",
                "High",
                "Alice Johnson",
                "Complete network failure in Block-A lab."
        );

        // Ticket 2
        Ticket t2 = new Ticket(
                "Printer Not Working",
                LocalDate.of(2025, 2, 14),
                "In Progress",
                "Hardware",
                "Medium",
                "Bob Smith",
                "Printer on 3rd floor shows offline status."
        );

        // Ticket 3
        Ticket t3 = new Ticket(
                "Software License Expired",
                LocalDate.of(2025, 3, 5),
                "Pending",
                "Software",
                "Low",
                "Carol Davis",
                "MATLAB license expired for student accounts."
        );

        // Ticket 4
        Ticket t4 = new Ticket(
                "CCTV Camera Down",
                LocalDate.of(2025, 4, 20),
                "Open",
                "Security",
                "Critical",
                "Dan Wilson",
                "CCTV camera at main gate not recording."
        );

        // Ticket 5
        Ticket t5 = new Ticket(
                "Projector Bulb Replacement",
                LocalDate.of(2025, 5, 1),
                "Resolved",
                "Hardware",
                "Low",
                "Eve Thomas",
                "Seminar hall projector bulb needs replacement."
        );

        insertTicket(t1);
        insertTicket(t2);
        insertTicket(t3);
        insertTicket(t4);
        insertTicket(t5);

        System.out.println("  All records inserted successfully.\n");
    }

    // ═════════════════════════════════════════════════════════════════════
    //   II. UPDATE  –  HQL with POSITIONAL parameters (?1, ?2, …)
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Updates the Name and Status of a Ticket identified by its ID.
     *
     * HQL used:
     *   UPDATE Ticket SET name = ?1, status = ?2 WHERE id = ?3
     *
     * Positional parameters use the JPA-style  ?<position>  syntax.
     */
    public static void updateTicketNameAndStatus(int ticketId,
                                                 String newName,
                                                 String newStatus) {
        Session     session = SESSION_FACTORY.openSession();
        Transaction tx      = null;
        try {
            tx = session.beginTransaction();

            // ── HQL Update with positional parameters ──────────────────
            String hql = "UPDATE Ticket SET name = ?1, status = ?2 WHERE id = ?3";

            Query<?> query = session.createQuery(hql);
            query.setParameter(1, newName);    // ?1 → newName
            query.setParameter(2, newStatus);  // ?2 → newStatus
            query.setParameter(3, ticketId);   // ?3 → ticketId

            int rowsAffected = query.executeUpdate();
            // ────────────────────────────────────────────────────────────

            tx.commit();

            if (rowsAffected > 0) {
                System.out.println("  ✔ Updated Ticket ID=" + ticketId
                        + "  →  Name='" + newName
                        + "',  Status='" + newStatus + "'");
            } else {
                System.out.println("  ⚠ No Ticket found with ID=" + ticketId);
            }

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("  ✘ Update failed: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    /** Runs several update scenarios to demonstrate positional HQL. */
    public static void runUpdateExamples() {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  OPERATION II :  UPDATE via HQL (Positional Params)");
        System.out.println("══════════════════════════════════════════════════");

        updateTicketNameAndStatus(1, "Network Failure – Block A",  "In Progress");
        updateTicketNameAndStatus(2, "Printer Offline – 3rd Floor","Resolved");
        updateTicketNameAndStatus(3, "MATLAB License Renewal",     "Open");
        updateTicketNameAndStatus(4, "CCTV Repair – Main Gate",    "In Progress");
        updateTicketNameAndStatus(5, "Projector Bulb – Seminar Hall","Closed");

        System.out.println("  All updates applied successfully.\n");
    }

    // ═════════════════════════════════════════════════════════════════════
    //   DISPLAY  –  Fetch and print all Ticket records using HQL SELECT
    // ═════════════════════════════════════════════════════════════════════

    public static void displayAllTickets(String label) {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  " + label);
        System.out.println("══════════════════════════════════════════════════");

        Session session = SESSION_FACTORY.openSession();
        try {
            // HQL SELECT – retrieves all Ticket entities
            Query<Ticket> query = session.createQuery(
                    "FROM Ticket ORDER BY id", Ticket.class);

            List<Ticket> tickets = query.list();

            if (tickets.isEmpty()) {
                System.out.println("  (no records found)");
            } else {
                System.out.printf("  %-4s  %-35s  %-12s  %-12s  %-12s  %-8s  %-15s%n",
                        "ID", "Name", "Date", "Status", "Category", "Priority", "AssignedTo");
                System.out.println("  " + "─".repeat(110));
                for (Ticket t : tickets) {
                    System.out.printf("  %-4d  %-35s  %-12s  %-12s  %-12s  %-8s  %-15s%n",
                            t.getId(),
                            t.getName(),
                            t.getDate(),
                            t.getStatus(),
                            t.getCategory(),
                            t.getPriority(),
                            t.getAssignedTo());
                }
            }
        } catch (Exception e) {
            System.err.println("  ✘ Display failed: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    //   MAIN
    // ═════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║   Hibernate HQL Demo – Ticket Entity             ║");
        System.out.println("║   Database : fsadendexam                         ║");
        System.out.println("║   Package  : com.klef.fsad.exam                  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // ── I. Insert records ──────────────────────────────────────────
        insertAllTickets();

        // ── Display after insert ───────────────────────────────────────
        displayAllTickets("TICKETS AFTER INSERT");

        // ── II. Update Name & Status using HQL positional params ───────
        runUpdateExamples();

        // ── Display after update ───────────────────────────────────────
        displayAllTickets("TICKETS AFTER UPDATE");

        // ── Cleanup ────────────────────────────────────────────────────
        SESSION_FACTORY.close();
        System.out.println("\n  SessionFactory closed. Program complete.");
    }
}
