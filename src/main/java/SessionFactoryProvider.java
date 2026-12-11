package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionFactoryProvider {

    private static SessionFactory SESSION_FACTORY =
            new Configuration()
                    .configure()
                    .setProperty("hibernate.connection.username", System.getenv("USER"))
                    .setProperty("hibernate.connection.password", System.getenv("PASSWORD"))
                    .buildSessionFactory();

    private SessionFactoryProvider() {}

    public static SessionFactory getSessionFactory() {return SESSION_FACTORY;
    }
}