package kpi.crawler.repository;

import java.util.List;
import java.util.Optional;

/** Шаблон Repository: колекція сутностей з точки зору клієнтського коду. */
public interface Repository<T> {
    T add(T entity);

    Optional<T> getById(long id);

    List<T> getAll();

    void update(T entity);

    void delete(long id);
}
