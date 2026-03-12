package com.example.hibernate6.dao;

import com.example.hibernate6.dto.UserDto;
import com.example.hibernate6.entity.User;

import java.util.List;

/**
 * ============================================================
 * UserDao インターフェース
 * ============================================================
 * Hibernate 4 版と同じメソッド構成を維持し、
 * 実装（UserDaoImpl）内での API の違いを際立たせる。
 * ============================================================
 */
public interface UserDao {

    /** ユーザーを新規保存する */
    void save(User user);

    /** IDでユーザーを1件取得する */
    User findById(Long id);

    /** 全ユーザーを Entity リストで取得する（通常の JPQL） */
    List<User> findAll();

    /**
     * ─────────────────────────────────────────────────────────
     * setTupleTransformer で全ユーザーを DTO で取得する
     * （Hibernate 4 の AliasToBeanResultTransformer に相当）
     * ─────────────────────────────────────────────────────────
     */
    List<UserDto> findAllAsDto();

    /**
     * ─────────────────────────────────────────────────────────
     * setTupleTransformer + setParameter（部署フィルタ）
     * ─────────────────────────────────────────────────────────
     */
    List<UserDto> findByDepartmentAsDto(String department);

    /**
     * ─────────────────────────────────────────────────────────
     * Native SQL + setTupleTransformer + addScalar
     * ─────────────────────────────────────────────────────────
     */
    List<UserDto> findAllAsDtoByNativeSql();

    /**
     * ─────────────────────────────────────────────────────────
     * createNamedQuery() + setTupleTransformer
     * （Hibernate 4 の getNamedQuery() に相当）
     * ─────────────────────────────────────────────────────────
     */
    List<UserDto> findAllAsDtoByNamedQuery();

    /**
     * ─────────────────────────────────────────────────────────
     * createNamedQuery() + setParameter + setTupleTransformer
     * ─────────────────────────────────────────────────────────
     */
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);
}
