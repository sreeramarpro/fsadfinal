import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class App {

    public static void main(String[] args) {
        // 1. Configure and build the SessionFactory
        Configuration config = new Configuration();
        config.configure("hibernate.cfg.xml");
        config.addAnnotatedClass(Hospital.class);
        
        try (SessionFactory sessionFactory = config.buildSessionFactory()) {
            
            // 2. Perform Action: Insert a new record
            Long generatedId = insertHospital(sessionFactory, "City General", "Main trauma center for the downtown district.");
            
            System.out.println("-------------------------------------------------");
            
            // 3. Perform Action: View record based on the generated ID
            if (generatedId != null) {
                viewHospitalById(sessionFactory, generatedId);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Inserts a new Hospital record and returns the auto-generated ID.
     */
    private static Long insertHospital(SessionFactory sessionFactory, String name, String desc) {
        System.out.println("Attempting to insert a new Hospital record...");
        Transaction transaction = null;
        Long generatedId = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Hospital hospital = new Hospital(name, desc);
            
            // persist() is the standard JPA method to save an entity
            session.persist(hospital); 
            
            transaction.commit();
            
            generatedId = hospital.getId();
            System.out.println("Success! Inserted record with ID: " + generatedId);
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Failed to insert record.");
            e.printStackTrace();
        }
        return generatedId;
    }

    /**
     * Retrieves and prints a Hospital record based on its ID.
     */
    private static void viewHospitalById(SessionFactory sessionFactory, Long id) {
        System.out.println("Attempting to fetch Hospital with ID: " + id + "...");
        
        try (Session session = sessionFactory.openSession()) {
            // get() fetches the entity by its primary key
            Hospital hospital = session.get(Hospital.class, id);
            
            if (hospital != null) {
                System.out.println("Record Found:");
                System.out.println(hospital.toString());
            } else {
                System.out.println("No record found with ID: " + id);
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch record.");
            e.printStackTrace();
        }
    }
}