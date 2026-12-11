package jdbc;

import java.util.List;
import java.util.Optional;

public interface DAO <T> {
    Optional<T> findById(int id);
    List<T> findAll();
    T save(T obj);
    void update(T obj);
    void deleteById(int id);

}
