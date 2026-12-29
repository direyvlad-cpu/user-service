package org.userservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.userservice.dao.UserDao;
import org.userservice.dao.UserDaoImpl;
import org.userservice.exception.DaoException;
import org.userservice.model.User;
import org.userservice.util.HibernateUtil;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        UserDao userDao = new UserDaoImpl(HibernateUtil.getSessionFactory());

        log.info("Приложение user-service запущено");
        System.out.println("=== User Service (Hibernate + PostgreSQL) ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> createUser(userDao);
                    case "2" -> getUserById(userDao);
                    case "3" -> listUsers(userDao);
                    case "4" -> updateUser(userDao);
                    case "5" -> deleteUser(userDao);
                    case "0" -> {
                        running = false;
                        System.out.println("Выход...");
                    }
                    default -> System.out.println("Неизвестная команда: " + choice);
                }
            } catch (DaoException e) {
                System.out.println("Ошибка: " + e.getMessage());
                log.error("Ошибка операции", e);
            } catch (Exception e) {
                System.out.println("Непредвиденная ошибка: " + e.getMessage());
                log.error("Непредвиденная ошибка", e);
            }
        }

        scanner.close();
        HibernateUtil.shutdown();
        log.info("Приложение завершено");
    }

    private static void printMenu() {
        System.out.println("""
                ------------------------------------
                1 - Создать пользователя
                2 - Найти пользователя по id
                3 - Список всех пользователей
                4 - Обновить пользователя
                5 - Удалить пользователя
                0 - Выход
                Выберите действие:""");
    }

    private static void createUser(UserDao userDao) {
        System.out.print("Имя: ");
        String name = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        Integer age = readAge();

        User user = userDao.create(new User(name, email, age));
        System.out.println("Создан пользователь: " + user);
    }

    private static void getUserById(UserDao userDao) {
        Long id = readId();
        userDao.findById(id).ifPresentOrElse(
                user -> System.out.println(user),
                () -> System.out.println("Пользователь с id=" + id + " не найден")
        );
    }

    private static void listUsers(UserDao userDao) {
        List<User> users = userDao.findAll();
        if (users.isEmpty()) {
            System.out.println("Пользователей нет.");
        } else {
            users.forEach(System.out::println);
        }
    }

    private static void updateUser(UserDao userDao) {
        Long id = readId();
        User existing = userDao.findById(id).orElse(null);
        if (existing == null) {
            System.out.println("Пользователь с id=" + id + " не найден");
            return;
        }

        System.out.print("Новое имя [" + existing.getName() + "]: ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) existing.setName(name);

        System.out.print("Новый email [" + existing.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) existing.setEmail(email);

        System.out.print("Новый возраст [" + existing.getAge() + "]: ");
        String ageInput = scanner.nextLine().trim();
        if (!ageInput.isEmpty()) {
            try {
                existing.setAge(Integer.parseInt(ageInput));
            } catch (NumberFormatException e) {
                System.out.println("Возраст должен быть числом — обновление отменено.");
                return;
            }
        }

        User updated = userDao.update(existing);
        System.out.println("Обновлён: " + updated);
    }

    private static void deleteUser(UserDao userDao) {
        Long id = readId();
        boolean deleted = userDao.deleteById(id);
        System.out.println(deleted
                ? "Пользователь удалён."
                : "Пользователь с id=" + id + " не найден.");
    }

    private static Integer readAge() {
        while (true) {
            System.out.print("Возраст: ");
            String input = scanner.nextLine().trim();
            try {
                int age = Integer.parseInt(input);
                if (age < 0 || age > 150) {
                    System.out.println("Введите возраст от 0 до 150.");
                    continue;
                }
                return age;
            } catch (NumberFormatException e) {
                System.out.println("Возраст должен быть числом.");
            }
        }
    }

    private static Long readId() {
        while (true) {
            System.out.print("Введите id: ");
            String input = scanner.nextLine().trim();
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("id должен быть числом.");
            }
        }
    }
}