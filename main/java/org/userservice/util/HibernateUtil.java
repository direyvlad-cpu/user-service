package org.userservice.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.userservice.exception.DaoException;

public class HibernateUtil {

    private static volatile SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        SessionFactory local = sessionFactory;
        if (local == null) {
            synchronized (HibernateUtil.class) {
                local = sessionFactory;
                if (local == null) {
                    sessionFactory = local = buildSessionFactory();
                }
            }
        }
        return local;
    }

    private static SessionFactory buildSessionFactory() {
        try {
            StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                    .configure()          // читает hibernate.cfg.xml из classpath
                    .build();
            Metadata metadata = new MetadataSources(registry)
                    .getMetadataBuilder()
                    .build();
            return metadata.getSessionFactoryBuilder().build();
        } catch (Exception e) {
            throw new DaoException("Не удалось инициализировать Hibernate: " + e.getMessage(), e);
        }
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
