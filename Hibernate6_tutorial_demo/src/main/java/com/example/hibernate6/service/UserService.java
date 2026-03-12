package com.example.hibernate6.service;

import com.example.hibernate6.dto.UserDto;
import com.example.hibernate6.entity.User;

import java.util.List;

/**
 * ============================================================
 * UserService インターフェース（Hibernate 6 版）
 * ============================================================
 * Hibernate 4 版と同一のメソッド構成。
 * Service 層の設計は Hibernate のバージョンに依存しない。
 * ============================================================
 */
public interface UserService {

    /** テストデータを初期化して保存する */
    void initTestData();

    /** 全ユーザーを Entity で取得 */
    List<User> findAll();

    /** JPQL + setTupleTransformer で全ユーザーを DTO で取得 */
    List<UserDto> findAllAsDto();

    /** JPQL + setParameter + setTupleTransformer（部署フィルタ） */
    List<UserDto> findByDepartmentAsDto(String department);

    /** Native SQL + addScalar + setTupleTransformer */
    List<UserDto> findAllAsDtoByNativeSql();

    /** createNamedQuery() + setTupleTransformer */
    List<UserDto> findAllAsDtoByNamedQuery();

    /** createNamedQuery() + setParameter + setTupleTransformer */
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);
}
