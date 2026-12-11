import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Proveedor único (singleton) de la {@link SessionFactory} de Hibernate.
 * <p>
 * Lee la configuración de {@code hibernate.cfg.xml} y sobrescribe el usuario y la
 * contraseña con las variables de entorno {@code USER} y {@code PASSWORD}.
 */
public class SessionFactoryProvider {

    /** Fábrica de sesiones compartida por toda la aplicación. */
    private static SessionFactory SESSION_FACTORY =
            new Configuration()
                    .configure()
                    .setProperty("hibernate.connection.username", System.getenv("USER"))
                    .setProperty("hibernate.connection.password", System.getenv("PASSWORD"))
                    .buildSessionFactory();

    /** Constructor privado: clase de utilidad, no se instancia. */
    private SessionFactoryProvider() {}

    /**
     * Devuelve la fábrica de sesiones de Hibernate.
     *
     * @return la {@link SessionFactory} configurada
     */
    public static SessionFactory getSessionFactory() {return SESSION_FACTORY;
    }
}