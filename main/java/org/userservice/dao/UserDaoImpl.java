package org.userservice.dao;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.userservice.exception.DaoException;
import org.userservice.model.User;

import java.util.List;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    private static final Logger log = LoggerFactory.getLogger(UserDaoImpl.class);

    private final SessionFactory sessionFactory;

    public UserDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public User create(User user) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
            log.info("Создан пользователь: id={}", user.getId());
            return user;
        } catch (ConstraintViolationException e) {
            rollbackQuietly(tx);
            log.warn("Нарушение уникальности при создании пользователя: {}", e.getMessage());
            throw new DaoException("Пользователь с таким email уже существует", e);
        } catch (HibernateException e) {
            rollbackQuietly(tx);
            log.error("Ошибка при создании пользователя", e);
            throw new DaoException("Не удалось сохранить пользователя: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.get(User.class, id));
        } catch (HibernateException e) {
            log.error("Ошибка при поиске пользователя id={}", id, e);
            throw new DaoException("Не удалось найти пользователя id=" + id, e);
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User ORDER BY id", User.class).list();
        } catch (HibernateException e) {
            log.error("Ошибка при получении списка пользователей", e);
            throw new DaoException("Не удалось получить список пользователей", e);
        }
    }

    @Override
    public User update(User user) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            User managed = session.get(User.class, user.getId());
            if (managed == null) {
                throw new DaoException("Пользователь с id=" + user.getId() + " не найден");
            }
            managed.setName(user.getName());
            managed.setEmail(user.getEmail());
            managed.setAge(user.getAge());
            tx.commit();
            log.info("Обновлён пользователь: id={}", managed.getId());
            return managed;
        } catch (ConstraintViolationException e) {
            rollbackQuietly(tx);
            log.warn("Нарушение уникальности при обновлении пользователя: {}", e.getMessage());
            throw new DaoException("Пользователь с таким email уже существует", e);
        } catch (HibernateException e) {
            rollbackQuietly(tx);
            log.error("Ошибка при обновлении пользователя id={}", user.getId(), e);
            throw new DaoException("Не удалось обновить пользователя: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
                tx.commit();
                log.info("Удалён пользователь: id={}", id);
                return true;
            }
            tx.commit();
            return false;
        } catch (HibernateException e) {
            rollbackQuietly(tx);
            log.error("Ошибка при удалении пользователя id={}", id, e);
            throw new DaoException("Не удалось удалить пользователя id=" + id, e);
        }
    }

    private void rollbackQuietly(Transaction tx) {
        try {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
        } catch (RuntimeException e) {
            // намеренно игнорируем: сессия могла быть уже закрыта
        }
    }
}