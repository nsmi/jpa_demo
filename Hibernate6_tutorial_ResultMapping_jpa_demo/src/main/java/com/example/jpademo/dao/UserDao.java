package com.example.jpademo.dao;

import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;

import java.util.List;

/**
 * UserDao インターフェース。
 * 純粋な JPA 標準 API（jakarta.persistence.*）のみを使って実装する。
 */
public interface UserDao {

    void save(User user);

    // ── em.createQuery(jpql, Class) ───────────────────────────
    List<User>    findAllEntity();
    List<UserDto> findAllAsDtoByConstructorExpr();
    List<UserDto> findByDepartmentAsDtoByConstructorExpr(String department);

    // ── em.createNativeQuery(sql, mappingName) ────────────────
    List<UserDto> findAllAsDtoByNativeSql();
    List<UserDto> findByDepartmentAsDtoByNativeSql(String department);
    List<UserDto> findSummaryAsDtoByNativeSql();
    List<User>    findAllEntityByNativeSql();

    // ── em.createNamedQuery(name, Class) ─────────────────────
    List<UserDto> findAllAsDtoByNamedQuery();
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);

    // ── em.createNamedQuery(name)（Named Native Query）────────
    List<UserDto> findAllAsDtoByNamedNativeQuery();
    List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department);
    List<UserDto> findSummaryAsDtoByNamedNativeQuery();
    List<User>    findAllEntityByNamedNativeQuery();
}
